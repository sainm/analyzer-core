package io.github.sainm.core.common;

import java.util.List;

/**
 * Common interface for parse results across all parsers.
 *
 * @param <E> the type of parse error
 */
public interface ParseResult<E extends ParseError> {
    
    /**
     * Gets the file name if parsed from a file, null otherwise.
     */
    String getFileName();
    
    /**
     * Gets the list of parse errors.
     */
    List<E> getErrors();
    
    /**
     * Checks if there are any parse errors.
     */
    default boolean hasErrors() {
        List<E> errors = getErrors();
        return errors != null && !errors.isEmpty();
    }
    
    /**
     * Checks if parsing was successful (no errors).
     */
    default boolean isSuccess() {
        return !hasErrors();
    }
}
