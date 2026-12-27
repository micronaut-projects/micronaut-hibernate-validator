package io.micronaut.configuration.hibernate.validator

import io.micronaut.context.ApplicationContext
import io.micronaut.context.annotation.Value
import io.micronaut.context.exceptions.BeanInstantiationException
import io.micronaut.context.exceptions.DependencyInjectionException
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.hibernate.validator.constraints.URL
import spock.lang.Specification

import java.lang.reflect.Constructor

class ValidatedConstructorBeanSpec extends Specification {

    void "a Hibernate constraint on a @Value constructor parameter is validated"() {
        given:
        ApplicationContext context = ApplicationContext.run(['c.url': 'test'])

        when:
        context.getBean(C)

        then:
        DependencyInjectionException e = thrown()
        e.cause instanceof BeanInstantiationException
        e.cause.message.contains('url - must be a valid URL')

        cleanup:
        context.close()
    }

    void "a Hibernate constraint on a @Value constructor parameter of an intercepted bean is validated"() {
        given:
        ApplicationContext context = ApplicationContext.run(['d.url': 'test'])

        when:
        context.getBean(D)

        then:
        DependencyInjectionException e = thrown()
        e.cause instanceof BeanInstantiationException
        e.cause.message.contains('url - must be a valid URL')

        cleanup:
        context.close()
    }

    void "constructor parameter names match the validated constructor"() {
        given:
        ApplicationContext context = ApplicationContext.run(['d.url': 'http://example.com'])
        DefaultParameterNameProvider provider = context.getBean(DefaultParameterNameProvider)
        Constructor<?> proxyConstructor = context.getBean(D).getClass().declaredConstructors.find { it.parameterCount == 6 }

        expect:
        proxyConstructor != null
        provider.getParameterNames(D.getDeclaredConstructor(String)) == ['url']
        provider.getParameterNames(C.getDeclaredConstructor(String)) == ['url']
        provider.getParameterNames(D.getDeclaredConstructor(String, String)) == ['arg0', 'arg1']
        provider.getParameterNames(E.getDeclaredConstructor(String)) == ['arg0']
        provider.getParameterNames(F.getDeclaredConstructor(String)) == ['arg0']
        provider.getParameterNames(F.getDeclaredConstructor(String, int)) == ['host', '$port']
        provider.getParameterNames(proxyConstructor) == ['url', '$beanResolutionContext', '$beanContext', '$qualifier', '$interceptors', '$interceptorRegistry']

        cleanup:
        context.close()
    }

    /**
     * The constrained method makes the bean intercepted by the validation advice.
     */
    @Singleton
    static class D {
        String url

        @Inject
        D(@URL @Value('${d.url}') String url) {
            this.url = url
        }

        D(String url, String other) {
            this.url = url
        }

        void update(@URL String url) {
            this.url = url
        }
    }

    @Singleton
    static class E {
        E(String url) {
        }

        @Inject
        E(String url, @Value('${e.other:x}') String other) {
        }
    }

    @Singleton
    static class F {
        F(String alias) {
        }

        @Inject
        F(@Value('${f.host:localhost}') String host, @Value('${f.port:80}') int $port) {
        }
    }

    @Singleton
    static class C {
        final String url

        C(@URL @Value('${c.url}') String url) {
            this.url = url
        }
    }
}
