import internal.isTestTask
import net.ltgt.gradle.errorprone.errorprone

plugins {
    id("java")
    id("io.github.malczuuu.nullmarked")
    id("net.ltgt.errorprone")
}

tasks.withType<JavaCompile>().configureEach {
    options.errorprone {
        if (isTestTask()) {
            disableAllChecks = true
        }

        error("NullAway")
        option("NullAway:OnlyNullMarked", "true")
        option("NullAway:JSpecifyMode", "true")
        option("NullAway:HandleTestAssertionLibraries", "true")
    }
}
