package io.github.sainm.core.common;

/**
 * Base exception for parsing errors such as file not found or read failures.
 */
public class ParseException extends RuntimeException {

    public ParseException(String message) {
        super(message);
    }

    public ParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
