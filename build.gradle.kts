plugins {
    kotlin("jvm") version "2.0.21"
    `java-library`
    `maven-publish`
}

group = "org.onekash.parsely"
version = "0.1.0"

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    jvmToolchain(11)
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.10.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "org.onekash.parsely"
            artifactId = "parsely"
            from(components["java"])

            pom {
                name.set("Parsely")
                description.set("Natural language date/time parser for Kotlin/JVM")
                url.set("https://github.com/KashCal/parsely")
                licenses {
                    license {
                        name.set("Apache License 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0")
                    }
                }
                developers {
                    developer {
                        id.set("onekash")
                        name.set("OneKash")
                        url.set("https://github.com/KashCal")
                    }
                }
                scm {
                    connection.set("scm:git:git://github.com/KashCal/parsely.git")
                    developerConnection.set("scm:git:ssh://github.com/KashCal/parsely.git")
                    url.set("https://github.com/KashCal/parsely")
                }
            }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/KashCal/parsely")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
