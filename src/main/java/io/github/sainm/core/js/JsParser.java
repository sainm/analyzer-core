package io.github.sainm.core.js;

import com.google.javascript.jscomp.*;
import com.google.javascript.rhino.Node;
import io.github.sainm.core.common.Parser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaScript parser using Google Closure Compiler.
 * Implements the Parser strategy interface.
 */
public class JsParser implements Parser<JsParseResult> {

    private static final String[] SUPPORTED_EXTENSIONS = {"js", "mjs", "cjs"};

    @Override
    public String[] getSupportedExtensions() {
        return SUPPORTED_EXTENSIONS;
    }

    @Override
    public JsParseResult parseString(String jsContent) {
        Compiler compiler = new Compiler();
        
        // Suppress console output
        compiler.setErrorManager(new BasicErrorManager() {
            @Override
            protected void printSummary() {}
            @Override
            public void println(CheckLevel level, JSError error) {}
        });
        
        CompilerOptions options = new CompilerOptions();
        options.setLanguageIn(CompilerOptions.LanguageMode.ECMASCRIPT_NEXT);
        options.setLanguageOut(CompilerOptions.LanguageMode.ECMASCRIPT_NEXT);
        
        // Create source file
        SourceFile sourceFile = SourceFile.fromCode("input.js", jsContent);
        SourceFile extern = SourceFile.fromCode("externs.js", "");
        
        // Compile to parse
        compiler.compile(List.of(extern), List.of(sourceFile), options);
        
        // Get AST
        Node ast = compiler.getRoot();
        
        // Collect errors with line numbers
        List<JsParseError> errors = collectErrors(compiler);
        
        return new JsParseResult(null, ast, errors);
    }

    @Override
    public JsParseResult parseFile(String filePath) {
        File file = new File(filePath);
        
        if (!file.exists()) {
            throw new JsParseException("JS file not found: " + filePath);
        }
        
        if (!file.canRead()) {
            throw new JsParseException("Cannot read JS file: " + filePath);
        }
        
        try {
            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            
            Compiler compiler = new Compiler();
            
            // Suppress console output
            compiler.setErrorManager(new BasicErrorManager() {
                @Override
                protected void printSummary() {}
                @Override
                public void println(CheckLevel level, JSError error) {}
            });
            
            CompilerOptions options = new CompilerOptions();
            options.setLanguageIn(CompilerOptions.LanguageMode.ECMASCRIPT_NEXT);
            options.setLanguageOut(CompilerOptions.LanguageMode.ECMASCRIPT_NEXT);
            
            // Create source file with actual file name
            SourceFile sourceFile = SourceFile.fromCode(file.getName(), content);
            SourceFile extern = SourceFile.fromCode("externs.js", "");
            
            // Compile to parse
            compiler.compile(List.of(extern), List.of(sourceFile), options);
            
            // Get AST
            Node ast = compiler.getRoot();
            
            // Collect errors with line numbers
            List<JsParseError> errors = collectErrors(compiler);
            
            return new JsParseResult(file.getName(), ast, errors);
            
        } catch (IOException e) {
            throw new JsParseException("Error reading JS file: " + filePath, e);
        }
    }

    /**
     * Collects parse errors from the compiler.
     */
    private List<JsParseError> collectErrors(Compiler compiler) {
        List<JsParseError> errors = new ArrayList<>();
        
        for (JSError error : compiler.getErrors()) {
            errors.add(new JsParseError(
                error.getDescription(),
                error.getLineNumber(),
                error.getCharno()
            ));
        }
        
        return errors;
    }
}
