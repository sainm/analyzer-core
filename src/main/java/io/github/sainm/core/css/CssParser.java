package io.github.sainm.core.css;

import com.helger.css.ICSSWriterSettings;
import com.helger.css.decl.CSSDeclaration;
import com.helger.css.decl.CSSStyleRule;
import com.helger.css.decl.CascadingStyleSheet;
import com.helger.css.reader.CSSReader;
import com.helger.css.reader.errorhandler.CollectingCSSParseErrorHandler;
import com.helger.css.writer.CSSWriterSettings;
import io.github.sainm.core.common.Parser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * CSS parser that uses ph-css library to parse CSS files and strings.
 * Implements the Parser strategy interface.
 */
public class CssParser implements Parser<CssParseResult> {

    private static final ICSSWriterSettings WRITER_SETTINGS = CSSWriterSettings.DEFAULT_SETTINGS;
    private static final String[] SUPPORTED_EXTENSIONS = {"css"};

    @Override
    public String[] getSupportedExtensions() {
        return SUPPORTED_EXTENSIONS;
    }

    @Override
    public CssParseResult parseString(String cssContent) {
        CollectingCSSParseErrorHandler errorHandler = new CollectingCSSParseErrorHandler();
        
        CascadingStyleSheet stylesheet = CSSReader.readFromString(cssContent, StandardCharsets.UTF_8, errorHandler);
        
        // If stylesheet is null, create an empty one
        if (stylesheet == null) {
            stylesheet = new CascadingStyleSheet();
        }
        
        // Convert ph-css errors to our CssParseError
        List<CssParseError> errors = convertErrors(errorHandler);
        
        // Extract property information
        List<CssPropertyInfo> properties = extractProperties(stylesheet);
        
        return new CssParseResult(null, stylesheet, properties, errors);
    }

    @Override
    public CssParseResult parseFile(String filePath) {
        File file = new File(filePath);
        
        if (!file.exists()) {
            throw new CssParseException("CSS file not found: " + filePath);
        }
        
        if (!file.canRead()) {
            throw new CssParseException("Cannot read CSS file: " + filePath);
        }
        
        CollectingCSSParseErrorHandler errorHandler = new CollectingCSSParseErrorHandler();
        
        CascadingStyleSheet stylesheet = CSSReader.readFromFile(file, StandardCharsets.UTF_8, errorHandler);
        
        // If stylesheet is null, create an empty one
        if (stylesheet == null) {
            stylesheet = new CascadingStyleSheet();
        }
        
        // Convert ph-css errors to our CssParseError
        List<CssParseError> errors = convertErrors(errorHandler);
        
        // Extract property information
        List<CssPropertyInfo> properties = extractProperties(stylesheet);
        
        return new CssParseResult(file.getName(), stylesheet, properties, errors);
    }

    /**
     * Converts ph-css parse errors to our CssParseError objects.
     */
    private List<CssParseError> convertErrors(CollectingCSSParseErrorHandler errorHandler) {
        List<CssParseError> errors = new ArrayList<>();
        
        for (com.helger.css.reader.errorhandler.CSSParseError phError : errorHandler.getAllParseErrors()) {
            String message = phError.getErrorMessage();
            int line = 0;
            int column = 0;
            
            // Get line/column from the last valid token if available
            if (phError.getLastValidToken() != null) {
                line = phError.getLastValidToken().getEndLine();
                column = phError.getLastValidToken().getEndColumn();
            }
            
            errors.add(new CssParseError(message, line, column));
        }
        
        return errors;
    }

    /**
     * Extracts property information from all style rules in the stylesheet.
     */
    private List<CssPropertyInfo> extractProperties(CascadingStyleSheet stylesheet) {
        List<CssPropertyInfo> properties = new ArrayList<>();
        
        for (CSSStyleRule rule : stylesheet.getAllStyleRules()) {
            String selector = rule.getSelectorsAsCSSString(WRITER_SETTINGS, 0);
            
            for (CSSDeclaration declaration : rule.getAllDeclarations()) {
                String propertyName = declaration.getProperty();
                String propertyValue = declaration.getExpressionAsCSSString();
                
                // Get source location from declaration
                int line = 0;
                int column = 0;
                if (declaration.getSourceLocation() != null) {
                    line = declaration.getSourceLocation().getFirstTokenBeginLineNumber();
                    column = declaration.getSourceLocation().getFirstTokenBeginColumnNumber();
                }
                
                properties.add(new CssPropertyInfo(selector, propertyName, propertyValue, line, column));
            }
        }
        
        return properties;
    }
}
