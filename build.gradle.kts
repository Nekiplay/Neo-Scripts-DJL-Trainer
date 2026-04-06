plugins {
    kotlin("jvm") version "2.2.21"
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
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation(kotlin("stdlib"))

    val luaj = "local:luaj-jse:3.0.2"
    implementation(luaj)

    implementation("ai.djl:api:0.15.0")
    implementation("ai.djl:basicdataset:0.15.0")

    implementation("ai.djl.pytorch:pytorch-engine:0.15.0")
    implementation("ai.djl.pytorch:pytorch-native-auto:1.9.1")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}