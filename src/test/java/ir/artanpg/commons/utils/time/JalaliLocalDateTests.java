package ir.artanpg.commons.utils.time;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import ir.artanpg.commons.utils.time.temporal.JalaliFields;
import ir.artanpg.commons.utils.time.temporal.JalaliUnits;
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
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link JalaliLocalDate}.
 *
 * @author Mohammad Yazdian
 */
class JalaliLocalDateTests {

    @Nested
    class GetYearTests {

        @Test
        @DisplayName("Return year when reading nowruz")
        void getYear_ShouldReturnYearWhenReadingNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.getDayOfWeek();

            // then
            then(result).as("Return day of week").isEqualTo(JalaliDayOfWeek.WEDNESDAY);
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
            var result = JalaliLocalDate.now(clock);

            // then
            then(result).as("Use clock zone").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Read current value when using system zone")
        void now_ShouldReadCurrentValueWhenUsingSystemZone() {
            // given
            var zone = ZoneId.systemDefault();
            var before = LocalDate.now(zone);

            // when
            var result = JalaliLocalDate.now().toGregorian();

            // then
            var after = LocalDate.now(zone);
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }

        @Test
        @DisplayName("Read current value when using utc")
        void now_ShouldReadCurrentValueWhenUsingUtc() {
            // given
            var zone = ZoneOffset.UTC;
            var before = LocalDate.now(zone);

            // when
            var result = JalaliLocalDate.now(zone).toGregorian();

            // then
            var after = LocalDate.now(zone);
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }
    }

    @Nested
    class OfTests {

        @Test
        @DisplayName("Accept named month when year is1403")
        void of_ShouldAcceptNamedMonthWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliLocalDate.of(1403, JalaliMonth.FARVARDIN, 1);

            // then
            then(result).as("Accept named month").isEqualTo(value);
        }

