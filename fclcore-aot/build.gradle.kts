plugins {
    java
    kotlin("jvm") version "2.1.20"
    kotlin("plugin.serialization") version "2.1.20"
}

group = "com.fclios"
version = "0.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xmulti-dollar-interpolation",
            "-Xwhen-guards",
            "-Xjvm-default=all"
        )
    }
}

repositories {
    mavenCentral()
    google()
    maven("https://jitpack.io")
}

sourceSets {
    main {
        java {
            srcDir("src/main/java")
            srcDir("../build/extracted-fclcore/src/main/java")
        }
        resources {
            srcDir("../build/extracted-fclcore/src/main/resources")
        }
    }
}

dependencies {
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.apache.commons:commons-compress:1.26.0")
    implementation("commons-io:commons-io:2.15.1")
    implementation("org.tukaani:xz:1.9")
    implementation("com.github.steveice10:opennbt:1.5")
    implementation("org.glavo:lz4-java:1.10.4.1")
    implementation("org.tomlj:tomlj:1.1.1")
    implementation("org.jenkins-ci:constant-pool-scanner:1.2")
    implementation("org.jsoup:jsoup:1.18.3")
    implementation("org.glavo:chardet:2.5.0")
    implementation("com.github.junrar:junrar:7.5.5")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("net.fornwall:jelf:0.9.0")
    implementation("org.jspecify:jspecify:1.0.0")
    implementation("org.jetbrains:annotations:24.1.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<ProcessResources>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.register<Jar>("fatJar") {
    archiveBaseName.set("fclcore-all")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })
}
