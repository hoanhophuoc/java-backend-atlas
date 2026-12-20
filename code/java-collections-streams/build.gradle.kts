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

// All APIs in this module are final in Java 25 (Sequenced Collections are final
// since 21, Gatherers since 24), so no preview flags are needed.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Werror"))
}

tasks.test {
    useJUnitPlatform()
}
