package io.github.sainm.core.jsp;

import io.github.sainm.core.common.ParseError;

/**
 * Represents a single JSP/HTML parse error with location information.
 */
public class JspParseError implements ParseError {
    private final String message;
    private final int line;
    private final int column;

    public JspParseError(String message, int line, int column) {
        this.message = message;
        this.line = line;
        this.column = column;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public int getLine() {
        return line;
    }

    @Override
    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        return "JspParseError{" +
                "message='" + message + '\'' +
                ", line=" + line +
                ", column=" + column +
                '}';
    }
}
