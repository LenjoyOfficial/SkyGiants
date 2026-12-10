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
    paperweight.paperDevBundle(libs.versions.paper.mc1211.get())
    implementation(project(":Plugin"))
    compileOnly(libs.dfu.v8)
    compileOnly(libs.aswm.api.v3)
    implementation(libs.aswm.loaders.v3)
}

tasks.assemble {
    dependsOn(tasks.reobfJar)
}
