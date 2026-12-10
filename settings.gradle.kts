pluginManagement {
	repositories {
		gradlePluginPortal()
		maven("https://repo.papermc.io/repository/maven-public/")
	}
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "SkyGiants"

include(
	"Plugin",
	"NMS-v1_8_R3",
	"NMS-v1_12_R1",
	"NMS-v1_13_R2",
	"NMS-v1_16_R3",
	"NMS-v1_17_R1",
	"NMS-v1_18_R2",
	"NMS-v1_19_R3",
	"NMS-v1_20_R1",
	"NMS-v1_21_R1",
	"NMS-v1_21_R2",
	"NMS-v1_21_R3",
	"NMS-v1_21_R4",
	"NMS-v26_1",
	"NMS-v26_2",
	"NMS-v26_3",
	"Dist",
)
