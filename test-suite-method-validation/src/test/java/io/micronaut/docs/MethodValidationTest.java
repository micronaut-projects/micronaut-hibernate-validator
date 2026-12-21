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
package io.micronaut.docs;

import io.micronaut.core.type.Argument;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.BlockingHttpClient;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * With micronaut-validation-processor as an annotation processor and micronaut-validation on the compile classpath,
 * methods with constraints and {@code @Valid} request bodies are validated with Hibernate Validator.
 */
@MicronautTest
class MethodValidationTest {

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
    void methodParameterIsValidated() {
        assertEquals("Dune", bookService.normalize(" Dune "));

        ConstraintViolationException e = assertThrows(ConstraintViolationException.class, () -> bookService.normalize(" "));
        assertEquals(1, e.getConstraintViolations().size());
        assertEquals("must not be blank", e.getConstraintViolations().iterator().next().getMessage());
    }

    @Test
    void requestBodyIsValidated() {
        BlockingHttpClient client = httpClient.toBlocking();
        assertEquals(HttpStatus.OK, client.exchange(HttpRequest.POST("/books", new Book("Dune"))).getStatus());

        HttpClientResponseException e = assertThrows(HttpClientResponseException.class,
            () -> client.exchange(HttpRequest.POST("/books", new Book("")), Argument.STRING, Argument.STRING));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }
}
