import io.papermc.paperweight.userdev.ReobfArtifactConfiguration

plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.REOBF_PRODUCTION

dependencies {
    paperweight.paperDevBundle(libs.versions.paper.mc12111.get())
    implementation(project(":Plugin"))
    implementation(libs.dfu.v9)
    compileOnly(libs.asp.api)
    compileOnly(libs.asp.file.loader)
}

tasks.assemble {
    dependsOn(tasks.reobfJar)
}
