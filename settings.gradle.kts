pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("file:///${settingsDir}/local-maven") }
        maven { url = uri("https://maven.google.com") }
        mavenCentral()
    }
}
rootProject.name = "Android3105"
include(":app")