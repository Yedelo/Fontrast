@file:OptIn(StonecutterExperimentalAPI::class)

import dev.kikugie.stonecutter.StonecutterExperimentalAPI
import jdk.jfr.internal.JVM.exclude
import org.gradle.api.tasks.Copy
import org.gradle.kotlin.dsl.invoke
import kotlin.reflect.KProperty
import me.modmuss50.mpp.ReleaseType
import sun.tools.jar.resources.jar

plugins {
	id("net.neoforged.moddev") version "2.0.140"
	id("me.modmuss50.mod-publish-plugin")
}

repositories {
	maven("https://maven.neoforged.net/releases/")
	maven("https://maven.terraformersmc.com/releases/")
	maven("https://maven.isxander.dev/releases")
}

// in stonecutter.gradle.kts
class CommonProperty<T> {
	operator fun getValue(thisRef: Any?, property: KProperty<*>): T = (rootProject.extra[sc.current.project] as Map<String, Any?>)[property.name] as T
}

val rangedVersion by CommonProperty<Boolean>()
val maxMc by CommonProperty<String?>()
val javaVersion by CommonProperty<JavaVersion>()
val yaclVersion by CommonProperty<String>()
val finalFileName by CommonProperty<String>()
val versionType: String by project
val minecraftTarget by CommonProperty<String>()
val modrinthReadme by CommonProperty<String>()
val license: String by project

dependencies {
	implementation("dev.isxander:yet-another-config-lib:$yaclVersion")
}

neoForge {
	version = sc.properties["versions.neoforge"]

	mods {
		register("fontrast") {
			sourceSet(sourceSets.main.get())
		}
	}

	runs {
		register("client") {
			gameDirectory = file("../../run/")
			client()
		}
	}
}

tasks {
	processResources {
		fun MutableMap<String, String>.register(key: String, value: String) {
			inputs.property(key, value)
			set(key, value)
		}
		exclude("fabric.mod.json")
		exclude("fontrast.classtweaker")

		fun target(version: String) = "[$version,)"
		val props = buildMap {
			register("version", version.toString())
			register("license", license)
			register("yacl", target(yaclVersion))
			register("java", target(javaVersion.majorVersion))
			register("neoforge", target(sc.properties["versions.neoforge"]))
			val minecraftDependency =
				if (rangedVersion) "[${sc.current.version},${maxMc}]" else "[${sc.current.version}]"
			register("minecraft", minecraftDependency)
		}
		filesMatching(listOf("META-INF/neoforge.mods.toml")) { expand(props) }

		val mixinJava = "JAVA_${javaVersion.majorVersion}"
		filesMatching("fontrast.mixins.json5") { expand("mixinJava" to mixinJava) }

        outputs.upToDateWhen { false }
	}

	register<Copy>("buildAndCollect") {
		group = "build"

		from(jar.map { it.archiveFile })
		into(rootProject.layout.buildDirectory.file("libs"))
		dependsOn("build")
	}
	jar {
		archiveFileName.set(finalFileName)
	}
}

tasks.named("createMinecraftArtifacts") {
	dependsOn("stonecutterGenerate")
}

publishMods {
	file.set(tasks.jar.map { it.archiveFile.get() })
	changelog.set(rootProject.file("CHANGELOG.md").readText())
	type.set(ReleaseType.of(versionType))
	modLoaders.add("neoforge")

	modrinth {
		displayName.set("Fontrast ${project.version.toString()} for NeoForge $minecraftTarget")
		accessToken = System.getenv("MODRINTH_TOKEN")
		projectId.set("U3ihDy6v")
		environment = CLIENT_ONLY
		projectDescription = modrinthReadme
		if (rangedVersion) {
			minecraftVersionRange {
				start = sc.current.version
				end = maxMc
			}
		}
		else {
			minecraftVersions.add(sc.current.version)
		}

		requires("yacl")
	}

    curseforge {
		displayName.set(project.version.toString())
        accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
        projectId.set("1742042")
        if (rangedVersion) {
            minecraftVersionRange {
                start = sc.current.version
                end = maxMc
            }
        }
        else {
            minecraftVersions.add(sc.current.version)
        }
        javaVersions.add(javaVersion)
        client.set(true)
        projectSlug.set("fontrast")
        requires("yacl")
        changelogType.set("markdown")
    }

	github {
		accessToken.set(providers.environmentVariable("GITHUB_TOKEN"))
		parent(project(":").tasks.named("publishGithub"))
	}
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(javaVersion.majorVersion.toInt()))
	}
	sourceCompatibility = javaVersion
	targetCompatibility = javaVersion
}