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

import java.util.Collection;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * Provides argument validation utility methods.
 *
 * @author Mohammad Yazdian
 */
public final class Validations {

    private static final String INCLUSIVE_BETWEEN_MESSAGE =
            "The value %s is not in the specified inclusive range of %s to %s";

    private static final String EXCLUSIVE_BETWEEN_MESSAGE =
            "The value %s is not in the specified exclusive range of %s to %s";

    private static final String TYPE_MUST_NOT_BE_NULL = "Type to check against must not be null";

    private static final String SUPERTYPE_MUST_NOT_BE_NULL = "Supertype to check against must not be null";

    private static final String SEPARATORS = ":;,.";

    private static final String ARRAY_NULL_ELEMENT_MESSAGE = "The validated array contains null element at index: %d";

    private static final String COLLECTION_NULL_ELEMENT_MESSAGE =
            "The validated collection contains null element at index: %d";

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if an attempt is made to instantiate this class
     */
    private Validations() {
        throw new UnsupportedOperationException("This class cannot be instantiated");
    }

    /**
     * Validates that the given value falls within the exclusive range.
     *
     * @param start the exclusive lower bound
     * @param end   the exclusive upper bound
     * @param value the value to check
     * @throws IllegalArgumentException if the value is out of range or NaN
     */
    public static void exclusiveBetween(double start, double end, double value) {
        exclusiveBetween(start, end, value, String.format(EXCLUSIVE_BETWEEN_MESSAGE, value, start, end));
    }

