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
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliLocalDateTime}.
 *
 * @author Mohammad Yazdian
 */
class JalaliLocalDateTimeTests {

    @Nested
    class OfTests {

        @Test
        @DisplayName("Preserve precision when using overloads")
        void of_ShouldPreservePrecisionWhenUsingOverloads() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);
            var month = JalaliMonth.FARVARDIN;

            // when & then
            then(JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 0))
                    .as("Numeric seconds")
                    .isEqualTo(value);
            then(JalaliLocalDateTime.of(1403, month, 1, 12, 30))
                    .as("Named month")
                    .isEqualTo(value);
            then(JalaliLocalDateTime.of(1403, month, 1, 12, 30, 0))
                    .as("Named month with seconds")
                    .isEqualTo(value);
            then(JalaliLocalDateTime.of(1403, month, 1, 12, 30, 0, 0))
                    .as("Nanosecond precision")
                    .isEqualTo(value);
            then(JalaliLocalDateTime.of(1403, month, 1, LocalTime.of(12, 30)))
                    .as("Separate local time")
                    .isEqualTo(value);
        }
    }

    @Nested
    class NowTests {

        @Test
        @DisplayName("Use clock zone when instant precedes nowruz")
        void now_ShouldUseClockZoneWhenInstantPrecedesNowruz() {
            // given
            var zone = ZoneId.of("Asia/Tehran");
            var clock = Clock.fixed(Instant.parse("2024-03-19T21:00:00Z"), zone);

            // when
            var result = JalaliLocalDateTime.now(clock);

            // then
            then(result).as("Use clock zone").isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 0, 30));
        }

        @Test
        @DisplayName("Read current value when using system zone")
        void now_ShouldReadCurrentValueWhenUsingSystemZone() {
            // given
            var zone = ZoneId.systemDefault();
            var before = LocalDateTime.now(zone);

            // when
            var result = JalaliLocalDateTime.now().toGregorian();

            // then
            var after = LocalDateTime.now(zone);
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }

        @Test
        @DisplayName("Read current value when using utc")
        void now_ShouldReadCurrentValueWhenUsingUtc() {
            // given
            var zone = ZoneOffset.UTC;
            var before = LocalDateTime.now(zone);

            // when
            var result = JalaliLocalDateTime.now(zone).toGregorian();

            // then
            var after = LocalDateTime.now(zone);
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }
    }

    @Nested
    class FromTests {

        @Test
        @DisplayName("Reuse instance when already jalali")
        void from_ShouldReuseInstanceWhenAlreadyJalali() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = JalaliLocalDateTime.from(value);

            // then
            then(result).as("Reuse instance").isSameAs(value);
        }

        @Test
        @DisplayName("Read Gregorian fields when converting")
        void from_ShouldReadGregorianFieldsWhenConverting() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = JalaliLocalDateTime.from(LocalDateTime.of(2024, 3, 20, 12, 30, 15, 123456789));

            // then
            then(result).as("Read Gregorian fields").isEqualTo(value);
        }

        @Test
        @DisplayName("Reject input when date is missing")
        void from_ShouldThrowDateTimeExceptionWhenDateIsMissing() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDateTime.from(LocalTime.NOON))
                    .as("Reject input when date is missing")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage(
                            "Unable to obtain JalaliLocalDateTime from TemporalAccessor: 12:00 of type " +
                                    "java.time.LocalTime");
        }
    }

    @Nested
    class ParseTests {

        @Test
        @DisplayName("Read jalali text when default parser used")
        void parse_ShouldReadJalaliTextWhenDefaultParserUsed() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = JalaliLocalDateTime.parse(value.toString());

            // then
            then(result).as("Read jalali text").isEqualTo(value);
        }

        @Test
        @DisplayName("Preserve day when formatter has iso chronology")
        void parse_ShouldPreserveDayWhenFormatterHasIsoChronology() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);
            var formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

            // when
            var result = JalaliLocalDateTime.parse(value.format(formatter), formatter);

            // then
            then(result).as("Preserve day").isEqualTo(value);
        }
    }

    @Nested
    class FromGregorianTests {

        @Test
        @DisplayName("Convert nowruz when Gregorian date supplied")
        void fromGregorian_ShouldConvertNowruzWhenGregorianDateSupplied() {
            // given
            var source = LocalDateTime.of(2024, 3, 20, 12, 30, 15, 123456789);

            // when
            var result = JalaliLocalDateTime.fromGregorian(source);

            // then
            then(result).as("Convert nowruz").isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789));
        }
    }

    @Nested
    class ToLocalDateTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void toLocalDate_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.toLocalDate();

            // then
            then(result).as("Preserve local fields").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }
    }

    @Nested
    class ToLocalTimeTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void toLocalTime_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.toLocalTime();

            // then
            then(result).as("Preserve local fields").isEqualTo(LocalTime.of(12, 30));
        }
    }

    @Nested
    class GetChronologyTests {

        @Test
        @DisplayName("Return chronology when reading nowruz")
        void getChronology_ShouldReturnChronologyWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getChronology();

            // then
            then(result).as("Return chronology").isEqualTo(JalaliChronology.INSTANCE);
        }
    }

    @Nested
    class GetYearTests {

        @Test
        @DisplayName("Return year when reading nowruz")
        void getYear_ShouldReturnYearWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getYear();

            // then
            then(result).as("Return year").isEqualTo(1403);
        }
    }

    @Nested
    class GetMonthTests {

        @Test
        @DisplayName("Return month when reading nowruz")
        void getMonth_ShouldReturnMonthWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getMonth();

            // then
            then(result).as("Return month").isEqualTo(JalaliMonth.FARVARDIN);
        }
    }

    @Nested
    class GetMonthValueTests {

        @Test
        @DisplayName("Return month value when reading nowruz")
        void getMonthValue_ShouldReturnMonthValueWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getMonthValue();

            // then
            then(result).as("Return month value").isEqualTo(1);
        }
    }

    @Nested
    class GetDayOfMonthTests {

        @Test
        @DisplayName("Return day of month when reading nowruz")
        void getDayOfMonth_ShouldReturnDayOfMonthWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getDayOfMonth();

            // then
            then(result).as("Return day of month").isEqualTo(1);
        }
    }

    @Nested
    class GetDayOfYearTests {

        @Test
        @DisplayName("Return day of year when reading nowruz")
        void getDayOfYear_ShouldReturnDayOfYearWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getDayOfYear();

            // then
            then(result).as("Return day of year").isEqualTo(1);
        }
    }

    @Nested
    class GetDayOfWeekTests {

        @Test
        @DisplayName("Return day of week when reading nowruz")
        void getDayOfWeek_ShouldReturnDayOfWeekWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getDayOfWeek();

            // then
            then(result).as("Return day of week").isEqualTo(JalaliDayOfWeek.WEDNESDAY);
        }
    }

    @Nested
    class GetHourTests {

        @Test
        @DisplayName("Return hour when reading nowruz")
        void getHour_ShouldReturnHourWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getHour();

            // then
            then(result).as("Return hour").isEqualTo(12);
        }
    }

    @Nested
    class GetMinuteTests {

        @Test
        @DisplayName("Return minute when reading nowruz")
        void getMinute_ShouldReturnMinuteWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getMinute();

            // then
            then(result).as("Return minute").isEqualTo(30);
        }
    }

    @Nested
    class GetSecondTests {

        @Test
        @DisplayName("Return second when reading nowruz")
        void getSecond_ShouldReturnSecondWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getSecond();

            // then
            then(result).as("Return second").isEqualTo(15);
        }
    }

    @Nested
    class GetNanoTests {

        @Test
        @DisplayName("Return nano when reading nowruz")
        void getNano_ShouldReturnNanoWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getNano();

            // then
            then(result).as("Return nano").isEqualTo(123456789);
        }
    }

    @Nested
    class IsSupportedTests {

        @Test
        @DisplayName("Distinguish fields when calendar and clock data differ")
        void isSupported_ShouldDistinguishFieldsWhenCalendarAndClockDataDiffer() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            then(value.isSupported(ChronoField.YEAR)).as("Year").isTrue();
            then(value.isSupported(ChronoField.HOUR_OF_DAY)).as("Clock field").isTrue();
            then(value.isSupported(ChronoField.INSTANT_SECONDS)).as("Instant field").isFalse();
            then(value.isSupported(JalaliFields.WEEK_OF_MONTH)).as("Custom week").isTrue();
            then(value.isSupported(ChronoUnit.FOREVER)).as("Unbounded unit").isFalse();
            then(value.isSupported(JalaliUnits.QUARTER_YEARS)).as("Custom quarter").isTrue();
        }

        @Test
        @DisplayName("Return false when argument is null")
        void isSupported_ShouldReturnFalseWhenArgumentIsNull() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);
            TemporalField field = null;
            TemporalUnit unit = null;

            // when & then
            then(value.isSupported(field)).as("Null field").isFalse();
            then(value.isSupported(unit)).as("Null unit").isFalse();
        }

        @Test
        @DisplayName("Reject custom field when unsupported")
        void isSupported_ShouldRejectCustomFieldWhenUnsupported() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            then(value.isSupported(UnsupportedField.INSTANCE)).as("Unsupported custom field").isFalse();
        }

        @Test
        @DisplayName("Accept bounded unit when enumerated")
        void isSupported_ShouldAcceptBoundedUnitWhenEnumerated() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            then(value.isSupported(ChronoUnit.DAYS)).as("Bounded unit").isTrue();
        }

        @Test
        @DisplayName("Reject custom unit when unsupported")
        void isSupported_ShouldRejectCustomUnitWhenUnsupported() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            then(value.isSupported(NoOpUnit.INSTANCE)).as("Unsupported custom unit").isFalse();
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Delegate when field is custom")
        void range_ShouldDelegateWhenFieldIsCustom() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.range(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isEqualTo(ValueRange.of(1, 4));
        }

        @Test
        @DisplayName("Delegate when field is time based")
        void range_ShouldDelegateWhenFieldIsTimeBased() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.range(ChronoField.HOUR_OF_DAY);

            // then
            then(result).as("Delegate").isEqualTo(ValueRange.of(0, 23));
        }

        @Test
        @DisplayName("Reject input when field requires zone")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldRequiresZone() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.range(ChronoField.OFFSET_SECONDS))
                    .as("Reject input when field requires zone")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: OffsetSeconds");
        }
    }

    @Nested
    class GetLongTests {

        @Test
        @DisplayName("Delegate when field is custom")
        void getLong_ShouldDelegateWhenFieldIsCustom() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.getLong(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isEqualTo(1L);
        }

        @Test
        @DisplayName("Reject input when field requires zone")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldRequiresZone() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.getLong(ChronoField.OFFSET_SECONDS))
                    .as("Reject input when field requires zone")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: OffsetSeconds");
        }
    }

    @Nested
    class GetTests {

        @Test
        @DisplayName("Return supported field values as int when queried")
        void get_ShouldReturnSupportedFieldValuesWhenQueried() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            then(value.get(ChronoField.YEAR)).as("Year").isEqualTo(1403);
            then(value.get(ChronoField.MONTH_OF_YEAR)).as("Month").isEqualTo(1);
            then(value.get(ChronoField.DAY_OF_MONTH)).as("Day").isEqualTo(1);
            then(value.get(ChronoField.HOUR_OF_DAY)).as("Hour").isEqualTo(12);
            then(value.get(ChronoField.MINUTE_OF_HOUR)).as("Minute").isEqualTo(30);
            then(value.get(JalaliFields.QUARTER_OF_YEAR)).as("Quarter").isEqualTo(1);
        }

        @Test
        @DisplayName("Reject unsupported field when queried")
        void get_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.get(ChronoField.OFFSET_SECONDS))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: OffsetSeconds");
        }
    }

    @Nested
    class WithTests {

        @Test
        @DisplayName("Apply quarter when custom field supplied")
        void with_ShouldApplyQuarterWhenCustomFieldSupplied() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.with(JalaliFields.QUARTER_OF_YEAR, 2);

            // then
            then(result).as("Apply quarter").isEqualTo(value.plus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Reject input when field requires zone")
        void with_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldRequiresZone() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.with(ChronoField.OFFSET_SECONDS, 1))
                    .as("Reject input when field requires zone")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: OffsetSeconds");
        }

        @Test
        @DisplayName("Adjust requested component when adjuster varies")
        void with_ShouldAdjustRequestedComponentWhenAdjusterVaries() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when & then
            then(value.with(LocalTime.NOON)).as("Time only").isEqualTo(value.withMinute(0));
            then(value.with(value.toLocalDate().plusDays(1))).as("Date only").isEqualTo(value.plusDays(1));
            then(value.with(value)).as("Entire timestamp").isEqualTo(value);
            then(value.with(TemporalAdjusters.firstDayOfMonth())).as("Calendar adjuster").isEqualTo(value);
        }
    }

    @Nested
    class PlusTests {

        @Test
        @DisplayName("Apply period when amount is calendar based")
        void plus_ShouldApplyPeriodWhenAmountIsCalendarBased() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plus(JalaliPeriod.ofMonths(1));

            // then
            then(result).as("Apply period").isEqualTo(value.plus(1, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Delegate when unit is quarter")
        void plus_ShouldDelegateWhenUnitIsQuarter() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plus(1, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate").isEqualTo(value.plus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Reject input when unit is forever")
        void plus_ShouldThrowUnsupportedTemporalTypeExceptionWhenUnitIsForever() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.plus(1, ChronoUnit.FOREVER))
                    .as("Reject input when unit is forever")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Forever");
        }

        @Test
        @DisplayName("Respect unit duration when starting at lower boundary")
        void plus_ShouldRespectUnitDurationWhenStartingAtLowerBoundary() {
            // given
            var start = JalaliLocalDateTime.of(1, 1, 1, 13, 30);

            // when & then
            for (var unit : ChronoUnit.values()) {
                if (unit.isTimeBased()) {
                    var result = start.plus(-1, unit);

                    then(result.toGregorian())
                            .as("Subtract one %s", unit)
                            .isEqualTo(start.toGregorian().minus(1, unit));
                }
            }
        }
    }

    @Nested
    class MinusTests {

        @Test
        @DisplayName("Apply period when amount is calendar based")
        void minus_ShouldApplyPeriodWhenAmountIsCalendarBased() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minus(JalaliPeriod.ofMonths(1));

            // then
            then(result).as("Apply period").isEqualTo(value.minus(1, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Delegate when unit is quarter")
        void minus_ShouldDelegateWhenUnitIsQuarter() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minus(1, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate").isEqualTo(value.minus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Match Gregorian instant when subtracting minimum nanos")
        void minus_ShouldMatchGregorianInstantWhenSubtractingMinimumNanos() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minus(Long.MIN_VALUE, ChronoUnit.NANOS).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result)
                    .as("Match Gregorian instant")
                    .isEqualTo(value.toGregorian().minus(Long.MIN_VALUE, ChronoUnit.NANOS));
        }
    }

    @Nested
    class WithYearTests {

        @Test
        @DisplayName("Update year when value is valid")
        void withYear_ShouldUpdateYearWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withYear(1404).getYear();

            // then
            then(result).as("Update year").isEqualTo(1404);
        }
    }

    @Nested
    class WithMonthTests {

        @Test
        @DisplayName("Update month when value is valid")
        void withMonth_ShouldUpdateMonthWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withMonth(2).getMonthValue();

            // then
            then(result).as("Update month").isEqualTo(2);
        }

        @Test
        @DisplayName("Use month enum when month is named")
        void withMonth_ShouldUseMonthEnumWhenMonthIsNamed() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withMonth(JalaliMonth.MEHR).getMonthValue();

            // then
            then(result).as("Use month enum").isEqualTo(7);
        }
    }

    @Nested
    class WithDayOfMonthTests {

        @Test
        @DisplayName("Update day of month when value is valid")
        void withDayOfMonth_ShouldUpdateDayOfMonthWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withDayOfMonth(15).getDayOfMonth();

            // then
            then(result).as("Update day of month").isEqualTo(15);
        }
    }

    @Nested
    class WithDayOfYearTests {

        @Test
        @DisplayName("Update day of year when value is valid")
        void withDayOfYear_ShouldUpdateDayOfYearWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withDayOfYear(32).getDayOfYear();

            // then
            then(result).as("Update day of year").isEqualTo(32);
        }
    }

    @Nested
    class WithHourTests {

        @Test
        @DisplayName("Update hour when value is valid")
        void withHour_ShouldUpdateHourWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withHour(0).getHour();

            // then
            then(result).as("Update hour").isEqualTo(0);
        }
    }

    @Nested
    class WithMinuteTests {

        @Test
        @DisplayName("Update minute when value is valid")
        void withMinute_ShouldUpdateMinuteWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withMinute(0).getMinute();

            // then
            then(result).as("Update minute").isEqualTo(0);
        }
    }

    @Nested
    class WithSecondTests {

        @Test
        @DisplayName("Update second when value is valid")
        void withSecond_ShouldUpdateSecondWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withSecond(0).getSecond();

            // then
            then(result).as("Update second").isEqualTo(0);
        }
    }

    @Nested
    class WithNanoTests {

        @Test
        @DisplayName("Update nano when value is valid")
        void withNano_ShouldUpdateNanoWhenValueIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.withNano(0).getNano();

            // then
            then(result).as("Update nano").isEqualTo(0);
        }
    }

    @Nested
    class PlusYearsTests {

        @Test
        @DisplayName("Move one year when starting at nowruz")
        void plusYears_ShouldMoveOneYearWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusYears(1).toLocalDate();

            // then
            then(result).as("Move one year").isEqualTo(JalaliLocalDate.of(1404, 1, 1));
        }
    }

    @Nested
    class PlusMonthsTests {

        @Test
        @DisplayName("Move one month when starting at nowruz")
        void plusMonths_ShouldMoveOneMonthWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusMonths(1).toLocalDate();

            // then
            then(result).as("Move one month").isEqualTo(JalaliLocalDate.of(1403, 2, 1));
        }
    }

    @Nested
    class PlusWeeksTests {

        @Test
        @DisplayName("Move one week when starting at nowruz")
        void plusWeeks_ShouldMoveOneWeekWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusWeeks(1).toLocalDate();

            // then
            then(result).as("Move one week").isEqualTo(JalaliLocalDate.of(1403, 1, 8));
        }
    }

    @Nested
    class PlusDaysTests {

        @Test
        @DisplayName("Move one day when starting at nowruz")
        void plusDays_ShouldMoveOneDayWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusDays(1).toLocalDate();

            // then
            then(result).as("Move one day").isEqualTo(JalaliLocalDate.of(1403, 1, 2));
        }
    }

    @Nested
    class PlusHoursTests {

        @Test
        @DisplayName("Move one hour when starting at nowruz")
        void plusHours_ShouldMoveOneHourWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusHours(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one hour").isEqualTo(value.toGregorian().plus(1, ChronoUnit.HOURS));
        }
    }

    @Nested
    class PlusMinutesTests {

        @Test
        @DisplayName("Move one minute when starting at nowruz")
        void plusMinutes_ShouldMoveOneMinuteWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusMinutes(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one minute").isEqualTo(value.toGregorian().plus(1, ChronoUnit.MINUTES));
        }
    }

    @Nested
    class PlusSecondsTests {

        @Test
        @DisplayName("Move one second when starting at nowruz")
        void plusSeconds_ShouldMoveOneSecondWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusSeconds(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one second").isEqualTo(value.toGregorian().plus(1, ChronoUnit.SECONDS));
        }
    }

    @Nested
    class PlusMillisTests {

        @Test
        @DisplayName("Move one milli when starting at nowruz")
        void plusMillis_ShouldMoveOneMilliWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusMillis(1).toGregorian();

            // then
            then(result).as("Move one milli").isEqualTo(value.toGregorian().plus(1, ChronoUnit.MILLIS));
        }
    }

    @Nested
    class PlusMicrosTests {

        @Test
        @DisplayName("Move one micro when starting at nowruz")
        void plusMicros_ShouldMoveOneMicroWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusMicros(1).toGregorian();

            // then
            then(result).as("Move one micro").isEqualTo(value.toGregorian().plus(1, ChronoUnit.MICROS));
        }
    }

    @Nested
    class PlusNanosTests {

        @Test
        @DisplayName("Move one nano when starting at nowruz")
        void plusNanos_ShouldMoveOneNanoWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusNanos(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one nano").isEqualTo(value.toGregorian().plus(1, ChronoUnit.NANOS));
        }
    }

    @Nested
    class PlusHalfDaysTests {

        @Test
        @DisplayName("Move one half day when starting at nowruz")
        void plusHalfDays_ShouldMoveOneHalfDayWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.plusHalfDays(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one half day").isEqualTo(value.toGregorian().plus(12, ChronoUnit.HOURS));
        }
    }

    @Nested
    class MinusYearsTests {

        @Test
        @DisplayName("Move one year when starting at nowruz")
        void minusYears_ShouldMoveOneYearWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusYears(1).toLocalDate();

            // then
            then(result).as("Move one year").isEqualTo(JalaliLocalDate.of(1402, 1, 1));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusYears_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.minusYears(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -9223372036854774406");
        }
    }

    @Nested
    class MinusMonthsTests {

        @Test
        @DisplayName("Move one month when starting at nowruz")
        void minusMonths_ShouldMoveOneMonthWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusMonths(1).toLocalDate();

            // then
            then(result).as("Move one month").isEqualTo(JalaliLocalDate.of(1402, 12, 1));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusMonths_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.minusMonths(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -768614336404563248");
        }
    }

    @Nested
    class MinusWeeksTests {

        @Test
        @DisplayName("Move one week when starting at nowruz")
        void minusWeeks_ShouldMoveOneWeekWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusWeeks(1).toLocalDate();

            // then
            then(result).as("Move one week").isEqualTo(JalaliLocalDate.of(1402, 12, 23));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusWeeks_ShouldThrowArithmeticExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.minusWeeks(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("long overflow");
        }
    }

    @Nested
    class MinusDaysTests {

        @Test
        @DisplayName("Move one day when starting at nowruz")
        void minusDays_ShouldMoveOneDayWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusDays(1).toLocalDate();

            // then
            then(result).as("Move one day").isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusDays_ShouldThrowArithmeticExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.minusDays(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("long overflow");
        }
    }

    @Nested
    class MinusHoursTests {

        @Test
        @DisplayName("Move one hour when starting at nowruz")
        void minusHours_ShouldMoveOneHourWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusHours(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one hour").isEqualTo(value.toGregorian().minus(1, ChronoUnit.HOURS));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusHours_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 0, 0);

            // when & then
            thenThrownBy(() -> value.minusHours(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): 384307168202302127");
        }
    }

    @Nested
    class MinusMinutesTests {

        @Test
        @DisplayName("Move one minute when starting at nowruz")
        void minusMinutes_ShouldMoveOneMinuteWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusMinutes(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one minute").isEqualTo(value.toGregorian().minus(1, ChronoUnit.MINUTES));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusMinutes_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 0, 0);

            // when & then
            thenThrownBy(() -> value.minusMinutes(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): 6405119470057840");
        }
    }

    @Nested
    class MinusSecondsTests {

        @Test
        @DisplayName("Move one second when starting at nowruz")
        void minusSeconds_ShouldMoveOneSecondWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusSeconds(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one second").isEqualTo(value.toGregorian().minus(1, ChronoUnit.SECONDS));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusSeconds_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 0, 0);

            // when & then
            thenThrownBy(() -> value.minusSeconds(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): 106751991187102");
        }
    }

    @Nested
    class MinusMillisTests {

        @Test
        @DisplayName("Move one milli when starting at nowruz")
        void minusMillis_ShouldMoveOneMilliWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusMillis(1).toGregorian();

            // then
            then(result).as("Move one milli").isEqualTo(value.toGregorian().minus(1, ChronoUnit.MILLIS));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusMillis_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 0, 0);

            // when & then
            thenThrownBy(() -> value.minusMillis(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): 106752010969");
        }
    }

    @Nested
    class MinusMicrosTests {

        @Test
        @DisplayName("Move one micro when starting at nowruz")
        void minusMicros_ShouldMoveOneMicroWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusMicros(1).toGregorian();

            // then
            then(result).as("Move one micro").isEqualTo(value.toGregorian().minus(1, ChronoUnit.MICROS));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusMicros_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 0, 0);

            // when & then
            thenThrownBy(() -> value.minusMicros(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): 106771793");
        }
    }

    @Nested
    class MinusNanosTests {

        @Test
        @DisplayName("Move one nano when starting at nowruz")
        void minusNanos_ShouldMoveOneNanoWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusNanos(1).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result).as("Move one nano").isEqualTo(value.toGregorian().minus(1, ChronoUnit.NANOS));
        }

        @Test
        @DisplayName("Match Gregorian instant when subtracting minimum nanos")
        void minusNanos_ShouldMatchGregorianInstantWhenSubtractingMinimumNanos() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.minusNanos(Long.MIN_VALUE).toGregorian();

            // then
            //noinspection RedundantJavaTimeOperations
            then(result)
                    .as("Match Gregorian instant")
                    .isEqualTo(value.toGregorian().minus(Long.MIN_VALUE, ChronoUnit.NANOS));
        }
    }

    @Nested
    class UntilTests {

        @Test
        @DisplayName("Count quarters when unit is custom")
        void until_ShouldCountQuartersWhenUnitIsCustom() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.until(value.plus(7, ChronoUnit.MONTHS), JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Count quarters").isEqualTo(2L);
        }

        @Test
        @DisplayName("Reject input when unit is forever")
        void until_ShouldThrowUnsupportedTemporalTypeExceptionWhenUnitIsForever() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            thenThrownBy(() -> value.until(value, ChronoUnit.FOREVER))
                    .as("Reject input when unit is forever")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Forever");
        }

        @Test
        @DisplayName("Measure elapsed time when crossing midnight")
        void until_ShouldMeasureElapsedTimeWhenCrossingMidnight() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);
            var end = value.plus(15, ChronoUnit.HOURS);

            // when & then
            for (var unit : ChronoUnit.values()) {
                if (unit.isTimeBased()) {
                    var expected = value.toGregorian().until(end.toGregorian(), unit);

                    then(value.until(end, unit)).as("Forward %s", unit).isEqualTo(expected);
                    then(end.until(value, unit)).as("Backward %s", unit).isEqualTo(-expected);
                }
            }
        }

        @Test
        @DisplayName("Truncate incomplete days when times straddle midnight")
        void until_ShouldTruncateIncompleteDaysWhenTimesStraddleMidnight() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when & then
            then(value.until(value.plusHours(23), ChronoUnit.DAYS)).as("Short positive day").isEqualTo(0L);
            then(value.until(value.minusHours(23), ChronoUnit.DAYS)).as("Short negative day").isEqualTo(0L);
            then(value.until(value.plusDays(1), ChronoUnit.DAYS)).as("Whole day").isEqualTo(1L);
        }

        @Test
        @DisplayName("Count whole days when end precedes start")
        void until_ShouldCountWholeDaysWhenEndPrecedesStart() {
            // given
            var start = JalaliLocalDateTime.of(1403, 1, 1, 12, 0);

            // when & then
            then(start.until(start.minusDays(1), ChronoUnit.DAYS)).as("Full day backwards").isEqualTo(-1L);
            then(start.until(start.minusDays(1), ChronoUnit.HOURS)).as("Full day in hours").isEqualTo(-24L);
            then(start.until(start.plusDays(2), ChronoUnit.HOURS)).as("Two days in hours").isEqualTo(48L);
        }
    }

    @Nested
    class AtZoneTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void atZone_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.atZone(ZoneOffset.UTC).toLocalDateTime();

            // then
            then(result).as("Preserve local fields").isEqualTo(value);
        }
    }

    @Nested
    class ToInstantTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void toInstant_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.toInstant(ZoneOffset.UTC);

            // then
            then(result).as("Preserve local fields").isEqualTo(Instant.parse("2024-03-20T12:30:00Z"));
        }
    }

    @Nested
    class ToEpochSecondTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void toEpochSecond_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.toEpochSecond(ZoneOffset.ofHours(1));

            // then
            then(result).as("Preserve local fields").isEqualTo(Instant.parse("2024-03-20T11:30:00Z").getEpochSecond());
        }
    }

    @Nested
    class ToGregorianTests {

        @Test
        @DisplayName("Preserve calendar day when converting nowruz")
        void toGregorian_ShouldPreserveCalendarDayWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when
            var result = value.toGregorian();

            // then
            then(result).as("Preserve calendar day").isEqualTo(LocalDateTime.of(2024, 3, 20, 12, 30, 15, 123456789));
        }
    }

    @Nested
    class FormatTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void format_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.format(DateTimeFormatter.ofPattern("uuuu/MM/dd HH:mm"));

            // then
            then(result).as("Preserve local fields").isEqualTo("1403/01/01 12:30");
        }

        @Test
        @DisplayName("Reject null formatter")
        void format_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when & then
            thenThrownBy(() -> value.format(null))
                    .as("Reject null formatter")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The formatter cannot be null");
        }
    }

    @Nested
    class IsAfterTests {

        @Test
        @DisplayName("Compare timeline when calendars differ")
        void isAfter_ShouldCompareTimelineWhenCalendarsDiffer() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);
            var iso = LocalDateTime.of(2024, 3, 20, 12, 30);

            // when & then
            then(value.isAfter(iso.minusHours(1))).as("Compare with earlier time").isTrue();
            then(value.isAfter(iso.plusHours(1))).as("Compare with later time").isFalse();
            then(value.isAfter(iso.plusHours(0))).as("Compare with same time").isFalse();
        }
    }

    @Nested
    class IsBeforeTests {

        @Test
        @DisplayName("Compare timeline when calendars differ")
        void isBefore_ShouldCompareTimelineWhenCalendarsDiffer() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);
            var iso = LocalDateTime.of(2024, 3, 20, 12, 30);

            // when & then
            then(value.isBefore(iso.minusHours(1))).as("Compare with earlier time").isFalse();
            then(value.isBefore(iso.plusHours(1))).as("Compare with later time").isTrue();
            then(value.isBefore(iso.plusHours(0))).as("Compare with same time").isFalse();
        }
    }

    @Nested
    class IsEqualTests {

        @Test
        @DisplayName("Compare timeline when calendars differ")
        void isEqual_ShouldCompareTimelineWhenCalendarsDiffer() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);
            var iso = LocalDateTime.of(2024, 3, 20, 12, 30);

            // when & then
            then(value.isEqual(iso.minusHours(1))).as("Compare with earlier time").isFalse();
            then(value.isEqual(iso.plusHours(1))).as("Compare with later time").isFalse();
            then(value.isEqual(iso.plusHours(0))).as("Compare with same time").isTrue();
        }
    }

    @Nested
    class QueryTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void query_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.query(TemporalQueries.localDate());

            // then
            then(result).as("Preserve local fields").isEqualTo(LocalDate.of(2024, 3, 20));
        }
    }

    @Nested
    class AdjustIntoTests {

        @Test
        @DisplayName("Preserve local fields when converting nowruz")
        void adjustInto_ShouldPreserveLocalFieldsWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30);

            // when
            var result = value.adjustInto(LocalDateTime.MIN);

            // then
            then(result).as("Preserve local fields").isEqualTo(LocalDateTime.of(2024, 3, 20, 12, 30));
        }
    }

    @Nested
    class EqualsTests {

        @SuppressWarnings({"EqualsWithItself", "EqualsBetweenInconvertibleTypes"})
        @Test
        @DisplayName("Compare components when values differ")
        void equals_ShouldCompareComponentsWhenValuesDiffer() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

            // when & then
            then(value.equals(value)).as("Reflexivity").isTrue();
            then(value.equals("other")).as("Different type").isFalse();
            then(value.equals(value.plusDays(1))).as("Different component 1").isFalse();
            then(value.equals(value.plusNanos(1))).as("Different component 2").isFalse();
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Match when values are equal")
        void hashCode_ShouldMatchWhenValuesAreEqual() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);
            var copy = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 3, 4);

            // when
            var result = value.toString();

            // then
            then(result).as("Render canonical text").isEqualTo("1403-01-01T03:04");
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789);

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
            var type = JalaliLocalDateTime.class;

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

    private enum NoOpUnit implements TemporalUnit {
        INSTANCE;

        @Override
        public Duration getDuration() {
            return ChronoUnit.DAYS.getDuration();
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

    private enum UnsupportedField implements TemporalField {
        INSTANCE;

        @Override
        public TemporalUnit getBaseUnit() {
            return ChronoUnit.DAYS;
        }

        @Override
        public TemporalUnit getRangeUnit() {
            return ChronoUnit.FOREVER;
        }

        @Override
        public ValueRange range() {
            return ValueRange.of(0, 1);
        }

        @Override
        public boolean isDateBased() {
            return false;
        }

        @Override
        public boolean isTimeBased() {
            return false;
        }

        @Override
        public boolean isSupportedBy(TemporalAccessor temporal) {
            return false;
        }

        @Override
        public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
            return range();
        }

        @Override
        public long getFrom(TemporalAccessor temporal) {
            return 0L;
        }

        @Override
        public <R extends Temporal> R adjustInto(R temporal, long newValue) {
            return temporal;
        }
    }
}
