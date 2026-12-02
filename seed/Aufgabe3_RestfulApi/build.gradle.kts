plugins {
    id("POS-exam-java-conventions")
}

description = "aufgabe3_restfulapi"

dependencies {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)

    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.hateoas)
    implementation(libs.spring.boot.starter.data.jpa)

    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.hateoas.test)
    testImplementation(libs.spring.boot.starter.data.jpa.test)

    runtimeOnly(libs.h2)
}
