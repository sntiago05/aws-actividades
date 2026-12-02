import org.springframework.boot.gradle.tasks.aot.ProcessAot

plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("org.graalvm.buildtools.native") version "1.1.18"
}

group = "com.santiago"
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
    implementation(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:deprecation"))
}

tasks.bootJar {
    archiveFileName = "product-api.jar"
}

tasks.named<ProcessAot>("processAot") {
    val dbMode = providers.environmentVariable("DB_MODE").orElse("postgres").get().ifEmpty { "postgres" }
    require(dbMode == "postgres" || dbMode == "h2") { "DB_MODE debe ser postgres o h2" }
    args("--spring.profiles.active=$dbMode")
}
