package io.github.sainm.core.common;

/**
 * Common interface for parse errors across all parsers.
 */
public interface ParseError {
    
    /**
     * Gets the error message.
     */
    String getMessage();
    
    /**
     * Gets the line number where the error occurred (1-based).
     */
    int getLine();
    
    /**
     * Gets the column number where the error occurred (1-based).
     */
    int getColumn();
}
