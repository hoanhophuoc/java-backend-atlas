plugins {
    java
    id("org.springframework.boot") version "4.2.1"
    id("com.google.protobuf") version "0.10.1"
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
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-graphql")
    implementation("org.springframework.boot:spring-boot-starter-grpc-server")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
    implementation("com.networknt:json-schema-validator:3.0.9")
    implementation("tools.jackson.dataformat:jackson-dataformat-yaml")
    implementation("io.grpc:grpc-stub")
    implementation("io.grpc:grpc-protobuf")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-graphql-test")
    testImplementation("org.springframework.boot:spring-boot-starter-grpc-server-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:${project.findProperty("protobufVersion") ?: "4.36.2"}"
    }
    plugins {
        create("grpc") {
            artifact = "io.grpc:protoc-gen-grpc-java:${project.findProperty("grpcVersion") ?: "1.84.1"}"
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
