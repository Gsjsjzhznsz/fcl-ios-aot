plugins {
    java
    id("com.mobidevelop.robovm") version "2.3.22"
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
    maven("https://jitpack.io")
}

// Include extracted upstream com.tungsten.fclcore alongside our thin iOS shims
sourceSets {
    main {
        java {
            srcDir("src/main/java")
            srcDir("../build/extracted-fclcore/src/main/java")
        }
    }
}

dependencies {
    // Core libraries used by FCL's fclcore (mirrors upstream dependencies)
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.apache.commons:commons-compress:1.27.1")
    implementation("commons-io:commons-io:2.17.0")
    implementation("org.tukaani:xz:1.10")
    implementation("org.jsoup:jsoup:1.18.1")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("org.glavo:kala-compress-archivers-zip:1.21.0.1")
    implementation("com.mobidevelop.robovm:robovm-rt:2.3.22")
    implementation("com.mobidevelop.robovm:robovm-cocoatouch:2.3.22")
}

robovm {
    // Compile directly to ARM64 iOS Mach-O (Zero DEX, AOT via LLVM)
    archs = "arm64"
    iosSignIdentity = "-"
    iosSkipSigning = true
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    // Allow gradual shim bring-up while auditing upstream android.* references
    options.isFailOnError = true
}
