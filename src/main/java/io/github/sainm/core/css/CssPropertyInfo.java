package io.github.sainm.core.css;

/**
 * Represents a single CSS property with its selector and location information.
 */
public class CssPropertyInfo {
    private final String selector;
    private final String propertyName;
    private final String propertyValue;
    private final int line;
    private final int column;

    public CssPropertyInfo(String selector, String propertyName, String propertyValue, int line, int column) {
        this.selector = selector;
        this.propertyName = propertyName;
        this.propertyValue = propertyValue;
        this.line = line;
        this.column = column;
    }

    public String getSelector() {
        return selector;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public String getPropertyValue() {
        return propertyValue;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        return "CssPropertyInfo{" +
                "selector='" + selector + '\'' +
                ", propertyName='" + propertyName + '\'' +
                ", propertyValue='" + propertyValue + '\'' +
                ", line=" + line +
                ", column=" + column +
                '}';
    }
}
