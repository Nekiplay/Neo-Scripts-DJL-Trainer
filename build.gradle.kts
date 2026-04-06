plugins {
    kotlin("jvm") version "2.2.21"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    flatDir {
        dirs("libs")
    }
    mavenLocal()
    mavenCentral()
    gradlePluginPortal()
    maven { url = uri("https://maven.fabricmc.net/") }
    maven { url = uri("https://maven.notenoughupdates.org/releases/") }
    maven { url = uri("https://repo.codemc.io/repository/maven-public/") }
    maven { url = uri("https://maven.azureaaron.net/releases") }
    maven { url = uri("https://repo1.maven.org/maven2/") }
    maven { url = uri("https://repo.nea.moe/releases") }
    maven { url = uri("https://api.modrinth.com/maven") }
}

dependencies {
    implementation("org.slf4j:slf4j-simple:2.0.9")

    implementation(kotlin("stdlib"))

    val luaj = "local:luaj-jse:3.0.2"
    implementation(luaj)

    implementation("ai.djl:api:0.15.0")
    implementation("ai.djl:basicdataset:0.15.0")

    implementation("ai.djl.pytorch:pytorch-engine:0.15.0")
    implementation("ai.djl.pytorch:pytorch-native-auto:1.9.1")
}

tasks.shadowJar {
    archiveFileName.set("ML.jar")

    manifest {
        attributes["Main-Class"] = "org.example.Main"
    }

    mergeServiceFiles() // Merges files in META-INF/services

    // 2. Exclude signatures (avoids SecurityException when running)
    exclude("META-INF/*.SF")
    exclude("META-INF/*.DSA")
    exclude("META-INF/*.RSA")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

kotlin {
    jvmToolchain(21)
}