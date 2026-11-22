// Architecture rules for the tests of Barkous applications, built on ArchUnit and jMolecules.
// Add it as a test dependency only.
plugins {
    id("barkous.library")
}

dependencies {
    api(project(":barkous-kernel"))
    api(libs.archunit)
    api(libs.jmolecules.archunit)
    // BarkousModuleDetectionStrategy: the application brings Spring Modulith in its tests
    compileOnly(libs.spring.modulith.core)

    testImplementation(libs.archunit.junit5)
    testImplementation(libs.jakarta.persistence.api)
    testImplementation(libs.spring.modulith.api)
    testImplementation(libs.spring.modulith.core)
}
