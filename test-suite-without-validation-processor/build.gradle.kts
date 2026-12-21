plugins {
    id("io.micronaut.build.internal.hibernate-validator-tests")
}

dependencies {
    // Intentionally without micronaut-validation-processor and without micronaut-validation on the compile classpath:
    // this suite shows that methods with constraints and @Valid request bodies are then not validated.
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
