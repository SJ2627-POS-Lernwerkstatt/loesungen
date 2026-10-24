import org.gradle.api.internal.artifacts.dsl.dependencies.DependenciesExtensionModule.module
import org.gradle.plugins.ide.idea.model.IdeaLanguageLevel

plugins {
    idea
}

repositories {
    mavenLocal()
    mavenCentral()
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
    project {
        languageLevel = IdeaLanguageLevel(JavaVersion.VERSION_26)
    }
}

val scratchRoot: java.io.File = run {
    val os = System.getProperty("os.name").lowercase()
    if (os.contains("windows")) java.io.File("C:/scratch") else java.io.File("/tmp/scratch")
}

allprojects {
    group = "at.spengergasse"
    version = "1.0-SNAPSHOT"

    // `build/` → <scratchRoot>/<rootName>/<projectName>/build
    layout.buildDirectory.set(layout.dir(providers.provider {
        scratchRoot.resolve("${rootProject.name}/${name}/build")
    }))
}
