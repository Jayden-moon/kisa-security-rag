plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
}

group = "com.cjmoon"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

val langchain4jVersion = "0.36.2"

dependencies {
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // LangChain4j Core
    implementation("dev.langchain4j:langchain4j:$langchain4jVersion")

    // LangChain4j - Ollama (LLM + Embedding)
    implementation("dev.langchain4j:langchain4j-ollama:$langchain4jVersion")

    // LangChain4j - Chroma (Vector Store)
    implementation("dev.langchain4j:langchain4j-chroma:$langchain4jVersion")

    // LangChain4j - PDF Parser
    implementation("dev.langchain4j:langchain4j-document-parser-apache-pdfbox:$langchain4jVersion")

    // Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
