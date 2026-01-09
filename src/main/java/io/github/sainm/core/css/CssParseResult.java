package io.github.sainm.core.css;

import com.helger.css.decl.CascadingStyleSheet;
import io.github.sainm.core.common.ParseResult;

import java.util.List;

/**
 * Encapsulates the result of CSS parsing, including the stylesheet,
 * property information, and any errors encountered.
 */
public class CssParseResult implements ParseResult<CssParseError> {
    private final String fileName;
    private final CascadingStyleSheet stylesheet;
    private final List<CssPropertyInfo> properties;
    private final List<CssParseError> errors;

    public CssParseResult(String fileName, CascadingStyleSheet stylesheet,
                          List<CssPropertyInfo> properties, List<CssParseError> errors) {
        this.fileName = fileName;
        this.stylesheet = stylesheet;
        this.properties = properties;
        this.errors = errors;
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    public CascadingStyleSheet getStylesheet() {
        return stylesheet;
    }

    public List<CssPropertyInfo> getProperties() {
        return properties;
    }

    @Override
    public List<CssParseError> getErrors() {
        return errors;
    }
}
