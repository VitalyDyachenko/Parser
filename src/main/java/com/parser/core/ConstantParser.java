package com.parser.core;

import com.parser.model.ParseResult;
import com.parser.model.SyntaxError;

import java.util.ArrayList;
import java.util.List;

// Синтаксический анализатор объявлений вещественных десятичных констант Java
public class ConstantParser implements Parser {

	private final RecoveryStrategy recoveryStrategy;

	// Создание парсера со стратегией нейтрализации ошибок по методу Айронса
	public ConstantParser() {
		this(new IronsRecoveryStrategy());
	}

	// Создание парсера с пользовательской стратегией восстановления
	public ConstantParser(RecoveryStrategy recoveryStrategy) {
		this.recoveryStrategy = recoveryStrategy;
	}

	// Последовательный разбор всех объявлений констант во входном тексте
	@Override
	public ParseResult parse(String input, String filePath) {
		String effectivePath = (filePath == null || filePath.isBlank()) ? "Безымянный" : filePath;
		SourceCursor cursor = new SourceCursor(input);
		List<SyntaxError> errors = new ArrayList<>();
		int declarationsCount = 0;

		while (cursor.hasNext()) {
			cursor.skipWhitespace();
			if (!cursor.hasNext()) {
				break;
			}

			boolean completed = parseSingleDeclaration(cursor, effectivePath, errors);
			if (completed) {
				declarationsCount++;
			} else {
				break;
			}
		}

		return new ParseResult(errors, declarationsCount);
	}

	// Разбор одного объявления константы от ключевого слова final до точки с запятой
	private boolean parseSingleDeclaration(SourceCursor cursor, String filePath, List<SyntaxError> errors) {
		ParserState state = ParserState.START_FINAL_F;

		while (state != ParserState.DONE) {
			if (!cursor.hasNext()) {
				errors.add(new SyntaxError(
						filePath,
						cursor.getLine(),
						cursor.getColumn(),
						"Неожиданный конец текста. Ожидалось: " + state.getExpectedDescription()
				));
				return false;
			}

			char current = cursor.peek();
			ParserState nextState = state.next(current);

			if (nextState != null) {
				cursor.advance();
				state = nextState;
			} else {
				errors.add(new SyntaxError(
						filePath,
						cursor.getLine(),
						cursor.getColumn(),
						"Недопустимый символ '" + formatChar(current) + "'. Ожидалось: " + state.getExpectedDescription()
				));

				// Применение метода Айронса для продолжения разбора после ошибки
				boolean recovered = recoveryStrategy.recover(cursor, state);
				if (!recovered) {
					return false;
				}
			}
		}

		return true;
	}

	// Форматирование управляющих и пробельных символов для вывода в таблицу ошибок
	private String formatChar(char ch) {
		return switch (ch) {
			case '\n' -> "\\n";
			case '\r' -> "\\r";
			case '\t' -> "\\t";
			case ' ' -> "пробел";
			default -> String.valueOf(ch);
		};
	}
}
