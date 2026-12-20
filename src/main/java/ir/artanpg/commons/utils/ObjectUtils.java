/*
 * Copyright (c) 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ir.artanpg.commons.utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

import static ir.artanpg.commons.utils.StringUtils.NULL;

/**
 * Provides utility methods for {@link Object} instances.
 *
 * @author Mohammad Yazdian
 */
public final class ObjectUtils {

    private static final String TYPE_CANNOT_BE_NULL = "The type cannot be null";

    private static final String EXCEPTION_SUPPLIER_CANNOT_BE_NULL = "The exception supplier cannot be null";

    private static final Map<Class<?>, BiPredicate<Object, Object>> PRIMITIVE_ARRAY_EQUALS = Map.of(
            boolean[].class, (a, b) -> Arrays.equals((boolean[]) a, (boolean[]) b),
            byte[].class, (a, b) -> Arrays.equals((byte[]) a, (byte[]) b),
            char[].class, (a, b) -> Arrays.equals((char[]) a, (char[]) b),
            short[].class, (a, b) -> Arrays.equals((short[]) a, (short[]) b),
            int[].class, (a, b) -> Arrays.equals((int[]) a, (int[]) b),
            long[].class, (a, b) -> Arrays.equals((long[]) a, (long[]) b),
            float[].class, (a, b) -> Arrays.equals((float[]) a, (float[]) b),
            double[].class, (a, b) -> Arrays.equals((double[]) a, (double[]) b)
    );

    private static final Map<Class<?>, ToIntFunction<Object>> PRIMITIVE_ARRAY_HASH_CODE = Map.of(
            boolean[].class, o -> Arrays.hashCode((boolean[]) o),
            byte[].class, o -> Arrays.hashCode((byte[]) o),
            char[].class, o -> Arrays.hashCode((char[]) o),
            short[].class, o -> Arrays.hashCode((short[]) o),
            int[].class, o -> Arrays.hashCode((int[]) o),
            long[].class, o -> Arrays.hashCode((long[]) o),
            float[].class, o -> Arrays.hashCode((float[]) o),
            double[].class, o -> Arrays.hashCode((double[]) o)
    );

    private static final Map<Class<?>, Function<Object, String>> PRIMITIVE_ARRAY_TO_STRING = Map.of(
            boolean[].class, o -> Arrays.toString((boolean[]) o),
            byte[].class, o -> Arrays.toString((byte[]) o),
            char[].class, o -> Arrays.toString((char[]) o),
            short[].class, o -> Arrays.toString((short[]) o),
            int[].class, o -> Arrays.toString((int[]) o),
            long[].class, o -> Arrays.toString((long[]) o),
            float[].class, o -> Arrays.toString((float[]) o),
            double[].class, o -> Arrays.toString((double[]) o)
    );

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if an attempt is made to instantiate this class
     */
    private ObjectUtils() {
        throw new UnsupportedOperationException("This class cannot be instantiated");
    }

    /**
     * Casts the given object to the given type if it is an instance of that
     * type; otherwise returns {@code null}.
     *
     * <p>Unlike {@link Class#cast(Object)}, this method never throws a
     * {@link ClassCastException}. A {@code null} object always yields
     * {@code null}. Primitive types are not supported; use their wrapper
     * types instead.
     *
     * @param <T>  the target type
     * @param obj  the object to cast
     * @param type the target type
     * @return the object cast to {@code T}, or {@code null} if the object is
     *         {@code null} or not an instance of {@code type}
     * @throws NullPointerException if {@code type} is {@code null}
     */
    public static <T> T cast(Object obj, Class<T> type) {
        Objects.requireNonNull(type, TYPE_CANNOT_BE_NULL);
        return type.isInstance(obj) ? type.cast(obj) : null;
    }

