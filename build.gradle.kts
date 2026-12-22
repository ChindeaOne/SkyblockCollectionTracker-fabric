plugins {
    id("com.gradleup.shadow") version "9.6.1"
    id("net.fabricmc.fabric-loom")
    kotlin("jvm") version "2.5.0"
    id("com.google.devtools.ksp") version "2.3.15"
    kotlin("plugin.serialization") version "2.5.0"
}

val gitVersion = objects.newInstance(sct.GitVersion::class)
version = gitVersion.versionProvider(rootDir).get()

group = project.property("maven_group").toString()

base {
    archivesName.set("${project.property("archives_base_name")}-mc${sc.current.version}")
}

repositories {
    mavenCentral()

    exclusiveContent {
        forRepository {
            maven("https://jitpack.io")
        }
        filter {
            includeGroup("com.github.ChindeaOne")
        }
    }

    // Fabric
    exclusiveContent {
        forRepository {
            maven("https://maven.fabricmc.net")
        }
        filter {
            includeGroup("net.fabricmc")
            includeGroup("net.fabricmc.fabric-api")
        }
    }

    // Mixin
    exclusiveContent {
        forRepository {
            maven("https://repo.spongepowered.org/repository/maven-public")
        }
        filter {
            includeGroup("org.spongepowered")
        }
    }

    // DevAuth
    exclusiveContent {
        forRepository {
            maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
        }
        filter {
            includeGroup("me.djtheredstoner")
        }
    }

    // Mod Menu
    exclusiveContent {
        forRepository {
            maven(url = "https://maven.terraformersmc.com/")
        }

        filter {
            includeGroup("com.terraformersmc")
            includeGroup("dev.emi")
        }
    }

    // Moulconfig
    exclusiveContent {
        forRepository {
            maven("https://maven.notenoughupdates.org/releases")
        }
        filter {
            includeGroup("org.notenoughupdates")
            includeGroup("org.notenoughupdates.moulconfig")
        }
    }

    // Modrinth
    exclusiveContent {
        forRepository {
            maven ("https://api.modrinth.com/maven")
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
}

val accessWidener = rootProject.file("src/main/resources/skyblockcollectiontracker.accesswidener")
val loomCache = rootProject.file(".gradle/loom-cache/${project.name}")

loom.accessWidenerPath.set(
    sc.process(accessWidener, loomCache.resolve(accessWidener.name).path)
)

val shadowImpl: Configuration = configurations.create("shadowImpl") {
    configurations.implementation.get().extendsFrom(this)
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")

    implementation("net.fabricmc:fabric-loader:${project.property("loader_version")}")

    // Fabric API
    implementation("net.fabricmc.fabric-api:fabric-api:${project.property("fabric_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${project.property("fabric_kotlin_version")}")
    runtimeOnly("me.djtheredstoner:DevAuth-fabric:1.2.2")

    implementation("com.terraformersmc:modmenu:${project.property("mod_menu_version")}")

    runtimeOnly("maven.modrinth:l6YH9Als:RH6bRLqh") // spark

    shadowImpl("org.notenoughupdates.moulconfig:modern-${project.property("moulconfig_version")}") {
        exclude(group = "org.jetbrains.kotlin")
    }
    shadowImpl("com.github.ChindeaOne:modrinthautoupdater:${project.property("modrinthautoupdater_version")}") {
        exclude(group = "com.google.code.gson")
    }
    shadowImpl("org.jetbrains.kotlinx:kotlinx-serialization-json:${project.property("kotlinx_serialization_version")}") {
        exclude(group = "org.jetbrains.kotlin")
    }
}

kotlin {
    sourceSets.all {
        languageSettings {
            languageVersion = "2.5"
        }
    }
    jvmToolchain(25)
}

tasks.processResources {
    val expandProps = mapOf(
        "version" to project.version,
        "minecraft_version" to sc.current.version
    )

    inputs.properties(expandProps)

    filesMatching("fabric.mod.json") {
        expand(expandProps)
    }

    from(rootProject.file("FAQ.md")) {
        into("assets/skyblockcollectiontracker")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.encoding = "UTF-8"
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
    archiveClassifier.set("dev")
}

tasks.shadowJar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    destinationDirectory.set(layout.buildDirectory.dir("libs"))
    archiveClassifier.set("")

    archiveFileName.set("${project.property("archives_base_name")}-${project.version}+mc${sc.current.version}.jar")

    val archivesNameValue = base.archivesName.get()
    inputs.property("archivesName", archivesNameValue)

    from("LICENSE") {
        rename { "${it}_${archivesNameValue}" }
    }

    configurations = listOf(shadowImpl)

    exclude("META-INF/versions/**")
    exclude("META-INF/*.kotlin_module")
    mergeServiceFiles()
    relocate("io.github.notenoughupdates.moulconfig", "io.github.chindeaone.collectiontracker.deps.moulconfig")
    relocate("io.github.chindeaone.modrinthautoupdater", "io.github.chindeaone.collectiontracker.deps.modrinthautoupdater")
    relocate("kotlinx.serialization", "io.github.chindeaone.collectiontracker.deps.kotlinx.serialization")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
