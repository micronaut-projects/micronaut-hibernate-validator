plugins {
    id("io.micronaut.build.internal.hibernate-validator-tests")
}

dependencies {
    // Intentionally with micronaut-validation-processor but without micronaut-validation on the compile classpath:
    // this suite shows that the processor alone does not make methods with constraints and @Valid request bodies validated.
    testAnnotationProcessor(mnValidation.micronaut.validation.processor)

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
