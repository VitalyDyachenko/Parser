package com.parser.model;

// Модель синтаксической ошибки с привязкой к позиции в тексте
public final class SyntaxError {

	private final String filePath;
	private final int line;
	private final int column;
	private final String message;

	// Инициализация объекта синтаксической ошибки
	public SyntaxError(String filePath, int line, int column, String message) {
		this.filePath = filePath;
		this.line = line;
		this.column = column;
		this.message = message;
	}

	// Возврат пути к файлу
	public String getFilePath() {
		return filePath;
	}

	// Возврат номера строки
	public int getLine() {
		return line;
	}

	// Возврат номера столбца
	public int getColumn() {
		return column;
	}

	// Возврат текста сообщения об ошибке
	public String getMessage() {
		return message;
	}

	@Override
	public String toString() {
		return String.format("%s:%d:%d: %s", filePath, line, column, message);
	}
}
