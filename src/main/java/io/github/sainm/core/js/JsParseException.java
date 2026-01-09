package io.github.sainm.core.js;

import io.github.sainm.core.common.ParseException;

/**
 * Exception thrown when JavaScript parsing encounters an unrecoverable error.
 */
public class JsParseException extends ParseException {

    public JsParseException(String message) {
        super(message);
    }

    public JsParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