    /**
     * Validates that the given value falls within the exclusive range.
     *
     * @param start   the exclusive lower bound
     * @param end     the exclusive upper bound
     * @param value   the value to check
     * @param message the exception message
     * @throws IllegalArgumentException if the value is out of range or NaN
     */
    public static void exclusiveBetween(double start, double end, double value, String message) {
        if (value <= start || value >= end || Double.isNaN(value)) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given value falls within the exclusive range.
     *
     * @param start the exclusive lower bound
     * @param end   the exclusive upper bound
     * @param value the value to check
     * @throws IllegalArgumentException if the value is out of range
     */
    public static void exclusiveBetween(long start, long end, long value) {
        exclusiveBetween(start, end, value, String.format(EXCLUSIVE_BETWEEN_MESSAGE, value, start, end));
    }

    /**
     * Validates that the given value falls within the exclusive range.
     *
     * @param start   the exclusive lower bound
     * @param end     the exclusive upper bound
     * @param value   the value to check
     * @param message the exception message
     * @throws IllegalArgumentException if the value is out of range
     */
    public static void exclusiveBetween(long start, long end, long value, String message) {
        if (value <= start || value >= end) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given value falls within the exclusive range.
     *
     * @param <T>   the type of the values
     * @param start the exclusive lower bound
     * @param end   the exclusive upper bound
     * @param value the value to check
     * @throws IllegalArgumentException if the value is out of range
     */
    public static <T> void exclusiveBetween(T start, T end, Comparable<T> value) {
        exclusiveBetween(start, end, value, String.format(EXCLUSIVE_BETWEEN_MESSAGE, value, start, end));
    }

    /**
     * Validates that the given value falls within the exclusive range.
     *
     * @param <T>     the type of the values
     * @param start   the exclusive lower bound
     * @param end     the exclusive upper bound
     * @param value   the value to check
     * @param message the exception message
     * @throws IllegalArgumentException if the value is out of range
     */
    public static <T> void exclusiveBetween(T start, T end, Comparable<T> value, String message) {
        if (value.compareTo(start) <= 0 || value.compareTo(end) >= 0) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given string is neither {@code null} nor
     * {@code empty}.
     *
     * @param text the string to check
     * @throws IllegalArgumentException if the string is {@code null} or
     *                                  {@code empty}
     * @see StringUtils#hasLength(String)
     */
    public static void hasLength(String text) {
        hasLength(text, "The validated string is empty");
    }

    /**
     * Validates that the given string is neither {@code null} nor
     * {@code empty}.
     *
     * @param text    the string to check
     * @param message the exception message
     * @throws IllegalArgumentException if the string is {@code null} or
     *                                  {@code empty}
     * @see StringUtils#hasLength(String)
     */
    public static void hasLength(String text, String message) {
        if (!StringUtils.hasLength(text)) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given string is neither {@code null} nor
     * {@code empty}.
     *
     * @param text      the string to check
     * @param exception the supplier of the exception
     * @throws IllegalArgumentException if the string is {@code null} or
     *                                  {@code empty}
     * @see StringUtils#hasLength(String)
     */
    public static void hasLength(String text, Supplier<RuntimeException> exception) {
        if (!StringUtils.hasLength(text)) throw exception.get();
    }

    /**
     * Validates that the given string contains at least one non-whitespace
     * character.
     *
     * @param text the string to check
     * @throws IllegalArgumentException if the string is {@code null} or blank
     * @see StringUtils#hasText(String)
     */
    public static void hasText(String text) {
        hasText(text, "The validated string is blank");
    }

    /**
     * Validates that the given string contains at least one non-whitespace
     * character.
     *
     * @param text    the string to check
     * @param message the exception message
     * @throws IllegalArgumentException if the string is {@code null} or blank
     * @see StringUtils#hasText(String)
     */
    public static void hasText(String text, String message) {
        if (!StringUtils.hasText(text)) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given string contains at least one non-whitespace
     * character.
     *
     * @param text      the string to check
     * @param exception the supplier of the exception
     * @throws IllegalArgumentException if the string is {@code null} or blank
     * @see StringUtils#hasText(String)
     */
    public static void hasText(String text, Supplier<RuntimeException> exception) {
        if (!StringUtils.hasText(text)) throw exception.get();
    }

    /**
     * Validates that the given value falls within the inclusive range.
     *
     * @param start the inclusive lower bound
     * @param end   the inclusive upper bound
     * @param value the value to check
     * @throws IllegalArgumentException if the value is out of range or NaN
     */
    public static void inclusiveBetween(double start, double end, double value) {
        inclusiveBetween(start, end, value, String.format(INCLUSIVE_BETWEEN_MESSAGE, value, start, end));
    }

    /**
     * Validates that the given value falls within the inclusive range.
     *
     * @param start   the inclusive lower bound
     * @param end     the inclusive upper bound
     * @param value   the value to check
     * @param message the exception message
     * @throws IllegalArgumentException if the value is out of range or NaN
     */
    public static void inclusiveBetween(double start, double end, double value, String message) {
        if (value < start || value > end || Double.isNaN(value)) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given value falls within the inclusive range.
     *
     * @param start the inclusive lower bound
     * @param end   the inclusive upper bound
     * @param value the value to check
     * @throws IllegalArgumentException if the value is out of range
     */
    public static void inclusiveBetween(long start, long end, long value) {
        inclusiveBetween(start, end, value, String.format(INCLUSIVE_BETWEEN_MESSAGE, value, start, end));
    }

    /**
     * Validates that the given value falls within the inclusive range.
     *
     * @param start   the inclusive lower bound
     * @param end     the inclusive upper bound
     * @param value   the value to check
     * @param message the exception message
     * @throws IllegalArgumentException if the value is out of range
     */
    public static void inclusiveBetween(long start, long end, long value, String message) {
        if (value < start || value > end) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given value falls within the inclusive range.
     *
     * @param <T>   the type of the values
     * @param start the inclusive lower bound
     * @param end   the inclusive upper bound
     * @param value the value to check
     * @throws IllegalArgumentException if the value is out of range
     */
    public static <T> void inclusiveBetween(T start, T end, Comparable<T> value) {
        inclusiveBetween(start, end, value, String.format(INCLUSIVE_BETWEEN_MESSAGE, value, start, end));
    }

    /**
     * Validates that the given value falls within the inclusive range.
     *
     * @param <T>     the type of the values
     * @param start   the inclusive lower bound
     * @param end     the inclusive upper bound
     * @param value   the value to check
     * @param message the exception message
     * @throws IllegalArgumentException if the value is out of range
     */
    public static <T> void inclusiveBetween(T start, T end, Comparable<T> value, String message) {
        if (value.compareTo(start) < 0 || value.compareTo(end) > 0) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given subtype is assignable to the given supertype.
     *
     * @param superType the supertype to check against
     * @param subType   the subtype to check
     * @throws IllegalArgumentException if the supertype is {@code null} or the subtype
     *                                  is not assignable to it
     */
    public static void isAssignableFrom(Class<?> superType, Class<?> subType) {
        isAssignableFrom(superType, subType, StringUtils.EMPTY);
    }

    /**
     * Validates that the given subtype is assignable to the given supertype.
     *
     * <p>The message is used as a prefix for the offending subtype's name.
     * If it ends with a separator ({@code :}, {@code ;}, {@code ,}, or
     * {@code .}), the subtype name is appended after a space. If it ends with
     * a space, the subtype name is appended directly. Otherwise, the subtype
     * name is appended after {@code ": "}.
     *
     * @param superType the supertype to check against
     * @param subType   the subtype to check
     * @param message   the exception message prefix
     * @throws IllegalArgumentException if the supertype is {@code null} or the subtype
     *                                  is not assignable to it
     */
    public static void isAssignableFrom(Class<?> superType, Class<?> subType, String message) {
        notNull(superType, SUPERTYPE_MUST_NOT_BE_NULL);
        if (subType == null || !superType.isAssignableFrom(subType)) {
            throw assignableCheckFailed(superType, subType, message);
        }
    }

    /**
     * Validates that the given subtype is assignable to the given supertype.
     *
     * @param superType the supertype to check against
     * @param subType   the subtype to check
     * @param exception the supplier of the exception
     * @throws IllegalArgumentException if the supertype is {@code null} or the subtype
     *                                  is not assignable to it
     */
    public static void isAssignableFrom(Class<?> superType, Class<?> subType, Supplier<RuntimeException> exception) {
        notNull(superType, SUPERTYPE_MUST_NOT_BE_NULL);
        if (subType == null || !superType.isAssignableFrom(subType)) throw exception.get();
    }

    /**
     * Validates that the given character sequence is {@code null} or blank,
     * and returns it.
     *
     * @param <T>   the type of the character sequence
     * @param value the character sequence to check
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence has text
     */
    public static <T extends CharSequence> T isBlank(T value) {
        return isBlank(value, "The character sequence is not blank");
    }

    /**
     * Validates that the given character sequence is {@code null} or blank,
     * and returns it.
     *
     * @param <T>     the type of the character sequence
     * @param chars   the character sequence to check
     * @param message the exception message
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence has text
     */
    public static <T extends CharSequence> T isBlank(T chars, String message) {
        if (chars != null && StringUtils.hasText(chars.toString())) throw new IllegalArgumentException(message);
        return chars;
    }

    /**
     * Validates that the given character sequence is {@code null} or blank,
     * and returns it.
     *
     * @param <T>       the type of the character sequence
     * @param chars     the character sequence to check
     * @param exception the supplier of the exception
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence has text
     */
    public static <T extends CharSequence> T isBlank(T chars, Supplier<RuntimeException> exception) {
        if (chars != null && StringUtils.hasText(chars.toString())) throw exception.get();
        return chars;
    }

    /**
     * Validates that the given character sequence is {@code null} or
     * {@code empty}, and returns it.
     *
     * @param <T>   the type of the character sequence
     * @param chars the character sequence to check
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is not {@code null}
     *                                  and not {@code empty}
     */
    public static <T extends CharSequence> T isEmpty(T chars) {
        return isEmpty(chars, "The character sequence is not empty");
    }

    /**
     * Validates that the given character sequence is {@code null} or
     * {@code empty}, and returns it.
     *
     * @param <T>     the type of the character sequence
     * @param chars   the character sequence to check
     * @param message the exception message
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is not {@code null} and
     *                                  not {@code empty}
     */
    public static <T extends CharSequence> T isEmpty(T chars, String message) {
        if (chars != null && !chars.isEmpty()) throw new IllegalArgumentException(message);
        return chars;
    }

    /**
     * Validates that the given character sequence is {@code null} or
     * {@code empty}, and returns it.
     *
     * @param <T>       the type of the character sequence
     * @param chars     the character sequence to check
     * @param exception the supplier of the exception
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is not {@code null} and
     *                                  not {@code empty}
     */
    public static <T extends CharSequence> T isEmpty(T chars, Supplier<RuntimeException> exception) {
        if (chars != null && !chars.isEmpty()) throw exception.get();
        return chars;
    }

    /**
     * Validates that the given array is {@code null} or {@code empty}, and
     * returns it.
     *
     * @param <T>   the type of the array elements
     * @param array the array to check
     * @return the validated array
     * @throws IllegalArgumentException if the array is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T> T[] isEmpty(T[] array) {
        return isEmpty(array, "The array is not empty");
    }

    /**
     * Validates that the given array is {@code null} or {@code empty}, and
     * returns it.
     *
     * @param <T>     the type of the array elements
     * @param array   the array to check
     * @param message the exception message
     * @return the validated array
     * @throws IllegalArgumentException if the array is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T> T[] isEmpty(T[] array, String message) {
        if (array != null && array.length > 0) throw new IllegalArgumentException(message);
        return array;
    }

    /**
     * Validates that the given array is {@code null} or {@code empty}, and
     * returns it.
     *
     * @param <T>       the type of the array elements
     * @param array     the array to check
     * @param exception the supplier of the exception
     * @return the validated array
     * @throws IllegalArgumentException if the array is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T> T[] isEmpty(T[] array, Supplier<RuntimeException> exception) {
        if (array != null && array.length > 0) throw exception.get();
        return array;
    }

    /**
     * Validates that the given collection is {@code null} or {@code empty},
     * and returns it.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @return the validated collection
     * @throws IllegalArgumentException if the collection is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T extends Collection<?>> T isEmpty(T collection) {
        return isEmpty(collection, "The collection is not empty");
    }

    /**
     * Validates that the given collection is {@code null} or {@code empty},
     * and returns it.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @param message    the exception message
     * @return the validated collection
     * @throws IllegalArgumentException if the collection is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T extends Collection<?>> T isEmpty(T collection, String message) {
        if (collection != null && !collection.isEmpty()) throw new IllegalArgumentException(message);
        return collection;
    }

    /**
     * Validates that the given collection is {@code null} or {@code empty},
     * and returns it.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @param exception  the supplier of the exception
     * @return the validated collection
     * @throws IllegalArgumentException if the collection is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T extends Collection<?>> T isEmpty(T collection, Supplier<RuntimeException> exception) {
        if (collection != null && !collection.isEmpty()) throw exception.get();
        return collection;
    }

    /**
     * Validates that the given map is {@code null} or {@code empty}, and
     * returns it.
     *
     * @param <T> the type of the map
     * @param map the map to check
     * @return the validated map
     * @throws IllegalArgumentException if the map is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T extends Map<?, ?>> T isEmpty(T map) {
        return isEmpty(map, "The validated map is not empty");
    }

    /**
     * Validates that the given map is {@code null} or {@code empty}, and
     * returns it.
     *
     * @param <T>     the type of the map
     * @param map     the map to check
     * @param message the exception message
     * @return the validated map
     * @throws IllegalArgumentException if the map is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T extends Map<?, ?>> T isEmpty(T map, String message) {
        if (map != null && !map.isEmpty()) throw new IllegalArgumentException(message);
        return map;
    }

    /**
     * Validates that the given map is {@code null} or {@code empty}, and
     * returns it.
     *
     * @param <T>       the type of the map
     * @param map       the map to check
     * @param exception the supplier of the exception
     * @return the validated map
     * @throws IllegalArgumentException if the map is not {@code null} and not
     *                                  {@code empty}
     */
    public static <T extends Map<?, ?>> T isEmpty(T map, Supplier<RuntimeException> exception) {
        if (map != null && !map.isEmpty()) throw exception.get();
        return map;
    }

    /**
     * Validates that the given state expression is {@code false}.
     *
     * @param expression the boolean expression to check
     * @throws IllegalArgumentException if the expression is {@code true}
     */
    public static void isFalse(boolean expression) {
        if (expression) throw new IllegalArgumentException("The validated expression is true");
    }

    /**
     * Validates that the given state expression is {@code false}.
     *
     * @param expression the boolean expression to check
     * @param message    the exception message
     * @throws IllegalArgumentException if the expression is {@code true}
     */
    public static void isFalse(boolean expression, String message) {
        if (expression) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given state expression is {@code false}.
     *
     * @param expression the boolean expression to check
     * @param exception  the supplier of the exception
     * @throws IllegalArgumentException if the expression is {@code true}
     */
    public static void isFalse(boolean expression, Supplier<RuntimeException> exception) {
        if (expression) throw exception.get();
    }

    /**
     * Validates that the given object is an instance of the given type.
     *
     * @param type the required type
     * @param obj  the object to check
     * @throws IllegalArgumentException if the type is {@code null} or the object is not
     *                                  an instance of the type
     */
    public static void isInstanceOf(Class<?> type, Object obj) {
        isInstanceOf(type, obj, StringUtils.EMPTY);
    }

    /**
     * Validates that the given object is an instance of the given type.
     *
     * <p>The message is used as a prefix for the offending object's type name.
     * If it ends with a separator ({@code :}, {@code ;}, {@code ,}, or
     * {@code .}), the type name is appended after a space. If it ends with a
     * space, the type name is appended directly. Otherwise, the type name is
     * appended after {@code ": "}.
     *
     * @param type    the required type
     * @param obj     the object to check
     * @param message the exception message prefix
     * @throws IllegalArgumentException if the type is {@code null} or the object is not
     *                                  an instance of the type
     */
    public static void isInstanceOf(Class<?> type, Object obj, String message) {
        notNull(type, TYPE_MUST_NOT_BE_NULL);
        if (!type.isInstance(obj)) throw instanceCheckFailed(type, obj, message);
    }

    /**
     * Validates that the given object is an instance of the given type.
     *
     * @param type      the required type
     * @param obj       the object to check
     * @param exception the supplier of the exception
     * @throws IllegalArgumentException if the type is {@code null} or the object is not
     *                                  an instance of the type
     */
    public static void isInstanceOf(Class<?> type, Object obj, Supplier<RuntimeException> exception) {
        notNull(type, TYPE_MUST_NOT_BE_NULL);
        if (!type.isInstance(obj)) throw exception.get();
    }

    /**
     * Validates that the given object is {@code null}.
     *
     * @param object the object to check
     * @throws IllegalArgumentException if the object is not {@code null}
     */
    public static void isNull(Object object) {
        isNull(object, "The input value must be null");
    }

    /**
     * Validates that the given object is {@code null}.
     *
     * @param object  the object to check
     * @param message the exception message
     * @throws IllegalArgumentException if the object is not {@code null}
     */
    public static void isNull(Object object, String message) {
        if (object != null) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given object is {@code null}.
     *
     * @param object    the object to check
     * @param exception the supplier of the exception
     * @throws IllegalArgumentException if the object is not {@code null}
     */
    public static void isNull(Object object, Supplier<RuntimeException> exception) {
        if (object != null) throw exception.get();
    }

    /**
     * Validates that the given expression is {@code true}.
     *
     * @param expression the boolean expression to check
     * @throws IllegalArgumentException if the expression is {@code false}
     */
    public static void isTrue(boolean expression) {
        if (!expression) throw new IllegalArgumentException("The validated expression is false");
    }

    /**
     * Validates that the given expression is {@code true}.
     *
     * @param expression the boolean expression to check
     * @param message    the exception message
     * @throws IllegalArgumentException if the expression is {@code false}
     */
    public static void isTrue(boolean expression, String message) {
        if (!expression) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given expression is {@code true}.
     *
     * @param expression the boolean expression to check
     * @param exception  the supplier of the exception
     * @throws IllegalArgumentException if the expression is {@code false}
     */
    public static void isTrue(boolean expression, Supplier<RuntimeException> exception) {
        if (!expression) throw exception.get();
    }

    /**
     * Validates that the given character sequence matches the given regular
     * expression pattern.
     *
     * @param input   the character sequence to check
     * @param pattern the regular expression pattern
     * @throws IllegalArgumentException if the input does not match the pattern
     */
    public static void matchesPattern(CharSequence input, String pattern) {
        if (!Pattern.matches(pattern, input)) {
            throw new IllegalArgumentException(
                    String.format("The string %s does not match the pattern %s", input, pattern));
        }
    }

    /**
     * Validates that the given character sequence matches the given regular
     * expression pattern.
     *
     * @param input   the character sequence to check
     * @param pattern the regular expression pattern
     * @param message the exception message
     * @throws IllegalArgumentException if the input does not match the pattern
     */
    public static void matchesPattern(CharSequence input, String pattern, String message) {
        if (!Pattern.matches(pattern, input)) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given array contains no {@code null} elements and
     * returns it.
     *
     * @param <T>   the type of the array elements
     * @param array the array to check
     * @return the validated array
     * @throws IllegalArgumentException if the array is {@code null} or
     *                                  contains a {@code null} element
     */
    public static <T> T[] noNullElements(T[] array) {
        notNull(array, ARRAY_NULL_ELEMENT_MESSAGE);
        for (int i = 0; i < array.length; i++) {
            if (array[i] == null) throw new IllegalArgumentException(String.format(ARRAY_NULL_ELEMENT_MESSAGE, i));
        }
        return array;
    }

    /**
     * Validates that the given array contains no {@code null} elements and
     * returns it.
     *
     * @param <T>     the type of the array elements
     * @param array   the array to check
     * @param message the exception message
     * @return the validated array
     * @throws IllegalArgumentException if the array is {@code null} or contains a
     *                                  {@code null} element
     */
    public static <T> T[] noNullElements(T[] array, String message) {
        notNull(array, message);
        for (T t : array) {
            if (t == null) throw new IllegalArgumentException(message);
        }
        return array;
    }

    /**
     * Validates that the given array contains no {@code null} elements and
     * returns it.
     *
     * @param <T>       the type of the array elements
     * @param array     the array to check
     * @param exception the supplier of the exception
     * @return the validated array
     * @throws IllegalArgumentException if the array is {@code null} or contains a
     *                                  {@code null} element
     */
    public static <T> T[] noNullElements(T[] array, Supplier<RuntimeException> exception) {
        notNull(array, exception);
        for (T element : array) {
            if (element == null) throw exception.get();
        }
        return array;
    }

    /**
     * Validates that the given iterable contains no {@code null} elements and
     * returns it.
     *
     * @param <T>      the type of the iterable
     * @param iterable the iterable to check
     * @return the validated iterable
     * @throws IllegalArgumentException if the iterable is {@code null} or contains a
     *                                  {@code null} element
     */
    public static <T extends Iterable<?>> T noNullElements(T iterable) {
        notNull(iterable, COLLECTION_NULL_ELEMENT_MESSAGE);
        int index = 0;
        for (Object element : iterable) {
            if (element == null) {
                throw new IllegalArgumentException(String.format(COLLECTION_NULL_ELEMENT_MESSAGE, index));
            }
            index++;
        }
        return iterable;
    }

    /**
     * Validates that the given iterable contains no {@code null} elements and
     * returns it.
     *
     * @param <T>      the type of the iterable
     * @param iterable the iterable to check
     * @param message  the exception message
     * @return the validated iterable
     * @throws IllegalArgumentException if the iterable is {@code null} or contains a
     *                                  {@code null} element
     */
    public static <T extends Iterable<?>> T noNullElements(T iterable, String message) {
        notNull(iterable, message);
        for (Object element : iterable) {
            if (element == null) throw new IllegalArgumentException(message);
        }
        return iterable;
    }

    /**
     * Validates that the given iterable contains no {@code null} elements and
     * returns it.
     *
     * @param <T>       the type of the iterable
     * @param iterable  the iterable to check
     * @param exception the supplier of the exception
     * @return the validated iterable
     * @throws IllegalArgumentException if the iterable is {@code null} or contains a
     *                                  {@code null} element
     */
    public static <T extends Iterable<?>> T noNullElements(T iterable, Supplier<RuntimeException> exception) {
        notNull(iterable, exception);
        for (Object element : iterable) {
            if (element == null) throw exception.get();
        }
        return iterable;
    }

    /**
     * Validates that the given character sequence is not {@code null}, not
     * {@code empty}, and not {@code blank}, and returns it.
     *
     * @param <T>   the type of the character sequence
     * @param chars the character sequence to check
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is {@code null},
     *                                  {@code empty}, or {@code blank}
     */
    public static <T extends CharSequence> T notBlank(T chars) {
        return notBlank(chars, "The validated character sequence is blank");
    }

    /**
     * Validates that the given character sequence is not {@code null}, not
     * {@code empty}, and not {@code blank}, and returns it.
     *
     * @param <T>     the type of the character sequence
     * @param chars   the character sequence to check
     * @param message the exception message
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is {@code null},
     *                                  {@code empty}, or {@code blank}
     */
    public static <T extends CharSequence> T notBlank(T chars, String message) {
        notNull(chars, message);
        if (!StringUtils.hasText(chars.toString())) throw new IllegalArgumentException(message);
        return chars;
    }

    /**
     * Validates that the given character sequence is not {@code null}, not
     * {@code empty}, and not {@code blank}, and returns it.
     *
     * @param <T>       the type of the character sequence
     * @param chars     the character sequence to check
     * @param exception the supplier of the exception
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is {@code null},
     *                                  {@code empty}, or {@code blank}
     */
    public static <T extends CharSequence> T notBlank(T chars, Supplier<RuntimeException> exception) {
        notNull(chars, exception);
        if (!StringUtils.hasText(chars.toString())) throw exception.get();
        return chars;
    }

    /**
     * Validates that the given character sequence is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>   the type of the character sequence
     * @param value the character sequence to check
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is {@code null} or
     *                                  {@code empty}
     */
    public static <T extends CharSequence> T notEmpty(T value) {
        return notEmpty(value, "The validated character sequence is empty");
    }

    /**
     * Validates that the given character sequence is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>     the type of the character sequence
     * @param chars   the character sequence to check
     * @param message the exception message
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is {@code null} or
     *                                  {@code empty}
     */
    public static <T extends CharSequence> T notEmpty(T chars, String message) {
        notNull(chars, message);
        if (chars.isEmpty()) throw new IllegalArgumentException(message);
        return chars;
    }

    /**
     * Validates that the given character sequence is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>       the type of the character sequence
     * @param chars     the character sequence to check
     * @param exception the supplier of the exception
     * @return the validated character sequence
     * @throws IllegalArgumentException if the character sequence is {@code null} or
     *                                  {@code empty}
     */
    public static <T extends CharSequence> T notEmpty(T chars, Supplier<RuntimeException> exception) {
        notNull(chars, exception);
        if (chars.isEmpty()) throw exception.get();
        return chars;
    }

    /**
     * Validates that the given array is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>   the type of the array elements
     * @param array the array to check
     * @return the validated array
     * @throws IllegalArgumentException if the array is {@code null} or {@code empty}
     */
    public static <T> T[] notEmpty(T[] array) {
        return notEmpty(array, "The validated array is empty");
    }

    /**
     * Validates that the given array is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>     the type of the array elements
     * @param array   the array to check
     * @param message the exception message
     * @return the validated array
     * @throws IllegalArgumentException if the array is {@code null} or {@code empty}
     */
    public static <T> T[] notEmpty(T[] array, String message) {
        notNull(array, message);
        if (array.length == 0) throw new IllegalArgumentException(message);
        return array;
    }

    /**
     * Validates that the given array is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>       the type of the array elements
     * @param array     the array to check
     * @param exception the supplier of the exception
     * @return the validated array
     * @throws IllegalArgumentException if the array is {@code null} or {@code empty}
     */
    public static <T> T[] notEmpty(T[] array, Supplier<RuntimeException> exception) {
        notNull(array, exception);
        if (array.length == 0) throw exception.get();
        return array;
    }

    /**
     * Validates that the given collection is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @return the validated collection
     * @throws IllegalArgumentException if the collection is {@code null} or {@code empty}
     */
    public static <T extends Collection<?>> T notEmpty(T collection) {
        return notEmpty(collection, "The validated collection is empty");
    }

    /**
     * Validates that the given collection is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @param message    the exception message
     * @return the validated collection
     * @throws IllegalArgumentException if the collection is {@code null} or {@code empty}
     */
    public static <T extends Collection<?>> T notEmpty(T collection, String message) {
        notNull(collection, message);
        if (collection.isEmpty()) throw new IllegalArgumentException(message);
        return collection;
    }

    /**
     * Validates that the given collection is not {@code null} and not
     * {@code empty}, and returns it.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @param exception  the supplier of the exception
     * @return the validated collection
     * @throws IllegalArgumentException if the collection is {@code null} or {@code empty}
     */
    public static <T extends Collection<?>> T notEmpty(T collection, Supplier<RuntimeException> exception) {
        notNull(collection, exception);
        if (collection.isEmpty()) throw exception.get();
        return collection;
    }

    /**
     * Validates that the given map is not {@code null} and not {@code empty},
     * and returns it.
     *
     * @param <T> the type of the map
     * @param map the map to check
     * @return the validated map
     * @throws IllegalArgumentException if the map is {@code null} or {@code empty}
     */
    public static <T extends Map<?, ?>> T notEmpty(T map) {
        return notEmpty(map, "The validated map is empty");
    }

    /**
     * Validates that the given map is not {@code null} and not {@code empty},
     * and returns it.
     *
     * @param <T>     the type of the map
     * @param map     the map to check
     * @param message the exception message
     * @return the validated map
     * @throws IllegalArgumentException if the map is {@code null} or {@code empty}
     */
    public static <T extends Map<?, ?>> T notEmpty(T map, String message) {
        notNull(map, message);
        if (map.isEmpty()) throw new IllegalArgumentException(message);
        return map;
    }

    /**
     * Validates that the given map is not {@code null} and not {@code empty},
     * and returns it.
     *
     * @param <T>       the type of the map
     * @param map       the map to check
     * @param exception the supplier of the exception
     * @return the validated map
     * @throws IllegalArgumentException if the map is {@code null} or {@code empty}
     */
    public static <T extends Map<?, ?>> T notEmpty(T map, Supplier<RuntimeException> exception) {
        notNull(map, exception);
        if (map.isEmpty()) throw exception.get();
        return map;
    }

    /**
     * Validates that the given value is not NaN.
     *
     * @param value the value to check
     * @throws IllegalArgumentException if the value is NaN
     */
    public static void notNaN(double value) {
        notNaN(value, "The validated value is not a number");
    }

    /**
     * Validates that the given value is not NaN.
     *
     * @param value   the value to check
     * @param message the exception message
     * @throws IllegalArgumentException if the value is NaN
     */
    public static void notNaN(double value, String message) {
        if (Double.isNaN(value)) throw new IllegalArgumentException(message);
    }

    /**
     * Validates that the given object is not {@code null} and returns it.
     *
     * @param <T>    the type of the object
     * @param object the object to check
     * @return the validated object
     * @throws IllegalArgumentException if the object is {@code null}
     */
    public static <T> T notNull(T object) {
        return notNull(object, "The input value cannot be null");
    }

    /**
     * Validates that the given object is not {@code null} and returns it.
     *
     * @param <T>     the type of the object
     * @param object  the object to check
     * @param message the exception message
     * @return the validated object
     * @throws IllegalArgumentException if the object is {@code null}
     */
    public static <T> T notNull(T object, String message) {
        if (object == null) throw new IllegalArgumentException(message);
        return object;
    }

    /**
     * Validates that the given object is not {@code null} and returns it.
     *
     * @param <T>       the type of the object
     * @param object    the object to check
     * @param exception the supplier of the exception
     * @return the validated object
     * @throws IllegalArgumentException if the object is {@code null}
     */
    public static <T> T notNull(T object, Supplier<RuntimeException> exception) {
        if (object == null) throw exception.get();
        return object;
    }

    /**
     * Validates that the given index is within the bounds of the given
     * character sequence and returns the sequence.
     *
     * @param <T>   the type of the character sequence
     * @param chars the character sequence to check
     * @param index the index to check
     * @return the validated character sequence
     * @throws IllegalArgumentException  if the character sequence is {@code null}
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    public static <T extends CharSequence> T validIndex(T chars, int index) {
        return validIndex(chars, index, String.format("The validated character sequence index is invalid: %d", index));
    }

    /**
     * Validates that the given index is within the bounds of the given
     * character sequence and returns the sequence.
     *
     * @param <T>     the type of the character sequence
     * @param chars   the character sequence to check
     * @param index   the index to check
     * @param message the exception message
     * @return the validated character sequence
     * @throws IllegalArgumentException  if the character sequence is {@code null}
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    public static <T extends CharSequence> T validIndex(T chars, int index, String message) {
        notNull(chars, "The character sequence cannot be null");
        if (index < 0 || index >= chars.length()) throw new IndexOutOfBoundsException(message);
        return chars;
    }

    /**
     * Validates that the given index is within the bounds of the given array
     * and returns the array.
     *
     * @param <T>   the type of the array elements
     * @param array the array to check
     * @param index the index to check
     * @return the validated array
     * @throws IllegalArgumentException  if the array is {@code null}
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    public static <T> T[] validIndex(T[] array, int index) {
        return validIndex(array, index, String.format("The validated array index is invalid: %d", index));
    }

    /**
     * Validates that the given index is within the bounds of the given array
     * and returns the array.
     *
     * @param <T>     the type of the array elements
     * @param array   the array to check
     * @param index   the index to check
     * @param message the exception message
     * @return the validated array
     * @throws IllegalArgumentException  if the array is {@code null}
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    public static <T> T[] validIndex(T[] array, int index, String message) {
        notNull(array, "The array cannot be null");
        if (index < 0 || index >= array.length) throw new IndexOutOfBoundsException(message);
        return array;
    }

    /**
     * Validates that the given index is within the bounds of the given
     * collection and returns the collection.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @param index      the index to check
     * @return the validated collection
     * @throws IllegalArgumentException  if the collection is {@code null}
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    public static <T extends Collection<?>> T validIndex(T collection, int index) {
        return validIndex(collection, index, String.format("The validated collection index is invalid: %d", index));
    }

    /**
     * Validates that the given index is within the bounds of the given
     * collection and returns the collection.
     *
     * @param <T>        the type of the collection
     * @param collection the collection to check
     * @param index      the index to check
     * @param message    the exception message
     * @return the validated collection
     * @throws IllegalArgumentException  if the collection is {@code null}
     * @throws IndexOutOfBoundsException if the index is out of bounds
     */
    public static <T extends Collection<?>> T validIndex(T collection, int index, String message) {
        notNull(collection, "The collection cannot be null");
        if (index < 0 || index >= collection.size()) throw new IndexOutOfBoundsException(message);
        return collection;
    }

    private static IllegalArgumentException assignableCheckFailed(
            Class<?> superType, Class<?> subType, String message) {
        String defaultMessage = subType + " is not assignable to " + superType;
        return new IllegalArgumentException(buildMessage(message, subType, defaultMessage));
    }

    private static String buildMessage(String message, Object typeName, String defaultMessage) {
        if (!StringUtils.hasLength(message)) return defaultMessage;
        if (endsWithSeparator(message)) return message + StringUtils.SPACE + defaultMessage;
        return messageWithTypeName(message, typeName);
    }

    private static boolean endsWithSeparator(String message) {
        return SEPARATORS.indexOf(message.charAt(message.length() - 1)) >= 0;
    }

    private static IllegalArgumentException instanceCheckFailed(
            Class<?> type, Object obj, String message) {
        String className = obj != null ? obj.getClass().getName() : StringUtils.NULL;
        String defaultMessage = "Object of class [" + className + "] must be an instance of " + type;
        return new IllegalArgumentException(buildMessage(message, className, defaultMessage));
    }

    private static String messageWithTypeName(String message, Object typeName) {
        return message + (message.endsWith(StringUtils.SPACE) ? StringUtils.EMPTY : ": ") + typeName;
    }
}
