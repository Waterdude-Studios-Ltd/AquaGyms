pluginManagement {
    repositories {
        mavenLocal()
        maven("https://waterdu.de/maven") {
            content { includeGroupAndSubgroups("de.waterdu") }
        }
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
    }
}

rootProject.name = "aquagyms"
