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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Comparator;
import java.util.OptionalInt;
import java.util.function.Predicate;

/**
 * Provides utility methods for {@link Comparable} instances.
 *
 * @author Mohammad Yazdian
 */
public final class ComparableUtils {

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if an attempt is made to instantiate this class
     */
    private ComparableUtils() {
        throw new UnsupportedOperationException("This class cannot be instantiated");
    }

    /**
     * Returns a predicate that checks whether a value is between two bounds
     * (inclusive).
     *
     * <p>The order of the bounds does not matter; the method treats them as
     * an unordered pair.
     *
     * <p>If the tested value, or either bound, is {@code null}, the predicate
     * returns {@code false}.
     *
     * @param <T>    the type of the comparable values
     * @param value1 the first bound
     * @param value2 the second bound
     * @return a predicate that returns {@code true} when the tested value lies
     *         between the two bounds (inclusive)
     */
    public static <T extends Comparable<? super T>> Predicate<T> between(T value1, T value2) {
        return a -> check(a).between(value1, value2);
    }

    /**
     * Returns a predicate that checks whether a value is strictly between two
     * bounds (exclusive).
     *
     * <p>The order of the bounds does not matter; the method treats them as an
     * unordered pair.
     *
     * <p>If the tested value, or either bound, is {@code null}, the predicate
     * returns {@code false}.
     *
     * @param <T>    the type of the comparable values
     * @param value1 the first bound
     * @param value2 the second bound
     * @return a predicate that returns {@code true} when the tested value lies
     *         strictly between the two bounds
     */
    public static <T extends Comparable<? super T>> Predicate<T> betweenExclusive(T value1, T value2) {
        return a -> check(a).betweenExclusive(value1, value2);
    }

    /**
     * Returns a predicate that evaluates if a value is within the closed-open range [value1, value2).
     * Order of bounds does not matter.
     *
     * @param <T>    the type of the value
     * @param value1 the first bound
     * @param value2 the second bound
     * @return a predicate for closed-open range check
     * @throws NullPointerException if any parameter is {@code null}
     */
    public static <T extends Comparable<? super T>> Predicate<T> betweenClosedOpen(T value1, T value2) {
        return a -> check(a).betweenClosedOpen(value1, value2);
    }

    /**
     * Returns a predicate that evaluates if a value is within the open-closed range (value1, value2].
     * Order of bounds does not matter.
     *
     * @param <T>    the type of the value
     * @param value1 the first bound
     * @param value2 the second bound
     * @return a predicate for open-closed range check
     * @throws NullPointerException if any parameter is {@code null}
     */
    public static <T extends Comparable<? super T>> Predicate<T> betweenOpenClosed(T value1, T value2) {
        return a -> check(a).betweenOpenClosed(value1, value2);
    }

    /**
     * Restricts the given value to the closed range defined by the two
     * bounds.
     *
     * <p>If the value is {@code null}, this method returns {@code null}.
     *
     * <p>All comparisons use natural ordering. If both bounds are non-null
     * and the first bound is greater than the second, this method swaps them.
     *
     * <p>A {@code null} bound means that side is unbounded.
     *
     * @param <T>    the type of the comparable values
     * @param value  the value to restrict
     * @param bound1 the first bound
     * @param bound2 the second bound
     * @return the value restricted to the range, or {@code null} if the
     *         value itself is {@code null}
     */
    public static <T extends Comparable<? super T>> T clamp(T value, T bound1, T bound2) {
        if (value == null) return null;

        T lower = bound1;
        T upper = bound2;
        if (lower != null && upper != null && lower.compareTo(upper) > 0) {
            T tmp = lower;
            lower = upper;
            upper = tmp;
        }

        if (lower != null && value.compareTo(lower) < 0) return lower;
        if (upper != null && value.compareTo(upper) > 0) return upper;
        return value;
    }

