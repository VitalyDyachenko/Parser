package com.parser.core;

// Курсор для посимвольного чтения входного текста с отслеживанием строки и столбца
public class SourceCursor {

	private final String source;
	private int position;
	private int line;
	private int column;

	// Инициализация курсора в начале входной строки
	public SourceCursor(String source) {
		this.source = source != null ? source : "";
		this.position = 0;
		this.line = 1;
		this.column = 1;
	}

	// Проверка наличия непрочитанных символов
	public boolean hasNext() {
		return position < source.length();
	}

	// Чтение текущего символа без смещения позиции
	public char peek() {
		return source.charAt(position);
	}

	// Смещение позиции на один символ вперед с обновлением координат
	public char advance() {
		char current = source.charAt(position);
		position++;

		if (current == '\n') {
			line++;
			column = 1;
		} else if (current == '\r') {
			if (position < source.length() && source.charAt(position) == '\n') {
				column++;
			} else {
				line++;
				column = 1;
			}
		} else {
			column++;
		}

		return current;
	}

	// Пропуск пробельных символов и переводов строк
	public void skipWhitespace() {
		while (hasNext() && Character.isWhitespace(peek())) {
			advance();
		}
	}

	// Возврат текущего номера строки
	public int getLine() {
		return line;
	}

	// Возврат текущего номера столбца
	public int getColumn() {
		return column;
	}
}
