package io.github.sainm.core.jsp;

import io.github.sainm.core.common.ParseException;

/**
 * Exception thrown when JSP/HTML parsing fails due to file access issues.
 */
public class JspParseException extends ParseException {

    public JspParseException(String message) {
        super(message);
    }

    public JspParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
