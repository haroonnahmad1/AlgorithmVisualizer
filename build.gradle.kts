plugins {
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

application {
    mainClass.set("app.Main")
}

javafx {
    version = "21.0.3"
    modules = listOf("javafx.controls", "javafx.graphics", "javafx.base")
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "app.Main"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}