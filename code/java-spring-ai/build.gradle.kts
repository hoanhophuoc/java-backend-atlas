plugins {
    java
    alias(libs.plugins.spring.boot)
}

group = "atlas.java27"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get().toInt())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(libs.spring.boot.bom))
    implementation(platform(libs.spring.ai.bom))
    implementation(libs.spring.boot.webmvc)
    implementation(libs.spring.boot.actuator)
    implementation(libs.spring.boot.validation)
    implementation(libs.spring.ai.client.chat)
    implementation(libs.spring.ai.session)
    implementation(libs.spring.ai.session.advisor)
    implementation(libs.spring.ai.rag)
    implementation(libs.spring.ai.vector.store.advisor)
    implementation(libs.spring.ai.mcp.annotations)
    implementation(libs.spring.ai.test)

    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spring.boot.webmvc.test)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