        @Test
        @DisplayName("Reject input when day is zero")
        void of_ShouldThrowDateTimeExceptionWhenDayIsZero() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.of(1403, 1, 0))
                    .as("Reject input when day is zero")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid date FARVARDIN 0");
        }

        @Test
        @DisplayName("Reject input when month is short")
        void of_ShouldThrowDateTimeExceptionWhenMonthIsShort() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.of(1403, 7, 31))
                    .as("Reject input when month is short")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid date MEHR 31");
        }

        @Test
        @DisplayName("Reject input when year is common")
        void of_ShouldThrowDateTimeExceptionWhenYearIsCommon() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.of(1402, 12, 30))
                    .as("Reject input when year is common")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid date ESFAND 30, as 1402 is not a leap year");
        }

        @Test
        @DisplayName("Reject input when leap year esfand exceeds limit")
        void of_ShouldThrowDateTimeExceptionWhenLeapYearEsfandExceedsLimit() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.of(1403, 12, 31))
                    .as("Reject input when leap year esfand exceeds limit")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid date ESFAND 31");
        }
    }

    @Nested
    class FromGregorianTests {

        @Test
        @DisplayName("Convert nowruz when Gregorian date supplied")
        void fromGregorian_ShouldConvertNowruzWhenGregorianDateSupplied() {
            // given
            var source = LocalDate.of(2024, 3, 20);

            // when
            var result = JalaliLocalDate.fromGregorian(source);

            // then
            then(result).as("Convert nowruz").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }
    }

    @Nested
    class ParseTests {

        @Test
        @DisplayName("Read jalali text when default parser used")
        void parse_ShouldReadJalaliTextWhenDefaultParserUsed() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliLocalDate.parse(value.toString());

            // then
            then(result).as("Read jalali text").isEqualTo(value);
        }

        @Test
        @DisplayName("Preserve day when formatter has iso chronology")
        void parse_ShouldPreserveDayWhenFormatterHasIsoChronology() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);
            var formatter = DateTimeFormatter.ISO_LOCAL_DATE;

            // when
            var result = JalaliLocalDate.parse(value.format(formatter), formatter);

            // then
            then(result).as("Preserve day").isEqualTo(value);
        }

        @Test
        @DisplayName("Use jalali when formatter has no calendar")
        void parse_ShouldUseJalaliWhenFormatterHasNoCalendar() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliLocalDate.parse("1403/01/01", DateTimeFormatter.ofPattern("uuuu/MM/dd"));

            // then
            then(result).as("Use jalali").isEqualTo(value);
        }
    }

    @Nested
    class FromTests {

        @Test
        @DisplayName("Reuse instance when already jalali")
        void from_ShouldReuseInstanceWhenAlreadyJalali() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliLocalDate.from(value);

            // then
            then(result).as("Reuse instance").isSameAs(value);
        }

        @Test
        @DisplayName("Read Gregorian fields when converting")
        void from_ShouldReadGregorianFieldsWhenConverting() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliLocalDate.from(LocalDate.of(2024, 3, 20));

            // then
            then(result).as("Read Gregorian fields").isEqualTo(value);
        }
    }

    @Nested
    class OfEpochDayTests {

        @Test
        @DisplayName("Include endpoints when day is in range")
        void ofEpochDay_ShouldIncludeEndpointsWhenDayIsInRange() {
            //give

            // when & then
            then(JalaliLocalDate.ofEpochDay(-492267)).as("Minimum date").isEqualTo(JalaliLocalDate.of(1, 1, 1));
            then(JalaliLocalDate.ofEpochDay(668106)).as("Maximum date").isEqualTo(JalaliLocalDate.of(3177, 12, 29));
        }

        @Test
        @DisplayName("Preserve every day when converting across supported range")
        void ofEpochDay_ShouldPreserveEveryDayWhenConvertingAcrossSupportedRange() {
            // given
            var first = LocalDate.of(622, 3, 22).toEpochDay();
            var last = LocalDate.of(3799, 3, 19).toEpochDay();

            // when & then
            for (long day = first; day <= last; day++) {
                var date = JalaliLocalDate.ofEpochDay(day);

                then(date.toEpochDay())
                        .as("Epoch day %d", day)
                        .isEqualTo(day);
                then(date.getDayOfWeek().toIsoDayOfWeek())
                        .as("Weekday at %d", day)
                        .isEqualTo(LocalDate.ofEpochDay(day).getDayOfWeek());
            }
        }

        @Test
        @DisplayName("Reject input when minimum long")
        void ofEpochDay_ShouldThrowDateTimeExceptionWhenMinimumLong() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.ofEpochDay(Long.MIN_VALUE))
                    .as("Reject input when minimum long")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): " + Long.MIN_VALUE);
        }

        @Test
        @DisplayName("Reject input when maximum long")
        void ofEpochDay_ShouldThrowDateTimeExceptionWhenMaximumLong() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.ofEpochDay(Long.MAX_VALUE))
                    .as("Reject input when maximum long")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): " + Long.MAX_VALUE);
        }

        @Test
        @DisplayName("Reject input when below range")
        void ofEpochDay_ShouldThrowDateTimeExceptionWhenBelowRange() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.ofEpochDay(-492268L))
                    .as("Reject input when below range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): " + -492268L);
        }

        @Test
        @DisplayName("Reject input when above range")
        void ofEpochDay_ShouldThrowDateTimeExceptionWhenAboveRange() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.ofEpochDay(668107L))
                    .as("Reject input when above range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for EpochDay (valid values -492267 - 668106): " + 668107L);
        }
    }

    @Nested
    class OfJulianDaysTests {

        @Test
        @DisplayName("Identify unix epoch when year is1403")
        void ofJulianDays_ShouldIdentifyUnixEpochWhenYearIs1403() {
            //give

            // when
            var result = JalaliLocalDate.ofJulianDays(2440588);

            // then
            then(result).as("Identify unix epoch").isEqualTo(JalaliLocalDate.of(1348, 10, 11));
        }
    }

    @Nested
    class EpochDayOfNowruzTests {

        @Test
        @DisplayName("Count epoch days when year is1403")
        void epochDayOfNowruz_ShouldCountEpochDaysWhenYearIs1403() {
            //give

            // when
            var result = JalaliLocalDate.epochDayOfNowruz(1403);

            // then
            then(result).as("Count epoch days").isEqualTo(19802L);
        }

        @Test
        @DisplayName("Reject input when below minimum")
        void epochDayOfNowruz_ShouldThrowDateTimeExceptionWhenBelowMinimum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.epochDayOfNowruz(-1))
                    .as("Reject input when below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali calculation year: -1");
        }

        @Test
        @DisplayName("Reject input when above maximum")
        void epochDayOfNowruz_ShouldThrowDateTimeExceptionWhenAboveMaximum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.epochDayOfNowruz(3180))
                    .as("Reject input when above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali calculation year: 3180");
        }
    }

    @Nested
    class GetChronologyTests {

        @Test
        @DisplayName("Return chronology when reading nowruz")
        void getChronology_ShouldReturnChronologyWhenReadingNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.getChronology();

            // then
            then(result).as("Return chronology").isEqualTo(JalaliChronology.INSTANCE);
        }
    }

    @Nested
    class LengthOfMonthTests {

        @Test
        @DisplayName("Count Farvardin days when year is1403")
        void lengthOfMonth_ShouldCountFarvardinDaysWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.lengthOfMonth();

            // then
            then(result).as("Count Farvardin days").isEqualTo(31);
        }
    }

    @Nested
    class UntilTests {

        @Test
        @DisplayName("Count quarters when unit is custom")
        void until_ShouldCountQuartersWhenUnitIsCustom() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.until(value.plus(7, ChronoUnit.MONTHS), JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Count quarters").isEqualTo(2L);
        }

        @Test
        @DisplayName("Reject input when unit is forever")
        void until_ShouldThrowUnsupportedTemporalTypeExceptionWhenUnitIsForever() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.until(value, ChronoUnit.FOREVER))
                    .as("Reject input when unit is forever")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Forever");
        }

        @Test
        @DisplayName("Use correct scale when unit varies")
        void until_ShouldUseCorrectScaleWhenUnitVaries() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.until(value.plus(1, ChronoUnit.DAYS), ChronoUnit.DAYS))
                    .as("DAYS distance")
                    .isEqualTo(1L);
            then(value.until(value.plus(1, ChronoUnit.WEEKS), ChronoUnit.WEEKS))
                    .as("WEEKS distance")
                    .isEqualTo(1L);
            then(value.until(value.plus(1, ChronoUnit.MONTHS), ChronoUnit.MONTHS))
                    .as("MONTHS distance")
                    .isEqualTo(1L);
            then(value.until(value.plus(1, ChronoUnit.YEARS), ChronoUnit.YEARS))
                    .as("YEARS distance")
                    .isEqualTo(1L);
            then(value.until(value.plus(1, ChronoUnit.DECADES), ChronoUnit.DECADES))
                    .as("DECADES distance")
                    .isEqualTo(1L);
            then(value.until(value.plus(1, ChronoUnit.CENTURIES), ChronoUnit.CENTURIES))
                    .as("CENTURIES distance")
                    .isEqualTo(1L);
            then(value.until(value.plus(1, ChronoUnit.MILLENNIA), ChronoUnit.MILLENNIA))
                    .as("MILLENNIA distance")
                    .isEqualTo(1L);
            then(value.until(value.plus(0, ChronoUnit.ERAS), ChronoUnit.ERAS))
                    .as("ERAS distance")
                    .isEqualTo(0L);
        }
    }

    @Nested
    class IsSupportedTests {

        @Test
        @DisplayName("Distinguish fields when calendar and clock data differ")
        void isSupported_ShouldDistinguishFieldsWhenCalendarAndClockDataDiffer() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.isSupported(ChronoField.YEAR)).as("Year").isTrue();
            then(value.isSupported(ChronoField.HOUR_OF_DAY)).as("Clock field").isFalse();
            then(value.isSupported(ChronoField.INSTANT_SECONDS)).as("Instant field").isFalse();
            then(value.isSupported(JalaliFields.WEEK_OF_MONTH)).as("Custom week").isTrue();
            then(value.isSupported(ChronoUnit.FOREVER)).as("Unbounded unit").isFalse();
            then(value.isSupported(JalaliUnits.QUARTER_YEARS)).as("Custom quarter").isTrue();
        }

        @Test
        @DisplayName("Return false when argument is null")
        void isSupported_ShouldReturnFalseWhenArgumentIsNull() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);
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
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.isSupported(UnsupportedField.INSTANCE)).as("Unsupported custom field").isFalse();
        }

        @Test
        @DisplayName("Accept date based unit when enumerated")
        void isSupported_ShouldAcceptDateBasedUnitWhenEnumerated() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.isSupported(ChronoUnit.DAYS)).as("Date based unit").isTrue();
        }

        @Test
        @DisplayName("Reject custom unit when unsupported")
        void isSupported_ShouldRejectCustomUnitWhenUnsupported() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.isSupported(NoOpUnit.INSTANCE)).as("Unsupported custom unit").isFalse();
        }
    }

    @Nested
    class LengthOfYearTests {

        @Test
        @DisplayName("Count leap days when year is1403")
        void lengthOfYear_ShouldCountLeapDaysWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.lengthOfYear();

            // then
            then(result).as("Count leap days").isEqualTo(366);
        }
    }

    @Nested
    class WithTests {

        @Test
        @DisplayName("Apply quarter when custom field supplied")
        void with_ShouldApplyQuarterWhenCustomFieldSupplied() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.with(JalaliFields.QUARTER_OF_YEAR, 2);

            // then
            then(result).as("Apply quarter").isEqualTo(value.plus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Reject input when field requires zone")
        void with_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldRequiresZone() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.with(ChronoField.OFFSET_SECONDS, 1))
                    .as("Reject input when field requires zone")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: OffsetSeconds");
        }

        @Test
        @DisplayName("Adjust to month end when year is1403")
        void with_ShouldAdjustToMonthEndWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.with(TemporalAdjusters.lastDayOfMonth());

            // then
            then(result).as("Adjust to month end").isEqualTo(JalaliLocalDate.of(1403, 1, 31));
        }

        @Test
        @DisplayName("Preserve date when setting each field to its value")
        void with_ShouldPreserveDateWhenSettingEachFieldToItsValue() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            for (var field : ChronoField.values()) {
                if (field.isDateBased()) {
                    var current = value.getLong(field);

                    then(value.range(field).isValidValue(current)).as("Valid range for %s", field).isTrue();
                    then(value.with(field, current)).as("Identity for %s", field).isEqualTo(value);
                }
            }
        }
    }

    @Nested
    class PlusTests {

        @Test
        @DisplayName("Apply period when amount is calendar based")
        void plus_ShouldApplyPeriodWhenAmountIsCalendarBased() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plus(JalaliPeriod.ofMonths(1));

            // then
            then(result).as("Apply period").isEqualTo(value.plus(1, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Delegate when unit is quarter")
        void plus_ShouldDelegateWhenUnitIsQuarter() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plus(1, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate").isEqualTo(value.plus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Reject input when unit is forever")
        void plus_ShouldThrowUnsupportedTemporalTypeExceptionWhenUnitIsForever() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.plus(1, ChronoUnit.FOREVER))
                    .as("Reject input when unit is forever")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Forever");
        }

        @Test
        @DisplayName("Use correct scale when unit varies")
        void plus_ShouldUseCorrectScaleWhenUnitVaries() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.plus(1, ChronoUnit.DAYS))
                    .as("DAYS increment")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 2));
            then(value.plus(1, ChronoUnit.WEEKS))
                    .as("WEEKS increment")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 8));
            then(value.plus(1, ChronoUnit.MONTHS))
                    .as("MONTHS increment")
                    .isEqualTo(JalaliLocalDate.of(1403, 2, 1));
            then(value.plus(1, ChronoUnit.YEARS))
                    .as("YEARS increment")
                    .isEqualTo(JalaliLocalDate.of(1404, 1, 1));
            then(value.plus(1, ChronoUnit.DECADES))
                    .as("DECADES increment")
                    .isEqualTo(JalaliLocalDate.of(1413, 1, 1));
            then(value.plus(1, ChronoUnit.CENTURIES))
                    .as("CENTURIES increment")
                    .isEqualTo(JalaliLocalDate.of(1503, 1, 1));
            then(value.plus(1, ChronoUnit.MILLENNIA))
                    .as("MILLENNIA increment")
                    .isEqualTo(JalaliLocalDate.of(2403, 1, 1));
            then(value.plus(0, ChronoUnit.ERAS))
                    .as("ERAS increment")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Reuse instance when year amount is zero")
        void plus_ShouldReuseInstanceWhenYearAmountIsZero() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plus(0, ChronoUnit.YEARS);

            // then
            then(result).as("Reuse instance").isSameAs(value);
        }
    }

    @Nested
    class MinusTests {

        @Test
        @DisplayName("Apply period when amount is calendar based")
        void minus_ShouldApplyPeriodWhenAmountIsCalendarBased() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minus(JalaliPeriod.ofMonths(1));

            // then
            then(result).as("Apply period").isEqualTo(value.minus(1, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Delegate when unit is quarter")
        void minus_ShouldDelegateWhenUnitIsQuarter() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minus(1, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate").isEqualTo(value.minus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minus_ShouldThrowArithmeticExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.minus(Long.MIN_VALUE, ChronoUnit.DAYS))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("long overflow");
        }

        @Test
        @DisplayName("Delegate to unit when amount is long minimum")
        void minus_ShouldDelegateToUnitWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minus(Long.MIN_VALUE, NoOpUnit.INSTANCE);

            // then
            then(result).as("Delegate to unit").isSameAs(value);
        }
    }

    @Nested
    class PlusWeeksTests {

        @Test
        @DisplayName("Move one week when starting at nowruz")
        void plusWeeks_ShouldMoveOneWeekWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plusWeeks(1);

            // then
            then(result).as("Move one week").isEqualTo(JalaliLocalDate.of(1403, 1, 8));
        }
    }

    @Nested
    class MinusWeeksTests {

        @Test
        @DisplayName("Move one week when starting at nowruz")
        void minusWeeks_ShouldMoveOneWeekWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minusWeeks(1);

            // then
            then(result).as("Move one week").isEqualTo(JalaliLocalDate.of(1402, 12, 23));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusWeeks_ShouldThrowArithmeticExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.minusWeeks(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("long overflow");
        }
    }

    @Nested
    class MinusYearsTests {

        @Test
        @DisplayName("Move one year when starting at nowruz")
        void minusYears_ShouldMoveOneYearWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minusYears(1);

            // then
            then(result).as("Move one year").isEqualTo(JalaliLocalDate.of(1402, 1, 1));
        }

        @Test
        @DisplayName("Use common year length when year is1403")
        void minusYears_ShouldUseCommonYearLengthWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minusYears(1).lengthOfYear();

            // then
            then(result).as("Use common year length").isEqualTo(365);
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusYears_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minusMonths(1);

            // then
            then(result).as("Move one month").isEqualTo(JalaliLocalDate.of(1402, 12, 1));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusMonths_ShouldThrowDateTimeExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.minusMonths(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -768614336404563248");
        }
    }

    @Nested
    class MinusDaysTests {

        @Test
        @DisplayName("Move one day when starting at nowruz")
        void minusDays_ShouldMoveOneDayWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.minusDays(1);

            // then
            then(result).as("Move one day").isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Reject input when amount is long minimum")
        void minusDays_ShouldThrowArithmeticExceptionWhenAmountIsLongMinimum() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.minusDays(Long.MIN_VALUE))
                    .as("Reject input when amount is long minimum")
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("long overflow");
        }
    }

    @Nested
    class WithYearTests {

        @Test
        @DisplayName("Update year when value is valid")
        void withYear_ShouldUpdateYearWhenValueIsValid() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.withYear(1404).getYear();

            // then
            then(result).as("Update year").isEqualTo(1404);
        }

        @Test
        @DisplayName("Clamp esfand when target is common")
        void withYear_ShouldClampEsfandWhenTargetIsCommon() {
            // given
            var leap = JalaliLocalDate.of(1403, 12, 30);

            // when & then
            then(leap.withYear(1404)).as("Last valid day").isEqualTo(JalaliLocalDate.of(1404, 12, 29));
            then(leap.withYear(1399)).as("Leap day retained").isEqualTo(JalaliLocalDate.of(1399, 12, 30));
        }
    }

    @Nested
    class WithMonthTests {

        @Test
        @DisplayName("Update month when value is valid")
        void withMonth_ShouldUpdateMonthWhenValueIsValid() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.withMonth(2).getMonthValue();

            // then
            then(result).as("Update month").isEqualTo(2);
        }

        @Test
        @DisplayName("Use month enum when month is named")
        void withMonth_ShouldUseMonthEnumWhenMonthIsNamed() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.withDayOfYear(32).getDayOfYear();

            // then
            then(result).as("Update day of year").isEqualTo(32);
        }
    }

    @Nested
    class GetLongTests {

        @Test
        @DisplayName("Delegate when field is custom")
        void getLong_ShouldDelegateWhenFieldIsCustom() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.getLong(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isEqualTo(1L);
        }

        @Test
        @DisplayName("Reject input when field requires zone")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldRequiresZone() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.get(ChronoField.YEAR)).as("Year").isEqualTo(1403);
            then(value.get(ChronoField.MONTH_OF_YEAR)).as("Month").isEqualTo(1);
            then(value.get(ChronoField.DAY_OF_MONTH)).as("Day").isEqualTo(1);
            then(value.get(ChronoField.DAY_OF_YEAR)).as("Day of year").isEqualTo(1);
            then(value.get(JalaliFields.QUARTER_OF_YEAR)).as("Quarter").isEqualTo(1);
        }

        @Test
        @DisplayName("Reject unsupported field when queried")
        void get_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.get(ChronoField.OFFSET_SECONDS))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: OffsetSeconds");
        }
    }

    @Nested
    class FormatTests {

        @Test
        @DisplayName("Format date when formatter is valid")
        void format_ShouldFormatDateWhenFormatterIsValid() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);
            var formatter = DateTimeFormatter.ofPattern("uuuu/MM/dd");

            // when
            var result = value.format(formatter);

            // then
            then(result).as("Format date").isEqualTo("1403/01/01");
        }

        @Test
        @DisplayName("Reject null formatter")
        void format_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.format(null))
                    .as("Reject null formatter")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The formatter cannot be null");
        }
    }

    @Nested
    class PlusYearsTests {

        @Test
        @DisplayName("Move one year when starting at nowruz")
        void plusYears_ShouldMoveOneYearWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plusYears(1);

            // then
            then(result).as("Move one year").isEqualTo(JalaliLocalDate.of(1404, 1, 1));
        }

        @Test
        @DisplayName("Return same date when amount is zero")
        void plusYears_ShouldReturnSameDateWhenAmountIsZero() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plusYears(0);

            // then
            then(result).as("Return same date").isSameAs(value);
        }
    }

    @Nested
    class PlusMonthsTests {

        @Test
        @DisplayName("Move one month when starting at nowruz")
        void plusMonths_ShouldMoveOneMonthWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plusMonths(1);

            // then
            then(result).as("Move one month").isEqualTo(JalaliLocalDate.of(1403, 2, 1));
        }
    }

    @Nested
    class PlusDaysTests {

        @Test
        @DisplayName("Move one day when starting at nowruz")
        void plusDays_ShouldMoveOneDayWhenStartingAtNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.plusDays(1);

            // then
            then(result).as("Move one day").isEqualTo(JalaliLocalDate.of(1403, 1, 2));
        }
    }

    @Nested
    class IsLeapYearTests {

        @Test
        @DisplayName("Identify leap year when year is1403")
        void isLeapYear_ShouldIdentifyLeapYearWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.isLeapYear();

            // then
            then(result).as("Identify leap year").isTrue();
        }

        @Test
        @DisplayName("Reject input when below minimum")
        void isLeapYear_ShouldThrowDateTimeExceptionWhenBelowMinimum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.isLeapYear(-1))
                    .as("Reject input when below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali year: -1");
        }

        @Test
        @DisplayName("Reject input when above maximum")
        void isLeapYear_ShouldThrowDateTimeExceptionWhenAboveMaximum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliLocalDate.isLeapYear(3180))
                    .as("Reject input when above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali year: 3180");
        }
    }

    @Nested
    class ToGregorianTests {

        @Test
        @DisplayName("Preserve calendar day when converting nowruz")
        void toGregorian_ShouldPreserveCalendarDayWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.toGregorian();

            // then
            then(result).as("Preserve calendar day").isEqualTo(LocalDate.of(2024, 3, 20));
        }
    }

    @Nested
    class AtTimeTests {

        @Test
        @DisplayName("Combine with noon when year is1403")
        void atTime_ShouldCombineWithNoonWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.atTime(LocalTime.NOON);

            // then
            then(result).as("Combine with noon").isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 12, 0));
        }
    }

    @Nested
    class ToEpochDayTests {

        @Test
        @DisplayName("Count days since epoch when year is1403")
        void toEpochDay_ShouldCountDaysSinceEpochWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.toEpochDay();

            // then
            then(result).as("Count days since epoch").isEqualTo(19802L);
        }
    }

    @Nested
    class ToJulianDayTests {

        @Test
        @DisplayName("Compute Julian number when year is1403")
        void toJulianDay_ShouldComputeJulianNumberWhenYearIs1403() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.toJulianDay();

            // then
            then(result).as("Compute Julian number").isEqualTo(2460390L);
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Delegate when field is custom")
        void range_ShouldDelegateWhenFieldIsCustom() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = value.range(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate").isEqualTo(ValueRange.of(1, 4));
        }

        @Test
        @DisplayName("Reject input when field requires zone")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldRequiresZone() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> value.range(ChronoField.OFFSET_SECONDS))
                    .as("Reject input when field requires zone")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: OffsetSeconds");
        }
    }

    @Nested
    class EqualsTests {

        @SuppressWarnings({"EqualsWithItself", "EqualsBetweenInconvertibleTypes"})
        @Test
        @DisplayName("Compare components when values differ")
        void equals_ShouldCompareComponentsWhenValuesDiffer() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(value.equals(value)).as("Reflexivity").isTrue();
            then(value.equals("other")).as("Different type").isFalse();
            then(value.equals(value.withYear(1402))).as("Different component 1").isFalse();
            then(value.equals(value.withMonth(2))).as("Different component 2").isFalse();
            then(value.equals(value.withDayOfMonth(2))).as("Different component 3").isFalse();
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Match when values are equal")
        void hashCode_ShouldMatchWhenValuesAreEqual() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);
            var copy = JalaliLocalDate.of(1403, 1, 1);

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
            var value = JalaliLocalDate.of(7, 2, 3);

            // when
            var result = value.toString();

            // then
            then(result).as("Render canonical text").isEqualTo("0007-02-03");
        }

        @Test
        @DisplayName("Render canonical text when month and day are two digits")
        void toString_ShouldRenderCanonicalTextWhenMonthAndDayAreTwoDigits() {
            // given
            var value = JalaliLocalDate.of(1403, 12, 29);

            // when
            var result = value.toString();

            // then
            then(result).as("Render canonical text").isEqualTo("1403-12-29");
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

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
            var type = JalaliLocalDate.class;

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
