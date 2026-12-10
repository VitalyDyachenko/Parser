package com.parser.core;

// Перечисление состояний конечного автомата для разбора десятичных констант Java
public enum ParserState {

	// Начало разбора ключевого слова final
	START_FINAL_F("символ 'f' (начало 'final')") {
		@Override
		public ParserState next(char ch) {
			return ch == 'f' ? FINAL_I : null;
		}
	},
	FINAL_I("символ 'i' в слове 'final'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'i' ? FINAL_N : null;
		}
	},
	FINAL_N("символ 'n' в слове 'final'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'n' ? FINAL_A : null;
		}
	},
	FINAL_A("символ 'a' в слове 'final'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'a' ? FINAL_L : null;
		}
	},
	FINAL_L("символ 'l' в слове 'final'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'l' ? SPACE_AFTER_FINAL_REQ : null;
		}
	},

	// Обязательный разделитель после final
	SPACE_AFTER_FINAL_REQ("пробельный символ после 'final'") {
		@Override
		public ParserState next(char ch) {
			return Character.isWhitespace(ch) ? SPACE_AFTER_FINAL_OPT : null;
		}
	},
	SPACE_AFTER_FINAL_OPT("пробельный символ или символ 'd' (начало 'double')") {
		@Override
		public ParserState next(char ch) {
			if (Character.isWhitespace(ch)) {
				return SPACE_AFTER_FINAL_OPT;
			}
			return ch == 'd' ? DOUBLE_O : null;
		}
	},

	// Разбор ключевого слова double
	DOUBLE_O("символ 'o' в слове 'double'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'o' ? DOUBLE_U : null;
		}
	},
	DOUBLE_U("символ 'u' в слове 'double'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'u' ? DOUBLE_B : null;
		}
	},
	DOUBLE_B("символ 'b' в слове 'double'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'b' ? DOUBLE_L : null;
		}
	},
	DOUBLE_L("символ 'l' в слове 'double'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'l' ? DOUBLE_E : null;
		}
	},
	DOUBLE_E("символ 'e' в слове 'double'") {
		@Override
		public ParserState next(char ch) {
			return ch == 'e' ? SPACE_AFTER_DOUBLE_REQ : null;
		}
	},

	// Обязательный разделитель после double
	SPACE_AFTER_DOUBLE_REQ("пробельный символ после 'double'") {
		@Override
		public ParserState next(char ch) {
			return Character.isWhitespace(ch) ? SPACE_AFTER_DOUBLE_OPT : null;
		}
	},
	SPACE_AFTER_DOUBLE_OPT("пробельный символ или начало идентификатора (латинская буква, '_', '$')") {
		@Override
		public ParserState next(char ch) {
			if (Character.isWhitespace(ch)) {
				return SPACE_AFTER_DOUBLE_OPT;
			}
			return isIdStart(ch) ? ID_REM : null;
		}
	},

	// Разбор идентификатора константы
	ID_REM("символ идентификатора (латинская буква, цифра, '_', '$'), пробельный символ или '='") {
		@Override
		public ParserState next(char ch) {
			if (isIdChar(ch)) {
				return ID_REM;
			}
			if (Character.isWhitespace(ch)) {
				return AFTER_ID;
			}
			return ch == '=' ? AFTER_EQ : null;
		}
	},
	AFTER_ID("пробельный символ или '='") {
		@Override
		public ParserState next(char ch) {
			if (Character.isWhitespace(ch)) {
				return AFTER_ID;
			}
			return ch == '=' ? AFTER_EQ : null;
		}
	},

	// Разбор знака равенства и начала числового литерала
	AFTER_EQ("пробельный символ, знак ('+', '-'), цифра или '.'") {
		@Override
		public ParserState next(char ch) {
			if (Character.isWhitespace(ch)) {
				return AFTER_EQ;
			}
			if (ch == '+' || ch == '-') {
				return AFTER_SIGN;
			}
			if (isDigit(ch)) {
				return INT_PART;
			}
			return ch == '.' ? DOT_START : null;
		}
	},
	AFTER_SIGN("пробельный символ, цифра или '.'") {
		@Override
		public ParserState next(char ch) {
			if (Character.isWhitespace(ch)) {
				return AFTER_SIGN;
			}
			if (isDigit(ch)) {
				return INT_PART;
			}
			return ch == '.' ? DOT_START : null;
		}
	},

	// Разбор целой и дробной частей числа
	INT_PART("цифра, '.', 'E' или 'e'") {
		@Override
		public ParserState next(char ch) {
			if (isDigit(ch)) {
				return INT_PART;
			}
			if (ch == '.') {
				return DOT_AFTER_INT;
			}
			if (ch == 'E' || ch == 'e') {
				return EXP_SIGN_OR_DIGIT;
			}
			return null;
		}
	},
	DOT_START("цифра после десятичной точки") {
		@Override
		public ParserState next(char ch) {
			return isDigit(ch) ? FRAC_PART : null;
		}
	},
	DOT_AFTER_INT("цифра, 'E', 'e', суффикс ('f', 'F', 'd', 'D'), пробельный символ или ';'") {
		@Override
		public ParserState next(char ch) {
			if (isDigit(ch)) {
				return FRAC_PART;
			}
			if (ch == 'E' || ch == 'e') {
				return EXP_SIGN_OR_DIGIT;
			}
			if (isFloatSuffix(ch)) {
				return SUFFIX;
			}
			if (Character.isWhitespace(ch)) {
				return BEFORE_SEMI;
			}
			return ch == ';' ? DONE : null;
		}
	},
	FRAC_PART("цифра, 'E', 'e', суффикс ('f', 'F', 'd', 'D'), пробельный символ или ';'") {
		@Override
		public ParserState next(char ch) {
			if (isDigit(ch)) {
				return FRAC_PART;
			}
			if (ch == 'E' || ch == 'e') {
				return EXP_SIGN_OR_DIGIT;
			}
			if (isFloatSuffix(ch)) {
				return SUFFIX;
			}
			if (Character.isWhitespace(ch)) {
				return BEFORE_SEMI;
			}
			return ch == ';' ? DONE : null;
		}
	},

	// Разбор экспоненциальной части числа
	EXP_SIGN_OR_DIGIT("знак ('+', '-') или цифра порядка") {
		@Override
		public ParserState next(char ch) {
			if (ch == '+' || ch == '-') {
				return EXP_FIRST_DIGIT;
			}
			return isDigit(ch) ? EXP_DIGITS : null;
		}
	},
	EXP_FIRST_DIGIT("цифра порядка") {
		@Override
		public ParserState next(char ch) {
			return isDigit(ch) ? EXP_DIGITS : null;
		}
	},
	EXP_DIGITS("цифра, суффикс ('f', 'F', 'd', 'D'), пробельный символ или ';'") {
		@Override
		public ParserState next(char ch) {
			if (isDigit(ch)) {
				return EXP_DIGITS;
			}
			if (isFloatSuffix(ch)) {
				return SUFFIX;
			}
			if (Character.isWhitespace(ch)) {
				return BEFORE_SEMI;
			}
			return ch == ';' ? DONE : null;
		}
	},

	// Разбор суффикса вещественного числа и завершающей точки с запятой
	SUFFIX("пробельный символ или ';'") {
		@Override
		public ParserState next(char ch) {
			if (Character.isWhitespace(ch)) {
				return BEFORE_SEMI;
			}
			return ch == ';' ? DONE : null;
		}
	},
	BEFORE_SEMI("пробельный символ или ';'") {
		@Override
		public ParserState next(char ch) {
			if (Character.isWhitespace(ch)) {
				return BEFORE_SEMI;
			}
			return ch == ';' ? DONE : null;
		}
	},

	// Конечное состояние успешного разбора объявления константы
	DONE("") {
		@Override
		public ParserState next(char ch) {
			return null;
		}
	};

	private final String expectedDescription;

	ParserState(String expectedDescription) {
		this.expectedDescription = expectedDescription;
	}

	// Вычисление следующего состояния автомата по входному символу
	public abstract ParserState next(char ch);

	// Проверка допустимости символа в текущем состоянии
	public boolean accepts(char ch) {
		return next(ch) != null;
	}

	// Возврат описания ожидаемых символов для диагностики ошибок
	public String getExpectedDescription() {
		return expectedDescription;
	}

	// Проверка принадлежности символа к латинскому алфавиту
	private static boolean isAsciiLetter(char ch) {
		return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
	}

	// Проверка принадлежности символа к десятичным цифрам
	private static boolean isDigit(char ch) {
		return ch >= '0' && ch <= '9';
	}

	// Проверка допустимости символа в начале идентификатора
	private static boolean isIdStart(char ch) {
		return isAsciiLetter(ch) || ch == '_' || ch == '$';
	}

	// Проверка допустимости символа в теле идентификатора
	private static boolean isIdChar(char ch) {
		return isIdStart(ch) || isDigit(ch);
	}

	// Проверка принадлежности символа к суффиксам вещественного литерала
	private static boolean isFloatSuffix(char ch) {
		return ch == 'f' || ch == 'F' || ch == 'd' || ch == 'D';
	}
}
