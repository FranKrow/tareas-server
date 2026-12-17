plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.openapi.generator") version "7.27.0"
}

group = "dev.dafc"
version = "0.0.1-SNAPSHOT"
description = "tareas-server"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    maven {
        name = "nexus"
        url = uri("http://localhost:8081/repository/maven-snapshots/")
        isAllowInsecureProtocol = true
        credentials(PasswordCredentials::class)
    }
    mavenCentral();
    //mavenLocal() // We are using NEXUS now.
}


// OPENAPI GENERATOR
val spec = configurations.create("spec") {
    isTransitive = false
}

val extractSpec = tasks.register<Copy>("extractSpec") {
    from(provider { zipTree(spec.single()) }) {
        include("openapi/tareas-api.yaml")
    }
    into(layout.buildDirectory.dir("openapi-from-jar"))
    includeEmptyDirs = false
}

openApiGenerate {
    generatorName.set("spring")
    library.set("spring-boot")
    inputSpec.set(extractSpec.flatMap { it.destinationDirectory }
        .map { it.file("openapi/tareas-api.yaml") })
    outputDir.set(layout.buildDirectory.dir("generated/openapi"))
    apiPackage.set("dev.dafc.api.server")
    modelPackage.set("dev.dafc.api.model")
    globalProperties.set(mapOf(
        "apis" to "",
        "models" to "false",
        "apiTests" to "false", "apiDocs" to "false",
        "modelTests" to "false", "modelDocs" to "false"
    ))
    configOptions.set(mapOf(
        "interfaceOnly" to "true",
        "skipDefaultInterface" to "true",
        "useSpringBoot4" to "true",
        "useTags" to "true",
        "useBeanValidation" to "false",
        "dateLibrary" to "java8"
    ))
}
sourceSets["main"].java.srcDir(layout.buildDirectory.dir("generated/openapi/src/main/java"))
tasks.named("compileJava") { dependsOn(tasks.named("openApiGenerate")) }


dependencies {
    // Add common-lib as a dependency
    implementation("dev.dafc:common-lib:1.0-SNAPSHOT")
    // If you want to use the OpenAPI spec directly from the common-lib jar, you can use the following configuration
    add("spec", "dev.dafc:common-lib:1.0-SNAPSHOT")

    // Spring Boot dependencies
    implementation("io.swagger.core.v3:swagger-annotations:3.0.0")
    // Show the OpenAPI UI in the browser
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
