package ir.artanpg.commons.utils.time;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link JalaliPeriod}.
 *
 * @author Mohammad Yazdian
 */
class JalaliPeriodTests {

    @Nested
    class OfTests {

        @Test
        @DisplayName("Reuse zero when all components are zero")
        void of_ShouldReuseZeroWhenAllComponentsAreZero() {
            //give

            // when
            var result = JalaliPeriod.of(0, 0, 0);

            // then
            then(result).as("Reuse zero").isSameAs(JalaliPeriod.ZERO);
        }
    }

    @Nested
    class OfYearsTests {

        @Test
        @DisplayName("Keep sign when negative")
        void ofYears_ShouldKeepSignWhenNegative() {
            //give

            // when
            var result = JalaliPeriod.ofYears(-2);

            // then
            then(result).as("Keep sign").isEqualTo(JalaliPeriod.of(-2, 0, 0));
        }
    }

    @Nested
    class OfMonthsTests {

        @Test
        @DisplayName("Keep sign when negative")
        void ofMonths_ShouldKeepSignWhenNegative() {
            //give

            // when
            var result = JalaliPeriod.ofMonths(-2);

            // then
            then(result).as("Keep sign").isEqualTo(JalaliPeriod.of(0, -2, 0));
        }
    }

    @Nested
    class OfWeeksTests {

        @Test
        @DisplayName("Convert weeks when negative")
        void ofWeeks_ShouldConvertWeeksWhenNegative() {
            //give

            // when
            var result = JalaliPeriod.ofWeeks(-3);

            // then
            then(result).as("Convert weeks").isEqualTo(JalaliPeriod.ofDays(-21));
        }

        @Test
        @DisplayName("Reject input when product overflows")
        void ofWeeks_ShouldThrowArithmeticExceptionWhenProductOverflows() {
            //give

            // when & then
            thenThrownBy(() -> JalaliPeriod.ofWeeks(Integer.MAX_VALUE))
                    .as("Reject input when product overflows")
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("integer overflow");
        }
    }

    @Nested
    class OfDaysTests {

        @Test
        @DisplayName("Keep sign when negative")
        void ofDays_ShouldKeepSignWhenNegative() {
            //give

            // when
            var result = JalaliPeriod.ofDays(-2);

            // then
            then(result).as("Keep sign").isEqualTo(JalaliPeriod.of(0, 0, -2));
        }
    }

    @Nested
    class BetweenTests {

        @Test
        @DisplayName("Count one day when crossing nowruz")
        void between_ShouldCountOneDayWhenCrossingNowruz() {
            // given
            var start = JalaliLocalDate.of(1402, 12, 29);
            var end = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliPeriod.between(start, end);

            // then
            then(result).as("Count one day").isEqualTo(JalaliPeriod.ofDays(1));
        }

        @Test
        @DisplayName("Rebuild dates when spanning month ends")
        void between_ShouldRebuildDatesWhenSpanningMonthEnds() {
            // given
            var first = JalaliLocalDate.of(1399, 12, 30);

            // when & then
            for (int year = 1; year <= 3177; year++) {
                for (var month : JalaliMonth.values()) {
                    var last = JalaliLocalDate.of(year, month, month.length(JalaliLocalDate.isLeapYear(year)));
                    var forward = JalaliPeriod.between(first, last);
                    var backward = JalaliPeriod.between(last, first);

                    then(first.plus(forward)).as("Forward to %s", last).isEqualTo(last);
                    then(last.plus(backward)).as("Backward from %s", last).isEqualTo(first);
                }
            }
        }
    }

    @Nested
    class GetYearsTests {

        @Test
        @DisplayName("Return years when period is mixed")
        void getYears_ShouldReturnYearsWhenPeriodIsMixed() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.getYears();

