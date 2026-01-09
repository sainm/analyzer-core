package io.github.sainm.core.css;

import io.github.sainm.core.common.ParseException;

/**
 * Exception thrown when CSS parsing encounters an unrecoverable error,
 * such as file not found or file read failure.
 */
public class CssParseException extends ParseException {

    public CssParseException(String message) {
        super(message);
    }

    public CssParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
