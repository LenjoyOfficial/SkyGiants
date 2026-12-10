plugins {
	`java-library`
}

group = "me.lenjoy"
version = "1.0.0"

repositories {
	mavenCentral()
	maven("https://repo.papermc.io/repository/maven-public/")
	maven("https://jitpack.io")
	maven("https://oss.sonatype.org/content/groups/public/")
	maven("https://repo.glaremasters.me/repository/concuncan/")
	maven("https://repo.infernalsuite.com/repository/maven-snapshots/")
	maven("https://libraries.minecraft.net")
	mavenLocal {
		content {
			excludeModule("io.papermc.paper", "paper-api")
			excludeModule("io.papermc.paper", "dev-bundle")
			excludeModule("io.papermc.paper", "paper-server")
		}
	}
}

dependencies {
	compileOnly(libs.lombok)
	annotationProcessor(libs.lombok)
	testCompileOnly(libs.lombok)
	testAnnotationProcessor(libs.lombok)

	compileOnly(libs.paper.api)
	api(libs.foundation) {
		exclude(group = "io.papermc.paper", module = "paper-api")
	}
}

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(25))
	sourceCompatibility = JavaVersion.VERSION_1_8
	targetCompatibility = JavaVersion.VERSION_1_8
}

configurations.named("compileClasspath") {
	attributes.attribute(TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE, 25)
}

tasks {
	withType<JavaCompile>().configureEach {
		options.encoding = "UTF-8"
	}

	processResources {
		filteringCharset = "UTF-8"
		val pluginVersion = project.version.toString()
		val pluginName = "SkyGiants"
		val pluginGroup = project.group.toString()
		val pluginAuthor = "Lenjoy"
		val pluginMainClass = "me.lenjoy.skygiants.SkyGiantsPlugin"
		val props = mapOf(
			"version" to pluginVersion,
			"name" to pluginName,
			"groupId" to pluginGroup,
			"author" to pluginAuthor,
			"mainClass" to pluginMainClass,
		)
		inputs.properties(props)
		filesMatching(listOf("plugin.yml", "paper-plugin.yml")) {
			expand(
				"project" to mapOf(
					"version" to pluginVersion,
					"name" to pluginName,
					"groupId" to pluginGroup,
					"parent" to mapOf(
						"version" to pluginVersion,
						"name" to pluginName,
					),
				),
				"main" to mapOf("class" to pluginMainClass),
				"author" to pluginAuthor,
			)
		}
	}
}
