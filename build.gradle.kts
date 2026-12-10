plugins {
	alias(libs.plugins.paperweight.userdev) apply false
	alias(libs.plugins.shadow) apply false
	alias(libs.plugins.runpaper) apply false
}

val lombok = libs.lombok

subprojects {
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

	plugins.withType<JavaPlugin> {
		dependencies {
			"compileOnly"(lombok)
			"annotationProcessor"(lombok)
			"testCompileOnly"(lombok)
			"testAnnotationProcessor"(lombok)
		}
	}

	tasks.withType<JavaCompile>().configureEach {
		options.encoding = "UTF-8"
	}
}
