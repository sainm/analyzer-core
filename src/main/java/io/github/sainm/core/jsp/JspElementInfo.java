package io.github.sainm.core.jsp;

import java.util.Map;

/**
 * Represents information about an HTML/JSP element.
 */
public class JspElementInfo {
    private final String tagName;
    private final Map<String, String> attributes;
    private final int startLine;
    private final int startColumn;
    private final int endLine;
    private final int endColumn;
    private final String content;

    public JspElementInfo(String tagName, Map<String, String> attributes,
                          int startLine, int startColumn, int endLine, int endColumn, String content) {
        this.tagName = tagName;
        this.attributes = attributes;
        this.startLine = startLine;
        this.startColumn = startColumn;
        this.endLine = endLine;
        this.endColumn = endColumn;
        this.content = content;
    }

    public String getTagName() {
        return tagName;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public String getAttribute(String name) {
        return attributes.get(name);
    }

    public int getStartLine() {
        return startLine;
    }

    public int getStartColumn() {
        return startColumn;
    }

    public int getEndLine() {
        return endLine;
    }

    public int getEndColumn() {
        return endColumn;
    }

    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "JspElementInfo{" +
                "tagName='" + tagName + '\'' +
                ", attributes=" + attributes +
                ", startLine=" + startLine +
                ", startColumn=" + startColumn +
                '}';
    }
}
