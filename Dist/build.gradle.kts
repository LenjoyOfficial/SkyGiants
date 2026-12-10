import xyz.jpenilla.runtask.service.DownloadsAPIService

plugins {
	java
	id("com.gradleup.shadow")
	id("xyz.jpenilla.run-paper")
}

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

val legacyNmsModules = listOf(
	":NMS-v1_8_R3",
	":NMS-v1_12_R1",
	":NMS-v1_13_R2",
	":NMS-v1_16_R3",
)

val reobfNmsModules = listOf(
	":NMS-v1_17_R1",
	":NMS-v1_18_R2",
	":NMS-v1_19_R3",
	":NMS-v1_20_R1",
	":NMS-v1_21_R1",
	":NMS-v1_21_R2",
	":NMS-v1_21_R3",
	":NMS-v1_21_R4",
)

val modernNmsModules = listOf(
	":NMS-v26_1",
	":NMS-v26_2",
	":NMS-v26_3",
)

dependencies {
	implementation(project(":Plugin"))
	legacyNmsModules.forEach { implementation(project(it)) }
	reobfNmsModules.forEach { implementation(project(path = it, configuration = "reobf")) }
	modernNmsModules.forEach { implementation(project(it)) }
}

tasks {
	runServer {
		minecraftVersion("26.3")
		serverJar(file("run/asp-server-26_3.jar"))
		downloadPlugins {
			// modrinth("multiverse-core", "lmHhJ4ZF") // multiverse-core
			// modrinth("essentialsx", "nY6VN1XH") // essentialsx
			// modrinth("luckperms", "b0mk8uS6") // luckperms
			// modrinth("fastasyncworldedit", "lmHhJ4ZF") // fastasyncworldedit
		}
	}

	shadowJar {
		archiveBaseName.set(rootProject.name)
		archiveVersion.set(project.version.toString())
		archiveClassifier.set("")

		relocate("org.mineacademy.fo", "${project.group}.skygiants.lib")

		dependencies {
			include(project(":Plugin"))
			legacyNmsModules.forEach { include(project(it)) }
			reobfNmsModules.forEach { include(project(it)) }
			modernNmsModules.forEach { include(project(it)) }
			include(dependency("org.mineacademy:Foundation:.*"))
		}
	}

	assemble {
		dependsOn(shadowJar)
	}
}
