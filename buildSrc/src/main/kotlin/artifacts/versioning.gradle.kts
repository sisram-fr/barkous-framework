package artifacts

plugins {
    id("com.figure.gradle.semver-plugin")
}

semver {
    tagPrefix("v")
    initialVersion("1.0.0")
    findProperty("semver.overrideVersion")?.toString()?.let { overrideVersion(it) }
}

version = semver.version
