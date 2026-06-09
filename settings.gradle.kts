pluginManagement {
    repositories {
        maven("https://maven.myket.ir")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.myket.ir")
    }
}

rootProject.name = "AirMouse"
include(":app")