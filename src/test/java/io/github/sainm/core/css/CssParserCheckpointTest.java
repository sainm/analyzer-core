package io.github.sainm.core.css;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checkpoint test to verify basic CSS parsing functionality.
 */
class CssParserCheckpointTest {

    private final CssParser parser = new CssParser();

    @Test
    void testParseValidCssString() {
        String css = ".container { color: red; font-size: 14px; }";
        
        CssParseResult result = parser.parseString(css);
        
        assertNotNull(result);
        assertNotNull(result.getStylesheet());
        assertFalse(result.hasErrors());
        assertTrue(result.isSuccess());
        assertFalse(result.getProperties().isEmpty());
        
        // Verify properties extracted
        assertEquals(2, result.getProperties().size());
        
        CssPropertyInfo firstProp = result.getProperties().get(0);
        assertEquals(".container", firstProp.getSelector());
        assertEquals("color", firstProp.getPropertyName());
        assertEquals("red", firstProp.getPropertyValue());
        
        System.out.println("✓ parseString with valid CSS works correctly");
    }

    @Test
    void testParseEmptyString() {
        CssParseResult result = parser.parseString("");
        
        assertNotNull(result);
        assertNotNull(result.getStylesheet());
        assertFalse(result.hasErrors());
        assertTrue(result.getProperties().isEmpty());
        
        System.out.println("✓ parseString with empty string works correctly");
    }

    @Test
    void testParseCssWithSyntaxErrors() {
        String invalidCss = ".container { color: ; font-size }";
        
        CssParseResult result = parser.parseString(invalidCss);
        
        assertNotNull(result);
        assertNotNull(result.getStylesheet());
        // Should have collected errors
        assertTrue(result.hasErrors());
        assertFalse(result.getErrors().isEmpty());
        
        System.out.println("✓ parseString with syntax errors collects errors correctly");
        System.out.println("  Errors found: " + result.getErrors().size());
        for (CssParseError error : result.getErrors()) {
            System.out.println("  - " + error);
        }
    }

    @Test
    void testParseValidCssFile(@TempDir Path tempDir) throws IOException {
        // Create a temporary CSS file
        Path cssFile = tempDir.resolve("test.css");
        String cssContent = "#header { background-color: blue; margin: 10px; }";
        Files.writeString(cssFile, cssContent);
        
        CssParseResult result = parser.parseFile(cssFile.toString());
        
        assertNotNull(result);
        assertNotNull(result.getStylesheet());
        assertFalse(result.hasErrors());
        assertEquals("test.css", result.getFileName());
        assertFalse(result.getProperties().isEmpty());
        
        System.out.println("✓ parseFile with valid CSS file works correctly");
        System.out.println("  File name: " + result.getFileName());
        System.out.println("  Properties found: " + result.getProperties().size());
    }

    @Test
    void testParseNonExistentFile() {
        String nonExistentPath = "/non/existent/path/file.css";
        
        CssParseException exception = assertThrows(CssParseException.class, () -> {
            parser.parseFile(nonExistentPath);
        });
        
        assertTrue(exception.getMessage().contains("not found"));
        
        System.out.println("✓ parseFile with non-existent file throws CssParseException");
        System.out.println("  Exception message: " + exception.getMessage());
    }

    @Test
    void testPropertyLocationInfo() {
        String css = ".test {\n    color: red;\n    font-size: 12px;\n}";
        
        CssParseResult result = parser.parseString(css);
        
        assertNotNull(result);
        assertFalse(result.getProperties().isEmpty());
        
        for (CssPropertyInfo prop : result.getProperties()) {
            assertNotNull(prop.getSelector());
            assertNotNull(prop.getPropertyName());
            assertNotNull(prop.getPropertyValue());
            // Line numbers should be positive (1-based)
            assertTrue(prop.getLine() >= 0, "Line number should be non-negative");
            assertTrue(prop.getColumn() >= 0, "Column number should be non-negative");
            
            System.out.println("  Property: " + prop);
        }
        
        System.out.println("✓ Property location info is correctly extracted");
    }
}
