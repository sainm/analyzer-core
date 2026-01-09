package io.github.sainm.core.jsp;

import io.github.sainm.core.common.Parser;
import net.htmlparser.jericho.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JSP/HTML parser that uses Jericho HTML library to parse JSP files and strings.
 * Implements the Parser strategy interface.
 */
public class JspParser implements Parser<JspParseResult> {

    private static final String[] SUPPORTED_EXTENSIONS = {"jsp", "jspx", "html", "htm", "xhtml"};

    static {
        // Suppress Jericho's verbose logging
        Logger.getLogger("net.htmlparser.jericho").setLevel(Level.OFF);
    }

    @Override
    public String[] getSupportedExtensions() {
        return SUPPORTED_EXTENSIONS;
    }

    @Override
    public JspParseResult parseString(String content) {
        Source source = new Source(content);
        source.fullSequentialParse();

        List<JspParseError> errors = collectErrors(source);
        List<JspElementInfo> elements = extractElements(source);

        return new JspParseResult(null, source, elements, errors);
    }

    @Override
    public JspParseResult parseFile(String filePath) {
        File file = new File(filePath);

        if (!file.exists()) {
            throw new JspParseException("File not found: " + filePath);
        }

        if (!file.canRead()) {
            throw new JspParseException("Cannot read file: " + filePath);
        }

        try {
            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            Source source = new Source(content);
            source.fullSequentialParse();

            List<JspParseError> errors = collectErrors(source);
            List<JspElementInfo> elements = extractElements(source);

            return new JspParseResult(file.getName(), source, elements, errors);
        } catch (IOException e) {
            throw new JspParseException("Failed to read file: " + filePath, e);
        }
    }

    /**
     * Collects parse errors from the Jericho source.
     */
    private List<JspParseError> collectErrors(Source source) {
        List<JspParseError> errors = new ArrayList<>();

        for (Tag tag : source.getAllTags()) {
            if (tag instanceof StartTag startTag) {
                if (startTag.getElement().getEndTag() == null 
                        && !startTag.isSyntacticalEmptyElementTag()
                        && !isVoidElement(startTag.getName())) {
                    int[] lineCol = getLineAndColumn(source, startTag.getBegin());
                    errors.add(new JspParseError(
                            "Unclosed tag: " + startTag.getName(),
                            lineCol[0], lineCol[1]));
                }
            }
        }

        return errors;
    }

    /**
     * Extracts element information from all elements in the source.
     */
    private List<JspElementInfo> extractElements(Source source) {
        List<JspElementInfo> elements = new ArrayList<>();

        for (Element element : source.getAllElements()) {
            String tagName = element.getName();
            Map<String, String> attributes = extractAttributes(element);

            int[] startLineCol = getLineAndColumn(source, element.getBegin());
            int[] endLineCol = getLineAndColumn(source, element.getEnd());

            String elementContent = element.getContent().toString();

            elements.add(new JspElementInfo(
                    tagName, attributes,
                    startLineCol[0], startLineCol[1],
                    endLineCol[0], endLineCol[1],
                    elementContent));
        }

        return elements;
    }

    /**
     * Extracts attributes from an element.
     */
    private Map<String, String> extractAttributes(Element element) {
        Map<String, String> attributes = new LinkedHashMap<>();
        Attributes attrs = element.getAttributes();

        if (attrs != null) {
            for (Attribute attr : attrs) {
                attributes.put(attr.getName(), attr.getValue());
            }
        }

        return attributes;
    }

    /**
     * Gets line and column number for a position in the source.
     */
    private int[] getLineAndColumn(Source source, int pos) {
        int line = source.getRow(pos);
        int column = source.getColumn(pos);
        return new int[]{line, column};
    }

    /**
     * Checks if the tag is a void element (self-closing in HTML5).
     */
    private boolean isVoidElement(String tagName) {
        return switch (tagName.toLowerCase()) {
            case "area", "base", "br", "col", "embed", "hr", "img", "input",
                 "link", "meta", "param", "source", "track", "wbr" -> true;
            default -> false;
        };
    }

    /**
     * Gets all elements with a specific tag name.
     */
    public List<JspElementInfo> getElementsByTagName(JspParseResult result, String tagName) {
        List<JspElementInfo> matching = new ArrayList<>();
        for (JspElementInfo element : result.getElements()) {
            if (element.getTagName().equalsIgnoreCase(tagName)) {
                matching.add(element);
            }
        }
        return matching;
    }

    /**
     * Gets all elements with a specific attribute.
     */
    public List<JspElementInfo> getElementsByAttribute(JspParseResult result, String attributeName) {
        List<JspElementInfo> matching = new ArrayList<>();
        for (JspElementInfo element : result.getElements()) {
            if (element.getAttributes().containsKey(attributeName)) {
                matching.add(element);
            }
        }
        return matching;
    }

    /**
     * Extracts all inline CSS styles from style attributes.
     */
    public Map<JspElementInfo, String> extractInlineStyles(JspParseResult result) {
        Map<JspElementInfo, String> styles = new LinkedHashMap<>();
        for (JspElementInfo element : result.getElements()) {
            String style = element.getAttribute("style");
            if (style != null && !style.isEmpty()) {
                styles.put(element, style);
            }
        }
        return styles;
    }

    /**
     * Extracts all script content from script tags.
     */
    public List<String> extractScripts(JspParseResult result) {
        List<String> scripts = new ArrayList<>();
        for (JspElementInfo element : getElementsByTagName(result, "script")) {
            String content = element.getContent();
            if (content != null && !content.trim().isEmpty()) {
                scripts.add(content);
            }
        }
        return scripts;
    }

    /**
     * Extracts all style content from style tags.
     */
    public List<String> extractStyleBlocks(JspParseResult result) {
        List<String> styles = new ArrayList<>();
        for (JspElementInfo element : getElementsByTagName(result, "style")) {
            String content = element.getContent();
            if (content != null && !content.trim().isEmpty()) {
                styles.add(content);
            }
        }
        return styles;
    }
}