    /**
     * Restricts the given value to the closed range defined by the two
     * bounds using the supplied comparator.
     *
     * <p>If the value is {@code null}, this method returns {@code null}.
     *
     * <p>All comparisons, including the comparison used to decide whether
     * to swap the bounds, use the supplied comparator.
     *
     * <p>If the comparator is {@code null}, natural ordering is used for all
     * comparisons.
     *
     * <p>A {@code null} bound means that side is unbounded. If both bounds
     * are non-null and the comparator orders the first after the second,
     * this method swaps them.
     *
     * @param <T>        the type of the values
     * @param value      the value to restrict
     * @param bound1     the first bound
     * @param bound2     the second bound
     * @param comparator the comparator to use, may be {@code null}
     * @return the value restricted to the range, or {@code null} if the
     *         value itself is {@code null}
     */
    public static <T extends Comparable<? super T>> T clamp(T value,
                                                            T bound1,
                                                            T bound2,
                                                            Comparator<? super T> comparator) {
        if (value == null) return null;

        Comparator<? super T> cmp = comparator != null ? comparator : Comparator.naturalOrder();

        T lower = bound1;
        T upper = bound2;
        if (lower != null && upper != null && cmp.compare(lower, upper) > 0) {
            T tmp = lower;
            lower = upper;
            upper = tmp;
        }

        if (lower != null && cmp.compare(value, lower) < 0) return lower;
        if (upper != null && cmp.compare(value, upper) > 0) return upper;
        return value;
    }

    /**
     * Returns a predicate that checks whether a value is equal to the given
     * reference value.
     *
     * <p>If the tested value or the reference value is {@code null}, the
     * predicate returns {@code false}.
     *
     * @param <T>   the type of the comparable values
     * @param value the reference value
     * @return a predicate that returns {@code true} when the tested value is
     *         equal to the reference
     */
    public static <T extends Comparable<? super T>> Predicate<T> equalTo(T value) {
        return a -> check(a).equalTo(value);
    }

    /**
     * Returns a predicate that checks whether a value is greater than the
     * given reference value.
     *
     * <p>If the tested value or the reference value is {@code null}, the
     * predicate returns {@code false}.
     *
     * @param <T>   the type of the comparable values
     * @param value the reference value
     * @return a predicate that returns {@code true} when the tested value is
     *         greater than the reference
     */
    public static <T extends Comparable<? super T>> Predicate<T> greaterThan(T value) {
        return a -> check(a).greaterThan(value);
    }

    /**
     * Returns a predicate that checks whether a value is greater than or
     * equal to the given reference value.
     *
     * <p>If the tested value or the reference value is {@code null}, the
     * predicate returns {@code false}.
     *
     * @param <T>   the type of the comparable values
     * @param value the reference value
     * @return a predicate that returns {@code true} when the tested value is
     *         greater than or equal to the reference
     */
    public static <T extends Comparable<? super T>> Predicate<T> greaterThanOrEqualTo(T value) {
        return a -> check(a).greaterThanOrEqualTo(value);
    }

