plugins {
  val loomVersion = "1.15-SNAPSHOT"
  id("net.fabricmc.fabric-loom-remap") version loomVersion
  id("io.freefair.lombok") version "9.2.0"
  id("net.yqloss.enchanted-java-plugin") version "0.2.0"
}

val group = "net.yqloss"
val modId = "yqclicker"
val version = "0.0.1"

val replacements = listOf(
  ::modId,
  ::version,
).associate { it.name to it() }

val minecraftVersion = "1.21.10"
val fabricLoaderVersion = "0.18.4"
val fabricApiVersion = "0.138.4+1.21.10"

base {
  archivesName = "$modId-$version-fabric-$minecraftVersion"
}

repositories {
  maven {
    name = "ParchmentMC"
    url = uri("https://maven.parchmentmc.org")
  }
  maven("https://maven.yqloss.net")
}

dependencies {
  minecraft("com.mojang:minecraft:$minecraftVersion")

  mappings(
    loom.layered {
      officialMojangMappings()
      parchment("org.parchmentmc.data:parchment-1.21.10:2025.10.12@zip")
    },
  )

  modImplementation("net.fabricmc:fabric-loader:$fabricLoaderVersion")
  modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")

  compileOnly("net.yqloss:enchanted-java-library:0.2.0")
}

tasks.processResources {
  inputs.properties(replacements)

  filesMatching("fabric.mod.json") {
    expand(replacements)
  }
}

tasks.withType<JavaCompile>().configureEach {
  options.release = 21
}

java {
  withSourcesJar()

  sourceCompatibility = JavaVersion.VERSION_21
  targetCompatibility = JavaVersion.VERSION_21

  toolchain { languageVersion = JavaLanguageVersion.of(21) }
}
