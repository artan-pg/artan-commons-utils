package ir.artanpg.commons.utils.time;

import ir.artanpg.commons.utils.time.temporal.JalaliFields;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.text.ParsePosition;
import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.time.temporal.WeekFields;
import java.util.Locale;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliDayOfWeek}.
 *
 * @author Mohammad Yazdian
 */
class JalaliDayOfWeekTests {

    @Nested
    class AdjustIntoTests {

        @Test
        @DisplayName("Select matching date when applied to nowruz")
        void adjustInto_ShouldSelectMatchingDateWhenAppliedToNowruz() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.adjustInto(date);

            // then
            then(result).as("Select matching date").isEqualTo(JalaliLocalDate.of(1402, 12, 26));
        }
    }

    @Nested
    class FromTests {

        @Test
        @DisplayName("Reuse value when already converted")
        void from_ShouldReuseValueWhenAlreadyConverted() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = JalaliDayOfWeek.from(value);

            // then
            then(result).as("Reuse value").isSameAs(value);
        }

        @Test
        @DisplayName("Convert Gregorian date when epoch day is available")
        void from_ShouldConvertGregorianDateWhenEpochDayIsAvailable() {
            // given
            var date = LocalDate.of(2024, 3, 20);

            // when
            var result = JalaliDayOfWeek.from(date);

            // then
            then(result).as("Convert Gregorian date").isEqualTo(JalaliDayOfWeek.WEDNESDAY);
        }

        @Test
        @DisplayName("Throw date time exception when only time is available")
        void from_ShouldThrowDateTimeExceptionWhenOnlyTimeIsAvailable() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDayOfWeek.from(LocalTime.NOON))
                    .as("Reject input when only time is available")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliDayOfWeek from TemporalAccessor: 12:00" +
                            " of type java.time.LocalTime");
        }

        @ParameterizedTest
        @EnumSource(JalaliDayOfWeek.class)
        @DisplayName("Preserve weekday across numbering systems")
        void from_ShouldMapAllDaysWhenConvertingWeekdays(JalaliDayOfWeek day) {
            // given
            var formatter =
                    new DateTimeFormatterBuilder()
                            .appendValue(JalaliFields.DAY_OF_WEEK)
                            .toFormatter();
            var raw = formatter.parseUnresolved(formatter.format(day), new ParsePosition(0));

            // when
            var result = JalaliDayOfWeek.from(raw);

            // then
            then(result).as("Weekday mapping for %s", day).isEqualTo(day);
        }

        @Test
        @DisplayName("Map iso Saturday when only iso field was parsed")
        void from_ShouldMapIsoSaturdayWhenOnlyIsoFieldWasParsed() {
            // given
            var day = new IsoDay(DayOfWeek.SATURDAY);

            // when
            var result = JalaliDayOfWeek.from(day);

            // then
            then(result).as("Map iso Saturday").isEqualTo(JalaliDayOfWeek.SATURDAY);
        }
    }

    @Nested
    class FromIsoTests {

        @ParameterizedTest
        @EnumSource(JalaliDayOfWeek.class)
        @DisplayName("Preserve weekday across numbering systems")
        void fromIso_ShouldMapAllDaysWhenConvertingWeekdays(JalaliDayOfWeek day) {
            //give

            // when
            var result = JalaliDayOfWeek.fromIso(day.toIsoDayOfWeek());

            // then
            then(result).as("Weekday mapping for %s", day).isEqualTo(day);
        }

        @Test
        @DisplayName("Reject input when ISO weekday is null")
        void fromIso_ShouldThrowIllegalArgumentExceptionWhenInputIsNull() {
            //give

            // when & then
            //noinspection ResultOfMethodCallIgnored
            thenThrownBy(() -> JalaliDayOfWeek.fromIso(null))
                    .as("Reject input when ISO weekday is null")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The dayOfWeek cannot be null");
        }
    }

    @Nested
    class GetLongTests {

        @Test
        @DisplayName("Return standard value when reading native field")
        void getLong_ShouldReturnStandardValueWhenReadingNativeField() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.getLong(ChronoField.DAY_OF_WEEK);

            // then
            then(result).as("Return standard value").isEqualTo(6L);
        }

        @Test
        @DisplayName("Throw unsupported temporal type exception when field is unsupported")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when & then
            thenThrownBy(() -> value.getLong(ChronoField.YEAR))
                    .as("Reject input when field is unsupported")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: Year");
        }

        @Test
        @DisplayName("Use Saturday first when field is jalali")
        void getLong_ShouldUseSaturdayFirstWhenFieldIsJalali() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.getLong(JalaliFields.DAY_OF_WEEK);

            // then
            then(result).as("Use Saturday first").isEqualTo(1L);
        }

        @Test
        @DisplayName("Delegate when week starts on Sunday")
        void getLong_ShouldDelegateWhenWeekStartsOnSunday() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.getLong(WeekFields.SUNDAY_START.dayOfWeek());

            // then
            then(result).as("Delegate").isEqualTo(7L);
        }
    }

    @Nested
    class GetDisplayNameTests {

        @Test
        @DisplayName("Select localized text when locale is persian")
        void getDisplayName_ShouldSelectLocalizedTextWhenLocaleIsPersian() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;
            var locale = Locale.forLanguageTag("fa-IR");

            // when & then
            then(value.getDisplayName(TextStyle.FULL, locale))
                    .as("FULL label")
                    .isEqualTo("شنبه");
            then(value.getDisplayName(TextStyle.FULL_STANDALONE, locale))
                    .as("FULL_STANDALONE label")
                    .isEqualTo("شنبه");
            then(value.getDisplayName(TextStyle.SHORT, locale))
                    .as("SHORT label")
                    .isEqualTo("شنبه");
            then(value.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                    .as("SHORT_STANDALONE label")
                    .isEqualTo("شنبه");
            then(value.getDisplayName(TextStyle.NARROW, locale))
                    .as("NARROW label")
                    .isEqualTo("ش");
            then(value.getDisplayName(TextStyle.NARROW_STANDALONE, locale))
                    .as("NARROW_STANDALONE label")
                    .isEqualTo("ش");
        }

        @Test
        @DisplayName("Select localized text when locale is English")
        void getDisplayName_ShouldSelectLocalizedTextWhenLocaleIsEnglish() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;
            var locale = Locale.US;

            // when & then
            then(value.getDisplayName(TextStyle.FULL, locale))
                    .as("FULL label")
                    .isEqualTo("Saturday");
            then(value.getDisplayName(TextStyle.FULL_STANDALONE, locale))
                    .as("FULL_STANDALONE label")
                    .isEqualTo("Saturday");
            then(value.getDisplayName(TextStyle.SHORT, locale))
                    .as("SHORT label")
                    .isEqualTo("Sat");
            then(value.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                    .as("SHORT_STANDALONE label")
                    .isEqualTo("Sat");
            then(value.getDisplayName(TextStyle.NARROW, locale))
                    .as("NARROW label")
                    .isEqualTo("S");
            then(value.getDisplayName(TextStyle.NARROW_STANDALONE, locale))
                    .as("NARROW_STANDALONE label")
                    .isEqualTo("S");
        }
    }

    @Nested
    class GetPersianNameTests {

        @Test
        @DisplayName("Return native name when Saturday")
        void getPersianName_ShouldReturnNativeNameWhenSaturday() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.getPersianName();

            // then
            then(result).as("Return native name").isEqualTo("شنبه");
        }
    }

    @Nested
    class GetValueTests {

        @Test
        @DisplayName("Return calendar number when called")
        void getValue_ShouldReturnCalendarNumberWhenCalled() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.getValue();

            // then
            then(result).as("Return calendar number").isEqualTo(1);
        }
    }

    @Nested
    class IsSupportedTests {

        @Test
        @DisplayName("Recognize only available fields when queried")
        void isSupported_ShouldRecognizeOnlyAvailableFieldsWhenQueried() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when & then
            then(value.isSupported(ChronoField.DAY_OF_WEEK)).as("Native field").isTrue();
            then(value.isSupported(ChronoField.YEAR)).as("Year requires a date").isFalse();
            then(value.isSupported(null)).as("Null is unsupported").isFalse();
        }

        @Test
        @DisplayName("Use Saturday first when field is jalali")
        void isSupported_ShouldUseSaturdayFirstWhenFieldIsJalali() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.isSupported(JalaliFields.DAY_OF_WEEK);

            // then
            then(result).as("Use Saturday first").isTrue();
        }

        @Test
        @DisplayName("Return false when argument is null")
        void isSupported_ShouldReturnFalseWhenArgumentIsNull() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;
            TemporalField field = null;

            // when & then
            then(value.isSupported(field)).as("Null field").isFalse();
        }

        @Test
        @DisplayName("Delegate to field when field is custom")
        void isSupported_ShouldDelegateWhenFieldIsCustom() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when & then
            then(value.isSupported(WeekFields.ISO.dayOfWeek())).as("Supported custom field").isTrue();
            then(value.isSupported(JalaliFields.WEEK_OF_YEAR)).as("Unsupported custom field").isFalse();
        }
    }

    @Nested
    class MinusTests {

        @Test
        @DisplayName("Wrap around when crossing cycle")
        void minus_ShouldWrapAroundWhenCrossingCycle() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when & then
            then(value.minus(1)).as("Single step").isEqualTo(JalaliDayOfWeek.FRIDAY);
            then(value.minus(-7)).as("Negative full cycle").isSameAs(value);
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
            var result = JalaliDayOfWeek.of(1);

            // then
            then(result).as("Return constant").isEqualTo(JalaliDayOfWeek.SATURDAY);
        }

        @Test
        @DisplayName("Throw date time exception when below minimum")
        void of_ShouldThrowDateTimeExceptionWhenBelowMinimum() {
            //give

            // when & then
            //noinspection ResultOfMethodCallIgnored
            thenThrownBy(() -> JalaliDayOfWeek.of(0))
                    .as("Reject input when below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfWeek: 0");
        }

        @Test
        @DisplayName("Throw date time exception when above maximum")
        void of_ShouldThrowDateTimeExceptionWhenAboveMaximum() {
            //give

            // when & then
            //noinspection ResultOfMethodCallIgnored
            thenThrownBy(() -> JalaliDayOfWeek.of(8))
                    .as("Reject input when above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfWeek: 8");
        }
    }

    @Nested
    class PlusTests {

        @Test
        @DisplayName("Wrap around when crossing cycle")
        void plus_ShouldWrapAroundWhenCrossingCycle() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when & then
            then(value.plus(1)).as("Single step").isEqualTo(JalaliDayOfWeek.SUNDAY);
            then(value.plus(-7)).as("Negative full cycle").isSameAs(value);
            then(value.plus(Long.MIN_VALUE).minus(Long.MIN_VALUE)).as("Extreme amount is reversible").isSameAs(value);
        }
    }

    @Nested
    class QueryTests {

        @Test
        @DisplayName("Expose precision and delegate when queried")
        void query_ShouldExposePrecisionAndDelegateWhenQueried() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when & then
            then(value.query(TemporalQueries.precision())).as("Smallest supported unit").isEqualTo(ChronoUnit.DAYS);
            then(value.query(TemporalQueries.chronology())).as("Calendar identity").isNull();
            then(value.query(TemporalQueries.zone())).as("No zone on an enum").isNull();
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Return valid interval when field is native")
        void range_ShouldReturnValidIntervalWhenFieldIsNative() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.range(ChronoField.DAY_OF_WEEK);

            // then
            then(result).as("Return valid interval").isEqualTo(ValueRange.of(1, 7));
        }

        @Test
        @DisplayName("Use Saturday first when field is jalali")
        void range_ShouldUseSaturdayFirstWhenFieldIsJalali() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.range(JalaliFields.DAY_OF_WEEK);

            // then
            then(result).as("Use Saturday first").isEqualTo(ValueRange.of(1, 7));
        }

        @Test
        @DisplayName("Delegate when week starts on Sunday")
        void range_ShouldDelegateWhenWeekStartsOnSunday() {
            // given
            var value = JalaliDayOfWeek.SATURDAY;

            // when
            var result = value.range(WeekFields.SUNDAY_START.dayOfWeek());

            // then
            then(result).as("Delegate").isEqualTo(ValueRange.of(1, 7));
        }
    }

    @Nested
    class ToIsoDayOfWeekTests {

        @ParameterizedTest
        @EnumSource(JalaliDayOfWeek.class)
        @DisplayName("Preserve weekday across numbering systems")
        void toIsoDayOfWeek_ShouldMapAllDaysWhenConvertingWeekdays(JalaliDayOfWeek day) {
            //give

            // when
            var result = day.toIsoDayOfWeek();

            // then
            then(result).as("Weekday mapping for %s", day).isEqualTo(DayOfWeek.SATURDAY.plus(day.ordinal()));
        }
    }

    // -------------------------------------------------------------------------
    // Helpers and test doubles
    // -------------------------------------------------------------------------

    private record IsoDay(DayOfWeek day) implements TemporalAccessor {

        @Override
        public boolean isSupported(TemporalField field) {
            return field == ChronoField.DAY_OF_WEEK;
        }

        @Override
        public long getLong(TemporalField field) {
            return day.getLong(field);
        }
    }
}
