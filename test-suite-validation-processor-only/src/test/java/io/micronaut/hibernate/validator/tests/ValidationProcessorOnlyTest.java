/*
 * Copyright 2017-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.hibernate.validator.tests;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * This suite declares micronaut-hibernate-validator and micronaut-validation-processor as an annotation processor, but
 * does not add micronaut-validation to the compile classpath. The processor alone is not enough: it only registers
 * the validation interceptor when it finds micronaut-validation on the compile classpath, so methods with constraints
 * and {@code @Valid} request bodies are not validated. The same beans are validated in test-suite-method-validation,
 * which also adds micronaut-validation to the compile classpath.
 */
@MicronautTest
class ValidationProcessorOnlyTest {

    @Inject
    Validator validator;

    @Inject
    BookService bookService;

    @Inject
    @Client("/")
    HttpClient httpClient;

    @Test
    void validatorBeanValidatesProgrammatically() {
        assertEquals(1, validator.validate(new Book("")).size());
        assertTrue(validator.validate(new Book("Dune")).isEmpty());
    }

    @Test
    void methodParameterIsNotValidated() {
        assertEquals("", bookService.normalize(" "));
    }

    @Test
    void requestBodyIsNotValidated() {
        assertEquals(HttpStatus.OK, httpClient.toBlocking().exchange(HttpRequest.POST("/books", new Book(""))).getStatus());
    }
}
