package io.github.sainm.core.common;

/**
 * Strategy interface for all parsers.
 * Defines the common contract for parsing files and strings.
 *
 * @param <R> the type of parse result
 */
public interface Parser<R extends ParseResult<?>> {
    
    /**
     * Parses content from a string.
     *
     * @param content the content to parse
     * @return the parse result
     */
    R parseString(String content);
    
    /**
     * Parses content from a file.
     *
     * @param filePath path to the file
     * @return the parse result
     * @throws ParseException if the file cannot be read
     */
    R parseFile(String filePath);
    
    /**
     * Gets the file extensions this parser supports.
     *
     * @return array of supported extensions (e.g., "css", "js")
     */
    String[] getSupportedExtensions();
    
    /**
     * Checks if this parser supports the given file extension.
     *
     * @param extension the file extension (without dot)
     * @return true if supported
     */
    default boolean supports(String extension) {
        if (extension == null) return false;
        String ext = extension.toLowerCase();
        for (String supported : getSupportedExtensions()) {
            if (supported.equalsIgnoreCase(ext)) {
                return true;
            }
        }
        return false;
    }
}
