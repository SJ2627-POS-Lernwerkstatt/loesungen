import java.io.File

plugins {
    java
    `kotlin-dsl`
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(26))
    }
}

kotlin {
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(26))
    }
}

repositories {
    mavenLocal()
    mavenCentral()
}

val scratchRoot: File = run {
    val os = System.getProperty("os.name").lowercase()
    if (os.contains("windows")) File("C:/scratch") else File("/tmp/scratch")
}

layout.buildDirectory.set(layout.dir(providers.provider {
    scratchRoot.resolve("gradle-try-me/${name}/build")
}))

dependencies {
    // Expose the generated version-catalog accessor (LibrariesForLibs) to precompiled script plugins.
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))

    implementation("${libs.spring.boot.gradle.plugin.get()}")
    implementation("${libs.spring.dependency.management.gradle.plugin.get()}")
}
