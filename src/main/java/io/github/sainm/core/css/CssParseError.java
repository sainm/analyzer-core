package io.github.sainm.core.css;

import io.github.sainm.core.common.ParseError;

/**
 * Represents a single CSS parse error with location information.
 */
public class CssParseError implements ParseError {
    private final String message;
    private final int line;
    private final int column;

    public CssParseError(String message, int line, int column) {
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
        return "CssParseError{" +
                "message='" + message + '\'' +
                ", line=" + line +
                ", column=" + column +
                '}';
    }
}