    /**
     * Returns {@code true} if the value lies between the two bounds
     * (inclusive).
     *
     * <p>The order of the bounds does not matter.
     *
     * <p>Returns {@code false} if the value, or either bound, is {@code null}.
     *
     * @param <T>    the type of the comparable values
     * @param value  the value to test
     * @param bound1 the first bound
     * @param bound2 the second bound
     * @return {@code true} if the value is between the bounds (inclusive), {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isBetween(T value, T bound1, T bound2) {
        return check(value).between(bound1, bound2);
    }

    /**
     * Returns {@code true} if the value lies strictly between the two bounds
     * (exclusive).
     *
     * <p>The order of the bounds does not matter.
     *
     * <p>Returns {@code false} if the value, or either bound, is {@code null}.
     *
     * @param <T>    the type of the comparable values
     * @param value  the value to test
     * @param bound1 the first bound
     * @param bound2 the second bound
     * @return {@code true} if the value is strictly between the bounds, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isBetweenExclusive(T value, T bound1, T bound2) {
        return check(value).betweenExclusive(bound1, bound2);
    }

    /**
     * Evaluates if a value is within the closed-open range [bound1, bound2).
     * Order of bounds does not matter.
     *
     * @param <T>    the type of the value
     * @param value  the value to check
     * @param bound1 the first bound
     * @param bound2 the second bound
     * @return {@code true} if the value is within the range, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isBetweenClosedOpen(T value, T bound1, T bound2) {
        return check(value).betweenClosedOpen(bound1, bound2);
    }

    /**
     * Evaluates if a value is within the open-closed range (bound1, bound2].
     * Order of bounds does not matter.
     *
     * @param <T>    the type of the value
     * @param value  the value to check
     * @param bound1 the first bound
     * @param bound2 the second bound
     * @return {@code true} if the value is within the range, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isBetweenOpenClosed(T value, T bound1, T bound2) {
        return check(value).betweenOpenClosed(bound1, bound2);
    }

    /**
     * Returns {@code true} if the two values are equal.
     *
     * <p>Returns {@code false} if either value is {@code null}.
     *
     * @param <T>    the type of the comparable values
     * @param value1 the first value
     * @param value2 the second value
     * @return {@code true} if the values are equal, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isEqualTo(T value1, T value2) {
        return check(value1).equalTo(value2);
    }

    /**
     * Returns {@code true} if the first value is greater than the second.
     *
     * <p>Returns {@code false} if either value is {@code null}.
     *
     * @param <T>    the type of the comparable values
     * @param value1 the first value
     * @param value2 the second value
     * @return {@code true} if value1 is greater than value2, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isGreaterThan(T value1, T value2) {
        return check(value1).greaterThan(value2);
    }

    /**
     * Returns {@code true} if the first value is greater than or equal to
     * the second.
     *
     * <p>Returns {@code false} if either value is {@code null}.
     *
     * @param <T>    the type of the comparable values
     * @param value1 the first value
     * @param value2 the second value
     * @return {@code true} if value1 is greater than or equal to value2, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isGreaterThanOrEqualTo(T value1, T value2) {
        return check(value1).greaterThanOrEqualTo(value2);
    }

    /**
     * Returns {@code true} if the value equals any of the given candidates.
     *
     * <p>Returns {@code false} if the value is {@code null}, if the
     * candidates array is {@code null}, or if the array is empty. A
     * {@code null} candidate never matches a value.
     *
     * @param <T>        the type of the comparable values
     * @param value      the value to look for
     * @param candidates the values to search among
     * @return {@code true} if the value equals at least one candidate, {@code false} otherwise
     */
    @SafeVarargs
    public static <T extends Comparable<? super T>> boolean isIn(T value, T... candidates) {
        if (value == null || candidates == null) return false;
        for (T candidate : candidates) {
            if (isEqualTo(value, candidate)) return true;
        }
        return false;
    }

    /**
     * Returns {@code true} if the first value is less than the second.
     *
     * <p>Returns {@code false} if either value is {@code null}.
     *
     * @param <T>    the type of the comparable values
     * @param value1 the first value
     * @param value2 the second value
     * @return {@code true} if value1 is less than value2, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isLessThan(T value1, T value2) {
        return check(value1).lessThan(value2);
    }

    /**
     * Returns {@code true} if the first value is less than or equal to
     * the second.
     *
     * <p>Returns {@code false} if either value is {@code null}.
     *
     * @param <T>    the type of the comparable values
     * @param value1 the first value
     * @param value2 the second value
     * @return {@code true} if value1 is less than or equal to value2, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isLessThanOrEqual(T value1, T value2) {
        return check(value1).lessThanOrEqualTo(value2);
    }

    /**
     * Returns a predicate that checks whether a value is strictly negative.
     *
     * <p>Returns {@code false} if the tested value is {@code null}.
     *
     * @param <T> the type of the comparable values
     * @return a predicate that returns {@code true} when the value is negative
     */
    public static <T extends Comparable<? super T>> Predicate<T> isNegative() {
        return a -> check(a).isNegative();
    }

    /**
     * Evaluates if the specified value is strictly negative.
     *
     * <p>Returns {@code false} if the value is {@code null}.
     *
     * @param <T>   the type of the value
     * @param value the value to evaluate
     * @return {@code true} if the value is negative, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isNegative(T value) {
        return check(value).isNegative();
    }

    /**
     * Returns a predicate that checks whether a value is strictly positive.
     *
     * <p>Returns {@code false} if the tested value is {@code null}.
     *
     * @param <T> the type of the comparable values
     * @return a predicate that returns {@code true} when the value is positive
     */
    public static <T extends Comparable<? super T>> Predicate<T> isPositive() {
        return a -> check(a).isPositive();
    }

