import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/*
 * Copyright (c) 2025. Viktor Pop
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *            http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.configure

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.dokka)
    id("maven-publish")
    id("signing")
}

apply(from = "${project.rootDir}/scripts/ktlint.gradle")
apply(from = "${project.rootDir}/scripts/lint.gradle")

android {
    namespace = "com.reboot297.jardin.preferences"
    //noinspection GradleDependency
    compileSdk = 35

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget("11")
    }
}

extensions.configure<PublishingExtension> {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.reboot297"
            artifactId = "jardin-preferences"
            version = "1.0.0"
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("jardin-preferences")
                description.set("Debug tool for editing shared preferences in Android app.")
                url.set("https://github.com/reboot297/jardin-preferences")
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        id.set("reboot297")
                        name.set("Reboot297")
                        url.set("https://github.com/reboot297")
                        email.set("reboot297@gmail.com")
                    }
                }
                scm {
                    connection.set("scm:git:https://github.com/reboot297/jardin-preferences.git")
                    developerConnection.set("scm:git:ssh://git@github.com:reboot297/jardin-preferences.git")
                    url.set("https://github.com/reboot297/jardin-preferences")
                }

            }
        }
    }
    repositories {
        maven {
            name = "Staging"
            url = uri(layout.buildDirectory.dir("staging-deploy"))
        }
    }
}

tasks.register<Zip>("bundleMavenCentral") {
    dependsOn("publishReleasePublicationToStagingRepository")
    from(layout.buildDirectory.dir("staging-deploy"))
    archiveFileName.set("bundle.zip")
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))
}

signing {
    useGpgCmd()
    sign(publishing.publications["release"])
}

dependencies {
    implementation(libs.androidx.appcompat)
}