            // then
            then(result).as("Return years").isEqualTo(1);
        }
    }

    @Nested
    class GetMonthsTests {

        @Test
        @DisplayName("Return months when period is mixed")
        void getMonths_ShouldReturnMonthsWhenPeriodIsMixed() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.getMonths();

            // then
            then(result).as("Return months").isEqualTo(2);
        }
    }

    @Nested
    class GetDaysTests {

        @Test
        @DisplayName("Return days when period is mixed")
        void getDays_ShouldReturnDaysWhenPeriodIsMixed() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.getDays();

            // then
            then(result).as("Return days").isEqualTo(3);
        }
    }

    @Nested
    class GetTests {

        @Test
        @DisplayName("Return components when units supported")
        void get_ShouldReturnComponentsWhenUnitsSupported() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            then(value.get(ChronoUnit.YEARS)).as("YEARS component").isEqualTo(1L);
            then(value.get(ChronoUnit.MONTHS)).as("MONTHS component").isEqualTo(2L);
            then(value.get(ChronoUnit.DAYS)).as("DAYS component").isEqualTo(3L);
        }

        @Test
        @DisplayName("Reject input when unit is weeks")
        void get_ShouldThrowUnsupportedTemporalTypeExceptionWhenUnitIsWeeks() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            thenThrownBy(() -> value.get(ChronoUnit.WEEKS))
                    .as("Reject input when unit is weeks")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Weeks");
        }
    }

    @Nested
    class GetUnitsTests {

        @Test
        @DisplayName("Order largest first when called")
        void getUnits_ShouldOrderLargestFirstWhenCalled() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.getUnits();

            // then
            then(result).as("Order largest first")
                    .containsExactly(ChronoUnit.YEARS, ChronoUnit.MONTHS, ChronoUnit.DAYS);
        }
    }

    @Nested
    class GetChronologyTests {

        @Test
        @DisplayName("Return jalali when called")
        void getChronology_ShouldReturnJalaliWhenCalled() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.getChronology();

            // then
            then(result).as("Return jalali").isEqualTo(JalaliChronology.INSTANCE);
        }
    }

    @Nested
    class IsZeroTests {

        @Test
        @DisplayName("Check each component when months cancel years")
        void isZero_ShouldCheckEachComponentWhenMonthsCancelYears() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            then(JalaliPeriod.ZERO.isZero()).as("Empty period").isTrue();
            then(value.isZero()).as("Positive period").isFalse();
            then(JalaliPeriod.of(1, -12, 0).isZero()).as("Unnormalized components").isFalse();
        }
    }

    @Nested
    class IsNegativeTests {

        @Test
        @DisplayName("Detect any negative part when signs differ")
        void isNegative_ShouldDetectAnyNegativePartWhenSignsDiffer() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            then(value.isNegative()).as("Positive components").isFalse();
            then(JalaliPeriod.ofYears(-1).isNegative()).as("Years below zero").isTrue();
            then(JalaliPeriod.ofMonths(-1).isNegative()).as("Months below zero").isTrue();
            then(JalaliPeriod.ofDays(-1).isNegative()).as("Days below zero").isTrue();
        }
    }

    @Nested
    class PlusTests {

        @Test
        @DisplayName("Combine components when calendars match")
        void plus_ShouldCombineComponentsWhenCalendarsMatch() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.plus(value);

            // then
            then(result).as("Combine components").isEqualTo(JalaliPeriod.of(2, 4, 6));
        }

        @Test
        @DisplayName("Reject input when amount is iso")
        void plus_ShouldThrowDateTimeExceptionWhenAmountIsIso() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            thenThrownBy(() -> value.plus(Period.ofDays(1)))
                    .as("Reject input when amount is iso")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to add amount: P1D; only JalaliPeriod is supported");
        }
    }

    @Nested
    class MinusTests {

        @Test
        @DisplayName("Combine components when calendars match")
        void minus_ShouldCombineComponentsWhenCalendarsMatch() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.minus(value);

            // then
            then(result).as("Combine components").isEqualTo(JalaliPeriod.of(0, 0, 0));
        }

        @Test
        @DisplayName("Reject input when amount is iso")
        void minus_ShouldThrowDateTimeExceptionWhenAmountIsIso() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            thenThrownBy(() -> value.minus(Period.ofDays(1)))
                    .as("Reject input when amount is iso")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to subtract amount: P1D; only JalaliPeriod is supported");
        }
    }

    @Nested
    class MultipliedByTests {

        @Test
        @DisplayName("Scale components when multiplier changes")
        void multipliedBy_ShouldScaleComponentsWhenMultiplierChanges() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            then(value.multipliedBy(0)).as("Multiply by zero").isEqualTo(JalaliPeriod.ZERO);
            then(value.multipliedBy(1)).as("Identity").isSameAs(value);
            then(value.multipliedBy(-2)).as("Negative multiplier").isEqualTo(JalaliPeriod.of(-2, -4, -6));
            then(JalaliPeriod.ZERO.multipliedBy(2)).as("Zero stays zero").isEqualTo(JalaliPeriod.ZERO);
        }
    }

    @Nested
    class NormalizedTests {

        @Test
        @DisplayName("Carry months when signs differ")
        void normalized_ShouldCarryMonthsWhenSignsDiffer() {
            //give

            // when
            var result = JalaliPeriod.of(1, -26, 7).normalized();

            // then
            then(result).as("Carry months").isEqualTo(JalaliPeriod.of(-1, -2, 7));
        }

        @Test
        @DisplayName("Normalize large years without int overflow")
        void normalized_ShouldNormalizeLargeYearsWhenResultFitsInInt() {
            // given
            var period = JalaliPeriod.ofYears(Integer.MAX_VALUE);

            // when
            var result = period.normalized();

            // then
            then(result).as("Normalized large years").isEqualTo(period);
        }
    }

    @Nested
    class AddToTests {

        @Test
        @DisplayName("Apply only nonzero components when adjusting date")
        void addTo_ShouldApplyOnlyNonzeroComponentsWhenAdjustingDate() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(JalaliPeriod.ofYears(1).addTo(date))
                    .as("Whole year")
                    .isEqualTo(JalaliLocalDate.of(1404, 1, 1));
            then(JalaliPeriod.of(1, -12, 0).addTo(date))
                    .as("Months cancel")
                    .isEqualTo(date);
            then(JalaliPeriod.ZERO.addTo(date))
                    .as("Zero amount")
                    .isEqualTo(date);
            then(JalaliPeriod.of(1, 1, 1).addTo(date))
                    .as("Months before days")
                    .isEqualTo(JalaliLocalDate.of(1404, 2, 2));
        }

        @Test
        @DisplayName("Reject input when target is iso")
        void addTo_ShouldThrowDateTimeExceptionWhenTargetIsIso() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            thenThrownBy(() -> value.addTo(LocalDate.EPOCH))
                    .as("Reject input when target is iso")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("JalaliPeriod requires Jalali chronology; found: ISO");
        }

        @Test
        @DisplayName("Preserve wall time when intermediate date hits gap")
        void addTo_ShouldPreserveWallTimeWhenIntermediateDateHitsGap() {
            // given
            var zone = ZoneId.of("America/New_York");
            var start = JalaliLocalDateTime.of(1402, 11, 20, 2, 30).atZone(zone);
            var expected = JalaliLocalDateTime.of(1402, 12, 21, 2, 30).atZone(zone);
            var period = JalaliPeriod.of(0, 1, 1);

            // when & then
            then(period.addTo(start))
                    .as("Direct adjustment")
                    .isEqualTo(expected);
            then(start.plus(period))
                    .as("Zoned adjustment")
                    .isEqualTo(expected);
            then(JalaliPeriod.ofMonths(1).addTo(start))
                    .as("Gap at destination")
                    .isEqualTo(JalaliLocalDateTime.of(1402, 12, 20, 3, 30).atZone(zone));
        }
    }

    @Nested
    class SubtractFromTests {

        @Test
        @DisplayName("Apply only nonzero components when adjusting date")
        void subtractFrom_ShouldApplyOnlyNonzeroComponentsWhenAdjustingDate() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(JalaliPeriod.ofYears(1).subtractFrom(date))
                    .as("Whole year")
                    .isEqualTo(JalaliLocalDate.of(1402, 1, 1));
            then(JalaliPeriod.of(1, -12, 0).subtractFrom(date))
                    .as("Months cancel")
                    .isEqualTo(date);
            then(JalaliPeriod.ZERO.subtractFrom(date))
                    .as("Zero amount")
                    .isEqualTo(date);
            then(JalaliPeriod.of(1, 1, 1).subtractFrom(date))
                    .as("Months before days")
                    .isEqualTo(JalaliLocalDate.of(1401, 11, 30));
        }

        @Test
        @DisplayName("Reject input when target is iso")
        void subtractFrom_ShouldThrowDateTimeExceptionWhenTargetIsIso() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            thenThrownBy(() -> value.subtractFrom(LocalDate.EPOCH))
                    .as("Reject input when target is iso")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("JalaliPeriod requires Jalali chronology; found: ISO");
        }

        @Test
        @DisplayName("Preserve wall time when intermediate date hits gap")
        void subtractFrom_ShouldPreserveWallTimeWhenIntermediateDateHitsGap() {
            // given
            var zone = ZoneId.of("America/New_York");
            var start = JalaliLocalDateTime.of(1403, 1, 20, 2, 30).atZone(zone);
            var expected = JalaliLocalDateTime.of(1402, 12, 19, 2, 30).atZone(zone);
            var period = JalaliPeriod.of(0, 1, 1);

            // when & then
            then(period.subtractFrom(start))
                    .as("Direct adjustment")
                    .isEqualTo(expected);
            then(start.minus(period))
                    .as("Zoned adjustment")
                    .isEqualTo(expected);
            then(JalaliPeriod.ofMonths(1).subtractFrom(start))
                    .as("Gap at destination")
                    .isEqualTo(JalaliLocalDateTime.of(1402, 12, 20, 3, 30).atZone(zone));
        }
    }

    @Nested
    class EqualsTests {

        @SuppressWarnings({"EqualsWithItself", "EqualsBetweenInconvertibleTypes"})
        @Test
        @DisplayName("Compare components when values differ")
        void equals_ShouldCompareComponentsWhenValuesDiffer() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when & then
            then(value.equals(value)).as("Reflexivity").isTrue();
            then(value.equals("other")).as("Different type").isFalse();
            then(value.equals(JalaliPeriod.of(0, 2, 3))).as("Different component 1").isFalse();
            then(value.equals(JalaliPeriod.of(1, 0, 3))).as("Different component 2").isFalse();
            then(value.equals(JalaliPeriod.of(1, 2, 0))).as("Different component 3").isFalse();
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Match when values are equal")
        void hashCode_ShouldMatchWhenValuesAreEqual() {
            // given
            var value = JalaliPeriod.of(1, 2, 3);
            var copy = JalaliPeriod.of(1, 2, 3);

            // when
            var result = value.hashCode();

            // then
            then(result).as("Match").isEqualTo(copy.hashCode());
        }
    }

    @Nested
    class ToStringTests {

        @Test
        @DisplayName("Render canonical text when value is defined")
        void toString_ShouldRenderCanonicalTextWhenValueIsDefined() {
            // given
            var value = JalaliPeriod.of(1, -2, 3);

            // when
            var result = value.toString();

            // then
            then(result).as("Render canonical text").isEqualTo("P1Y-2M3D");
        }

        @Test
        @DisplayName("Omit zero components when period is sparse")
        void toString_ShouldOmitZeroComponentsWhenPeriodIsSparse() {
            //give

            // when & then
            then(JalaliPeriod.ofDays(0).toString()).as("Zero duration").isEqualTo("P0D");
            then(JalaliPeriod.ofDays(2).toString()).as("Days only").isEqualTo("P2D");
            then(JalaliPeriod.ofMonths(2).toString()).as("Months only").isEqualTo("P2M");
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliPeriod.of(1, 2, 3);

            // when
            var result = roundTrip(value);

            // then
            then(result).as("Preserve value").isEqualTo(value);
        }
    }

    @Nested
    class ReadObjectTests {

        @Test
        @DisplayName("Reject input when stream bypasses serialization proxy")
        void readObject_ShouldThrowInvalidObjectExceptionWhenStreamBypassesSerializationProxy() {
            // given
            var type = JalaliPeriod.class;

            // when & then
            thenThrownBy(() -> SerializationStreams.readDirectly(type))
                    .as("Reject input when stream bypasses serialization proxy")
                    .isInstanceOf(InvalidObjectException.class)
                    .hasMessage("Deserialization via serialization delegate");
        }
    }

    // -------------------------------------------------------------------------
    // Helpers and test doubles
    // -------------------------------------------------------------------------

    private static Object roundTrip(Object value) throws IOException, ClassNotFoundException {
        var buffer = new ByteArrayOutputStream();
        try (var output = new ObjectOutputStream(buffer)) {
            output.writeObject(value);
        }
        try (var input = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            return input.readObject();
        }
    }
}
