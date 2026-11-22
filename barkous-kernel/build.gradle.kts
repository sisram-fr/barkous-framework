// The kernel holds the types shared by every Barkous application: DDD building blocks,
// commands and queries, paging, search, errors and ports. It is plain Java, without Spring,
// JPA or Jackson (KernelArchitectureTest checks it).
plugins {
    id("barkous.library")
}

dependencies {
    api(libs.jspecify)
    api(libs.jmolecules.ddd)
    api(libs.jmolecules.events)
    api(libs.jmolecules.cqrs.architecture)
    api(libs.jmolecules.hexagonal.architecture)
    api(libs.jmolecules.onion.architecture)

    testImplementation(libs.archunit.junit5)
}
