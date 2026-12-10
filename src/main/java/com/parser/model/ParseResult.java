package com.parser.model;

import java.util.Collections;
import java.util.List;

// Модель результата синтаксического анализа
public final class ParseResult {

	private final List<SyntaxError> errors;
	private final int declarationsCount;

	// Инициализация результата разбора
	public ParseResult(List<SyntaxError> errors, int declarationsCount) {
		this.errors = Collections.unmodifiableList(errors);
		this.declarationsCount = declarationsCount;
	}

	// Возврат неизменяемого списка найденных ошибок
	public List<SyntaxError> getErrors() {
		return errors;
	}

	// Возврат количества успешно разобранных объявлений констант
	public int getDeclarationsCount() {
		return declarationsCount;
	}

	// Проверка отсутствия синтаксических ошибок
	public boolean isSuccess() {
		return errors.isEmpty();
	}
}
