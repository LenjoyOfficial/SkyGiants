import io.papermc.paperweight.userdev.ReobfArtifactConfiguration

plugins {
	`java-library`
	`maven-publish`
	id("io.papermc.paperweight.userdev")
}

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.REOBF_PRODUCTION

paperweight {
	javaLauncher = javaToolchains.launcherFor {
		// Example scenario:
		// Paper 1.17.1 was originally built with JDK 16 and the bundle
		// has not been updated to work with 21+ (but we want to compile with a 25 toolchain)
		languageVersion = JavaLanguageVersion.of(17)
	}
}

dependencies {
	paperweight.paperDevBundle(libs.versions.paper.mc1182.get())
	implementation(project(":Plugin"))
	compileOnly(libs.dfu.v4)
	compileOnly(libs.slimeworldmanager.api)
}

tasks.assemble {
	dependsOn(tasks.reobfJar)
}

publishing {
	publications.create<MavenPublication>("maven") {
		artifactId = "skygiants-v1_18_R2"
		artifact(tasks.reobfJar)
	}
}
