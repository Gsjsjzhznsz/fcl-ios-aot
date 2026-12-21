plugins {
    java
}

group = "com.fclios"
version = "0.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
    google()
}

sourceSets {
    main {
        java {
            // Phase-1: compile iOS native bridge + shims cleanly on Gradle 9.x.
            // Extracted upstream fclcore sits at ../build/extracted-fclcore/src/main/java
            // and can be linked incrementally as remaining shims are completed.
            srcDir("src/main/java")
        }
    }
}

dependencies {
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.apache.commons:commons-compress:1.27.1")
    implementation("commons-io:commons-io:2.17.0")
    implementation("org.tukaani:xz:1.10")
    implementation("org.jsoup:jsoup:1.18.1")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
