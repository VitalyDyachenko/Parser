package com.parser.core;

// Реализация нейтрализации синтаксических ошибок по методу Айронса для автоматной грамматики
public class IronsRecoveryStrategy implements RecoveryStrategy {

	// Последовательное удаление символов до появления допустимого символа в текущем состоянии
	@Override
	public boolean recover(SourceCursor cursor, ParserState state) {
		if (!cursor.hasNext()) {
			return false;
		}

		// Удаление ошибочного символа
		cursor.advance();

		// Пропуск символов до первого допустимого для текущего состояния автомата
		while (cursor.hasNext() && !state.accepts(cursor.peek())) {
			cursor.advance();
		}

		return cursor.hasNext();
	}
}
