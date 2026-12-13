pluginManagement {
    repositories {
        maven { url = java.net.URI.create("https://maven-central.storage-download.googleapis.com/maven2/") }
        gradlePluginPortal()
        google()
        maven { url = java.net.URI.create("https://jitpack.io") }
    }
    resolutionStrategy {
        eachPlugin {
            val prefix = "murglar-gradle-plugin-"
            if (requested.id.id.startsWith(prefix)) {
                val artifactId = "${requested.id.id.substringAfter(prefix)}-plugin-gradle-plugin"
                useModule("com.github.badmannersteam.murglar-plugins:$artifactId:${requested.version}")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = java.net.URI.create("https://maven-central.storage-download.googleapis.com/maven2/") }
        google()
        mavenCentral()
        maven { url = java.net.URI.create("https://jitpack.io") }
    }
}

rootProject.name = "DJ-Trackbook-Murglar-Plugin"
include(":dj-tags-core", ":dj-tags-android")
