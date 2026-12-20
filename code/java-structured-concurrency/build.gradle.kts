plugins {
    java
}

group = "bible.java25"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// JEP 505 (StructuredTaskScope) is a preview API in Java 25, so preview must be
// enabled for both compilation and the test JVM. The scoped-value code uses the
// final JEP 506 API and needs no preview flag of its own.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.compilerArgs.add("--enable-preview")
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("--enable-preview")
}
