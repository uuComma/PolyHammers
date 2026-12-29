pluginManagement {
	repositories {
		gradlePluginPortal()
		mavenCentral()
		maven("https://maven.fabricmc.net")
	}
}


dependencyResolutionManagement {
	versionCatalogs {
		create("libs")
	}
}

// Should match your modid
rootProject.name = "polyhammers"
