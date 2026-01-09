package io.github.sainm.core.js;

import com.google.javascript.rhino.Node;
import io.github.sainm.core.common.ParseResult;

import java.util.List;

/**
 * Encapsulates the result of JavaScript parsing, including the AST,
 * file name, and any errors encountered.
 */
public class JsParseResult implements ParseResult<JsParseError> {
    private final String fileName;
    private final Node ast;
    private final List<JsParseError> errors;

    public JsParseResult(String fileName, Node ast, List<JsParseError> errors) {
        this.fileName = fileName;
        this.ast = ast;
        this.errors = errors;
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    public Node getAst() {
        return ast;
    }

    @Override
    public List<JsParseError> getErrors() {
        return errors;
    }
}
