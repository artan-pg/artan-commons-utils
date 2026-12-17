package ir.artanpg.commons.utils.time;

import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import ir.artanpg.commons.utils.time.temporal.JalaliFields;
import ir.artanpg.commons.utils.time.temporal.JalaliUnits;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.text.ParsePosition;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Year;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliYear}.
 *
 * @author Mohammad Yazdian
 */
class JalaliYearTests {

    @Nested
    class NowTests {

        @Test
        @DisplayName("Use clock zone when instant precedes nowruz")
        void now_ShouldUseClockZoneWhenInstantPrecedesNowruz() {
            // given
            var zone = ZoneId.of("Asia/Tehran");
            var clock = Clock.fixed(Instant.parse("2024-03-19T21:00:00Z"), zone);

            // when
            var result = JalaliYear.now(clock);

            // then
            then(result).as("Use clock zone").isEqualTo(JalaliYear.of(1403));
        }

        @Test
        @DisplayName("Read current value when using system zone")
        void now_ShouldReadCurrentValueWhenUsingSystemZone() {
            // given
            var zone = ZoneId.systemDefault();
            var before = JalaliLocalDate.now(zone).getYear();

            // when
            var result = JalaliYear.now().getValue();

            // then
            var after = JalaliLocalDate.now(zone).getYear();
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }

        @Test
        @DisplayName("Read current value when using utc")
        void now_ShouldReadCurrentValueWhenUsingUtc() {
            // given
            var zone = ZoneOffset.UTC;
            var before = JalaliLocalDate.now(zone).getYear();

            // when
            var result = JalaliYear.now(zone).getValue();

            // then
            var after = JalaliLocalDate.now(zone).getYear();
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }
    }

    @Nested
    class OfTests {

        @Test
        @DisplayName("Accept maximum year when input is valid")
        void of_ShouldAcceptMaximumYearWhenInputIsValid() {
            //give

            // when
            var result = JalaliYear.of(3177).getValue();

            // then
            then(result).as("Accept maximum year").isEqualTo(3177);
        }

