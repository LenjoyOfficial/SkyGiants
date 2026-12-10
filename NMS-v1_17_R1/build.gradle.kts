import io.papermc.paperweight.userdev.ReobfArtifactConfiguration

plugins {
	`java-library`
	id("io.papermc.paperweight.userdev")
}

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(16))
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.REOBF_PRODUCTION
paperweight.javaLauncher.set(javaToolchains.launcherFor {
	languageVersion.set(JavaLanguageVersion.of(17))
})

dependencies {
	paperweight.paperDevBundle(libs.versions.paper.mc1171.get())
	implementation(project(":Plugin"))
	compileOnly(libs.slimeworldmanager.api)
}

tasks.assemble {
	dependsOn(tasks.reobfJar)
}
