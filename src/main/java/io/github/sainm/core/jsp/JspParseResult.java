package io.github.sainm.core.jsp;

import io.github.sainm.core.common.ParseResult;
import net.htmlparser.jericho.Source;

import java.util.List;

/**
 * Encapsulates the result of JSP/HTML parsing, including the source document,
 * element information, and any errors encountered.
 */
public class JspParseResult implements ParseResult<JspParseError> {
    private final String fileName;
    private final Source source;
    private final List<JspElementInfo> elements;
    private final List<JspParseError> errors;

    public JspParseResult(String fileName, Source source,
                          List<JspElementInfo> elements, List<JspParseError> errors) {
        this.fileName = fileName;
        this.source = source;
        this.elements = elements;
        this.errors = errors;
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    public Source getSource() {
        return source;
    }

    public List<JspElementInfo> getElements() {
        return elements;
    }

    @Override
    public List<JspParseError> getErrors() {
        return errors;
    }
}
