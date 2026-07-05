import com.diffplug.spotless.LineEnding
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.spring")
    id("com.diffplug.spotless")
    id("org.springframework.boot")
    id("internal.jacoco-convention")
}

kotlin {
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    compilerOptions {
        javaParameters = true
        apiVersion = KotlinVersion.KOTLIN_2_2
        languageVersion = KotlinVersion.KOTLIN_2_2
    }
}

dependencies {
    implementation(platform(libs.spring.boot.dependencies))

    implementation(kotlin("stdlib"))
    implementation(kotlin("reflect"))
    implementation(project(":natspring-starter"))
    implementation(libs.spring.boot.starter.data.mongodb)

    testImplementation(project(":natspring-starter-test"))
    testImplementation(libs.spring.boot.starter.data.mongodb.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.mongodb)
    testImplementation(libs.testcontainers.nats)

    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

tasks.withType<Jar>().configureEach {
    if (name != "bootJar") {
        enabled = false
    }
}

spotless {
    kotlin {
        target("src/**/*.kt")
        targetExclude("build/**")

        ktlint("1.8.0")
        endWithNewline()
        lineEndings = LineEnding.UNIX
    }
    format("yaml") {
        target("src/**/*.yml", "src/**/*.yaml")
        targetExclude("build/**")

        trimTrailingWhitespace()
        leadingTabsToSpaces(2)
        endWithNewline()
        lineEndings = LineEnding.UNIX
    }
}
