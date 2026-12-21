plugins {
    id("io.micronaut.build.internal.hibernate-validator-tests")
}

dependencies {
    // Both are required for methods with constraints and @Valid request bodies to be validated:
    // micronaut-hibernate-validator brings micronaut-validation at runtime only.
    testAnnotationProcessor(mnValidation.micronaut.validation.processor)
    testCompileOnly(mnValidation.micronaut.validation)

    testAnnotationProcessor(mn.micronaut.inject.java)
    testAnnotationProcessor(mnSerde.micronaut.serde.processor)
    testImplementation(project(":micronaut-hibernate-validator"))
    testImplementation(mnSerde.micronaut.serde.jackson)
    testImplementation(mn.micronaut.http.client)
    testImplementation(mn.micronaut.http.server.netty)
    testImplementation(mnTest.micronaut.test.junit5)
    testRuntimeOnly(mnTest.junit.jupiter.engine)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testRuntimeOnly(mnLogging.logback.classic)
}