    /**
     * Evaluates if the specified value is strictly positive.
     *
     * <p>Returns {@code false} if the value is {@code null}.
     *
     * @param <T>   the type of the value
     * @param value the value to evaluate
     * @return {@code true} if the value is positive, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isPositive(T value) {
        return check(value).isPositive();
    }

    /**
     * Returns a predicate that checks whether a value is zero.
     *
     * <p>Returns {@code false} if the tested value is {@code null}.
     *
     * @param <T> the type of the comparable values
     * @return a predicate that returns {@code true} when the value is zero
     */
    public static <T extends Comparable<? super T>> Predicate<T> isZero() {
        return a -> check(a).isZero();
    }

    /**
     * Evaluates if the specified value is zero.
     *
     * <p>Returns {@code false} if the value is {@code null}.
     *
     * @param <T>   the type of the value
     * @param value the value to evaluate
     * @return {@code true} if the value is zero, {@code false} otherwise
     */
    public static <T extends Comparable<? super T>> boolean isZero(T value) {
        return check(value).isZero();
    }

    /**
     * Returns a predicate that checks whether a value is less than the
     * given reference value.
     *
     * <p>If the tested value or the reference value is {@code null}, the
     * predicate returns {@code false}.
     *
     * @param <T>   the type of the comparable values
     * @param value the reference value
     * @return a predicate that returns {@code true} when the tested value is
     *         less than the reference
     */
    public static <T extends Comparable<? super T>> Predicate<T> lessThan(T value) {
        return a -> check(a).lessThan(value);
    }

    /**
     * Returns a predicate that checks whether a value is less than or equal
     * to the given reference value.
     *
     * <p>If the tested value or the reference value is {@code null}, the
     * predicate returns {@code false}.
     *
     * @param <T>   the type of the comparable values
     * @param value the reference value
     * @return a predicate that returns {@code true} when the tested value is
     *         less than or equal to the reference
     */
    public static <T extends Comparable<? super T>> Predicate<T> lessThanOrEqualTo(T value) {
        return a -> check(a).lessThanOrEqualTo(value);
    }

    /**
     * Finds the greater of two comparable values.
     *
     * <p>{@code null} is considered less than any non-null value. If both
     * values are {@code null}, {@code null} is returned.
     *
     * <p>If both values are equal, the second argument is returned.
     *
     * @param <T>         the type of the comparable values
     * @param comparable1 the first value
     * @param comparable2 the second value
     * @return the greater of the two values
     */
    public static <T extends Comparable<? super T>> T max(T comparable1, T comparable2) {
        return ObjectUtils.compare(comparable1, comparable2) <= 0 ? comparable2 : comparable1;
    }

    /**
     * Finds the greatest value among the given arguments.
     *
     * <p>{@code null} values are ignored (treated as less than any
     * non-null value).
     *
     * <p>If all values are {@code null} or the array is empty, returns
     * {@code null}.
     *
     * @param <T>   the type of the comparable values
     * @param first the first value
     * @param rest  the remaining values
     * @return the greatest value, or {@code null} if none is non-null
     */
    @SafeVarargs
    public static <T extends Comparable<? super T>> T max(T first, T... rest) {
        T result = first;
        if (rest != null) {
            for (T value : rest) {
                result = max(result, value);
            }
        }
        return result;
    }

    /**
     * Finds the lesser of two comparable values.
     *
     * <p>{@code null} values are ignored. If both values are {@code null},
     * {@code null} is returned.
     *
     * <p>If both values are equal, the second argument is returned.
     *
     * @param <T>         the type of the comparable values
     * @param comparable1 the first value
     * @param comparable2 the second value
     * @return the lesser of the two values
     */
    public static <T extends Comparable<? super T>> T min(T comparable1, T comparable2) {
        if (comparable1 == null) return comparable2;
        if (comparable2 == null) return comparable1;
        return ObjectUtils.compare(comparable1, comparable2) < 0 ? comparable1 : comparable2;
    }

    /**
     * Finds the least value among the given arguments.
     *
     * <p>{@code null} values are ignored (treated as less than any
     * non-null value) except when all values are {@code null}.
     *
     * <p>If all values are {@code null} or the array is empty, returns
     * {@code null}.
     *
     * @param <T>   the type of the comparable values
     * @param first the first value
     * @param rest  the remaining values
     * @return the least value, or {@code null} if none is non-null
     */
    @SafeVarargs
    public static <T extends Comparable<? super T>> T min(T first, T... rest) {
        T result = first;
        if (rest != null) {
            for (T value : rest) {
                result = min(result, value);
            }
        }
        return result;
    }

