package com.parser.core;

// Интерфейс стратегии нейтрализации синтаксических ошибок
public interface RecoveryStrategy {

	// Восстановление входного потока до допустимого символа для заданного состояния
	boolean recover(SourceCursor cursor, ParserState state);
}
