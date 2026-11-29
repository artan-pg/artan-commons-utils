package ir.artanpg.commons.utils;

import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Comparator;
import java.util.function.Predicate;

import static org.assertj.core.api.BDDAssertions.assertThat;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link ComparableUtils}.
 *
 * @author Mohammad Yazdian
 */
class ComparableUtilsTests {

    @Nested
    class ConstructorTests {

        @SneakyThrows
        @Test
        @DisplayName("Should throw UnsupportedOperationException when trying to instantiate")
        void constructor_ShouldThrow_WhenInvokedReflectively() {
            // given
            Constructor<ComparableUtils> constructor = ComparableUtils.class.getDeclaredConstructor();
            constructor.setAccessible(true);

            // when & then
            thenThrownBy(constructor::newInstance)
                    .isInstanceOf(InvocationTargetException.class)
                    .hasCauseInstanceOf(UnsupportedOperationException.class)
                    .hasRootCauseMessage("This class cannot be instantiated");
        }
    }

    @Nested
    class Between {

        @Test
        @DisplayName("Matches inclusive unordered bounds")
        void between_ShouldMatch_WhenValueIsWithinOrOnBounds() {
            // given
            Predicate<Integer> predicate = ComparableUtils.between(2, 6);

            // when & then
            assertThat(predicate.test(2))
                    .as("lower bound is included")
                    .isTrue();
            assertThat(predicate.test(4))
                    .as("interior value matches")
                    .isTrue();
            assertThat(ComparableUtils.between(6, 2).test(6))
                    .as("reversed upper bound is included")
                    .isTrue();
            assertThat(predicate.test(7))
                    .as("outside value does not match")
                    .isFalse();
        }

        @Test
        @DisplayName("Rejects null values and bounds")
        void between_ShouldNotMatch_WhenAnyArgumentIsNull() {
            // given
            Predicate<Integer> predicate = ComparableUtils.between(1, 4);

            // when & then
            assertThat(predicate.test(null))
                    .as("null tested value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.between(null, 4).test(2))
                    .as("null first bound is rejected")
                    .isFalse();
            assertThat(ComparableUtils.between(1, null).test(2))
                    .as("null second bound is rejected")
                    .isFalse();
        }
    }

    @Nested
    class BetweenExclusive {

        @Test
        @DisplayName("Matches strictly between unordered bounds")
        void betweenExclusive_ShouldMatch_WhenValueIsInsideBounds() {
            // given
            Predicate<Integer> predicate = ComparableUtils.betweenExclusive(2, 6);

            // when & then
            assertThat(predicate.test(4))
                    .as("interior value matches")
                    .isTrue();
            assertThat(ComparableUtils.betweenExclusive(6, 2).test(4))
                    .as("reversed bounds match")
                    .isTrue();
            assertThat(predicate.test(2))
                    .as("lower endpoint is excluded")
                    .isFalse();
            assertThat(predicate.test(6))
                    .as("upper endpoint is excluded")
                    .isFalse();
        }

        @Test
        @DisplayName("Rejects null values and bounds")
        void betweenExclusive_ShouldNotMatch_WhenAnyArgumentIsNull() {
            // given
            Predicate<Integer> predicate = ComparableUtils.betweenExclusive(1, 4);

            // when & then
            assertThat(predicate.test(null))
                    .as("null tested value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.betweenExclusive(null, 4).test(2))
                    .as("null first bound is rejected")
                    .isFalse();
            assertThat(ComparableUtils.betweenExclusive(1, null).test(2))
                    .as("null second bound is rejected")
                    .isFalse();
        }
    }

    @Nested
    class BetweenClosedOpen {

        @Test
        @DisplayName("should match when value is within closed-open range with ordered bounds")
        void betweenClosedOpen_ShouldMatch_WhenValueIsWithinRange() {
            // given
            Integer value = 10;
            Integer lowerBound = 10;
            Integer upperBound = 20;

            // when
            boolean result = ComparableUtils.betweenClosedOpen(lowerBound, upperBound).test(value);

            // then
            assertThat(result)
                    .as("Expected value %s to be within closed-open range [%s, %s)", value, lowerBound, upperBound)
                    .isTrue();
        }

