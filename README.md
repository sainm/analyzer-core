# Analyzer Core

一个轻量级的前端代码解析库，支持 CSS、JavaScript 和 JSP/HTML 文件的解析。

## 特性

- 🎨 **CSS 解析** - 提取选择器、属性、值和位置信息
- 📜 **JavaScript 解析** - 生成 AST，支持 ES6+ 语法
- 🌐 **JSP/HTML 解析** - 提取元素、属性、内联样式和脚本

## 安装

### Gradle

```kotlin
dependencies {
    implementation("io.github.sainm:analyzer-core:1.0-SNAPSHOT")
}
```

### Maven

```xml
<dependency>
    <groupId>io.github.sainm</groupId>
    <artifactId>analyzer-core</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 快速开始

### 使用 Parsers 门面类（推荐）

```java
import io.github.sainm.core.Parsers;

// 解析 CSS
var cssResult = Parsers.css().parseFile("style.css");
var cssResult2 = Parsers.css().parseString(".btn { color: red; }");

// 解析 JavaScript
var jsResult = Parsers.js().parseFile("app.js");
var jsResult2 = Parsers.js().parseString("const x = 1;");

// 解析 JSP/HTML
var jspResult = Parsers.jsp().parseFile("index.jsp");
var jspResult2 = Parsers.jsp().parseString("<div class='container'></div>");

// 根据文件扩展名自动选择解析器
var result = Parsers.parseFile("style.css");  // 自动使用 CssParser
```

## CSS 解析

```java
import io.github.sainm.core.Parsers;
import io.github.sainm.core.css.*;

CssParser parser = Parsers.css();
CssParseResult result = parser.parseFile("style.css");

// 检查是否有错误
if (result.hasErrors()) {
    for (CssParseError error : result.getErrors()) {
        System.out.println("Error at line " + error.getLine() + ": " + error.getMessage());
    }
}

// 获取所有 CSS 属性
for (CssPropertyInfo prop : result.getProperties()) {
    System.out.println(prop.getSelector() + " { " + 
                       prop.getPropertyName() + ": " + 
                       prop.getPropertyValue() + " }");
    System.out.println("  Location: line " + prop.getLine() + ", column " + prop.getColumn());
}

// 获取原始样式表对象 (ph-css)
CascadingStyleSheet stylesheet = result.getStylesheet();
```

## JavaScript 解析

```java
import io.github.sainm.core.Parsers;
import io.github.sainm.core.js.*;

JsParser parser = Parsers.js();
JsParseResult result = parser.parseFile("app.js");

// 检查语法错误
if (result.hasErrors()) {
    for (JsParseError error : result.getErrors()) {
        System.out.println("Error at line " + error.getLine() + ": " + error.getMessage());
    }
}

// 获取 AST (Closure Compiler Node)
Node ast = result.getAst();
```

## JSP/HTML 解析

```java
import io.github.sainm.core.Parsers;
import io.github.sainm.core.jsp.*;

JspParser parser = Parsers.jsp();
JspParseResult result = parser.parseFile("index.jsp");

// 获取所有元素
for (JspElementInfo element : result.getElements()) {
    System.out.println("Tag: " + element.getTagName());
    System.out.println("Attributes: " + element.getAttributes());
    System.out.println("Location: line " + element.getStartLine());
}

// 按标签名查找元素
List<JspElementInfo> divs = parser.getElementsByTagName(result, "div");

// 按属性查找元素
List<JspElementInfo> withId = parser.getElementsByAttribute(result, "id");

// 提取内联样式
Map<JspElementInfo, String> styles = parser.extractInlineStyles(result);

// 提取 script 标签内容
List<String> scripts = parser.extractScripts(result);

// 提取 style 标签内容
List<String> styleBlocks = parser.extractStyleBlocks(result);
```

## 工厂模式使用

```java
import io.github.sainm.core.common.*;
import io.github.sainm.core.Parsers;

// 根据扩展名获取解析器
Optional<Parser<?>> parser = Parsers.forExtension("css");

// 根据文件路径获取解析器
Optional<Parser<?>> parser2 = Parsers.forFile("style.css");

// 注册自定义解析器
Parsers.factory().register(myCustomParser);

// 获取所有已注册的解析器
List<Parser<?>> allParsers = Parsers.factory().getRegisteredParsers();
```

## 支持的文件类型

| 解析器 | 扩展名 |
|--------|--------|
| CssParser | `.css` |
| JsParser | `.js`, `.mjs`, `.cjs` |
| JspParser | `.jsp`, `.jspx`, `.html`, `.htm`, `.xhtml` |

## 项目结构

```
io.github.sainm.core/
├── Parsers.java                 # 门面类
├── common/
│   ├── Parser.java              # 解析器接口 (策略模式)
│   ├── ParserFactory.java       # 解析器工厂 (工厂模式)
│   ├── ParseResult.java         # 解析结果接口
│   ├── ParseError.java          # 错误信息接口
│   └── ParseException.java      # 解析异常基类
├── css/
│   ├── CssParser.java
│   ├── CssParseResult.java
│   ├── CssParseError.java
│   ├── CssParseException.java
│   └── CssPropertyInfo.java
├── js/
│   ├── JsParser.java
│   ├── JsParseResult.java
│   ├── JsParseError.java
│   └── JsParseException.java
└── jsp/
    ├── JspParser.java
    ├── JspParseResult.java
    ├── JspParseError.java
    ├── JspParseException.java
    └── JspElementInfo.java
```

## 依赖库

- [ph-css](https://github.com/phax/ph-css) - CSS 解析
- [Closure Compiler](https://github.com/google/closure-compiler) - JavaScript 解析
- [Jericho HTML Parser](http://jericho.htmlparser.net/) - HTML/JSP 解析

## 构建

```bash
./gradlew build
```

## 测试

```bash
./gradlew test
```

## License

MIT
