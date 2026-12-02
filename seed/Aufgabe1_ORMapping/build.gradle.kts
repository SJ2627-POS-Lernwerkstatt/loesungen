plugins {
    id("POS-exam-java-conventions")
}

description = "aufgabe1_ormapping"

dependencies {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)

    implementation(libs.spring.boot.starter.data.jpa)

    testImplementation(libs.spring.boot.starter.data.jpa.test)

    runtimeOnly(libs.h2)
}
