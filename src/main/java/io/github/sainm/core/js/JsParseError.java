package io.github.sainm.core.js;

import io.github.sainm.core.common.ParseError;

/**
 * Represents a single JavaScript parse error with location information.
 */
public class JsParseError implements ParseError {
    private final String message;
    private final int line;
    private final int column;

    public JsParseError(String message, int line, int column) {
        this.message = message;
        this.line = line;
        this.column = column;
    }

    public String getMessage() {
        return message;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        return "JsParseError{" +
                "message='" + message + '\'' +
                ", line=" + line +
                ", column=" + column +
                '}';
    }
}
