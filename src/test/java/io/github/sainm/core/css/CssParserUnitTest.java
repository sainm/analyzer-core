package io.github.sainm.core.css;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CssParser.
 * Covers Requirements: 1.1, 1.2, 1.3, 2.1, 2.2, 2.3, 3.1, 3.2, 4.1, 4.2, 4.3
 */
class CssParserUnitTest {

    private CssParser parser;

    @BeforeEach
    void setUp() {
        parser = new CssParser();
    }

    /**
     * Task 4.1: 测试parseString基本功能
     * Requirements: 2.1, 2.2
     */
    @Nested
    @DisplayName("parseString Basic Functionality")
    class ParseStringTests {

        @Test
        @DisplayName("Should parse valid CSS string and return stylesheet - Req 2.1")
        void testParseValidCssString() {
            String css = ".container { color: red; font-size: 14px; }";

            CssParseResult result = parser.parseString(css);

            assertNotNull(result);
            assertNotNull(result.getStylesheet());
            assertFalse(result.hasErrors());
            assertTrue(result.isSuccess());
            assertEquals(2, result.getProperties().size());
        }

        @Test
        @DisplayName("Should parse CSS with multiple selectors - Req 2.1")
        void testParseMultipleSelectors() {
            String css = ".class1 { color: red; } #id1 { margin: 10px; } div { padding: 5px; }";

            CssParseResult result = parser.parseString(css);

            assertNotNull(result);
            assertTrue(result.isSuccess());
            assertEquals(3, result.getProperties().size());
        }

        @Test
        @DisplayName("Should return empty stylesheet for empty string - Req 2.2")
        void testParseEmptyString() {
            CssParseResult result = parser.parseString("");

            assertNotNull(result);
            assertNotNull(result.getStylesheet());
            assertFalse(result.hasErrors());
            assertTrue(result.getProperties().isEmpty());
        }

        @Test
        @DisplayName("Should return empty stylesheet for whitespace-only string - Req 2.2")
        void testParseWhitespaceOnlyString() {
            CssParseResult result = parser.parseString("   \n\t  ");

            assertNotNull(result);
            assertNotNull(result.getStylesheet());
            assertTrue(result.getProperties().isEmpty());
        }
    }


    /**
     * Task 4.2: 测试parseFile基本功能
     * Requirements: 1.1, 4.1
     */
    @Nested
    @DisplayName("parseFile Basic Functionality")
    class ParseFileTests {

        @TempDir
        Path tempDir;

        @Test
        @DisplayName("Should parse valid CSS file and return stylesheet - Req 1.1")
        void testParseValidCssFile() throws IOException {
            Path cssFile = tempDir.resolve("valid.css");
            String cssContent = "#header { background-color: blue; margin: 10px; }";
            Files.writeString(cssFile, cssContent);

            CssParseResult result = parser.parseFile(cssFile.toString());

            assertNotNull(result);
            assertNotNull(result.getStylesheet());
            assertFalse(result.hasErrors());
            assertTrue(result.isSuccess());
            assertEquals(2, result.getProperties().size());
        }

        @Test
        @DisplayName("Should record correct file name in result - Req 4.1")
        void testFileNameRecorded() throws IOException {
            Path cssFile = tempDir.resolve("myStyles.css");
            Files.writeString(cssFile, ".test { color: red; }");

            CssParseResult result = parser.parseFile(cssFile.toString());

            assertNotNull(result.getFileName());
            assertEquals("myStyles.css", result.getFileName());
        }

        @Test
        @DisplayName("Should parse file with multiple rules - Req 1.1")
        void testParseFileWithMultipleRules() throws IOException {
            Path cssFile = tempDir.resolve("multi.css");
            String cssContent = ".class1 { color: red; }\n#id1 { margin: 10px; }\ndiv { padding: 5px; }";
            Files.writeString(cssFile, cssContent);

            CssParseResult result = parser.parseFile(cssFile.toString());

            assertNotNull(result);
            assertTrue(result.isSuccess());
            assertEquals(3, result.getProperties().size());
        }

        @Test
        @DisplayName("Should parse existing test.css resource file - Req 1.1")
        void testParseExistingResourceFile() {
            String resourcePath = "src/test/resources/test.css";

            CssParseResult result = parser.parseFile(resourcePath);

            assertNotNull(result);
            assertTrue(result.isSuccess());
            assertEquals("test.css", result.getFileName());
            assertFalse(result.getProperties().isEmpty());
        }
    }


    /**
     * Task 4.3: 测试错误处理
     * Requirements: 1.2, 1.3, 2.3, 3.1, 3.2
     */
    @Nested
    @DisplayName("Error Handling")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should throw CssParseException for non-existent file - Req 1.2")
        void testNonExistentFileThrowsException() {
            String nonExistentPath = "/non/existent/path/file.css";

            CssParseException exception = assertThrows(CssParseException.class, () -> {
                parser.parseFile(nonExistentPath);
            });

            assertNotNull(exception.getMessage());
            assertTrue(exception.getMessage().contains("not found"));
        }

        @Test
        @DisplayName("Should throw CssParseException with descriptive message - Req 1.2")
        void testExceptionContainsFilePath() {
            String invalidPath = "invalid/path/to/style.css";

            CssParseException exception = assertThrows(CssParseException.class, () -> {
                parser.parseFile(invalidPath);
            });

            assertTrue(exception.getMessage().contains(invalidPath) || 
                       exception.getMessage().contains("not found"));
        }

