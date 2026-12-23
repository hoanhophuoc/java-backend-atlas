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

// Java 27 makes G1 the default collector (JEP 523) and compact object headers the
// default on 64-bit JVMs (JEP 534); the module uses final APIs and needs no preview flags.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(27)
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Werror"))
}

tasks.test {
    useJUnitPlatform()
}