        @Test
        @DisplayName("should not match when value equals upper bound in closed-open range")
        void betweenClosedOpen_ShouldNotMatch_WhenValueEqualsUpperBound() {
            // given
            Integer value = 20;
            Integer lowerBound = 10;
            Integer upperBound = 20;

            // when
            boolean result = ComparableUtils.isBetweenClosedOpen(value, lowerBound, upperBound);

            // then
            assertThat(result)
                    .as("Expected closed-open range [%s, %s) to exclude upper bound %s", lowerBound, upperBound, value)
                    .isFalse();
        }

        @Test
        @DisplayName("should handle null values and bounds safely for closed-open range")
        void betweenClosedOpen_ShouldReturnFalse_WhenAnyParameterIsNull() {
            // given

            // when & then
            assertThat(ComparableUtils.isBetweenClosedOpen(null, 10, 20))
                    .as("Value null should return false")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenClosedOpen(15, null, 20))
                    .as("Lower bound null should return false")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenClosedOpen(15, 10, null))
                    .as("Upper bound null should return false")
                    .isFalse();
        }
    }

    @Nested
    class BetweenOpenClosed {

        @Test
        @DisplayName("should match when value is within open-closed range with ordered bounds")
        void betweenOpenClosed_ShouldMatch_WhenValueIsWithinRange() {
            // given
            Integer value = 20;
            Integer lowerBound = 10;
            Integer upperBound = 20;

            // when
            boolean result = ComparableUtils.betweenOpenClosed(lowerBound, upperBound).test(value);

            // then
            assertThat(result)
                    .as("Expected value %s to be within open-closed range (%s, %s]", value, lowerBound, upperBound)
                    .isTrue();
        }

        @Test
        @DisplayName("should not match when value equals lower bound in open-closed range")
        void betweenOpenClosed_ShouldNotMatch_WhenValueEqualsLowerBound() {
            // given
            Integer value = 10;
            Integer lowerBound = 10;
            Integer upperBound = 20;

            // when
            boolean result = ComparableUtils.isBetweenOpenClosed(value, lowerBound, upperBound);

            // then
            assertThat(result)
                    .as("Expected open-closed range (%s, %s] to exclude lower bound %s", lowerBound, upperBound, value)
                    .isFalse();
        }

