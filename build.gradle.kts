import dev.isxander.mtk.modrepos.modrinthApi
import me.modmuss50.mpp.ReleaseType

plugins {
	->
	`java-library`

	alias(libs.plugins.fabric.loom)

	alias(libs.plugins.modstitch.manifests)
	alias(libs.plugins.modstitch.modrepos)
	alias(libs.plugins.modpublishplugin)

	`maven-publish`
}

val modversion = providers.gradleProperty("mod.version").get();

group = "com.github.uucomma.polyhammers"
version = "$modversion+mc${libs.versions.minecraft.get()}"

val buildNumber = providers.gradleProperty("mod.buildNum").get()
if (buildNumber.isNotBlank()) {
	version = "$version-b$buildNumber"
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

val modid = providers.gradleProperty("mod.id").get()

val minecraftVersionRange = providers.gradleProperty("minecraft.vr").get()
val supportedMinecraftVersions = manifests.minecraftReleasesMatching(minecraftVersionRange)

manifests {
	fabricModJson(sourceSets.main.get()) {
		modId = modid
		version = project.version.toString()
		displayName = providers.gradleProperty("mod.displayName")
		description = providers.gradleProperty("mod.description")
		authors.addAll(providers.gradleProperty("mod.authors").get().split(","))
		sourcesUrl = providers.gradleProperty("mod.sourceURL");
		issueTrackerUrl = providers.gradleProperty("mod.issueURL")
		homepage = providers.gradleProperty("mod.homepageURL")
		licenses.add(providers.gradleProperty("mod.license"))
		iconPath = providers.gradleProperty("mod.icon")

		mixin("$modid.mixins.json")

		entrypoint("main", "com.github.uucomma.polyhammers.PolyHammers")

		environment = BOTH

		dependency {
			modId = "minecraft"
			versionRange(minecraftVersionRange)
			required()
		}

		dependency {
			modId = "fabricloader"
			versionRange(providers.gradleProperty("fabric-loader.vr").get())
			required()
		}

		dependency {
			modId = "fabric-api"
			versionRange(providers.gradleProperty("fabric-api.vr").get())
			required()
		}

		dependency {
			modId = "neohammers"
			versionRange(providers.gradleProperty("neohammers.vr").get())
			required()
		}

		dependency {
			modId = "polymer-core"
			versionRange(providers.gradleProperty("polymer-core.vr").get())
			required()
		}

		dependency {
			modId = "polymer-resource-pack"
			versionRange(providers.gradleProperty("polymer-resourcepack.vr").get())
			required()
		}

		//customData.put("modmenu.links.modmenu\\.source", sourcesUrl.get())
	}
}

repositories {
	mavenCentral()
	terraformersMC()
	modrinthApi()

	maven {
		name = "Fuzs Mod Resources"
		url = uri("https://raw.githubusercontent.com/Fuzss/modresources/main/maven/")
	}

	maven {
		name = "Nucleoid Maven"
		url = uri("https://maven.nucleoid.xyz")
	}
}

dependencies {
	minecraft(libs.minecraft)
	implementation(libs.fabric.loader)

	implementation(libs.fabric.api)
	implementation(libs.neohammers)
	implementation(libs.polymer.core)
	implementation(libs.polymer.resourcepack)

	runtimeOnly(libs.fcapi.fabricimpl)
	runtimeOnly(libs.polymer.autohost)
	runtimeOnly(libs.modmenu)
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("UNLICENSE.txt") {
		rename { "${it}_$projectName" }
	}
}

publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	repositories {

	}
}

publishMods {
	val jarArchive = tasks.jar.flatMap { it.archiveFile }

	type.set(ReleaseType.of(providers.gradleProperty("publish.releaseType").get()))
	displayName.set("Poly Hammers v${project.version}")

	dryRun.set(providers.gradleProperty("publish.dryRun").get() == "true")

	changelog.set(providers.fileContents(rootProject.layout.projectDirectory.file("Changelog.md")).asText
		.map {
			it
				.replace("{version}", project.version.toString())
				.replace("{mc}", supportedMinecraftVersions.get().joinToString(","))
		})

	curseforge {
		accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
		javaVersions.add(JavaVersion.VERSION_25)
		minecraftVersions.set(supportedMinecraftVersions)
		client.set(false)
		server.set(true)
		projectId.set(providers.gradleProperty("publish.curseforgeId"))

		file = jarArchive
		modLoaders.add("fabric")

		requires("fabric-api", "forge-config-api-port", "neo-hammers", "polymer")
		optional("modmenu")
	}

	modrinth {
		accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
		minecraftVersions.set(supportedMinecraftVersions)
		environment.set(SERVER_ONLY)
		projectId.set(providers.gradleProperty("publish.modrinthId"))

		file = jarArchive
		modLoaders.add("fabric")

		requires("fabric-api", "forge-config-api-port", "neo-hammers", "polymer")
		optional("modmenu")
	}

	github {
		accessToken.set(providers.environmentVariable("GITHUB_TOKEN"))
		repository.set(providers.gradleProperty("publish.githubRepo"))
		commitish.set(providers.gradleProperty("publish.githubRepo.branch").get())
		tagName.set(project.version.toString())

		file = jarArchive
	}
}