@file:OptIn(StonecutterExperimentalAPI::class)

import dev.kikugie.stonecutter.StonecutterExperimentalAPI
import jdk.jfr.internal.JVM.exclude
import org.gradle.api.tasks.Copy
import org.gradle.kotlin.dsl.invoke
import kotlin.reflect.KProperty
import me.modmuss50.mpp.ReleaseType

plugins {
	id("dev.kikugie.loom-back-compat")
	id("me.modmuss50.mod-publish-plugin")
}

repositories {
	maven("https://maven.terraformersmc.com/releases/")
	maven("https://maven.isxander.dev/releases")
	maven("https://repo.polyfrost.org/releases/")
}

// in stonecutter.gradle.kts
class CommonProperty<T> {
	operator fun getValue(thisRef: Any?, property: KProperty<*>): T = (rootProject.extra[sc.current.project] as Map<String, Any?>)[property.name] as T
}

val rangedVersion by CommonProperty<Boolean>()
val maxMc by CommonProperty<String?>()
val javaVersion by CommonProperty<JavaVersion>()
val yaclVersion by CommonProperty<String>()
val modTogglesVersion by CommonProperty<String>()
val finalFileName by CommonProperty<String>()
val versionType: String by project
val minecraftTarget by CommonProperty<String>()
val modrinthReadme by CommonProperty<String>()
val license: String by project

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")
	loomx.applyMojangMappings()
	modImplementation("net.fabricmc:fabric-loader:${property("versions.fabricLoader")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${property("versions.fabricApi")}")

	modApi("com.terraformersmc:modmenu:${property("versions.modMenu")}")
	modImplementation("dev.isxander:yet-another-config-lib:$yaclVersion")
	compileOnly("org.polyfrost.oneconfig:mod-toggles:$modTogglesVersion")
}

loom {
	accessWidenerPath = sc.process(
		rootProject.file("src/main/resources/fontrast.classtweaker"),
		"build/processed.classtweaker"
	)

	runConfigs.all {
		runDir = "../../run"
	}
}

tasks {
	processResources {
		fun MutableMap<String, String>.register(key: String, value: String) {
			inputs.property(key, value)
			set(key, value)
		}
		exclude("META-INF/neoforge.mods.toml")

		fun target(version: String) = ">=$version"
		val props = buildMap {
			register("version", version.toString())
			register("license", license)
			register("yacl", target(yaclVersion))
			register("java", target(javaVersion.majorVersion))
			register("fabricLoader", target(sc.properties["versions.fabricLoader"]))
			val minecraftDependency =
				if (rangedVersion) ">=${sc.current.version} <=${maxMc}" else sc.current.version
			register("minecraft", minecraftDependency)
		}
		filesMatching(listOf("fabric.mod.json")) { expand(props) }

		val mixinJava = "JAVA_${javaVersion.majorVersion}"
		filesMatching("fontrast.mixins.json5") { expand("mixinJava" to mixinJava) }

        outputs.upToDateWhen { false }
	}

	register<Copy>("buildAndCollect") {
		group = "build"

		from(loomx.modJar.map { it.archiveFile })
		into(rootProject.layout.buildDirectory.file("libs"))
		dependsOn("build")
	}
	loomx.modJar {
		archiveFileName.set(finalFileName)
	}
}

publishMods {
	file.set(loomx.modJar.map { it.archiveFile.get() })
	changelog.set(rootProject.file("CHANGELOG.md").readText())
	type.set(ReleaseType.of(versionType))
	modLoaders.add("fabric")

	modrinth {
		displayName.set("Fontrast ${project.version.toString()} for Fabric $minecraftTarget")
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

		requires("fabric-api")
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
		requires("fabric-api")
		requires("yacl")
		changelogType.set("markdown")
	}

	github {
		accessToken.set(providers.environmentVariable("GITHUB_TOKEN"))
		parent(project(":").tasks.named("publishGithub"))
	}
}

java {
	sourceCompatibility = javaVersion
	targetCompatibility = javaVersion
}