    private static <T extends Comparable<? super T>> CheckBuilder<T> check(T value) {
        return new CheckBuilder<>(value);
    }

    /**
     * Fluent builder that performs comparison checks.
     *
     * <p>The builder is stateless and immutable.
     *
     * <p>All checks are fully null-safe: if either the tested value or the
     * threshold argument is {@code null}, the check evaluates to
     * {@code false}.
     *
     * @param <T> the type of values the builder will test
     */
    private record CheckBuilder<T extends Comparable<? super T>>(T value) {

        /**
         * Safely compares the held value with the given target.
         *
         * <p>Returns {@link OptionalInt#empty()} if either value is {@code null}
         * or if a {@link ClassCastException} occurs during comparison.
         *
         * @param other the target to compare with
         * @return an {@link OptionalInt} containing the comparison result,
         *         or empty if comparison is not possible
         */
        private OptionalInt safeCompare(T other) {
            if (this.value == null || other == null) return OptionalInt.empty();

            try {
                return OptionalInt.of(this.value.compareTo(other));
            } catch (ClassCastException _) {
                return OptionalInt.empty();
            }
        }

        /**
         * Tests whether the value is between the two given bounds
         * (inclusive), regardless of their order.
         *
         * <p>Returns {@code false} if the value or either bound is
         * {@code null}.
         *
         * @param value1 one bound
         * @param value2 the other bound
         * @return {@code true} when the tested value is between
         *         {@code value1} and {@code value2} inclusive
         */
        public boolean between(T value1, T value2) {
            if (value == null || value1 == null || value2 == null) return false;
            return betweenOrdered(value1, value2) || betweenOrdered(value2, value1);
        }

        /**
         * Tests whether the value is strictly between the two given bounds
         * (exclusive), regardless of their order.
         *
         * <p>Returns {@code false} if the value or either bound is
         * {@code null}.
         *
         * @param value1 one bound
         * @param value2 the other bound
         * @return {@code true} when the tested value is strictly between
         *         {@code value1} and {@code value2}
         */
        public boolean betweenExclusive(T value1, T value2) {
            if (value == null || value1 == null || value2 == null) return false;
            return betweenOrderedExclusive(value1, value2) || betweenOrderedExclusive(value2, value1);
        }

        /**
         * Tests whether the value is within the closed-open range
         * [value1, value2] (inclusive of lower/first bound, exclusive of
         * upper/second bound), regardless of their order.
         *
         * <p>Returns {@code false} if the value or either bound is
         * {@code null}.
         *
         * @param value1 one bound
         * @param value2 the other bound
         * @return {@code true} when the tested value is within the closed-open
         *         range, {@code false} otherwise
         */
        public boolean betweenClosedOpen(T value1, T value2) {
            if (value == null || value1 == null || value2 == null) return false;
            return betweenOrderedClosedOpen(value1, value2) || betweenOrderedClosedOpen(value2, value1);
        }

        /**
         * Tests whether the value is within the open-closed range
         * [value1, value2] (exclusive of lower/first bound, inclusive of
         * upper/second bound), regardless of their order.
         *
         * <p>Returns {@code false} if the value or either bound is
         * {@code null}.
         *
         * @param value1 one bound
         * @param value2 the other bound
         * @return {@code true} when the tested value is within the open-closed
         *         range, {@code false} otherwise
         */
        public boolean betweenOpenClosed(T value1, T value2) {
            if (value == null || value1 == null || value2 == null) return false;
            return betweenOrderedOpenClosed(value1, value2) || betweenOrderedOpenClosed(value2, value1);
        }

        private boolean betweenOrdered(T low, T high) {
            return greaterThanOrEqualTo(low) && lessThanOrEqualTo(high);
        }

        private boolean betweenOrderedExclusive(T low, T high) {
            return greaterThan(low) && lessThan(high);
        }

        private boolean betweenOrderedClosedOpen(T low, T high) {
            return greaterThanOrEqualTo(low) && lessThan(high);
        }

