import io.papermc.paperweight.userdev.ReobfArtifactConfiguration

plugins {
    `java-library`
    id("io.papermc.paperweight.userdev")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION

dependencies {
    paperweight.paperDevBundle(libs.versions.paper.mc263.get())
    implementation(project(":Plugin"))
    implementation(libs.dfu.v9)
    compileOnly(libs.asp.api)
    compileOnly(libs.asp.file.loader)
}
