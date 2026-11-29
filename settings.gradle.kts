pluginManagement {
    repositories {
        maven("https://maven.neoforged.net/releases/") { content { includeGroupByRegex("net\\.neoforged.*") } }
        maven("https://maven.fabricmc.net/") { content { includeGroupByRegex("net\\.fabricmc.*") } }
        maven("https://maven.architectury.dev/") { content { includeGroupByRegex("dev\\.architectury.*"); includeGroup("architectury-plugin"); includeGroup("architectury-plugin-marker") } }
        maven("https://maven.minecraftforge.net/") { content { includeGroup("net.minecraftforge"); includeGroup("de.oceanlabs.mcp") } }
        maven("https://libraries.minecraft.net/") { content { includeGroup("com.mojang") } }
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "Cobblemon-Daycare"
include("fabric", "neoforge")
