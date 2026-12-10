plugins {
	`java-library`
}

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.compileJava {
	options.release.set(8)
}

dependencies {
	compileOnly("io.papermc.paper:paper:${libs.versions.paper.mc1132.get()}")
	implementation(project(":Plugin"))
	compileOnly(libs.slimeworldmanager.api)
}
