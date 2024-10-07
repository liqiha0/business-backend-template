import org.gradle.api.initialization.resolve.RepositoriesMode

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "backend-template"

listOf(
    "starter",
    "core",
    "vben5-adapter",
    "storage",
    "order",
    "verification",
    "notification",
    "postgis",
    "testing-support",
    "wechat",
).forEach(::include)

rootDir.resolve("app")
    .takeIf { it.resolve("build.gradle.kts").isFile }
    ?.let { include("app") }

rootDir.resolve("apps")
    .listFiles { directory ->
        directory.isDirectory &&
            directory.resolve("build.gradle.kts").isFile &&
            !directory.resolve("settings.gradle.kts").isFile &&
            !directory.resolve("settings.gradle").isFile
    }
    ?.sortedBy { it.name }
    ?.forEach { include(":apps:${it.name}") }
