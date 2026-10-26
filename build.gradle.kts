plugins {
    id("de.waterdu.atlantis.tine") version "9.1.0"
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

    modLocalRuntime("com.cobblemon:fabric:${property("dev.cobblemon.version")}") { isTransitive = false }
}
