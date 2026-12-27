/*
 * Copyright 2017-2020 original authors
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
package io.micronaut.configuration.hibernate.validator;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import io.micronaut.aop.Intercepted;
import io.micronaut.context.BeanContext;
import io.micronaut.core.type.Argument;
import io.micronaut.inject.DelegatingBeanDefinition;
import io.micronaut.inject.ExecutableMethod;

import jakarta.inject.Singleton;
import jakarta.validation.ParameterNameProvider;

/**
 * Default implementation of the {@link ParameterNameProvider} interface that.
 *
 * @author Graeme Rocher
 * @since 1.0
 */
@Singleton
public class DefaultParameterNameProvider implements ParameterNameProvider {

    private static final Set<String> INTERNAL_CLASS_NAMES = Set.of(Object.class.getName(), "groovy.lang.GroovyObject");
    /**
     * The arguments that the AOP proxy writer appends to the constructor of an intercepted bean.
     */
    private static final List<String> INTERCEPTED_CONSTRUCTOR_ARGUMENT_NAMES = List.of(
        "$beanResolutionContext", "$beanContext", "$qualifier", "$interceptors", "$interceptorRegistry"
    );
    private final BeanContext beanContext;

    /**
     * Constructor.
     *
     * @param beanContext beanContext
     */
    public DefaultParameterNameProvider(BeanContext beanContext) {
        this.beanContext = beanContext;
    }

    @Override
    public List<String> getParameterNames(Constructor<?> constructor) {
        Class<?> declaringClass = constructor.getDeclaringClass();
        if (INTERNAL_CLASS_NAMES.contains(declaringClass.getName())) {
            return doGetParameterNames(constructor);
        }
        return beanContext.getBeanDefinitions(declaringClass)
                .stream()
                .map(bd -> {
                    if (bd instanceof DelegatingBeanDefinition<?> dbd) {
                        return dbd.getTarget();
                    }
                    return bd;
                })
                .distinct()
                .map(def -> constructorParameterNames(def.getBeanType(), declaringClass, def.getConstructor().getArguments(), constructor.getParameterTypes()))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseGet(() -> defaultParameterTypes(constructor.getParameterTypes()));
    }

    @Override
    public List<String> getParameterNames(Method method) {
        Class<?> declaringClass = method.getDeclaringClass();
        if (INTERNAL_CLASS_NAMES.contains(declaringClass.getName())) {
            return doGetParameterNames(method);
        }

        Class<?>[] parameterTypes = method.getParameterTypes();
        Optional<? extends ExecutableMethod<?, Object>> executableMethod = beanContext.findExecutableMethod(declaringClass, method.getName(), parameterTypes);
        return executableMethod.map(m ->
                Arrays.stream(m.getArguments()).map(Argument::getName).collect(Collectors.toList())
        ).orElseGet(() -> defaultParameterTypes(parameterTypes));
    }

    /**
     * Resolves the names of the given constructor parameters from the arguments of a bean definition constructor. The
     * constructor of an intercepted bean definition declares the arguments of the original constructor followed by
     * the arguments generated for the proxy ({@code $beanResolutionContext}, {@code $beanContext}, ...), which are ignored
     * unless the validated constructor is the one declared by the proxy itself.
     *
     * @param beanType the bean type of the bean definition
     * @param declaringClass the class declaring the validated constructor
     * @param arguments the arguments of the bean definition constructor
     * @param parameterTypes the parameter types of the validated constructor
     * @return the parameter names, or empty if the arguments do not match the parameter types
     */
    private static Optional<List<String>> constructorParameterNames(Class<?> beanType, Class<?> declaringClass, Argument<?>[] arguments, Class<?>[] parameterTypes) {
        int generatedArguments = 0;
        if (Intercepted.class.isAssignableFrom(beanType) && !Intercepted.class.isAssignableFrom(declaringClass)) {
            generatedArguments = INTERCEPTED_CONSTRUCTOR_ARGUMENT_NAMES.size();
            if (arguments.length < generatedArguments) {
                return Optional.empty();
            }
            for (int i = 0; i < generatedArguments; i++) {
                if (!INTERCEPTED_CONSTRUCTOR_ARGUMENT_NAMES.get(i).equals(arguments[arguments.length - generatedArguments + i].getName())) {
                    return Optional.empty();
                }
            }
        }
        if (arguments.length - generatedArguments != parameterTypes.length) {
            return Optional.empty();
        }
        var names = new ArrayList<String>(parameterTypes.length);
        for (int i = 0; i < parameterTypes.length; i++) {
            if (arguments[i].getType() != parameterTypes[i]) {
                return Optional.empty();
            }
            names.add(arguments[i].getName());
        }
        return Optional.of(names);
    }

    /**
     * Add the parameter types to a list of names.
     *
     * @param parameterTypes parameterTypes
     * @return list of strings
     */
    protected List<String> defaultParameterTypes(Class<?>[] parameterTypes) {
        var names = new ArrayList<String>(parameterTypes.length);
        for (int i = 0; i < parameterTypes.length; i++) {
            names.add("arg" + i);
        }
        return names;
    }

    private List<String> doGetParameterNames(Executable executable) {
        Parameter[] parameters = executable.getParameters();
        var parameterNames = new ArrayList<String>(parameters.length);

        for (Parameter parameter : parameters) {
            parameterNames.add(parameter.getName());
        }

        return Collections.unmodifiableList(parameterNames);
    }
}
