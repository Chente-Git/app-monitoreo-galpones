// Proyecto del backend: dos microservicios independientes.
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "backend-galpones"
include("ms-galpones", "ms-alertas")
