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
    paperweight.paperDevBundle(libs.versions.paper.mc1206.get())
    implementation(project(":Plugin"))
    compileOnly(libs.dfu.v7)
    compileOnly(libs.aswm.api.mc1206)
}

tasks.assemble {
    dependsOn(tasks.reobfJar)
}
