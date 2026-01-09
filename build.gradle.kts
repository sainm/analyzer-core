plugins {
    id("java")
}

group = "io.github.sainm"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("net.htmlparser.jericho:jericho-html:3.4")
    implementation("com.helger:ph-css:8.1.1")
    implementation("com.google.javascript:closure-compiler:v20251216")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("net.jqwik:jqwik:1.9.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}