        @Test
        @DisplayName("should handle null values and bounds safely for open-closed range")
        void betweenOpenClosed_ShouldReturnFalse_WhenAnyParameterIsNull() {
            // given

            // when & then
            assertThat(ComparableUtils.isBetweenOpenClosed(null, 10, 20))
                    .as("Value null should return false")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenOpenClosed(15, null, 20))
                    .as("Lower bound null should return false")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenOpenClosed(15, 10, null))
                    .as("Upper bound null should return false")
                    .isFalse();
        }
    }

    @Nested
    class Clamp {

        @Test
        @DisplayName("Clamps to natural-order bounds")
        void clamp_ShouldRestrictValue_WhenBoundsAreOrderedOrReversed() {
            // given
            Integer lower = 2;
            Integer upper = 8;

            // when & then
            assertThat(ComparableUtils.clamp(1, lower, upper))
                    .as("value below bounds clamps to lower")
                    .isEqualTo(lower);
            assertThat(ComparableUtils.clamp(9, lower, upper))
                    .as("value above bounds clamps to upper")
                    .isEqualTo(upper);
            assertThat(ComparableUtils.clamp(5, upper, lower))
                    .as("reversed bounds preserve an interior value")
                    .isEqualTo(5);
            assertThat(ComparableUtils.clamp(5, lower, upper))
                    .as("interior value is unchanged")
                    .isEqualTo(5);
            assertThat(ComparableUtils.clamp(5, lower, lower))
                    .as("equal bounds clamp to that bound")
                    .isEqualTo(lower);
        }

        @Test
        @DisplayName("Supports null value and unbounded sides")
        void clamp_ShouldHandleNulls_WhenValueOrBoundIsNull() {
            // given
            Integer value = 5;

            // when & then
            assertThat(ComparableUtils.clamp(null, 1, 8))
                    .as("null input remains null")
                    .isNull();
            assertThat(ComparableUtils.clamp(value, 8, null))
                    .as("null upper bound leaves value above lower bound")
                    .isEqualTo(8);
            assertThat(ComparableUtils.clamp(value, null, 3))
                    .as("null lower bound clamps against upper bound")
                    .isEqualTo(3);
            assertThat(ComparableUtils.clamp(value, null, null))
                    .as("two unbounded sides leave value unchanged")
                    .isEqualTo(value);
        }

        @Test
        @DisplayName("Uses supplied comparator or natural ordering")
        void clamp_ShouldUseComparator_WhenComparatorIsProvided() {
            // given
            Comparator<String> reverse = Comparator.reverseOrder();

            // when & then
            assertThat(ComparableUtils.clamp("b", "a", "c", reverse))
                    .as("custom order determines range endpoints")
                    .isEqualTo("b");
            assertThat(ComparableUtils.clamp("a", "b", "c", reverse))
                    .as("custom order clamps against swapped bounds")
                    .isEqualTo("b");
            assertThat(ComparableUtils.clamp("a", "b", "c", null))
                    .as("null comparator uses natural ordering")
                    .isEqualTo("b");
        }

        @Test
        @DisplayName("Handles nulls with comparator")
        void clamp_ShouldHandleNulls_WhenComparatorIsProvided() {
            // given
            Comparator<Integer> reverse = Comparator.reverseOrder();

            // when & then
            assertThat(ComparableUtils.clamp(null, 1, 3, reverse))
                    .as("null value remains null")
                    .isNull();
            assertThat(ComparableUtils.clamp(2, 3, null, reverse))
                    .as("null bound is unbounded")
                    .isEqualTo(2);
            assertThat(ComparableUtils.clamp(2, null, 1, reverse))
                    .as("other null bound is unbounded")
                    .isEqualTo(2);
            assertThat(ComparableUtils.clamp(2, null, null, reverse))
                    .as("two null bounds leave value unchanged")
                    .isEqualTo(2);
        }
    }

    @Nested
    class EqualTo {

        @Test
        @DisplayName("Matches equal values")
        void equalTo_ShouldMatch_WhenValuesCompareEqual() {
            // given
            Predicate<Integer> predicate = ComparableUtils.equalTo(4);

            // when & then
            assertThat(predicate.test(4))
                    .as("equal value matches")
                    .isTrue();
            assertThat(predicate.test(5))
                    .as("different value does not match")
                    .isFalse();
            assertThat(predicate.test(null))
                    .as("null input does not match")
                    .isFalse();
        }
    }

    @Nested
    class GreaterThan {

        @Test
        @DisplayName("Matches values above reference")
        void greaterThan_ShouldMatch_WhenValueIsGreater() {
            // given
            Predicate<Integer> predicate = ComparableUtils.greaterThan(3);

            // when & then
            assertThat(predicate.test(4))
                    .as("greater value matches")
                    .isTrue();
            assertThat(predicate.test(3))
                    .as("equal value does not match")
                    .isFalse();
            assertThat(predicate.test(2))
                    .as("smaller value does not match")
                    .isFalse();
            assertThat(predicate.test(null))
                    .as("null tested value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class GreaterThanOrEqualTo {

        @Test
        @DisplayName("Matches values at or above reference")
        void greaterThanOrEqualTo_ShouldMatch_WhenValueMeetsThreshold() {
            // given
            Predicate<Integer> predicate = ComparableUtils.greaterThanOrEqualTo(3);

            // when & then
            assertThat(predicate.test(4))
                    .as("greater value matches")
                    .isTrue();
            assertThat(predicate.test(3))
                    .as("equal value matches")
                    .isTrue();
            assertThat(predicate.test(2))
                    .as("smaller value does not match")
                    .isFalse();
            assertThat(predicate.test(null))
                    .as("null tested value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsBetween {

        @Test
        @DisplayName("Checks inclusive unordered bounds")
        void isBetween_ShouldMatch_WhenValueIsWithinOrOnBounds() {
            // given

            // when & then
            assertThat(ComparableUtils.isBetween(2, 2, 6))
                    .as("lower endpoint is included")
                    .isTrue();
            assertThat(ComparableUtils.isBetween(6, 6, 2))
                    .as("reversed upper endpoint is included")
                    .isTrue();
            assertThat(ComparableUtils.isBetween(4, 2, 6))
                    .as("interior value matches")
                    .isTrue();
            assertThat(ComparableUtils.isBetween(7, 2, 6))
                    .as("outside value does not match")
                    .isFalse();
            assertThat(ComparableUtils.isBetween(2, 2, 2))
                    .as("equal bounds include their value")
                    .isTrue();
        }

        @Test
        @DisplayName("Rejects null values and bounds")
        void isBetween_ShouldNotMatch_WhenAnyArgumentIsNull() {
            // given

            // when & then
            assertThat(ComparableUtils.isBetween(null, 1, 3))
                    .as("null value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isBetween(2, null, 3))
                    .as("null first bound is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isBetween(2, 1, null))
                    .as("null second bound is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsBetweenExclusive {
        @Test
        @DisplayName("Checks strict unordered bounds")
        void isBetweenExclusive_ShouldMatch_WhenValueIsInsideBounds() {
            // given

            // when & then
            assertThat(ComparableUtils.isBetweenExclusive(4, 2, 6))
                    .as("interior value matches")
                    .isTrue();
            assertThat(ComparableUtils.isBetweenExclusive(4, 6, 2))
                    .as("reversed bounds match")
                    .isTrue();
            assertThat(ComparableUtils.isBetweenExclusive(2, 2, 6))
                    .as("lower endpoint is excluded")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenExclusive(6, 2, 6))
                    .as("upper endpoint is excluded")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenExclusive(2, 2, 2))
                    .as("equal bounds contain no strict interior")
                    .isFalse();
        }

        @Test
        @DisplayName("Rejects null values and bounds")
        void isBetweenExclusive_ShouldNotMatch_WhenAnyArgumentIsNull() {
            // given

            // when & then
            assertThat(ComparableUtils.isBetweenExclusive(null, 1, 3))
                    .as("null value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenExclusive(2, null, 3))
                    .as("null first bound is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isBetweenExclusive(2, 1, null))
                    .as("null second bound is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsEqualTo {

        @Test
        @DisplayName("Compares equality safely")
        void isEqualTo_ShouldMatch_WhenValuesAreEqual() {
            // given
            // when & then
            assertThat(ComparableUtils.isEqualTo(3, 3))
                    .as("equal values match")
                    .isTrue();
            assertThat(ComparableUtils.isEqualTo(3, 4))
                    .as("unequal values do not match")
                    .isFalse();
            assertThat(ComparableUtils.isEqualTo(null, 3))
                    .as("null left value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isEqualTo(3, null))
                    .as("null right value is rejected")
                    .isFalse();
        }

        @Test
        @DisplayName("Rejects incomparable values")
        @SuppressWarnings({"rawtypes", "unchecked"})
        void isEqualTo_ShouldNotMatch_WhenComparisonThrowsClassCastException() {
            // given
            Comparable integer = 1;
            Comparable text = "1";

            // when & then
            assertThat(ComparableUtils.isEqualTo(integer, text))
                    .as("incompatible types safely return false")
                    .isFalse();
        }
    }

    @Nested
    class IsGreaterThan {

        @Test
        @DisplayName("Checks strict greater-than relation")
        void isGreaterThan_ShouldMatch_WhenFirstValueIsGreater() {
            // given

            // when & then
            assertThat(ComparableUtils.isGreaterThan(4, 3))
                    .as("greater first value matches")
                    .isTrue();
            assertThat(ComparableUtils.isGreaterThan(3, 3))
                    .as("equal values do not match")
                    .isFalse();
            assertThat(ComparableUtils.isGreaterThan(2, 3))
                    .as("smaller first value does not match")
                    .isFalse();
            assertThat(ComparableUtils.isGreaterThan(null, 3))
                    .as("null first value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isGreaterThan(3, null))
                    .as("null second value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsGreaterThanOrEqualTo {

        @Test
        @DisplayName("Checks greater-than-or-equal relation")
        void isGreaterThanOrEqualTo_ShouldMatch_WhenFirstValueMeetsThreshold() {
            // given

            // when & then
            assertThat(ComparableUtils.isGreaterThanOrEqualTo(4, 3))
                    .as("greater first value matches")
                    .isTrue();
            assertThat(ComparableUtils.isGreaterThanOrEqualTo(3, 3))
                    .as("equal values match")
                    .isTrue();
            assertThat(ComparableUtils.isGreaterThanOrEqualTo(2, 3))
                    .as("smaller first value does not match")
                    .isFalse();
            assertThat(ComparableUtils.isGreaterThanOrEqualTo(null, 3))
                    .as("null first value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isGreaterThanOrEqualTo(3, null))
                    .as("null second value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsIn {
        @Test
        @DisplayName("Finds a candidate in the array")
        void isIn_ShouldMatch_WhenCandidateEqualsValue() {
            // given
            Integer[] candidates = {1, 3, 5};

            // when & then
            assertThat(ComparableUtils.isIn(3, candidates))
                    .as("present value matches")
                    .isTrue();
            assertThat(ComparableUtils.isIn(4, candidates))
                    .as("absent value does not match")
                    .isFalse();
            assertThat(ComparableUtils.isIn(3, 1, null, 3))
                    .as("null candidates are skipped")
                    .isTrue();
            assertThat(ComparableUtils.isIn(3, 1, null, 2))
                    .as("nonmatching null candidate is skipped")
                    .isFalse();
        }

        @Test
        @DisplayName("Rejects null values and empty arrays")
        void isIn_ShouldNotMatch_WhenValueOrCandidatesAreNullOrEmpty() {
            // given
            Integer[] empty = {};
            Integer[] nullCandidates = null;

            // when & then
            assertThat(ComparableUtils.isIn(null, 1, 2))
                    .as("null searched value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isIn(1, nullCandidates))
                    .as("null candidate array is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isIn(1, empty))
                    .as("empty candidate array is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsLessThan {

        @Test
        @DisplayName("Checks strict less-than relation")
        void isLessThan_ShouldMatch_WhenFirstValueIsSmaller() {
            // given

            // when & then
            assertThat(ComparableUtils.isLessThan(2, 3))
                    .as("smaller first value matches")
                    .isTrue();
            assertThat(ComparableUtils.isLessThan(3, 3))
                    .as("equal values do not match")
                    .isFalse();
            assertThat(ComparableUtils.isLessThan(4, 3))
                    .as("greater first value does not match")
                    .isFalse();
            assertThat(ComparableUtils.isLessThan(null, 3))
                    .as("null first value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isLessThan(3, null))
                    .as("null second value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsLessThanOrEqual {

        @Test
        @DisplayName("Checks less-than-or-equal relation")
        void isLessThanOrEqual_ShouldMatch_WhenFirstValueMeetsThreshold() {
            // given

            // when & then
            assertThat(ComparableUtils.isLessThanOrEqual(2, 3))
                    .as("smaller first value matches")
                    .isTrue();
            assertThat(ComparableUtils.isLessThanOrEqual(3, 3))
                    .as("equal values match")
                    .isTrue();
            assertThat(ComparableUtils.isLessThanOrEqual(4, 3))
                    .as("greater first value does not match")
                    .isFalse();
            assertThat(ComparableUtils.isLessThanOrEqual(null, 3))
                    .as("null first value is rejected")
                    .isFalse();
            assertThat(ComparableUtils.isLessThanOrEqual(3, null))
                    .as("null second value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class IsNegativeTests {

        @Test
        @DisplayName("Should return true when value is strictly negative")
        void isNegative_ShouldReturnTrue_WhenValueIsNegative() {
            // given
            Integer value = -5;

            // when
            boolean result = ComparableUtils.isNegative(value);

            // then
            assertThat(result)
                    .as("Negative value should be identified as negative")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when value is zero")
        void isNegative_ShouldReturnFalse_WhenValueIsZero() {
            // given
            Integer value = 0;

            // when
            boolean result = ComparableUtils.isNegative(value);

            // then
            assertThat(result)
                    .as("Zero should not be identified as negative")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when value is positive")
        void isNegative_ShouldReturnFalse_WhenValueIsPositive() {
            // given
            Integer value = 4;

            // when
            boolean result = ComparableUtils.isNegative(value);

            // then
            assertThat(result)
                    .as("Positive value should not be identified as negative")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when value is null")
        void isNegative_ShouldReturnFalse_WhenValueIsNull() {
            // given
            Integer value = null;

            // when
            boolean result = ComparableUtils.isNegative(value);

            // then
            assertThat(result)
                    .as("Null value should return false for negative check")
                    .isFalse();
        }
    }

    @Nested
    class IsPositiveTests {

        @Test
        @DisplayName("Should return true when value is strictly positive")
        void isPositive_ShouldReturnTrue_WhenValueIsPositive() {
            // given
            Integer value = 10;

            // when
            boolean result = ComparableUtils.isPositive(value);

            // then
            assertThat(result)
                    .as("Positive value should be identified as positive")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when value is zero")
        void isPositive_ShouldReturnFalse_WhenValueIsZero() {
            // given
            Integer value = 0;

            // when
            boolean result = ComparableUtils.isPositive(value);

            // then
            assertThat(result)
                    .as("Zero should not be identified as positive")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when value is negative")
        void isPositive_ShouldReturnFalse_WhenValueIsNegative() {
            // given
            Integer value = -3;

            // when
            boolean result = ComparableUtils.isPositive(value);

            // then
            assertThat(result)
                    .as("Negative value should not be identified as positive")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when value is null")
        void isPositive_ShouldReturnFalse_WhenValueIsNull() {
            // given
            Integer value = null;

            // when
            boolean result = ComparableUtils.isPositive(value);

            // then
            assertThat(result)
                    .as("Null value should return false for positive check")
                    .isFalse();
        }
    }

    @Nested
    class IsZeroTests {

        @Test
        @DisplayName("Should return true when value is zero number")
        void isZero_ShouldReturnTrue_WhenValueIsZero() {
            // given
            Integer value = 0;

            // when
            boolean result = ComparableUtils.isZero(value);

            // then
            assertThat(result)
                    .as("Zero value should be identified as zero")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when value is positive number")
        void isZero_ShouldReturnFalse_WhenValueIsPositive() {
            // given
            Integer value = 5;

            // when
            boolean result = ComparableUtils.isZero(value);

            // then
            assertThat(result)
                    .as("Positive value should not be zero")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when value is null")
        void isZero_ShouldReturnFalse_WhenValueIsNull() {
            // given
            Integer value = null;

            // when
            boolean result = ComparableUtils.isZero(value);

            // then
            assertThat(result)
                    .as("Null value should return false for zero check")
                    .isFalse();
        }
    }

    @Nested
    class IsNegativePredicate {

        @Test
        @DisplayName("Returns true when value is a negative integer")
        void isNegative_ShouldReturnTrue_WhenValueIsNegativeInteger() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isNegative();

            // when
            boolean result = predicate.test(-5);

            // then
            assertThat(result)
                    .as("Negative integer must be recognized as negative")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns true when value is a negative BigDecimal")
        void isNegative_ShouldReturnTrue_WhenValueIsNegativeBigDecimal() {
            // given
            Predicate<BigDecimal> predicate = ComparableUtils.isNegative();

            // when
            boolean result = predicate.test(new BigDecimal("-1.5"));

            // then
            assertThat(result)
                    .as("Negative BigDecimal must be recognized as negative")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns true when value is a negative BigInteger")
        void isNegative_ShouldReturnTrue_WhenValueIsNegativeBigInteger() {
            // given
            Predicate<BigInteger> predicate = ComparableUtils.isNegative();

            // when
            boolean result = predicate.test(new BigInteger("-10"));

            // then
            assertThat(result)
                    .as("Negative BigInteger must be recognized as negative")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns false when value is a positive integer")
        void isNegative_ShouldReturnFalse_WhenValueIsPositiveInteger() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isNegative();

            // when
            boolean result = predicate.test(5);

            // then
            assertThat(result)
                    .as("Positive integer must not be negative")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is zero")
        void isNegative_ShouldReturnFalse_WhenValueIsZero() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isNegative();

            // when
            boolean result = predicate.test(0);

            // then
            assertThat(result)
                    .as("Zero is not negative")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is null")
        void isNegative_ShouldReturnFalse_WhenValueIsNull() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isNegative();

            // when
            boolean result = predicate.test(null);

            // then
            assertThat(result)
                    .as("Null must not be considered negative")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is not a number")
        void isNegative_ShouldReturnFalse_WhenValueIsNotNumber() {
            // given
            Predicate<String> predicate = ComparableUtils.isNegative();

            // when
            boolean result = predicate.test("abc");

            // then
            assertThat(result)
                    .as("Non-number must not be considered negative")
                    .isFalse();
        }
    }

    @Nested
    class IsPositivePredicate {

        @Test
        @DisplayName("Returns true when value is a positive integer")
        void isPositive_ShouldReturnTrue_WhenValueIsPositiveInteger() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isPositive();

            // when
            boolean result = predicate.test(5);

            // then
            assertThat(result)
                    .as("Positive integer must be recognized as positive")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns true when value is a positive BigDecimal")
        void isPositive_ShouldReturnTrue_WhenValueIsPositiveBigDecimal() {
            // given
            Predicate<BigDecimal> predicate = ComparableUtils.isPositive();

            // when
            boolean result = predicate.test(new BigDecimal("1.5"));

            // then
            assertThat(result)
                    .as("Positive BigDecimal must be recognized as positive")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns true when value is a positive BigInteger")
        void isPositive_ShouldReturnTrue_WhenValueIsPositiveBigInteger() {
            // given
            Predicate<BigInteger> predicate = ComparableUtils.isPositive();

            // when
            boolean result = predicate.test(new BigInteger("10"));

            // then
            assertThat(result)
                    .as("Positive BigInteger must be recognized as positive")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns false when value is a negative integer")
        void isPositive_ShouldReturnFalse_WhenValueIsNegativeInteger() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isPositive();

            // when
            boolean result = predicate.test(-5);

            // then
            assertThat(result)
                    .as("Negative integer must not be positive")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is zero")
        void isPositive_ShouldReturnFalse_WhenValueIsZero() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isPositive();

            // when
            boolean result = predicate.test(0);

            // then
            assertThat(result)
                    .as("Zero is not positive")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is null")
        void isPositive_ShouldReturnFalse_WhenValueIsNull() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isPositive();

            // when
            boolean result = predicate.test(null);

            // then
            assertThat(result)
                    .as("Null must not be considered positive")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is not a number")
        void isPositive_ShouldReturnFalse_WhenValueIsNotNumber() {
            // given
            Predicate<String> predicate = ComparableUtils.isPositive();

            // when
            boolean result = predicate.test("abc");

            // then
            assertThat(result)
                    .as("Non-number must not be considered positive")
                    .isFalse();
        }
    }

    @Nested
    class IsZeroPredicate {

        @Test
        @DisplayName("Returns true when value is zero integer")
        void isZero_ShouldReturnTrue_WhenValueIsZeroInteger() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isZero();

            // when
            boolean result = predicate.test(0);

            // then
            assertThat(result)
                    .as("Zero integer must be recognized as zero")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns true when value is zero BigDecimal")
        void isZero_ShouldReturnTrue_WhenValueIsZeroBigDecimal() {
            // given
            Predicate<BigDecimal> predicate = ComparableUtils.isZero();

            // when
            boolean result = predicate.test(BigDecimal.ZERO);

            // then
            assertThat(result)
                    .as("Zero BigDecimal must be recognized as zero")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns true when value is zero BigInteger")
        void isZero_ShouldReturnTrue_WhenValueIsZeroBigInteger() {
            // given
            Predicate<BigInteger> predicate = ComparableUtils.isZero();

            // when
            boolean result = predicate.test(BigInteger.ZERO);

            // then
            assertThat(result)
                    .as("Zero BigInteger must be recognized as zero")
                    .isTrue();
        }

        @Test
        @DisplayName("Returns false when value is a positive integer")
        void isZero_ShouldReturnFalse_WhenValueIsPositiveInteger() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isZero();

            // when
            boolean result = predicate.test(5);

            // then
            assertThat(result)
                    .as("Positive integer is not zero")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is a negative integer")
        void isZero_ShouldReturnFalse_WhenValueIsNegativeInteger() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isZero();

            // when
            boolean result = predicate.test(-5);

            // then
            assertThat(result)
                    .as("Negative integer is not zero")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is null")
        void isZero_ShouldReturnFalse_WhenValueIsNull() {
            // given
            Predicate<Integer> predicate = ComparableUtils.isZero();

            // when
            boolean result = predicate.test(null);

            // then
            assertThat(result)
                    .as("Null must not be considered zero")
                    .isFalse();
        }

        @Test
        @DisplayName("Returns false when value is not a number")
        void isZero_ShouldReturnFalse_WhenValueIsNotNumber() {
            // given
            Predicate<String> predicate = ComparableUtils.isZero();

            // when
            boolean result = predicate.test("abc");

            // then
            assertThat(result)
                    .as("Non-number must not be considered zero")
                    .isFalse();
        }
    }

    @Nested
    class LessThan {

        @Test
        @DisplayName("Matches values below reference")
        void lessThan_ShouldMatch_WhenValueIsSmaller() {
            // given
            Predicate<Integer> predicate = ComparableUtils.lessThan(3);

            // when & then
            assertThat(predicate.test(2))
                    .as("smaller value matches")
                    .isTrue();
            assertThat(predicate.test(3))
                    .as("equal value does not match")
                    .isFalse();
            assertThat(predicate.test(4))
                    .as("greater value does not match")
                    .isFalse();
            assertThat(predicate.test(null))
                    .as("null tested value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class LessThanOrEqualTo {

        @Test
        @DisplayName("Matches values at or below reference")
        void lessThanOrEqualTo_ShouldMatch_WhenValueMeetsThreshold() {
            // given
            Predicate<Integer> predicate = ComparableUtils.lessThanOrEqualTo(3);

            // when & then
            assertThat(predicate.test(2))
                    .as("smaller value matches")
                    .isTrue();
            assertThat(predicate.test(3))
                    .as("equal value matches")
                    .isTrue();
            assertThat(predicate.test(4))
                    .as("greater value does not match")
                    .isFalse();
            assertThat(predicate.test(null))
                    .as("null tested value is rejected")
                    .isFalse();
        }
    }

    @Nested
    class Max {

        @Test
        @DisplayName("Returns the greater of two values")
        void max_ShouldReturnGreater_WhenComparingTwoValues() {
            // given
            Integer first = 2;
            Integer second = 5;

            // when & then
            assertThat(ComparableUtils.max(first, second))
                    .as("greater second value is returned")
                    .isSameAs(second);
            assertThat(ComparableUtils.max(second, first))
                    .as("greater first value is returned")
                    .isSameAs(second);
            assertThat(ComparableUtils.max(first, first))
                    .as("equal values return second argument")
                    .isSameAs(first);
            assertThat(ComparableUtils.max(null, second))
                    .as("non-null value wins over null")
                    .isSameAs(second);
            assertThat(ComparableUtils.max(first, (Integer) null))
                    .as("non-null value wins in reverse order")
                    .isSameAs(first);
            assertThat(ComparableUtils.max(null, (Integer) null))
                    .as("two nulls return null")
                    .isNull();
        }

        @Test
        @DisplayName("Finds maximum among varargs")
        void max_ShouldReturnGreatest_WhenGivenVarargs() {
            // given
            Integer[] values = {2, null, 7, 4};

            // when & then
            assertThat(ComparableUtils.max(1, values))
                    .as("greatest non-null value is returned")
                    .isEqualTo(7);
            assertThat(ComparableUtils.max(null, 2, null, 1))
                    .as("null values do not replace maximum")
                    .isEqualTo(2);
            assertThat(ComparableUtils.max((Integer) null))
                    .as("single null remains null")
                    .isNull();
            assertThat(ComparableUtils.max(3, (Integer[]) null))
                    .as("null rest returns first value")
                    .isEqualTo(3);
        }
    }

    @Nested
    class Min {

        @Test
        @DisplayName("Returns the lesser of two values")
        void min_ShouldReturnLesser_WhenComparingTwoValues() {
            // given
            Integer first = 2;
            Integer second = 5;

            // when & then
            assertThat(ComparableUtils.min(first, second))
                    .as("lesser first value is returned")
                    .isSameAs(first);
            assertThat(ComparableUtils.min(second, first))
                    .as("lesser second value is returned")
                    .isSameAs(first);
            assertThat(ComparableUtils.min(first, first))
                    .as("equal values return second argument")
                    .isSameAs(first);
            assertThat(ComparableUtils.min(null, second))
                    .as("null first value is ignored")
                    .isSameAs(second);
            assertThat(ComparableUtils.min(first, (Integer) null))
                    .as("null second value is ignored")
                    .isSameAs(first);
            assertThat(ComparableUtils.min(null, (Integer) null))
                    .as("two nulls return null")
                    .isNull();
        }

        @Test
        @DisplayName("Finds minimum among varargs")
        void min_ShouldReturnLeast_WhenGivenVarargs() {
            // given
            Integer[] values = {8, null, 3, 5};

            // when & then
            assertThat(ComparableUtils.min(9, values))
                    .as("least non-null value is returned")
                    .isEqualTo(3);
            assertThat(ComparableUtils.min(null, 2, null, 4))
                    .as("null values do not replace minimum")
                    .isEqualTo(2);
            assertThat(ComparableUtils.min((Integer) null))
                    .as("single null remains null")
                    .isNull();
            assertThat(ComparableUtils.min(3, (Integer[]) null))
                    .as("null rest returns first value")
                    .isEqualTo(3);
        }
    }
}
