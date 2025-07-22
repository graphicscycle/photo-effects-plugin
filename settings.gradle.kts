pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://www.jitpack.io") }
        maven { url = uri("https://maven.google.com")  }
        maven { url = uri("https://maven.scijava.org/content/repositories/public/") }

        maven {
            // Use github hosted maven repo for now.
            // Will be uploaded to maven central later.
            url = uri("https://maven.wysaid.org/")
        }
    }
}

rootProject.name = "PhotoEditor"
include(":app")
include(":simplecropview")