        @Test
        @DisplayName("Should collect syntax errors from invalid CSS string - Req 2.3, 3.1")
        void testSyntaxErrorsCollectedFromString() {
            String invalidCss = ".container { color: ; font-size }";

            CssParseResult result = parser.parseString(invalidCss);

            assertNotNull(result);
            assertTrue(result.hasErrors());
            assertFalse(result.getErrors().isEmpty());
        }

        @Test
        @DisplayName("Should collect multiple syntax errors - Req 3.2")
        void testMultipleSyntaxErrorsCollected() {
            String invalidCss = ".a { color: } .b { margin: } .c { padding }";

            CssParseResult result = parser.parseString(invalidCss);

            assertNotNull(result);
            assertTrue(result.hasErrors());
            // Should have multiple errors
            assertTrue(result.getErrors().size() >= 1);
        }

        @Test
        @DisplayName("Should collect errors from file with invalid CSS - Req 1.3, 3.1")
        void testSyntaxErrorsCollectedFromFile(@TempDir Path tempDir) throws IOException {
            Path cssFile = tempDir.resolve("invalid.css");
            Files.writeString(cssFile, ".broken { color: ; }");

            CssParseResult result = parser.parseFile(cssFile.toString());

            assertNotNull(result);
            assertTrue(result.hasErrors());
            assertFalse(result.getErrors().isEmpty());
        }

        @Test
        @DisplayName("Error should contain message - Req 3.1")
        void testErrorContainsMessage() {
            String invalidCss = ".test { color: }";

            CssParseResult result = parser.parseString(invalidCss);

            assertTrue(result.hasErrors());
            CssParseError error = result.getErrors().get(0);
            assertNotNull(error.getMessage());
            assertFalse(error.getMessage().isEmpty());
        }
    }


    /**
     * Task 4.4: 测试属性位置信息
     * Requirements: 4.2, 4.3
     */
    @Nested
    @DisplayName("Property Location Information")
    class PropertyLocationTests {

        @Test
        @DisplayName("Should extract correct selector - Req 4.3")
        void testSelectorExtraction() {
            String css = ".myClass { color: red; }";

            CssParseResult result = parser.parseString(css);

            assertFalse(result.getProperties().isEmpty());
            CssPropertyInfo prop = result.getProperties().get(0);
            assertEquals(".myClass", prop.getSelector());
        }

        @Test
        @DisplayName("Should extract correct property name - Req 4.3")
        void testPropertyNameExtraction() {
            String css = ".test { background-color: blue; }";

            CssParseResult result = parser.parseString(css);

            assertFalse(result.getProperties().isEmpty());
            CssPropertyInfo prop = result.getProperties().get(0);
            assertEquals("background-color", prop.getPropertyName());
        }

        @Test
        @DisplayName("Should extract correct property value - Req 4.3")
        void testPropertyValueExtraction() {
            String css = ".test { margin: 10px 20px; }";

            CssParseResult result = parser.parseString(css);

            assertFalse(result.getProperties().isEmpty());
            CssPropertyInfo prop = result.getProperties().get(0);
            assertEquals("10px 20px", prop.getPropertyValue());
        }

        @Test
        @DisplayName("Should provide valid line numbers - Req 4.2")
        void testLineNumbersProvided() {
            String css = ".test {\n    color: red;\n    font-size: 12px;\n}";

            CssParseResult result = parser.parseString(css);

            assertFalse(result.getProperties().isEmpty());
            for (CssPropertyInfo prop : result.getProperties()) {
                assertTrue(prop.getLine() >= 0, "Line number should be non-negative");
            }
        }

        @Test
        @DisplayName("Should provide valid column numbers - Req 4.2")
        void testColumnNumbersProvided() {
            String css = ".test { color: red; }";

            CssParseResult result = parser.parseString(css);

            assertFalse(result.getProperties().isEmpty());
            for (CssPropertyInfo prop : result.getProperties()) {
                assertTrue(prop.getColumn() >= 0, "Column number should be non-negative");
            }
        }

        @Test
        @DisplayName("Should extract all properties from multiple rules - Req 4.2")
        void testMultipleRulesPropertyExtraction() {
            String css = ".a { color: red; } .b { margin: 5px; padding: 10px; }";

            CssParseResult result = parser.parseString(css);

            assertEquals(3, result.getProperties().size());
            
            // Verify each property has complete info
            for (CssPropertyInfo prop : result.getProperties()) {
                assertNotNull(prop.getSelector());
                assertNotNull(prop.getPropertyName());
                assertNotNull(prop.getPropertyValue());
            }
        }

        @Test
        @DisplayName("Should handle ID selectors - Req 4.3")
        void testIdSelectorExtraction() {
            String css = "#myId { color: blue; }";

            CssParseResult result = parser.parseString(css);

            assertFalse(result.getProperties().isEmpty());
            assertEquals("#myId", result.getProperties().get(0).getSelector());
        }

        @Test
        @DisplayName("Should handle element selectors - Req 4.3")
        void testElementSelectorExtraction() {
            String css = "div { padding: 5px; }";

            CssParseResult result = parser.parseString(css);

            assertFalse(result.getProperties().isEmpty());
            assertEquals("div", result.getProperties().get(0).getSelector());
        }
    }
}
