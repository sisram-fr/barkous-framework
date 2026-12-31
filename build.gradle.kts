plugins {
    id("org.sonarqube")
    id("org.owasp.dependencycheck")
}

sonar {
    properties {
        property("sonar.projectKey", "com.sqidram.barkousframework:barkous-framework")
        property("sonar.projectName", "barkous-framework")
    }
}

// Known vulnerabilities (CVE) in the dependencies of every project:
// ./gradlew dependencyCheckAggregate --no-configuration-cache --no-parallel
// (Gradle 9 refuses the aggregate task while the projects run in parallel)
// Set NVD_API_KEY (free key: https://nvd.nist.gov/developers/request-an-api-key), or the first
// download of the vulnerability database takes hours.
dependencyCheck {
    failBuildOnCVSS = 7.0f
    formats = listOf("HTML", "SARIF")
    suppressionFile = "config/dependency-check-suppressions.xml"
    nvd {
        // An empty value (a secret that is not set) counts as no key: NVD refuses an empty key
        apiKey = providers.environmentVariable("NVD_API_KEY").orNull?.takeIf { it.isNotBlank() }
    }
    // Same folder as the cache of the Security workflow
    data {
        directory = gradle.gradleUserHomeDir.resolve("dependency-check-data").path
    }
    analyzers {
        // .NET and JavaScript are not used; OSS Index now needs an account
        assemblyEnabled = false
        nodeAudit { enabled = false }
        ossIndex { enabled = false }
        retirejs { enabled = false }
    }
}
