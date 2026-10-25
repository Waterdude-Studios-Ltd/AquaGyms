plugins {
    id("de.waterdu.atlantis.tine") version "9.0.0"
}

group = property("tine.group").toString()
version = property("tine.version").toString()

base {
    archivesName = "aquagyms"
}