        private boolean betweenOrderedOpenClosed(T low, T high) {
            return greaterThan(low) && lessThanOrEqualTo(high);
        }

        /**
         * Tests whether the value is equal to the given value.
         *
         * <p>Returns {@code false} if either value is {@code null}.
         *
         * @param value the value to compare with
         * @return {@code true} when the tested value is equal to {@code value}
         */
        public boolean equalTo(T value) {
            OptionalInt safeCompare = safeCompare(value);
            return safeCompare.isPresent() && safeCompare.getAsInt() == 0;
        }

        /**
         * Tests whether the value is greater than the given threshold.
         *
         * <p>Returns {@code false} if either value is {@code null}.
         *
         * @param value the threshold
         * @return {@code true} when the tested value is greater than
         *         {@code value}
         */
        public boolean greaterThan(T value) {
            OptionalInt safeCompare = safeCompare(value);
            return safeCompare.isPresent() && safeCompare.getAsInt() > 0;
        }

        /**
         * Tests whether the value is greater than or equal to the given
         * threshold.
         *
         * <p>Returns {@code false} if either value is {@code null}.
         *
         * @param value the threshold
         * @return {@code true} when the tested value is greater than or
         *         equal to {@code value}
         */
        public boolean greaterThanOrEqualTo(T value) {
            OptionalInt safeCompare = safeCompare(value);
            return safeCompare.isPresent() && safeCompare.getAsInt() >= 0;
        }

        /**
         * Tests whether the value is equal to zero.
         *
         * <p>Returns {@code false} if the value is {@code null}. Supports both
         * standard numbers and general comparable types.
         *
         * @return {@code true} when the value is zero, {@code false} otherwise
         */
        public boolean isZero() {
            if (value == null) return false;
            if (value instanceof Number num) {
                if (num instanceof BigDecimal bd) return bd.compareTo(BigDecimal.ZERO) == 0;
                if (num instanceof BigInteger bi) return bi.compareTo(BigInteger.ZERO) == 0;
                return num.doubleValue() == 0.0;
            }
            return false;
        }

        /**
         * Tests whether the value is strictly positive (greater than zero).
         *
         * <p>Returns {@code false} if the value is {@code null}. Supports both
         * standard numbers and general comparable types.
         *
         * @return {@code true} when the value is positive, {@code false} otherwise
         */
        public boolean isPositive() {
            if (value == null) return false;
            if (value instanceof Number num) {
                if (num instanceof BigDecimal bd) return bd.compareTo(BigDecimal.ZERO) > 0;
                if (num instanceof BigInteger bi) return bi.compareTo(BigInteger.ZERO) > 0;
                return num.doubleValue() > 0.0;
            }
            return false;
        }

        /**
         * Tests whether the value is strictly negative (less than zero).
         *
         * <p>Returns {@code false} if the value is {@code null}. Supports both
         * standard numbers and general comparable types.
         *
         * @return {@code true} when the value is negative, {@code false} otherwise
         */
        public boolean isNegative() {
            if (value == null) return false;
            if (value instanceof Number num) {
                if (num instanceof BigDecimal bd) return bd.compareTo(BigDecimal.ZERO) < 0;
                if (num instanceof BigInteger bi) return bi.compareTo(BigInteger.ZERO) < 0;
                return num.doubleValue() < 0.0;
            }
            return false;
        }


        /**
         * Tests whether the value is less than the given threshold.
         *
         * <p>Returns {@code false} if either value is {@code null}.
         *
         * @param value the threshold
         * @return {@code true} when the tested value is less than {@code value}
         */
        public boolean lessThan(T value) {
            OptionalInt safeCompare = safeCompare(value);
            return safeCompare.isPresent() && safeCompare.getAsInt() < 0;
        }

        /**
         * Tests whether the value is less than or equal to the given
         * threshold.
         *
         * <p>Returns {@code false} if either value is {@code null}.
         *
         * @param value the threshold
         * @return {@code true} when the tested value is less than or equal
         *         to {@code value}
         */
        public boolean lessThanOrEqualTo(T value) {
            OptionalInt safeCompare = safeCompare(value);
            return safeCompare.isPresent() && safeCompare.getAsInt() <= 0;
        }
    }
}
