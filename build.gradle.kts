plugins {
    id("de.waterdu.atlantis.tine") version "9.3.4"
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
    modLocalRuntime("com.cobblemon:fabric:${property("dev.cobblemon.version")}")
}

configurations.matching { it.name.endsWith("untimeClasspath") }.configureEach {
    resolutionStrategy.force("com.ibm.icu:icu4j:71.1")
}
