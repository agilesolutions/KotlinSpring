import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.springframework.boot.gradle.tasks.bundling.BootJar
import java.io.ByteArrayOutputStream

plugins {
	kotlin("jvm") version "1.9.25"
	kotlin("plugin.spring") version "1.9.25"
	id("org.springframework.boot") version "3.5.4"
	id("io.spring.dependency-management") version "1.1.7"
	kotlin("plugin.jpa") version "1.9.25"
}

group = "com.agilesolutions"
version = "0.0.2"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

extra["testcontainersVersion"] = "1.20.1"

dependencyManagement {
	imports {
		mavenBom("org.testcontainers:testcontainers-bom:${property("testcontainersVersion")}")
	}
}


dependencies {

	//web
	implementation("org.springframework.boot:spring-boot-starter-web")

	//web
	implementation("org.springframework.boot:spring-boot-starter-validation")

	//kotlin
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")

	//validator
	implementation("org.springframework.boot:spring-boot-starter-validation")

	//logging
	implementation("io.github.microutils:kotlin-logging-jvm:2.0.11")


	//db
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	//runtimeOnly("com.h2database:h2")
    runtimeOnly("org.postgresql:postgresql")

	// swagger ui for testing
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:2.8.9")

	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework:spring-webflux")
	testImplementation("org.springframework.boot:spring-boot-starter-webflux")
	testImplementation("io.mockk:mockk:1.10.4")
	testImplementation("com.ninja-squad:springmockk:3.0.1")

	//test-containers
	testImplementation("org.testcontainers:junit-jupiter")
	testImplementation("org.testcontainers:postgresql")

}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}

allOpen {
	annotation("jakarta.persistence.Entity")
	annotation("jakarta.persistence.MappedSuperclass")
	annotation("jakarta.persistence.Embeddable")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

sourceSets {
	test {
		java {
			setSrcDirs(listOf("src/test/int", "src/test/unit"))
		}
	}
}

// Read environment from property (-Penv=dev/prod)
val env: String = project.findProperty("env")?.toString() ?: "dev"
val overlayDir = "kustomize/overlays/$env"

// Function to read latest git tag or fallback
fun gitVersion(): String {
	return try {
		val stdout = ByteArrayOutputStream()
		exec {
			commandLine("git", "describe", "--tags", "--abbrev=0")
			standardOutput = stdout
		}
		stdout.toString().trim()
	} catch (e: Exception) {
		"0.1.0"
	}
}

//version = gitVersion()

val dockerImageName = "agilesolutions/allinone:${version}"

/**
 * Explicit bootJar task customization
 */
tasks.withType<BootJar> {
	archiveFileName.set("application.jar") // final jar name
	archiveVersion.set("")              // omit version in filename
	launchScript()                       // makes jar runnable with ./application.jar
	mainClass.set("com.example.demo.DemoApplication") // main class for the application
}

tasks.register<Exec>("dockerBuild") {
	group = "docker"
	description = "Builds Docker image for current project version"
	commandLine("docker", "build", "-t", dockerImageName, ".")
}

/*tasks.register<Exec>("dockerPush") {
	group = "docker"
	description = "Pushes Docker image to registry"
	commandLine("docker", "push", dockerImageName)
	dependsOn("dockerBuild")
}*/

tasks.register<Exec>("kustomizeDeploy") {
	group = "deployment"
	description = "Deploys current version to Kubernetes using kustomize overlay for $env"

	doFirst {
		println("Deploying overlay $overlayDir to environment: $env")
		exec {
			commandLine(
				"kustomize",
				"edit", "set", "image",
				"agilesolutions/allinone=$dockerImageName"
			)
			workingDir = file(overlayDir)
		}
	}

	commandLine("kubectl", "apply", "-k", overlayDir)
	dependsOn("dockerBuild")
}
tasks.register("deploy") {
	group = "deployment"
	description = "Build, push, and deploy the current version"
	dependsOn("kustomizeDeploy")
}

tasks.test {
	// Always show results in console
	testLogging {
		events(
			org.gradle.api.tasks.testing.logging.TestLogEvent.FAILED,
			org.gradle.api.tasks.testing.logging.TestLogEvent.SKIPPED,
			org.gradle.api.tasks.testing.logging.TestLogEvent.PASSED,
			org.gradle.api.tasks.testing.logging.TestLogEvent.STANDARD_OUT,
			org.gradle.api.tasks.testing.logging.TestLogEvent.STANDARD_ERROR
		)
		exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
		showStandardStreams = true
	}

	// Ensure HTML report is generated
	reports {
		html.required.set(true) // Default: build/reports/tests/test/index.html
		junitXml.required.set(true)
	}
}