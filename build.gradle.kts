plugins {
    id("dev.architectury.loom")
    id("architectury-plugin")
}

val minecraft = stonecutter.current.version

version = "${mod.version}-$minecraft"
base {
    archivesName.set("${mod.id}-common")
}

architectury.common(stonecutter.tree.branches.mapNotNull {
    if (stonecutter.current.project !in it) null
    else it.project.prop("loom.platform")
})

repositories {
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraft")

    mappings(loom.officialMojangMappings())

    modImplementation("net.fabricmc:fabric-loader:${mod.dep("fabric_loader")}")
    if (stonecutter.eval(minecraft, ">=1.21")) {
        modCompileOnly("maven.modrinth:lootr:${mod.dep("lootr")}")
    }
}

java {
    withSourcesJar()
    val java = when {
        stonecutter.eval(minecraft, ">=1.20.5") -> JavaVersion.VERSION_21
        stonecutter.eval(minecraft, ">=1.17") -> JavaVersion.VERSION_17
        else -> JavaVersion.VERSION_1_8
    }
    targetCompatibility = java
    sourceCompatibility = java
}

tasks.processResources {
    properties(listOf("lootall-common.mixins.json"), "java" to java.targetCompatibility.majorVersion)
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}
