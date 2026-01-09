package io.github.sainm.core;

import io.github.sainm.core.common.ParseResult;
import io.github.sainm.core.common.Parser;
import io.github.sainm.core.common.ParserFactory;
import io.github.sainm.core.css.CssParser;
import io.github.sainm.core.js.JsParser;
import io.github.sainm.core.jsp.JspParser;

import java.util.Optional;

/**
 * Facade class providing convenient access to all parsers.
 * Automatically registers all built-in parsers with the factory.
 */
public final class Parsers {
    
    private static final CssParser CSS_PARSER = new CssParser();
    private static final JsParser JS_PARSER = new JsParser();
    private static final JspParser JSP_PARSER = new JspParser();
    
    static {
        // Register all built-in parsers
        ParserFactory factory = ParserFactory.getInstance();
        factory.register(CSS_PARSER);
        factory.register(JS_PARSER);
        factory.register(JSP_PARSER);
    }
    
    private Parsers() {
        // Utility class
    }
    
    /**
     * Gets the CSS parser instance.
     */
    public static CssParser css() {
        return CSS_PARSER;
    }
    
    /**
     * Gets the JavaScript parser instance.
     */
    public static JsParser js() {
        return JS_PARSER;
    }
    
    /**
     * Gets the JSP/HTML parser instance.
     */
    public static JspParser jsp() {
        return JSP_PARSER;
    }
    
    /**
     * Gets a parser for the given file extension.
     *
     * @param extension the file extension (e.g., "css", "js", "jsp")
     * @return Optional containing the parser if found
     */
    public static Optional<Parser<?>> forExtension(String extension) {
        return ParserFactory.getInstance().getParser(extension);
    }
    
    /**
     * Gets a parser for the given file path based on its extension.
     *
     * @param filePath the file path
     * @return Optional containing the parser if found
     */
    public static Optional<Parser<?>> forFile(String filePath) {
        return ParserFactory.getInstance().getParserForFile(filePath);
    }
    
    /**
     * Parses a file using the appropriate parser based on file extension.
     *
     * @param filePath the file path
     * @return the parse result
     */
    public static ParseResult<?> parseFile(String filePath) {
        return ParserFactory.getInstance().parseFile(filePath);
    }
    
    /**
     * Gets the parser factory for advanced usage.
     */
    public static ParserFactory factory() {
        return ParserFactory.getInstance();
    }
}
