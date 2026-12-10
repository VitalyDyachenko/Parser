package com.parser.core;

import com.parser.model.ParseResult;

// Интерфейс синтаксического анализатора
public interface Parser {

	// Выполнение синтаксического анализа входного текста
	ParseResult parse(String input, String filePath);
}
