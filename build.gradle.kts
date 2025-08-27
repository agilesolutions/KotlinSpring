import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.springframework.boot.gradle.tasks.bundling.BootJar
import java.io.ByteArrayOutputStream

plugins {
	kotlin("jvm") version "1.9.25"
	kotlin("plugin.spring") version "1.9.25"
	id("org.springframework.boot") version "3.5.4"
	id("io.spring.dependency-management") version "1.1.7"
	kotlin("plugin.jpa") version "1.9.25"
	id("com.github.davidmc24.gradle.plugin.avro") version "1.9.1" // Avro plugin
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
	maven {
		url = uri("https://packages.confluent.io/maven/")
	}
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
	implementation("org.springframework.boot:spring-boot-starter-logging")
	implementation("org.springframework.boot:spring-boot-starter-actuator")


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
	implementation("org.springframework.boot:spring-boot-starter-data-mongodb")
	runtimeOnly("com.h2database:h2")
    //runtimeOnly("org.postgresql:postgresql")

	// kafka & avro
	implementation("org.springframework.kafka:spring-kafka")
	implementation("org.springframework.kafka:spring-kafka-test")
	implementation("org.apache.kafka:kafka-clients:3.9.1")
	implementation("io.confluent:kafka-avro-serializer:7.7.0")
	implementation("io.confluent:kafka-schema-registry-client:7.7.0")
	implementation("org.apache.avro:avro:1.11.3")

	// MongoDB in memory
	implementation("org.mongodb:mongodb-driver-core:5.1.1")
	implementation("org.mongodb:mongodb-driver-sync:5.1.1")
	implementation("de.bwaldvogel:mongo-java-server:1.45.0")
	implementation("de.bwaldvogel:mongo-java-server-memory-backend:1.45.0")

	// swagger ui for testing
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:2.8.9")

	implementation("org.projectlombok:lombok:1.18.34")
	annotationProcessor("org.projectlombok:lombok:1.18.34")

	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	testImplementation("org.springframework.kafka:spring-kafka-test")
	testImplementation("org.springframework:spring-webflux")
	testImplementation("org.springframework.boot:spring-boot-starter-webflux")
	testImplementation("io.mockk:mockk:1.10.4")
	testImplementation("com.ninja-squad:springmockk:3.0.1")

	//test-containers
	testImplementation("org.testcontainers:testcontainers")
	testImplementation("org.testcontainers:junit-jupiter")
	testImplementation("org.testcontainers:postgresql")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.testcontainers:mongodb")
	testImplementation("org.testcontainers:kafka")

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
/*
* https://stackoverflow.com/questions/66432418/using-avro-to-java-plugin-in-gradle-kotlin-dsl
 */
tasks.register<com.github.davidmc24.gradle.plugin.avro.GenerateAvroJavaTask>("generateAvro") {
	source("src/main/resources/avro")
	setOutputDir(file("src/main/java"))
}

// Ensure Avro code is generated before compiling Java
tasks.named("compileKotlin") {
	dependsOn("generateAvro")
}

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

// https://jskim1991.medium.com/gradle-creating-a-new-source-set-for-integration-test-using-kotlin-dsl-f5b67da2aea3
tasks.withType<Test> {
	useJUnitPlatform()

	testLogging {
		events(TestLogEvent.PASSED, "skipped", "failed", TestLogEvent.STANDARD_OUT, TestLogEvent.STANDARD_ERROR)
		exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
		showStandardStreams = true

	}

	afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ _, result ->
			println( "\n--------------------------------------------------")
			println( "Test Results: ${result.resultType}")
			println("Tests run: ${result.testCount}, Passed: ${result.successfulTestCount}, Failed: ${result.failedTestCount}, Skipped: ${result.skippedTestCount}")
			println("--------------------------------------------------")

	}))

	// Ensure HTML report is generated
	reports {
		html.required.set(true) // Default: build/reports/tests/test/index.html
		junitXml.required.set(true)
	}

}

val integrationTest: SourceSet = sourceSets.create("integrationTest") {
	java {
		compileClasspath += sourceSets.main.get().output + sourceSets.test.get().output
		runtimeClasspath += sourceSets.main.get().output + sourceSets.test.get().output
		srcDir("src/integrationTest/kotlin")
	}
	//resources.srcDir("src/integrationTest/resources")
}

configurations[integrationTest.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[integrationTest.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

val integrationTestTask = tasks.register<Test>("integrationTest") {
	group = "verification"

	useJUnitPlatform()

	testClassesDirs = integrationTest.output.classesDirs
	classpath = sourceSets["integrationTest"].runtimeClasspath

	shouldRunAfter("test")
}

tasks.check {
	dependsOn(integrationTestTask)
}