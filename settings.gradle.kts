pluginManagement {
    repositories {
        google { content { includeGroupByRegex("com\\.android.*"); includeGroupByRegex("androidx\\..*"); includeGroup("com.google.testing.platform") } }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("androidx\\..*")
                includeGroupByRegex("com\\.android.*")
                includeGroup("com.google.testing.platform")
                includeGroup("com.google.mlkit")
                includeGroup("com.google.android.gms")
                includeGroup("com.google.android.datatransport")
                includeGroup("com.google.android.odml")
                includeGroup("com.google.firebase")
            }
        }
        mavenCentral()
        maven {
            url = uri("https://jitpack.io")
            content { includeModule("cz.adaptech.tesseract4android", "tesseract4android") }
        }
    }
}
rootProject.name = "MADAR-OS-2030"
include(":core", ":app")
