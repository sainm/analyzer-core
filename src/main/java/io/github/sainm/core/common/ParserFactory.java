package io.github.sainm.core.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Factory for creating parsers based on file type.
 * Uses the Factory pattern to provide appropriate parser instances.
 */
public class ParserFactory {
    
    private static final ParserFactory INSTANCE = new ParserFactory();
    
    private final List<Parser<?>> registeredParsers = new ArrayList<>();
    
    private ParserFactory() {
    }
    
    /**
     * Gets the singleton instance.
     */
    public static ParserFactory getInstance() {
        return INSTANCE;
    }
    
    /**
     * Registers a parser with the factory.
     *
     * @param parser the parser to register
     */
    public void register(Parser<?> parser) {
        if (!registeredParsers.contains(parser)) {
            registeredParsers.add(parser);
        }
    }
    
    /**
     * Unregisters a parser from the factory.
     *
     * @param parser the parser to unregister
     */
    public void unregister(Parser<?> parser) {
        registeredParsers.remove(parser);
    }
    
    /**
     * Gets a parser for the given file extension.
     *
     * @param extension the file extension (e.g., "css", "js", "jsp")
     * @return Optional containing the parser if found
     */
    public Optional<Parser<?>> getParser(String extension) {
        return registeredParsers.stream()
                .filter(p -> p.supports(extension))
                .findFirst();
    }
    
    /**
     * Gets a parser for the given file path based on its extension.
     *
     * @param filePath the file path
     * @return Optional containing the parser if found
     */
    public Optional<Parser<?>> getParserForFile(String filePath) {
        String extension = extractExtension(filePath);
        return getParser(extension);
    }
    
    /**
     * Parses a file using the appropriate parser.
     *
     * @param filePath the file path
     * @return the parse result
     * @throws ParseException if no parser found or parsing fails
     */
    public ParseResult<?> parseFile(String filePath) {
        Parser<?> parser = getParserForFile(filePath)
                .orElseThrow(() -> new ParseException(
                        "No parser found for file: " + filePath));
        return parser.parseFile(filePath);
    }
    
    /**
     * Gets all registered parsers.
     */
    public List<Parser<?>> getRegisteredParsers() {
        return new ArrayList<>(registeredParsers);
    }
    
    /**
     * Clears all registered parsers.
     */
    public void clear() {
        registeredParsers.clear();
    }
    
    /**
     * Extracts file extension from path.
     */
    private String extractExtension(String filePath) {
        if (filePath == null) return "";
        int lastDot = filePath.lastIndexOf('.');
        if (lastDot < 0 || lastDot == filePath.length() - 1) {
            return "";
        }
        return filePath.substring(lastDot + 1);
    }
}