        @Test
        @DisplayName("Reject input when below minimum")
        void of_ShouldThrowDateTimeExceptionWhenBelowMinimum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYear.of(0))
                    .as("Reject input when below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year: 0");
        }

        @Test
        @DisplayName("Reject input when above maximum")
        void of_ShouldThrowDateTimeExceptionWhenAboveMaximum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYear.of(3178))
                    .as("Reject input when above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year: 3178");
        }
    }

    @Nested
    class FromTests {

        @Test
        @DisplayName("Reuse year when input is valid")
        void from_ShouldReuseYearWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = JalaliYear.from(value);

            // then
            then(result).as("Reuse year").isSameAs(value);
        }

        @Test
        @DisplayName("Use source chronology when converting dates")
        void from_ShouldUseSourceChronologyWhenConvertingDates() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(JalaliYear.from(LocalDate.of(2024, 3, 20)))
                    .as("Gregorian date")
                    .isEqualTo(value);
            then(JalaliYear.from(JalaliLocalDate.of(1403, 1, 1)))
                    .as("Jalali date")
                    .isEqualTo(value);
            then(JalaliYear.parse("2024-03-20", DateTimeFormatter.ISO_LOCAL_DATE))
                    .as("Explicit ISO formatter")
                    .isEqualTo(value);
        }

        @Test
        @DisplayName("Reject input when iso year has no date")
        void from_ShouldThrowDateTimeExceptionWhenIsoYearHasNoDate() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYear.from(Year.of(2024)))
                    .as("Reject input when iso year has no date")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliYear from TemporalAccessor: 2024 of type java.time.Year, as " +
                            "it does not use the Jalali chronology");
        }

        @Test
        @DisplayName("Reject input when year is missing")
        void from_ShouldThrowDateTimeExceptionWhenYearIsMissing() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYear.from(LocalTime.NOON))
                    .as("Reject input when year is missing")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliYear from TemporalAccessor: 12:00 of type java.time.LocalTime");
        }

        @Test
        @DisplayName("Read year of era when proleptic year is absent")
        void from_ShouldReadYearOfEraWhenProlepticYearIsAbsent() {
            // given
            var formatter =
                    new DateTimeFormatterBuilder()
                            .appendChronologyId()
                            .appendLiteral(' ')
                            .appendValue(ChronoField.YEAR_OF_ERA)
                            .toFormatter(Locale.ROOT);

            var parsed = formatter.parseUnresolved("Jalali 1403", new ParsePosition(0));

            // when
            var result = JalaliYear.from(parsed);

            // then
            then(result).as("Read year of era").isEqualTo(JalaliYear.of(1403));
        }

        @Test
        @DisplayName("Read year when era is present")
        void from_ShouldReadYearWhenEraIsPresent() {
            // given
            var formatter =
                    new DateTimeFormatterBuilder()
                            .appendChronologyId()
                            .appendLiteral(' ')
                            .appendValue(ChronoField.YEAR_OF_ERA)
                            .appendLiteral(' ')
                            .appendValue(ChronoField.ERA)
                            .toFormatter(Locale.ROOT);

            var parsed = formatter.parseUnresolved("Jalali 1403 1", new ParsePosition(0));

            // when
            var result = JalaliYear.from(parsed);

            // then
            then(result).as("Read year with era").isEqualTo(JalaliYear.of(1403));
        }

        @Test
        @DisplayName("Reject invalid era")
        void from_ShouldThrowDateTimeExceptionWhenEraIsInvalid() {
            // given
            var formatter =
                    new DateTimeFormatterBuilder()
                            .appendChronologyId()
                            .appendLiteral(' ')
                            .appendValue(ChronoField.YEAR_OF_ERA)
                            .appendLiteral(' ')
                            .appendValue(ChronoField.ERA)
                            .toFormatter(Locale.ROOT);

            var parsed = formatter.parseUnresolved("Jalali 1403 2", new ParsePosition(0));

            // when & then
            thenThrownBy(() -> JalaliYear.from(parsed))
                    .as("Reject invalid era")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali era: 2");
        }
    }

    @Nested
    class ParseTests {

        @Test
        @DisplayName("Accept padded year when input is valid")
        void parse_ShouldAcceptPaddedYearWhenInputIsValid() {
            //give

            // when
            var result = JalaliYear.parse("0001");

            // then
            then(result).as("Accept padded year").isEqualTo(JalaliYear.of(1));
        }

        @Test
        @DisplayName("Recover original year when text is unpadded")
        void parse_ShouldRecoverOriginalYearWhenTextIsUnpadded() {
            //give

            // when & then
            for (int year = 1; year <= 3177; year++) {
                var original = JalaliYear.of(year);

                then(JalaliYear.parse(original.toString())).as("Round trip for %d", year).isEqualTo(original);
            }
        }
    }

    @Nested
    class GetValueTests {

        @Test
        @DisplayName("Return year number when input is valid")
        void getValue_ShouldReturnYearNumberWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.getValue();

            // then
            then(result).as("Return year number").isEqualTo(1403);
        }
    }

    @Nested
    class IsLeapTests {

        @Test
        @DisplayName("Identify leap year when input is valid")
        void isLeap_ShouldIdentifyLeapYearWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.isLeap();

            // then
            then(result).as("Identify leap year").isTrue();
        }
    }

    @Nested
    class LengthTests {

        @Test
        @DisplayName("Include extra day when input is valid")
        void length_ShouldIncludeExtraDayWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.length();

            // then
            then(result).as("Include extra day").isEqualTo(366);
        }

        @Test
        @DisplayName("Return365 when year is common")
        void length_ShouldReturn365WhenYearIsCommon() {
            // given
            var year = JalaliYear.of(1402);

            // when
            var result = year.length();

            // then
            then(result).as("Return365").isEqualTo(365);
        }
    }

    @Nested
    class IsValidMonthDayTests {

        @Test
        @DisplayName("Check month bounds when day is at limit")
        void isValidMonthDay_ShouldCheckMonthBoundsWhenDayIsAtLimit() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.isValidMonthDay(JalaliMonth.ESFAND, 30)).as("Leap day").isTrue();
            then(value.isValidMonthDay(JalaliMonth.TIR, 0)).as("Zero day").isFalse();
            then(value.isValidMonthDay(JalaliMonth.MEHR, 31)).as("Autumn overflow").isFalse();
        }
    }

    @Nested
    class AtMonthDayTests {

        @Test
        @DisplayName("Create leap day when input is valid")
        void atMonthDay_ShouldCreateLeapDayWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.atMonthDay(JalaliMonth.ESFAND, 30);

            // then
            then(result).as("Create leap day").isEqualTo(JalaliLocalDate.of(1403, 12, 30));
        }
    }

    @Nested
    class AtDayTests {

        @Test
        @DisplayName("Resolve last day when input is valid")
        void atDay_ShouldResolveLastDayWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.atDay(366);

            // then
            then(result).as("Resolve last day").isEqualTo(JalaliLocalDate.of(1403, 12, 30));
        }
    }

    @Nested
    class PlusTests {

        @Test
        @DisplayName("Use calendar scale when unit changes")
        void plus_ShouldUseCalendarScaleWhenUnitChanges() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.plus(1, ChronoUnit.YEARS)).as("YEARS scale").isEqualTo(JalaliYear.of(1404));
            then(value.plus(1, ChronoUnit.DECADES)).as("DECADES scale").isEqualTo(JalaliYear.of(1413));
            then(value.plus(1, ChronoUnit.CENTURIES)).as("CENTURIES scale").isEqualTo(JalaliYear.of(1503));
            then(value.plus(1, ChronoUnit.MILLENNIA)).as("MILLENNIA scale").isEqualTo(JalaliYear.of(2403));
            then(value.plus(0, ChronoUnit.ERAS)).as("ERAS scale").isEqualTo(JalaliYear.of(1403));
        }

        @Test
        @DisplayName("Reject input when unit is days")
        void plus_ShouldThrowUnsupportedTemporalTypeExceptionWhenUnitIsDays() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.plus(1, ChronoUnit.DAYS))
                    .as("Reject input when unit is days")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Days");
        }

        @Test
        @DisplayName("Reject input when quarter needs month")
        void plus_ShouldThrowUnsupportedTemporalTypeExceptionWhenQuarterNeedsMonth() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.plus(1, JalaliUnits.QUARTER_YEARS))
                    .as("Reject input when quarter needs month")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: QUARTER_YEARS");
        }

        @Test
        @DisplayName("Delegate when unit counts pairs of years")
        void plus_ShouldDelegateWhenUnitCountsPairsOfYears() {
            // given
            var year = JalaliYear.of(1403);

            // when
            var result = year.plus(2, Biennium.INSTANCE);

            // then
            then(result).as("Delegate").isEqualTo(JalaliYear.of(1407));
        }
    }

    @Nested
    class PlusYearsTests {

        @Test
        @DisplayName("Reuse unchanged year when input is valid")
        void plusYears_ShouldReuseUnchangedYearWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.plusYears(0);

            // then
            then(result).as("Reuse unchanged year").isSameAs(value);
        }
    }

    @Nested
    class MinusTests {

        @Test
        @DisplayName("Subtract decade when input is valid")
        void minus_ShouldSubtractDecadeWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.minus(1, ChronoUnit.DECADES);

            // then
            then(result).as("Subtract decade").isEqualTo(JalaliYear.of(1393));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minus_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.minus(Long.MIN_VALUE, ChronoUnit.YEARS))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -9223372036854774406");
        }

        @Test
        @DisplayName("Delegate to unit when amount is long minimum")
        void minus_ShouldDelegateToUnitWhenAmountIsLongMinimum() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.minus(Long.MIN_VALUE, NoOpUnit.INSTANCE);

            // then
            then(result).as("Delegate to unit").isSameAs(value);
        }
    }

    @Nested
    class MinusYearsTests {

        @Test
        @DisplayName("Subtract year when input is valid")
        void minusYears_ShouldSubtractYearWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.minusYears(1);

            // then
            then(result).as("Subtract year").isEqualTo(JalaliYear.of(1402));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusYears_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.minusYears(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -9223372036854774406");
        }
    }

    @Nested
    class WithTests {

        @Test
        @DisplayName("Handle year and era when field is supported")
        void with_ShouldHandleYearAndEraWhenFieldIsSupported() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.with(ChronoField.YEAR, 1403)).as("YEAR field").isEqualTo(value);
            then(value.with(ChronoField.YEAR_OF_ERA, 1403)).as("YEAR_OF_ERA field").isEqualTo(value);
            then(value.with(ChronoField.ERA, 1)).as("ERA field").isEqualTo(value);
        }

        @Test
        @DisplayName("Reject input when field is day")
        void with_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsDay() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.with(ChronoField.DAY_OF_MONTH, 1))
                    .as("Reject input when field is day")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }

        @Test
        @DisplayName("Apply adjuster when year supplied")
        void with_ShouldApplyAdjusterWhenYearSupplied() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.with(JalaliYear.of(1404));

            // then
            then(result).as("Apply adjuster").isEqualTo(JalaliYear.of(1404));
        }

        @Test
        @DisplayName("Reject input when quarter needs month")
        void with_ShouldThrowUnsupportedTemporalTypeExceptionWhenQuarterNeedsMonth() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.with(JalaliFields.QUARTER_OF_YEAR, 1))
                    .as("Reject input when quarter needs month")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: QuarterOfYear");
        }

        @Test
        @DisplayName("Delegate when field counts from zero")
        void with_ShouldDelegateWhenFieldCountsFromZero() {
            // given
            var year = JalaliYear.of(1403);

            // when
            var result = year.with(YearIndex.INSTANCE, 0);

            // then
            then(result).as("Delegate").isEqualTo(JalaliYear.of(1));
        }
    }

    @Nested
    class IsSupportedTests {

        @Test
        @DisplayName("Recognize only year fields and units when enumerated")
        void isSupported_ShouldRecognizeOnlyYearFieldsAndUnitsWhenEnumerated() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            for (var field : ChronoField.values()) {
                var supported = List.of(ChronoField.YEAR, ChronoField.YEAR_OF_ERA, ChronoField.ERA);

                then(value.isSupported(field)).as("Support for %s", field).isEqualTo(supported.contains(field));
            }

            for (var unit : ChronoUnit.values()) {
                var supported =
                        List.of(
                                ChronoUnit.YEARS,
                                ChronoUnit.DECADES,
                                ChronoUnit.CENTURIES,
                                ChronoUnit.MILLENNIA,
                                ChronoUnit.ERAS);

                then(value.isSupported(unit)).as("Support for %s", unit).isEqualTo(supported.contains(unit));
            }
        }

        @Test
        @DisplayName("Return false when argument is null")
        void isSupported_ShouldReturnFalseWhenArgumentIsNull() {
            // given
            var value = JalaliYear.of(1403);
            TemporalField field = null;
            TemporalUnit unit = null;

            // when & then
            then(value.isSupported(field)).as("Null field").isFalse();
            then(value.isSupported(unit)).as("Null unit").isFalse();
        }

        @Test
        @DisplayName("Reject quarter when month is missing")
        void isSupported_ShouldRejectQuarterWhenMonthIsMissing() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.isSupported(JalaliFields.QUARTER_OF_YEAR)).as("Quarter field").isFalse();
            then(value.isSupported(JalaliUnits.QUARTER_YEARS)).as("Quarter unit").isFalse();
        }

        @Test
        @DisplayName("Accept custom field when supported by year")
        void isSupported_ShouldAcceptCustomFieldWhenSupportedByYear() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.isSupported(YearIndex.INSTANCE)).as("Custom field").isTrue();
        }

        @Test
        @DisplayName("Accept custom unit when supported by year")
        void isSupported_ShouldAcceptCustomUnitWhenSupportedByYear() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.isSupported(Biennium.INSTANCE)).as("Custom unit").isTrue();
        }
    }

    @Nested
    class GetLongTests {

        @Test
        @DisplayName("Handle year and era when field is supported")
        void getLong_ShouldHandleYearAndEraWhenFieldIsSupported() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.getLong(ChronoField.YEAR)).as("YEAR field").isEqualTo(1403L);
            then(value.getLong(ChronoField.YEAR_OF_ERA)).as("YEAR_OF_ERA field").isEqualTo(1403L);
            then(value.getLong(ChronoField.ERA)).as("ERA field").isEqualTo(1L);
        }

        @Test
        @DisplayName("Reject input when field is day")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsDay() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.getLong(ChronoField.DAY_OF_MONTH))
                    .as("Reject input when field is day")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }

        @Test
        @DisplayName("Reject input when quarter needs month")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenQuarterNeedsMonth() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.getLong(JalaliFields.QUARTER_OF_YEAR))
                    .as("Reject input when quarter needs month")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: QuarterOfYear");
        }

        @Test
        @DisplayName("Delegate when field counts from zero")
        void getLong_ShouldDelegateWhenFieldCountsFromZero() {
            // given
            var year = JalaliYear.of(1403);

            // when
            var result = year.getLong(YearIndex.INSTANCE);

            // then
            then(result).as("Delegate").isEqualTo(1402L);
        }
    }

    @Nested
    class GetTests {

        @Test
        @DisplayName("Return supported field values as int when queried")
        void get_ShouldReturnSupportedFieldValuesWhenQueried() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.get(ChronoField.YEAR)).as("Year").isEqualTo(1403);
            then(value.get(ChronoField.YEAR_OF_ERA)).as("Year of era").isEqualTo(1403);
            then(value.get(ChronoField.ERA)).as("Era").isEqualTo(1);
        }

        @Test
        @DisplayName("Reject unsupported field when queried")
        void get_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.get(ChronoField.DAY_OF_MONTH))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Handle year and era when field is supported")
        void range_ShouldHandleYearAndEraWhenFieldIsSupported() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.range(ChronoField.YEAR)).as("YEAR field").isEqualTo(ValueRange.of(1, 3177));
            then(value.range(ChronoField.YEAR_OF_ERA)).as("YEAR_OF_ERA field").isEqualTo(ValueRange.of(1, 3177));
            then(value.range(ChronoField.ERA)).as("ERA field").isEqualTo(ValueRange.of(1, 1));
        }

        @Test
        @DisplayName("Reject input when field is day")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsDay() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.range(ChronoField.DAY_OF_MONTH))
                    .as("Reject input when field is day")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }

        @Test
        @DisplayName("Return supported years when field is year")
        void range_ShouldReturnSupportedYearsWhenFieldIsYear() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.range(ChronoField.YEAR);

            // then
            then(result).as("Return supported years").isEqualTo(JalaliChronology.INSTANCE.range(ChronoField.YEAR));
        }

        @Test
        @DisplayName("Reject input when quarter needs month")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenQuarterNeedsMonth() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.range(JalaliFields.QUARTER_OF_YEAR))
                    .as("Reject input when quarter needs month")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: QuarterOfYear");
        }

        @Test
        @DisplayName("Delegate when field counts from zero")
        void range_ShouldDelegateWhenFieldCountsFromZero() {
            // given
            var year = JalaliYear.of(1403);

            // when
            var result = year.range(YearIndex.INSTANCE);

            // then
            then(result).as("Delegate").isEqualTo(ValueRange.of(0, 3176));
        }
    }

    @Nested
    class QueryTests {

        @Test
        @DisplayName("Expose calendar metadata when queried")
        void query_ShouldExposeCalendarMetadataWhenQueried() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.query(TemporalQueries.precision())).as("Year precision").isEqualTo(ChronoUnit.YEARS);
            then(value.query(TemporalQueries.chronology())).as("Calendar").isEqualTo(JalaliChronology.INSTANCE);
            then(value.query(TemporalQueries.zone())).as("No zone").isNull();
        }
    }

    @Nested
    class GetChronologyTests {

        @Test
        @DisplayName("Return Jalali chronology when called")
        void getChronology_ShouldReturnJalaliChronologyWhenCalled() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.getChronology();

            // then
            then(result).as("Return chronology").isEqualTo(JalaliChronology.INSTANCE);
        }
    }

    @Nested
    class AdjustIntoTests {

        @Test
        @DisplayName("Replace year when input is valid")
        void adjustInto_ShouldReplaceYearWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.adjustInto(JalaliLocalDate.of(1402, 1, 1));

            // then
            then(result).as("Replace year").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Reject input when calendar is iso")
        void adjustInto_ShouldThrowDateTimeExceptionWhenCalendarIsIso() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.adjustInto(LocalDate.EPOCH))
                    .as("Reject input when calendar is iso")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Adjustment only supported on Jalali chronology");
        }
    }

    @Nested
    class UntilTests {

        @Test
        @DisplayName("Use calendar scale when unit changes")
        void until_ShouldUseCalendarScaleWhenUnitChanges() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.until(JalaliYear.of(2403), ChronoUnit.YEARS)).as("YEARS scale").isEqualTo(1000L);
            then(value.until(JalaliYear.of(2403), ChronoUnit.DECADES)).as("DECADES scale").isEqualTo(100L);
            then(value.until(JalaliYear.of(2403), ChronoUnit.CENTURIES)).as("CENTURIES scale").isEqualTo(10L);
            then(value.until(JalaliYear.of(2403), ChronoUnit.MILLENNIA)).as("MILLENNIA scale").isEqualTo(1L);
            then(value.until(JalaliYear.of(2403), ChronoUnit.ERAS)).as("ERAS scale").isEqualTo(0L);
        }

        @Test
        @DisplayName("Reject input when unit is days")
        void until_ShouldThrowUnsupportedTemporalTypeExceptionWhenUnitIsDays() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.until(value, ChronoUnit.DAYS))
                    .as("Reject input when unit is days")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Days");
        }

        @Test
        @DisplayName("Reject input when quarter needs month")
        void until_ShouldThrowUnsupportedTemporalTypeExceptionWhenQuarterNeedsMonth() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.until(value, JalaliUnits.QUARTER_YEARS))
                    .as("Reject input when quarter needs month")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: QUARTER_YEARS");
        }

        @Test
        @DisplayName("Delegate when unit counts pairs of years")
        void until_ShouldDelegateWhenUnitCountsPairsOfYears() {
            // given
            var year = JalaliYear.of(1403);

            // when
            var result = year.until(JalaliYear.of(1410), Biennium.INSTANCE);

            // then
            then(result).as("Delegate").isEqualTo(3L);
        }
    }

    @Nested
    class FormatTests {

        @Test
        @DisplayName("Use four digits when input is valid")
        void format_ShouldUseFourDigitsWhenInputIsValid() {
            // given
            var value = JalaliYear.of(1403);

            // when
            var result = value.format(DateTimeFormatter.ofPattern("uuuu"));

            // then
            then(result).as("Use four digits").isEqualTo("1403");
        }

        @Test
        @DisplayName("Reject null formatter")
        void format_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> value.format(null))
                    .as("Reject null formatter")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The formatter cannot be null");
        }
    }

    @Nested
    class CompareToTests {

        @Test
        @DisplayName("Compare years when order varies")
        void compareTo_ShouldCompareYearsWhenOrderVaries() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.compareTo(JalaliYear.of(1402))).as("Comparison to 1402").isEqualTo(1);
            then(value.compareTo(JalaliYear.of(1403))).as("Comparison to 1403").isEqualTo(0);
            then(value.compareTo(JalaliYear.of(1404))).as("Comparison to 1404").isEqualTo(-1);
        }
    }

    @Nested
    class IsAfterTests {

        @Test
        @DisplayName("Compare years when order varies")
        void isAfter_ShouldCompareYearsWhenOrderVaries() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.isAfter(JalaliYear.of(1402))).as("Comparison to 1402").isTrue();
            then(value.isAfter(JalaliYear.of(1403))).as("Comparison to 1403").isFalse();
            then(value.isAfter(JalaliYear.of(1404))).as("Comparison to 1404").isFalse();
        }
    }

    @Nested
    class IsBeforeTests {

        @Test
        @DisplayName("Compare years when order varies")
        void isBefore_ShouldCompareYearsWhenOrderVaries() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.isBefore(JalaliYear.of(1402))).as("Comparison to 1402").isFalse();
            then(value.isBefore(JalaliYear.of(1403))).as("Comparison to 1403").isFalse();
            then(value.isBefore(JalaliYear.of(1404))).as("Comparison to 1404").isTrue();
        }
    }

    @Nested
    class EqualsTests {

        @SuppressWarnings({"EqualsWithItself", "EqualsBetweenInconvertibleTypes"})
        @Test
        @DisplayName("Compare components when values differ")
        void equals_ShouldCompareComponentsWhenValuesDiffer() {
            // given
            var value = JalaliYear.of(1403);

            // when & then
            then(value.equals(value)).as("Reflexivity").isTrue();
            then(value.equals("other")).as("Different type").isFalse();
            then(value.equals(JalaliYear.of(1402))).as("Different component 1").isFalse();
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Match when values are equal")
        void hashCode_ShouldMatchWhenValuesAreEqual() {
            // given
            var value = JalaliYear.of(1403);
            var copy = JalaliYear.of(1403);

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
            var value = JalaliYear.of(7);

            // when
            var result = value.toString();

            // then
            then(result).as("Render canonical text").isEqualTo("7");
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliYear.of(1403);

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
            var type = JalaliYear.class;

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

    private enum Biennium implements TemporalUnit {
        INSTANCE;

        @Override
        public Duration getDuration() {
            return ChronoUnit.YEARS.getDuration().multipliedBy(2);
        }

        @Override
        public boolean isDurationEstimated() {
            return true;
        }

        @Override
        public boolean isDateBased() {
            return true;
        }

        @Override
        public boolean isTimeBased() {
            return false;
        }

        @Override
        public boolean isSupportedBy(Temporal temporal) {
            return temporal instanceof JalaliYear;
        }

        @Override
        public <R extends Temporal> R addTo(R temporal, long amount) {
            return ChronoUnit.YEARS.addTo(temporal, Math.multiplyExact(amount, 2));
        }

        @Override
        public long between(Temporal startInclusive, Temporal endExclusive) {
            return ChronoUnit.YEARS.between(startInclusive, endExclusive) / 2;
        }
    }

    private enum NoOpUnit implements TemporalUnit {
        INSTANCE;

        @Override
        public Duration getDuration() {
            return Duration.ZERO;
        }

        @Override
        public boolean isDurationEstimated() {
            return false;
        }

        @Override
        public boolean isDateBased() {
            return true;
        }

        @Override
        public boolean isTimeBased() {
            return false;
        }

        @Override
        public boolean isSupportedBy(Temporal temporal) {
            return false;
        }

        @Override
        public <R extends Temporal> R addTo(R temporal, long amount) {
            return temporal;
        }

        @Override
        public long between(Temporal startInclusive, Temporal endExclusive) {
            return 0L;
        }
    }

    private enum YearIndex implements TemporalField {
        INSTANCE;

        @Override
        public TemporalUnit getBaseUnit() {
            return ChronoUnit.YEARS;
        }

        @Override
        public TemporalUnit getRangeUnit() {
            return ChronoUnit.FOREVER;
        }

        @Override
        public ValueRange range() {
            return ValueRange.of(0, JalaliYear.MAX_VALUE - 1);
        }

        @Override
        public boolean isDateBased() {
            return true;
        }

        @Override
        public boolean isTimeBased() {
            return false;
        }

        @Override
        public boolean isSupportedBy(TemporalAccessor temporal) {
            return temporal instanceof JalaliYear;
        }

        @Override
        public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
            return range();
        }

        @Override
        public long getFrom(TemporalAccessor temporal) {
            return temporal.getLong(ChronoField.YEAR) - 1;
        }

        @Override
        public <R extends Temporal> R adjustInto(R temporal, long newValue) {
            return ChronoField.YEAR.adjustInto(temporal, Math.incrementExact(newValue));
        }
    }
}
