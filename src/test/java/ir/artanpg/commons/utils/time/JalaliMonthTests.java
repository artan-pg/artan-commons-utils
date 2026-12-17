package ir.artanpg.commons.utils.time;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import ir.artanpg.commons.utils.time.temporal.JalaliFields;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link JalaliMonth}.
 *
 * @author Mohammad Yazdian
 */
class JalaliMonthTests {

    @Nested
    class AdjustIntoTests {

        @Test
        @DisplayName("Select matching date when applied to nowruz")
        void adjustInto_ShouldSelectMatchingDateWhenAppliedToNowruz() {
            // given
            var value = JalaliMonth.ESFAND;
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.adjustInto(date);

            // then
            then(result).as("Select matching date").isEqualTo(JalaliLocalDate.of(1403, 12, 1));
        }

        @Test
        @DisplayName("Throw date time exception when target is iso")
        void adjustInto_ShouldThrowDateTimeExceptionWhenTargetIsIso() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            thenThrownBy(() -> value.adjustInto(LocalDate.EPOCH))
                    .as("Reject input when target is iso")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Adjustment is only supported on the Jalali chronology");
        }
    }

    @Nested
    class DaysToFirstOfMonthTests {

        @Test
        @DisplayName("Return calendar value when month is esfand")
        void daysToFirstOfMonth_ShouldReturnCalendarValueWhenMonthIsEsfand() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.daysToFirstOfMonth();

            // then
            then(result).as("Return calendar value").isEqualTo(336);
        }
    }

    @Nested
    class FirstDayOfYearTests {

        @Test
        @DisplayName("Return calendar value when month is esfand")
        void firstDayOfYear_ShouldReturnCalendarValueWhenMonthIsEsfand() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.firstDayOfYear(true);

            // then
            then(result).as("Return calendar value").isEqualTo(337);
        }
    }

    @Nested
    class FirstMonthOfQuarterTests {

        @Test
        @DisplayName("Return calendar value when month is esfand")
        void firstMonthOfQuarter_ShouldReturnCalendarValueWhenMonthIsEsfand() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.firstMonthOfQuarter();

            // then
            then(result).as("Return calendar value").isEqualTo(JalaliMonth.DEY);
        }
    }

    @Nested
    class FromTests {

        @Test
        @DisplayName("Reuse value when already converted")
        void from_ShouldReuseValueWhenAlreadyConverted() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = JalaliMonth.from(value);

            // then
            then(result).as("Reuse value").isSameAs(value);
        }

        @Test
        @DisplayName("Convert Gregorian date when epoch day is available")
        void from_ShouldConvertGregorianDateWhenEpochDayIsAvailable() {
            // given
            var date = LocalDate.of(2024, 3, 20);

            // when
            var result = JalaliMonth.from(date);

            // then
            then(result).as("Convert Gregorian date").isEqualTo(JalaliMonth.FARVARDIN);
        }

        @Test
        @DisplayName("Throw date time exception when only time is available")
        void from_ShouldThrowDateTimeExceptionWhenOnlyTimeIsAvailable() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonth.from(LocalTime.NOON))
                    .as("Reject input when only time is available")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliMonth from TemporalAccessor: 12:00 of " +
                            "type java.time.LocalTime");
        }

        @Test
        @DisplayName("Read month when source is jalali")
        void from_ShouldReadMonthWhenSourceIsJalali() {
            // given
            var date = JalaliLocalDate.of(1403, 6, 31);

            // when
            var result = JalaliMonth.from(date);

            // then
            then(result).as("Read month").isEqualTo(JalaliMonth.SHAHRIVAR);
        }
    }

    @Nested
    class GetTests {

        @Test
        @DisplayName("Return calendar value when month is esfand")
        void get_ShouldReturnCalendarValueWhenMonthIsEsfand() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.get(ChronoField.MONTH_OF_YEAR);

            // then
            then(result).as("Return calendar value").isEqualTo(12);
        }

        @Test
        @DisplayName("Delegate when field is quarter")
        void get_ShouldDelegateWhenFieldIsQuarter() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.get(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isEqualTo(4);
        }
    }

    @Nested
    class GetDisplayNameTests {

        @Test
        @DisplayName("Select localized text when locale is persian")
        void getDisplayName_ShouldSelectLocalizedTextWhenLocaleIsPersian() {
            // given
            var value = JalaliMonth.ESFAND;
            var locale = Locale.forLanguageTag("fa-IR");

            // when & then
            then(value.getDisplayName(TextStyle.FULL, locale))
                    .as("FULL label")
                    .isEqualTo("اسفند");
            then(value.getDisplayName(TextStyle.FULL_STANDALONE, locale))
                    .as("FULL_STANDALONE label")
                    .isEqualTo("اسفند");
            then(value.getDisplayName(TextStyle.SHORT, locale))
                    .as("SHORT label")
                    .isEqualTo("اسف");
            then(value.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                    .as("SHORT_STANDALONE label")
                    .isEqualTo("اسف");
            then(value.getDisplayName(TextStyle.NARROW, locale))
                    .as("NARROW label")
                    .isEqualTo("ا");
            then(value.getDisplayName(TextStyle.NARROW_STANDALONE, locale))
                    .as("NARROW_STANDALONE label")
                    .isEqualTo("ا");
        }

        @Test
        @DisplayName("Select localized text when locale is English")
        void getDisplayName_ShouldSelectLocalizedTextWhenLocaleIsEnglish() {
            // given
            var value = JalaliMonth.ESFAND;
            var locale = Locale.US;

            // when & then
            then(value.getDisplayName(TextStyle.FULL, locale))
                    .as("FULL label")
                    .isEqualTo("Esfand");
            then(value.getDisplayName(TextStyle.FULL_STANDALONE, locale))
                    .as("FULL_STANDALONE label")
                    .isEqualTo("Esfand");
            then(value.getDisplayName(TextStyle.SHORT, locale))
                    .as("SHORT label")
                    .isEqualTo("Esf");
            then(value.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                    .as("SHORT_STANDALONE label")
                    .isEqualTo("Esf");
            then(value.getDisplayName(TextStyle.NARROW, locale))
                    .as("NARROW label")
                    .isEqualTo("E");
            then(value.getDisplayName(TextStyle.NARROW_STANDALONE, locale))
                    .as("NARROW_STANDALONE label")
                    .isEqualTo("E");
        }
    }

    @Nested
    class GetLongTests {

        @Test
        @DisplayName("Return standard value when reading native field")
        void getLong_ShouldReturnStandardValueWhenReadingNativeField() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.getLong(ChronoField.MONTH_OF_YEAR);

            // then
            then(result).as("Return standard value").isEqualTo(12L);
        }

        @Test
        @DisplayName("Throw unsupported temporal type exception when field is unsupported")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            thenThrownBy(() -> value.getLong(ChronoField.YEAR))
                    .as("Reject input when field is unsupported")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: Year");
        }

        @Test
        @DisplayName("Delegate when field is quarter")
        void getLong_ShouldDelegateWhenFieldIsQuarter() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.getLong(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isEqualTo(4L);
        }
    }

    @Nested
    class GetValueTests {

        @Test
        @DisplayName("Return calendar number when called")
        void getValue_ShouldReturnCalendarNumberWhenCalled() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.getValue();

            // then
            then(result).as("Return calendar number").isEqualTo(12);
        }
    }

    @Nested
    class IsSupportedTests {

        @Test
        @DisplayName("Recognize only available fields when queried")
        void isSupported_ShouldRecognizeOnlyAvailableFieldsWhenQueried() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            then(value.isSupported(ChronoField.MONTH_OF_YEAR)).as("Native field").isTrue();
            then(value.isSupported(ChronoField.YEAR)).as("Year requires a date").isFalse();
            then(value.isSupported(null)).as("Null is unsupported").isFalse();
        }

        @Test
        @DisplayName("Delegate when field is quarter")
        void isSupported_ShouldDelegateWhenFieldIsQuarter() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.isSupported(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isTrue();
        }

        @Test
        @DisplayName("Return false when argument is null")
        void isSupported_ShouldReturnFalseWhenArgumentIsNull() {
            // given
            var value = JalaliMonth.ESFAND;
            TemporalField field = null;

            // when & then
            then(value.isSupported(field)).as("Null field").isFalse();
        }

        @Test
        @DisplayName("Return false when custom field is unsupported")
        void isSupported_ShouldReturnFalseWhenCustomFieldIsUnsupported() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            then(value.isSupported(JalaliFields.DAY_OF_QUARTER)).as("Unsupported custom field").isFalse();
        }
    }

    @Nested
    class LengthTests {

        @Test
        @DisplayName("Distinguish seasons when leap status changes")
        void length_ShouldDistinguishSeasonsWhenLeapStatusChanges() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            then(value.length(false)).as("Common Esfand").isEqualTo(29);
            then(value.length(true)).as("Leap Esfand").isEqualTo(30);
            then(JalaliMonth.TIR.length(false)).as("Summer month").isEqualTo(31);
            then(JalaliMonth.MEHR.length(true)).as("Autumn month").isEqualTo(30);
        }
    }

    @Nested
    class MaxLengthTests {

        @Test
        @DisplayName("Return calendar value when month is esfand")
        void maxLength_ShouldReturnCalendarValueWhenMonthIsEsfand() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.maxLength();

            // then
            then(result).as("Return calendar value").isEqualTo(30);
        }
    }

    @Nested
    class MinLengthTests {

        @Test
        @DisplayName("Return calendar value when month is esfand")
        void minLength_ShouldReturnCalendarValueWhenMonthIsEsfand() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.minLength();

            // then
            then(result).as("Return calendar value").isEqualTo(29);
        }
    }

    @Nested
    class MinusTests {

        @Test
        @DisplayName("Wrap around when crossing cycle")
        void minus_ShouldWrapAroundWhenCrossingCycle() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            then(value.minus(1)).as("Single step").isEqualTo(JalaliMonth.BAHMAN);
            then(value.minus(-12)).as("Negative full cycle").isSameAs(value);
            then(value.minus(Long.MIN_VALUE).plus(Long.MIN_VALUE)).as("Extreme amount is reversible").isSameAs(value);
        }
    }

    @Nested
    class OfTests {

        @Test
        @DisplayName("Return constant when number is valid")
        void of_ShouldReturnConstantWhenNumberIsValid() {
            //give

            // when
            var result = JalaliMonth.of(12);

            // then
            then(result).as("Return constant").isEqualTo(JalaliMonth.ESFAND);
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Throw date time exception when below minimum")
        void of_ShouldThrowDateTimeExceptionWhenBelowMinimum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonth.of(0))
                    .as("Reject input when below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear: 0");
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Throw date time exception when above maximum")
        void of_ShouldThrowDateTimeExceptionWhenAboveMaximum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonth.of(13))
                    .as("Reject input when above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear: 13");
        }
    }

    @Nested
    class PlusTests {

        @Test
        @DisplayName("Wrap around when crossing cycle")
        void plus_ShouldWrapAroundWhenCrossingCycle() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            then(value.plus(1)).as("Single step").isEqualTo(JalaliMonth.FARVARDIN);
            then(value.plus(-12)).as("Negative full cycle").isSameAs(value);
            then(value.plus(Long.MIN_VALUE).minus(Long.MIN_VALUE)).as("Extreme amount is reversible").isSameAs(value);
        }
    }

    @Nested
    class QueryTests {

        @Test
        @DisplayName("Expose precision and delegate when queried")
        void query_ShouldExposePrecisionAndDelegateWhenQueried() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            then(value.query(TemporalQueries.precision()))
                    .as("Smallest supported unit")
                    .isEqualTo(ChronoUnit.MONTHS);
            then(value.query(TemporalQueries.chronology()))
                    .as("Calendar identity")
                    .isEqualTo(JalaliChronology.INSTANCE);
            then(value.query(TemporalQueries.zone()))
                    .as("No zone on an enum")
                    .isNull();
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Return valid interval when field is native")
        void range_ShouldReturnValidIntervalWhenFieldIsNative() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.range(ChronoField.MONTH_OF_YEAR);

            // then
            then(result).as("Return valid interval").isEqualTo(ValueRange.of(1, 12));
        }

        @Test
        @DisplayName("Delegate when field is quarter")
        void range_ShouldDelegateWhenFieldIsQuarter() {
            // given
            var value = JalaliMonth.ESFAND;

            // when
            var result = value.range(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isEqualTo(ValueRange.of(1, 4));
        }

        @Test
        @DisplayName("Throw unsupported temporal type exception when field is unsupported")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliMonth.ESFAND;

            // when & then
            thenThrownBy(() -> value.range(ChronoField.YEAR))
                    .as("Reject input when field is unsupported")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: Year");
        }
    }
}
