plugins {
  java
  jacoco
  `maven-publish`
  signing
}

group = "com.soda3x"
version = "1.0.0"

java {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
  withSourcesJar()
  withJavadocJar()
}

repositories {
  mavenCentral()
}

dependencies {
  testImplementation(platform("org.junit:junit-bom:5.11.4"))
  testImplementation("org.junit.jupiter:junit-jupiter")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

publishing {
  publications {
    create<MavenPublication>("mavenJava") {
      from(components["java"])
      pom {
        name.set("str-fmt")
        description.set("Better String formatting in Java")
        url.set("https://github.com/soda3x/str-fmt/")
        licenses {
          license {
            name.set("The Apache License, Version 2.0")
            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
          }
        }
        developers {
          developer {
            id.set("soda3x")
            name.set("Bradley Newman")
            url.set("https://github.com/soda3x/")
          }
        }
        scm {
          url.set("https://github.com/soda3x/str-fmt/")
          connection.set("scm:git:git://github.com/soda3x/str-fmt.git")
          developerConnection.set("scm:git:ssh://git@github.com/soda3x/str-fmt.git")
        }
      }
    }
  }
  repositories {
    maven {
      name = "CentralPortal"
      url = uri("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
      credentials {
        username = project.findProperty("centralPortalUsername") as String? ?: ""
        password = project.findProperty("centralPortalPassword") as String? ?: ""
      }
    }
  }
}

signing {
  val signingKeyId: String? by project
  val signingKey: String? by project
  val signingPassword: String? by project
  if (signingKey != null && signingPassword != null) {
    useInMemoryPgpKeys(signingKeyId, signingKey, signingPassword)
  }
  sign(publishing.publications["mavenJava"])
}

tasks.test {
  useJUnitPlatform()
  finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
  dependsOn(tasks.test) 
  reports {
    xml.required.set(true)
    html.required.set(true)
  }
}

tasks.withType<JavaCompile>() {
  options.encoding = "UTF-8"
}

tasks.withType<Javadoc>() {
  options.encoding = "UTF-8"
}
