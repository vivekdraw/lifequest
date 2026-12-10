pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }
rootProject.name = "LifeQuest"
include(":app")
// EXPANSION: add feature modules here later, e.g. include(":feature:habits") — no rewrite needed.
