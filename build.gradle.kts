plugins {
    id("de.waterdu.atlantis.tine") version "9.3.2"
    // No Kotlin sources: Loom only remaps the Kotlin metadata of Kotlin mods, such as Cobblemon on the dev runtime, when this is applied.
    kotlin("jvm") version "2.2.20"
}

group = property("tine.group").toString()
version = property("tine.version").toString()

base {
    archivesName = "aquagyms"
}

repositories {
    exclusiveContent {
        forRepository { maven("https://maven.impactdev.net/repository/development/") { name = "ImpactDev" } }
        filter { includeGroup("com.cobblemon") }
    }
}

dependencies {
    compileOnly("org.projectlombok:lombok:${property("lombok.version")}")
    annotationProcessor("org.projectlombok:lombok:${property("lombok.version")}")

    // Transitive, because dev runs don't load the libraries Cobblemon bundles; its POM lists the same ones.
    modLocalRuntime("com.cobblemon:fabric:${property("dev.cobblemon.version")}")
}

configurations.matching { it.name.endsWith("untimeClasspath") }.configureEach {
    // Minecraft's newer icu4j would otherwise win, and the GraalJS that runs Cobblemon's Showdown can't use it.
    resolutionStrategy.force("com.ibm.icu:icu4j:71.1")
}
