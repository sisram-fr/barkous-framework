// Conventions for runnable Spring Boot applications built on the framework.

plugins {
    id("barkous.java-conventions")
    id("org.springframework.boot")
}

springBoot {
    buildInfo()
}
