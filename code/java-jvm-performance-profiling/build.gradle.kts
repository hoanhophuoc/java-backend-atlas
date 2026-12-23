plugins {
    java
}

group = "bible.java27"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(27)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// JFR (jdk.jfr / jdk.jfr.consumer) is a final JDK 27 API; no preview or experimental
// JVM flags are needed by this module.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(27)
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Werror"))
}

tasks.test {
    useJUnitPlatform()
}
