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

// JDK 25 ships compact object headers and generational Shenandoah as product features
// (JEP 519, JEP 521); the module uses final JDK 25 APIs only and needs no preview flags.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Werror"))
}

tasks.test {
    useJUnitPlatform()
}
