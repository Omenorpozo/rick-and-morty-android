pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "rick-and-morty"
include(":app")
include(":data:data-common")
include(":data:data-characters")
include(":ui:ui-common")
include(":ui:ui-home")
include(":domain:domain-characters")
include(":di")
include(":ui:ui-detail")
include(":testing")
