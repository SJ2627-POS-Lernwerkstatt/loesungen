plugins {
    id("POS-exam-java-conventions")
}

description = "aufgabe2_businessservice"

dependencies {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)
}
