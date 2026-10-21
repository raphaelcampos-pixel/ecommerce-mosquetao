package org.acme.resource;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ResourceTestSupport {

    private ResourceTestSupport() {
    }

    static final class ServiceStub implements InvocationHandler {
        private final Map<String, Object> results = new HashMap<>();
        private final Map<String, RuntimeException> failures = new HashMap<>();
        private final Map<String, Object[]> arguments = new HashMap<>();

        <T> T as(Class<T> serviceType) {
            return serviceType.cast(Proxy.newProxyInstance(
                    serviceType.getClassLoader(),
                    new Class<?>[] { serviceType },
                    this));
        }

        ServiceStub returns(String method, Object result) {
            results.put(method, result);
            failures.remove(method);
            return this;
        }

        ServiceStub fails(String method, RuntimeException exception) {
            failures.put(method, exception);
            results.remove(method);
            return this;
        }

        Object[] argumentsFor(String method) {
            return arguments.get(method);
        }

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
            String name = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                return switch (name) {
                    case "toString" -> "ServiceStub";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> throw new IllegalStateException("Unexpected Object method: " + name);
                };
            }
            arguments.put(name, args == null ? new Object[0] : args.clone());
            RuntimeException failure = failures.get(name);
            if (failure != null) {
                throw failure;
            }
            if (results.containsKey(name)) {
                return results.get(name);
            }
            if (name.equals("create") && args != null && args.length == 1) {
                return args[0];
            }
            if (java.util.List.class.isAssignableFrom(method.getReturnType())) {
                return java.util.List.of();
            }
            return null;
        }
    }

    static void assertEmptyList(jakarta.ws.rs.core.Response response) {
        assertEquals(200, response.getStatus());
        assertInstanceOf(java.util.List.class, response.getEntity());
        assertEquals(0, ((java.util.List<?>) response.getEntity()).size());
    }

    static void assertListResponse(jakarta.ws.rs.core.Response response, int expectedSize) {
        assertEquals(200, response.getStatus());
        assertInstanceOf(java.util.List.class, response.getEntity());
        assertEquals(expectedSize, ((java.util.List<?>) response.getEntity()).size());
    }

    static void assertServiceFailure(Runnable call, RuntimeException expected) {
        RuntimeException actual = assertThrows(expected.getClass(), call::run);
        assertSame(expected, actual);
    }

    static void assertCapturedEntity(ServiceStub stub, String method, Class<?> entityType) {
        Object[] arguments = stub.argumentsFor(method);
        assertNotNull(arguments);
        assertEquals(1, arguments.length);
        assertInstanceOf(entityType, arguments[0]);
    }
}
