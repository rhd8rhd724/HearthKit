plugins {
    kotlin("jvm") version "2.1.0"
}

group = "dev.hearthkit"
version = "0.1.0"

val kotlinVersion = "2.1.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")

    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(21)
}

tasks.processResources {
    // Kotlin stdlib is not shaded; Paper downloads it at runtime via plugin.yml `libraries`.
    val props = mapOf("version" to version, "kotlinVersion" to kotlinVersion)
    inputs.properties(props)
    filesMatching("plugin.yml") {
        expand(props)
    }
}

tasks.test {
    useJUnitPlatform()
}