    /**
     * Compares two {@link Comparable} values, treating {@code null} as less
     * than non-null.
     *
     * <p>If both values are the same instance (including both being
     * {@code null}), this method returns {@code 0}.
     *
     * <p>If the first value is {@code null} and the second is not, returns
     * a negative value. If the second value is {@code null} and the first
     * is not, returns a positive value.
     *
     * <p>Otherwise the result of {@link Comparable#compareTo(Object)} is
     * returned.
     *
     * @param <T>    the type of the values being compared
     * @param value1 the first value
     * @param value2 the second value
     * @return a negative integer, zero, or a positive integer as the first
     *         argument is less than, equal to, or greater than the second
     */
    public static <T extends Comparable<? super T>> int compare(T value1, T value2) {
        if (value1 == value2) return 0;
        if (value1 == null) return -1;
        if (value2 == null) return 1;
        return value1.compareTo(value2);
    }

    /**
     * Selects the given value if it is not {@code null}; otherwise falls back
     * to the specified default value.
     *
     * @param <T>          the type of the value
     * @param value        the value to check
     * @param defaultValue the value to return when the first argument is {@code null}
     * @return the value if it is not {@code null}, otherwise the default value
     */
    public static <T> T defaultIfNull(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }

    /**
     * Selects the given value if it is not {@code null}; otherwise falls back
     * to the result of the given supplier.
     *
     * <p>If the supplier itself is {@code null}, this method returns
     * {@code null} when the value is {@code null}.
     *
     * @param <T>             the type of the value
     * @param value           the value to check
     * @param defaultSupplier the supplier that provides the default value
     * @return the value if it is not {@code null}, otherwise the result of
     *         the supplier (or {@code null} if the supplier is {@code null})
     */
    public static <T> T defaultIfNull(T value, Supplier<T> defaultSupplier) {
        if (value != null) return value;
        return defaultSupplier == null ? null : defaultSupplier.get();
    }

    /**
     * Returns {@code true} if the two given objects are equal, handling
     * {@code null} values and arrays correctly.
     *
     * <p>This method is null-safe and uses deep equality for arrays.
     * Arrays are considered equal only when they have compatible types;
     * comparing arrays of different types (for example, a primitive array
     * and an object array, or arrays of different primitive types) returns
     * {@code false} instead of throwing an exception.
     *
     * @param a the first object
     * @param b the second object
     * @return {@code true} if the objects are equal, {@code false} otherwise
     */
    public static boolean equals(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        if (a.equals(b)) return true;

        if (a instanceof Object[] objects) {
            return b instanceof Object[] other && Arrays.deepEquals(objects, other);
        }

        Class<?> type = a.getClass();
        BiPredicate<Object, Object> comparator = PRIMITIVE_ARRAY_EQUALS.get(type);
        return comparator != null && b.getClass() == type && comparator.test(a, b);
    }

    /**
     * Finds the first throwable in the cause chain of the given throwable
     * that is an instance of the given type.
     *
     * <p>The search starts with the given throwable itself and then follows
     * {@link Throwable#getCause()}. Cyclic cause chains are handled safely.
     *
     * @param <T>       the type of the throwable to look for
     * @param throwable the throwable whose cause chain is searched
     * @param type      the type to look for
     * @return the first matching throwable, or {@code null} if there is none
     *         (or if {@code throwable} is {@code null})
     * @throws NullPointerException if {@code type} is {@code null}
     */
    public static <T extends Throwable> T findCause(Throwable throwable, Class<T> type) {
        Objects.requireNonNull(type, TYPE_CANNOT_BE_NULL);
        for (Throwable current : getCauseChain(throwable)) {
            if (type.isInstance(current)) return type.cast(current);
        }
        return null;
    }

    /**
     * Collects the cause chain of the given throwable as an unmodifiable list.
     *
     * <p>The first element is the given throwable itself, followed by its
     * cause, the cause of its cause, and so on. Cyclic cause chains are
     * handled safely: the chain stops before a throwable would be visited
     * twice.
     *
     * @param throwable the throwable
     * @return the cause chain, or an empty list if {@code throwable} is {@code null}
     */
    public static List<Throwable> getCauseChain(Throwable throwable) {
        List<Throwable> chain = new ArrayList<>();
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable current = throwable; current != null && visited.add(current); current = current.getCause()) {
            chain.add(current);
        }
        return Collections.unmodifiableList(chain);
    }

    /**
     * Finds the root cause of the given throwable, i.e. the last throwable
     * in its cause chain.
     *
     * <p>If the throwable has no cause, the throwable itself is returned.
     * Cyclic cause chains are handled safely.
     *
     * @param throwable the throwable
     * @return the root cause, or {@code null} if {@code throwable} is {@code null}
     */
    public static Throwable getRootCause(Throwable throwable) {
        List<Throwable> chain = getCauseChain(throwable);
        return chain.isEmpty() ? null : chain.getLast();
    }

    /**
     * Converts the stack trace of the given throwable (including its causes) to
     * a string, in the same format as {@link Throwable#printStackTrace()}.
     *
     * @param throwable the throwable
     * @return the stack trace as a string, or an empty string if {@code throwable} is {@code null}
     */
    public static String getStackTraceAsString(Throwable throwable) {
        if (throwable == null) return "";

        StringWriter stringWriter = new StringWriter();
        try (PrintWriter printWriter = new PrintWriter(stringWriter)) {
            throwable.printStackTrace(printWriter);
        }
        return stringWriter.toString();
    }

    /**
     * Returns a hash code for the given object.
     *
     * <p>If the object is {@code null}, this method returns {@code 0}.
     *
     * <p>If the object is an array, a deep hash code is computed that takes
     * the array contents into account (supporting both object arrays and
     * all primitive array types).
     *
     * <p>For non-array objects the result of {@link Object#hashCode()} is
     * returned.
     *
     * @param obj the object to compute the hash code for
     * @return the hash code of the object, or {@code 0} if the object is {@code null}
     */
    public static int hashCode(Object obj) {
        if (obj == null) return 0;

        Class<?> clazz = obj.getClass();
        if (!clazz.isArray()) return obj.hashCode();
        if (!clazz.getComponentType().isPrimitive()) return Arrays.deepHashCode((Object[]) obj);

        ToIntFunction<Object> hasher = PRIMITIVE_ARRAY_HASH_CODE.get(clazz);
        return hasher.applyAsInt(obj);
    }

    /**
     * Builds the string that the given object would have if it did not
     * override {@link Object#toString()}, i.e. the class name, an
     * {@code '@'} sign and the hexadecimal identity hash code.
     *
     * <p>If the object is {@code null}, the constant {@link StringUtils#NULL}
     * is returned.
     *
     * @param obj the object
     * @return the identity string of the object, or {@link StringUtils#NULL}
     *         if the object is {@code null}
     */
    public static String identityToString(Object obj) {
        if (obj == null) return NULL;
        return obj.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(obj));
    }

    /**
     * Performs the given action with the given value if it is not
     * {@code null}; otherwise does nothing.
     *
     * @param <T>    the type of the value
     * @param value  the value
     * @param action the action to perform
     * @throws NullPointerException if {@code action} is {@code null} (even when the value is {@code null})
     */
    public static <T> void ifNotNull(T value, Consumer<? super T> action) {
        Objects.requireNonNull(action, "The action cannot be null");
        if (value != null) action.accept(value);
    }

    /**
     * Determines whether the given throwable is a checked exception.
     *
     * <p>A checked exception is any {@link Throwable} that is neither a
     * {@link RuntimeException} nor an {@link Error}.
     *
     * @param ex the throwable to check
     * @return {@code true} if the throwable is a checked exception, {@code false} otherwise
     * @throws NullPointerException if {@code ex} is {@code null}
     */
    public static boolean isCheckedException(Throwable ex) {
        Objects.requireNonNull(ex, "The throwable cannot be null");
        return !(ex instanceof RuntimeException) && !(ex instanceof Error);
    }

    /**
     * Checks whether the given throwable is compatible with the declared
     * exception types of a method's throws clause.
     *
     * <p>If the throwable is not a checked exception, this method always
     * returns {@code true}.
     *
     * <p>If the throwable is a checked exception, it returns {@code true}
     * only when at least one of the declared exception types is assignable
     * from the throwable's class.
     *
     * <p>{@code null} elements inside {@code declaredExceptions} are ignored.
     *
     * @param throwable          the throwable to check, must not be
     *                           {@code null}
     * @param declaredExceptions the declared exception types, may be
     *                           {@code null} or empty
     * @return {@code true} if the throwable is compatible with the throws clause, {@code false} otherwise
     * @throws NullPointerException if {@code throwable} is {@code null}
     */
    @SuppressWarnings("java:S4968")
    // false positive: Iterable<Class<?>> would reject List<Class<? extends X>> (generics invariance)
    public static boolean isCompatibleWithThrowsClause(Throwable throwable,
                                                       Iterable<? extends Class<?>> declaredExceptions) {
        if (!isCheckedException(throwable)) return true;
        if (declaredExceptions == null) return false;

        Class<?> thrownType = throwable.getClass();
        for (Class<?> declaredException : declaredExceptions) {
            if (declaredException != null && declaredException.isAssignableFrom(thrownType)) return true;
        }
        return false;
    }

    /**
     * Array-based variant of
     * {@link #isCompatibleWithThrowsClause(Throwable, Iterable)}, convenient
     * for use with {@link Method#getExceptionTypes()}.
     *
     * @param throwable          the throwable to check, must not be
     *                           {@code null}
     * @param declaredExceptions the declared exception types, may be
     *                           {@code null} or empty
     * @return {@code true} if the throwable is compatible with the throws clause, {@code false} otherwise
     * @throws NullPointerException if {@code throwable} is {@code null}
     */
    @SuppressWarnings("java:S4968")
    // false positive: Iterable<Class<?>> would reject List<Class<? extends X>> (generics invariance)
    public static boolean isCompatibleWithThrowsClause(Throwable throwable, Class<?>... declaredExceptions) {
        Iterable<? extends Class<?>> exceptions = declaredExceptions == null ? null : Arrays.asList(declaredExceptions);
        return isCompatibleWithThrowsClause(throwable, exceptions);
    }

    /**
     * Applies the given mapper to the given value if it is not {@code null};
     * otherwise returns {@code null}.
     *
     * <p>This is convenient for null-safe navigation, e.g.
     * {@code mapIfNotNull(mapIfNotNull(order, Order::getCustomer), Customer::getName)}.
     *
     * @param <T>    the type of the value
     * @param <R>    the type of the mapped result
     * @param value  the value
     * @param mapper the mapping function
     * @return the result of the mapper, or {@code null} if the value is {@code null}
     * @throws NullPointerException if {@code mapper} is {@code null} (even when the value is {@code null})
     */
    public static <T, R> R mapIfNotNull(T value, Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper, "The mapper cannot be null");
        return value == null ? null : mapper.apply(value);
    }

    /**
     * Applies the given mapper to the given value if it is not {@code null};
     * returns the default value if the value is {@code null} or if the mapper
     * returns {@code null}.
     *
     * <p>This is equivalent to
     * {@code Optional.ofNullable(value).map(mapper).orElse(defaultValue)}.
     *
     * @param <T>          the type of the value
     * @param <R>          the type of the mapped result
     * @param value        the value
     * @param mapper       the mapping function
     * @param defaultValue the value to return when there is no mapped result
     * @return the non-{@code null} result of the mapper, otherwise the default value
     * @throws NullPointerException if {@code mapper} is {@code null} (even when the value is {@code null})
     */
    public static <T, R> R mapIfNotNull(T value, Function<? super T, ? extends R> mapper, R defaultValue) {
        R result = mapIfNotNull(value, mapper);
        return result != null ? result : defaultValue;
    }

    /**
     * Checks that the given object is an instance of the given type and
     * returns it cast to that type.
     *
     * <p>If the object is {@code null} or not an instance of the type, an
     * {@link IllegalArgumentException} is thrown with a default message.
     *
     * @param <T>  the required type
     * @param obj  the object to check
     * @param type the required type
     * @return the object cast to {@code T}
     * @throws IllegalArgumentException if the object is {@code null} or not an instance of {@code type}
     * @throws NullPointerException     if {@code type} is {@code null}
     */
    public static <T> T requireInstanceOf(Object obj, Class<T> type) {
        Objects.requireNonNull(type, TYPE_CANNOT_BE_NULL);
        return requireInstanceOf(
                obj,
                type,
                "Expected an instance of " + type.getName() + " but was " +
                        (obj == null ? NULL : obj.getClass().getName()));
    }

    /**
     * Checks that the given object is an instance of the given type and
     * returns it cast to that type.
     *
     * <p>If the object is {@code null} or not an instance of the type, an
     * {@link IllegalArgumentException} is thrown with the given message.
     *
     * @param <T>     the required type
     * @param obj     the object to check
     * @param type    the required type
     * @param message the detail message of the exception
     * @return the object cast to {@code T}
     * @throws IllegalArgumentException if the object is {@code null} or not an instance of {@code type}
     * @throws NullPointerException     if {@code type} is {@code null}
     */
    public static <T> T requireInstanceOf(Object obj, Class<T> type, String message) {
        Objects.requireNonNull(type, TYPE_CANNOT_BE_NULL);
        if (!type.isInstance(obj)) throw new IllegalArgumentException(message);
        return type.cast(obj);
    }

    /**
     * Gets the given value if it is not {@code null}; otherwise returns
     * the specified default object.
     *
     * <p>If the default object is {@code null}, the exception produced by
     * the given supplier is thrown. The supplier is invoked only when an
     * exception is actually needed, so no exception (and no stack trace)
     * is created on the success path.
     *
     * @param <T>               the type of the value
     * @param <X>               the type of the exception to throw
     * @param value             the value to check
     * @param defaultObj        the default object to return when value is {@code null}
     * @param exceptionSupplier the supplier of the exception to throw when both value and defaultObj are {@code null}
     * @return the value if not {@code null}, otherwise the default object
     * @throws X                    if both value and defaultObj are {@code null}
     * @throws NullPointerException if {@code exceptionSupplier} is {@code null},
     *                              or if it returns {@code null} when invoked
     */
    public static <T, X extends Throwable> T requireNonNullOrElse(
            T value, T defaultObj, Supplier<? extends X> exceptionSupplier) throws X {
        Objects.requireNonNull(exceptionSupplier, EXCEPTION_SUPPLIER_CANNOT_BE_NULL);
        return (value != null) ? value : requireNonNull(defaultObj, exceptionSupplier);
    }

    /**
     * Gets the given value if it is not {@code null}; otherwise returns
     * the specified default object.
     *
     * <p>If the default object is {@code null}, an
     * {@link IllegalArgumentException} is thrown with the given message.
     *
     * @param <T>        the type of the value
     * @param value      the value to check
     * @param defaultObj the default object to return when value is {@code null}
     * @param message    the exception message used when defaultObj is {@code null}
     * @return the value if not {@code null}, otherwise the default object
     * @throws IllegalArgumentException if both value and defaultObj are {@code null}
     */
    public static <T> T requireNonNullOrElse(T value, T defaultObj, String message) {
        return (value != null) ? value : requireNonNull(defaultObj, message);
    }

    /**
     * Gets the given value if it is not {@code null}; otherwise returns
     * the specified default object.
     *
     * <p>If the default object is {@code null}, the provided runtime
     * exception is thrown.
     *
     * @param <T>        the type of the value
     * @param value      the value to check
     * @param defaultObj the default object to return when value is
     *                   {@code null}
     * @param exception  the exception to throw when defaultObj is
     *                   {@code null}
     * @return the value if not {@code null}, otherwise the default object
     * @throws RuntimeException     if both value and defaultObj are {@code null}
     * @throws NullPointerException if the exception parameter itself is {@code null}
     */
    public static <T> T requireNonNullOrElse(T value, T defaultObj, RuntimeException exception) {
        return (value != null) ? value : requireNonNull(defaultObj, exception);
    }

    /**
     * Checks that the specified object reference is not {@code null} and
     * returns it.
     *
     * <p>If the value is {@code null}, the exception produced by the given
     * supplier is thrown. The supplier is invoked only when the value is
     * {@code null}, so no exception (and no stack trace) is created on the
     * success path, and the stack trace points to the failing call site.
     *
     * @param <T>               the type of the value
     * @param <X>               the type of the exception to throw
     * @param value             the object reference to check for nullity
     * @param exceptionSupplier the supplier of the exception to throw when
     *                          value is {@code null}
     * @return the non-null value
     * @throws X                    if value is {@code null}
     * @throws NullPointerException if {@code exceptionSupplier} is {@code null},
     *                              or if it returns {@code null} when invoked
     */
    public static <T, X extends Throwable> T requireNonNull(T value, Supplier<? extends X> exceptionSupplier) throws X {
        Objects.requireNonNull(exceptionSupplier, EXCEPTION_SUPPLIER_CANNOT_BE_NULL);
        if (value != null) return value;

        X exception = exceptionSupplier.get();
        if (exception == null) throw new NullPointerException("The exception supplier returned null");
        throw exception;
    }

    /**
     * Checks that the specified object reference is not {@code null} and
     * returns it.
     *
     * <p>If the value is {@code null}, an {@link IllegalArgumentException}
     * is thrown with the given message.
     *
     * @param <T>     the type of the value
     * @param value   the object reference to check for nullity
     * @param message the detail message of the exception
     * @return the non-null value
     * @throws IllegalArgumentException if value is {@code null}
     */
    public static <T> T requireNonNull(T value, String message) {
        if (value == null) throw new IllegalArgumentException(message);
        return value;
    }

    /**
     * Checks that the specified object reference is not {@code null} and
     * returns it.
     *
     * <p>If the value is {@code null}, the provided runtime exception is
     * thrown.
     *
     * @param <T>       the type of the value
     * @param value     the object reference to check for nullity
     * @param exception the exception to throw when value is {@code null}
     * @return the non-null value
     * @throws RuntimeException     if value is {@code null}
     * @throws NullPointerException if the exception parameter itself is {@code null}
     */
    public static <T> T requireNonNull(T value, RuntimeException exception) {
        if (exception == null) throw new NullPointerException("The exception parameter cannot be null");
        if (value == null) throw exception;
        return value;
    }

    /**
     * Returns a string representation of the given object.
     *
     * <p>If the value is {@code null}, the constant {@link StringUtils#NULL}
     * is returned.
     *
     * <p>If the value is an array, a human-readable representation of its
     * contents is returned (using deep conversion for object arrays and
     * the standard conversion for primitive arrays).
     *
     * <p>For all other objects the result of {@link Object#toString()} is
     * returned.
     *
     * @param value the object to convert to a string
     * @return a string representation of the object
     */
    public static String toString(Object value) {
        if (value == null) return NULL;
        if (value instanceof Object[] arr) return Arrays.deepToString(arr);

        if (value.getClass().isArray()) {
            Function<Object, String> formatter = PRIMITIVE_ARRAY_TO_STRING.get(value.getClass());
            return formatter.apply(value);
        }

        return value.toString();
    }

    /**
     * Returns a string representation of the given object, or the given
     * default if the object is {@code null}.
     *
     * <p>For non-{@code null} objects the result of {@link #toString(Object)}
     * is returned, so arrays are rendered with their contents.
     *
     * @param obj         the object to convert to a string
     * @param nullDefault the string to return if the object is {@code null}
     * @return a string representation of the object, or {@code nullDefault} if the object is {@code null}
     */
    public static String toString(Object obj, String nullDefault) {
        return obj == null ? nullDefault : toString(obj);
    }
}
