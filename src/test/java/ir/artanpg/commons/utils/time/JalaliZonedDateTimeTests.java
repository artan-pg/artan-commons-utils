package ir.artanpg.commons.utils.time;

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
import java.time.Instant;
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
import java.time.temporal.TemporalUnit;
import java.time.temporal.ValueRange;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliZonedDateTime}.
 *
 * @author Mohammad Yazdian
 */
class JalaliZonedDateTimeTests {

    @Nested
    class NowTests {

        @Test
        @DisplayName("Use clock zone when instant precedes nowruz")
        void now_ShouldUseClockZoneWhenInstantPrecedesNowruz() {
            // given
            var zone = ZoneId.of("Asia/Tehran");
            var clock = Clock.fixed(Instant.parse("2024-03-19T21:00:00Z"), zone);

            // when
            var result = JalaliZonedDateTime.now(clock);

            // then
            then(result).as("Use clock zone").isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 0, 30).atZone(zone));
        }

        @Test
        @DisplayName("Read current value when using system zone")
        void now_ShouldReadCurrentValueWhenUsingSystemZone() {
            // given
            var before = Instant.now();

            // when
            var result = JalaliZonedDateTime.now().toInstant();

            // then
            var after = Instant.now();
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }

        @Test
        @DisplayName("Read current value when using utc")
        void now_ShouldReadCurrentValueWhenUsingUtc() {
            // given
            var zone = ZoneOffset.UTC;
            var before = Instant.now();

            // when
            var result = JalaliZonedDateTime.now(zone).toInstant();

            // then
            var after = Instant.now();
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }
    }

    @Nested
    class OfTests {

        @Test
        @DisplayName("Resolve offset when wall time repeats")
        void of_ShouldResolveOffsetWhenWallTimeRepeats() {
            // given
            var zone = ZoneId.of("America/New_York");
            var local = JalaliLocalDateTime.of(1403, 8, 13, 1, 30);

            // when
            var result = JalaliZonedDateTime.of(local.toLocalDate(), local.toLocalTime(), zone).getOffset();

            // then
            then(result).as("Resolve offset").isEqualTo(ZoneOffset.ofHours(-4));
        }
    }

    @Nested
    class OfLocalTests {

        @Test
        @DisplayName("Resolve offset when wall time repeats")
        void ofLocal_ShouldResolveOffsetWhenWallTimeRepeats() {
            // given
            var zone = ZoneId.of("America/New_York");
            var local = JalaliLocalDateTime.of(1403, 8, 13, 1, 30);
            var late = JalaliZonedDateTime.ofLocal(local, zone, ZoneOffset.ofHours(-5));

            // when
            var result = late.toInstant();

            // then
            then(result).as("Resolve offset").isEqualTo(Instant.parse("2024-11-03T06:30:00Z"));
        }
    }

    @Nested
    class OfInstantTests {

        @Test
        @DisplayName("Resolve offset when wall time repeats")
        void ofInstant_ShouldResolveOffsetWhenWallTimeRepeats() {
            // given
            var zone = ZoneId.of("America/New_York");
            var local = JalaliLocalDateTime.of(1403, 8, 13, 1, 30);
            var late = JalaliZonedDateTime.ofLocal(local, zone, ZoneOffset.ofHours(-5));

            // when
            var result = JalaliZonedDateTime.ofInstant(late.toInstant(), zone);

            // then
            then(result).as("Resolve offset").isEqualTo(late);
        }
    }

    @Nested
    class FromGregorianTests {

        @Test
        @DisplayName("Convert nowruz when Gregorian date supplied")
        void fromGregorian_ShouldConvertNowruzWhenGregorianDateSupplied() {
            // given
            var source = LocalDateTime.of(2024, 3, 20, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = JalaliZonedDateTime.fromGregorian(source);

            // then
            then(result)
                    .as("Convert nowruz").isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789)
                            .atZone(ZoneOffset.UTC));
        }
    }

    @Nested
    class FromTests {

        @Test
        @DisplayName("Reuse instance when already jalali")
        void from_ShouldReuseInstanceWhenAlreadyJalali() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = JalaliZonedDateTime.from(value);

            // then
            then(result).as("Reuse instance").isSameAs(value);
        }

        @Test
        @DisplayName("Read Gregorian fields when converting")
        void from_ShouldReadGregorianFieldsWhenConverting() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            LocalDateTime localDateTime = LocalDateTime.of(2024, 3, 20, 12, 30, 15, 123456789);
            var result = JalaliZonedDateTime.from(localDateTime.atZone(ZoneOffset.UTC));

            // then
            then(result).as("Read Gregorian fields").isEqualTo(value);
        }

        @Test
        @DisplayName("Reject input when date is missing")
        void from_ShouldThrowDateTimeExceptionWhenDateIsMissing() {
            //give

            // when & then
            thenThrownBy(() -> JalaliZonedDateTime.from(LocalTime.NOON))
                    .as("Reject input when date is missing")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliZonedDateTime from TemporalAccessor: 12:00 of type " +
                            "java.time.LocalTime");
        }

        @Test
        @DisplayName("Resolve local fields when instant is missing")
        void from_ShouldResolveLocalFieldsWhenInstantIsMissing() {
            // given
            var local = new LocalFields(LocalDateTime.of(2024, 3, 20, 12, 30), ZoneOffset.ofHours(4));

            // when
            var result = JalaliZonedDateTime.from(local);

            // then
            then(result)
                    .as("Resolve local fields")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 12, 30).atZone(ZoneOffset.ofHours(4)));
        }
    }

    @Nested
    class ParseTests {

        @Test
        @DisplayName("Read jalali text when default parser used")
        void parse_ShouldReadJalaliTextWhenDefaultParserUsed() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = JalaliZonedDateTime.parse(value.toString());

            // then
            then(result).as("Read jalali text").isEqualTo(value);
        }

        @Test
        @DisplayName("Preserve day when formatter has iso chronology")
        void parse_ShouldPreserveDayWhenFormatterHasIsoChronology() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);
            var formatter = DateTimeFormatter.ISO_ZONED_DATE_TIME;

            // when
            var result = JalaliZonedDateTime.parse(value.format(formatter), formatter);

            // then
            then(result).as("Preserve day").isEqualTo(value);
        }
    }

    @Nested
    class FormatTests {

        @Test
        @DisplayName("Format zoned date-time when formatter is valid")
        void format_ShouldFormatZonedDateTimeWhenFormatterIsValid() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30).atZone(ZoneOffset.UTC);
            var formatter = DateTimeFormatter.ofPattern("uuuu/MM/dd HH:mm");

            // when
            var result = value.format(formatter);

            // then
            then(result).as("Format zoned date-time").isEqualTo("1403/01/01 12:30");
        }

        @Test
        @DisplayName("Reject null formatter")
        void format_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30).atZone(ZoneOffset.UTC);

            // when & then
            thenThrownBy(() -> value.format(null))
                    .as("Reject null formatter")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The formatter cannot be null");
        }
    }

    @Nested
    class GetYearTests {

        @Test
        @DisplayName("Return year when reading nowruz")
        void getYear_ShouldReturnYearWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.getNano();

            // then
            then(result).as("Return nano").isEqualTo(123456789);
        }
    }

    @Nested
    class GetOffsetTests {

        @Test
        @DisplayName("Return offset when reading nowruz")
        void getOffset_ShouldReturnOffsetWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.getOffset();

            // then
            then(result).as("Return offset").isEqualTo(ZoneOffset.UTC);
        }
    }

    @Nested
    class GetZoneTests {

        @Test
        @DisplayName("Return zone when reading nowruz")
        void getZone_ShouldReturnZoneWhenReadingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.getZone();

            // then
            then(result).as("Return zone").isEqualTo(ZoneOffset.UTC);
        }
    }

    @Nested
    class ToLocalDateTimeTests {

        @Test
        @DisplayName("Resolve offset when wall time repeats")
        void toLocalDateTime_ShouldResolveOffsetWhenWallTimeRepeats() {
            // given
            var zone = ZoneId.of("America/New_York");
            var local = JalaliLocalDateTime.of(1403, 8, 13, 1, 30);
            var early = JalaliZonedDateTime.of(local, zone);

            // when
            var result = early.toLocalDateTime();

            // then
            then(result).as("Resolve offset").isEqualTo(local);
        }
    }

    @Nested
    class ToGregorianTests {

        @Test
        @DisplayName("Preserve calendar day when converting nowruz")
        void toGregorian_ShouldPreserveCalendarDayWhenConvertingNowruz() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.toGregorian();

            // then
            then(result)
                    .as("Preserve calendar day").isEqualTo(LocalDateTime.of(2024, 3, 20, 12, 30, 15, 123456789)
                            .atZone(ZoneOffset.UTC));
        }
    }

    @Nested
    class WithEarlierOffsetAtOverlapTests {

        @Test
        @DisplayName("Resolve offset when wall time repeats")
        void withEarlierOffsetAtOverlap_ShouldResolveOffsetWhenWallTimeRepeats() {
            // given
            var zone = ZoneId.of("America/New_York");
            var local = JalaliLocalDateTime.of(1403, 8, 13, 1, 30);
            var early = JalaliZonedDateTime.of(local, zone);
            var late = JalaliZonedDateTime.ofLocal(local, zone, ZoneOffset.ofHours(-5));

            // when
            var result = late.withEarlierOffsetAtOverlap();

            // then
            then(result).as("Resolve offset").isEqualTo(early);
        }
    }

    @Nested
    class WithLaterOffsetAtOverlapTests {

        @Test
        @DisplayName("Resolve offset when wall time repeats")
        void withLaterOffsetAtOverlap_ShouldResolveOffsetWhenWallTimeRepeats() {
            // given
            var zone = ZoneId.of("America/New_York");
            var local = JalaliLocalDateTime.of(1403, 8, 13, 1, 30);
            var early = JalaliZonedDateTime.of(local, zone);
            var late = JalaliZonedDateTime.ofLocal(local, zone, ZoneOffset.ofHours(-5));

            // when
            var result = early.withLaterOffsetAtOverlap();

            // then
            then(result).as("Resolve offset").isEqualTo(late);
        }
    }

    @Nested
    class WithZoneSameLocalTests {

        @Test
        @DisplayName("Keep requested value when changing zone")
        void withZoneSameLocal_ShouldKeepRequestedValueWhenChangingZone() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 1, 0).atZone(ZoneOffset.UTC);

            // when & then
            then(value.withZoneSameLocal(ZoneOffset.MAX).toLocalDateTime())
                    .as("Change zone")
                    .isEqualTo(value.toLocalDateTime());
            then(value.withZoneSameLocal(ZoneOffset.UTC))
                    .as("Same zone")
                    .isSameAs(value);
        }
    }

    @Nested
    class WithZoneSameInstantTests {

        @Test
        @DisplayName("Keep requested value when changing zone")
        void withZoneSameInstant_ShouldKeepRequestedValueWhenChangingZone() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 1, 0).atZone(ZoneOffset.UTC);

            // when & then
            then(value.withZoneSameInstant(ZoneOffset.MAX).toInstant()).as("Change zone").isEqualTo(value.toInstant());
            then(value.withZoneSameInstant(ZoneOffset.UTC)).as("Same zone").isSameAs(value);
        }
    }

    @Nested
    class IsSupportedTests {

        @Test
        @DisplayName("Distinguish fields when calendar and clock data differ")
        void isSupported_ShouldDistinguishFieldsWhenCalendarAndClockDataDiffer() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when & then
            then(value.isSupported(ChronoField.YEAR)).as("Year").isTrue();
            then(value.isSupported(ChronoField.HOUR_OF_DAY)).as("Clock field").isTrue();
            then(value.isSupported(ChronoField.INSTANT_SECONDS)).as("Instant field").isTrue();
            then(value.isSupported(JalaliFields.WEEK_OF_MONTH)).as("Custom week").isTrue();
            then(value.isSupported(ChronoUnit.FOREVER)).as("Unbounded unit").isFalse();
            then(value.isSupported(JalaliUnits.QUARTER_YEARS)).as("Custom quarter").isTrue();
        }

        @Test
        @DisplayName("Return false when argument is null")
        void isSupported_ShouldReturnFalseWhenArgumentIsNull() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);
            TemporalField field = null;

            // when & then
            then(value.isSupported(field)).as("Null field").isFalse();
        }

        @Test
        @DisplayName("Return false when custom field is unsupported")
        void isSupported_ShouldReturnFalseWhenCustomFieldIsUnsupported() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when & then
            then(value.isSupported(UnsupportedField.INSTANCE)).as("Unsupported custom field").isFalse();
        }
    }

    @Nested
    class WithTests {

        @Test
        @DisplayName("Apply quarter when custom field supplied")
        void with_ShouldApplyQuarterWhenCustomFieldSupplied() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.with(JalaliFields.QUARTER_OF_YEAR, 2);

            // then
            then(result).as("Apply quarter").isEqualTo(value.plus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Preserve valid offset when time repeats")
        void with_ShouldPreserveValidOffsetWhenTimeRepeats() {
            // given
            var zone = ZoneId.of("America/New_York");
            var local = JalaliLocalDateTime.of(1403, 8, 13, 1, 30);
            var early = JalaliZonedDateTime.of(local, zone);
            var late = JalaliZonedDateTime.ofLocal(local, zone, ZoneOffset.ofHours(-5));

            // when & then
            then(late.with(ZoneOffset.UTC)).as("Invalid preferred offset").isEqualTo(late);
            then(late.with(ChronoField.OFFSET_SECONDS, 0)).as("Invalid offset seconds").isEqualTo(late);
            then(late.with(early.getOffset())).as("Other valid offset").isEqualTo(early);
            then(late.with(late.getOffset())).as("Current offset").isEqualTo(late);
            then(late.with(early.toInstant())).as("Instant adjuster").isEqualTo(early);
            then(late.with(ChronoField.INSTANT_SECONDS, early.toEpochSecond())).as("Instant seconds").isEqualTo(early);
            then(late.with(local.toLocalDate())).as("Date only").isEqualTo(late);
            then(late.with(local.toLocalTime())).as("Time only").isEqualTo(late);
            then(late.with(TemporalAdjusters.firstDayOfMonth()).getDayOfMonth()).as("Custom adjuster").isEqualTo(1);
            then(late.with(ChronoField.MINUTE_OF_HOUR, 15).getMinute()).as("Clock field").isEqualTo(15);
        }
    }

    @Nested
    class PlusTests {

        @Test
        @DisplayName("Apply period when amount is calendar based")
        void plus_ShouldApplyPeriodWhenAmountIsCalendarBased() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.plus(JalaliPeriod.ofMonths(1));

            // then
            then(result).as("Apply period").isEqualTo(value.plus(1, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Delegate when unit is quarter")
        void plus_ShouldDelegateWhenUnitIsQuarter() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.plus(1, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate").isEqualTo(value.plus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Add128 days when adding256 half days")
        void plus_ShouldAdd128DaysWhenAdding256HalfDays() {
            // given
            var start = JalaliLocalDateTime.of(1403, 1, 1, 10, 0).atZone(ZoneOffset.UTC);

            // when
            var result = start.plus(256, ChronoUnit.HALF_DAYS);

            // then
            then(result).as("Add128 days").isEqualTo(start.plus(3072, ChronoUnit.HOURS));
        }
    }

    @Nested
    class MinusTests {

        @Test
        @DisplayName("Apply period when amount is calendar based")
        void minus_ShouldApplyPeriodWhenAmountIsCalendarBased() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.minus(JalaliPeriod.ofMonths(1));

            // then
            then(result).as("Apply period").isEqualTo(value.minus(1, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Delegate when unit is quarter")
        void minus_ShouldDelegateWhenUnitIsQuarter() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.minus(1, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate").isEqualTo(value.minus(3, ChronoUnit.MONTHS));
        }

        @Test
        @DisplayName("Match Gregorian instant when subtracting minimum nanos")
        void minus_ShouldMatchGregorianInstantWhenSubtractingMinimumNanos() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
    class UntilTests {

        @Test
        @DisplayName("Count quarters when unit is custom")
        void until_ShouldCountQuartersWhenUnitIsCustom() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when
            var result = value.until(value.plus(7, ChronoUnit.MONTHS), JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Count quarters").isEqualTo(2L);
        }

        @Test
        @DisplayName("Measure elapsed time when crossing midnight")
        void until_ShouldMeasureElapsedTimeWhenCrossingMidnight() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);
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
        @DisplayName("Measure elapsed time when offsets differ at minimum date")
        void until_ShouldMeasureElapsedTimeWhenOffsetsDifferAtMinimumDate() {
            // given
            var local = JalaliLocalDateTime.of(1, 1, 1, 0, 0);
            var start = local.atZone(ZoneOffset.UTC);
            var end = local.atZone(ZoneOffset.ofHours(1));

            // when & then
            then(start.until(end, ChronoUnit.HOURS)).as("Negative hour").isEqualTo(-1L);
            then(end.until(start, ChronoUnit.HOURS)).as("Positive hour").isEqualTo(1L);
            then(start.until(start.plus(1, ChronoUnit.DAYS), ChronoUnit.DAYS)).as("Calendar day").isEqualTo(1L);
        }
    }

    @Nested
    class EqualsTests {

        @SuppressWarnings({"EqualsWithItself", "EqualsBetweenInconvertibleTypes"})
        @Test
        @DisplayName("Compare components when values differ")
        void equals_ShouldCompareComponentsWhenValuesDiffer() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

            // when & then
            then(value.equals(value)).as("Reflexivity").isTrue();
            then(value.equals("other")).as("Different type").isFalse();
            then(value.equals(value.plus(1, ChronoUnit.DAYS))).as("Different component 1").isFalse();
            then(value.equals(value.withZoneSameLocal(ZoneOffset.MAX))).as("Different component 2").isFalse();
            then(value.equals(value.withZoneSameLocal(ZoneId.of("UTC")))).as("Different component 3").isFalse();
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Match when values are equal")
        void hashCode_ShouldMatchWhenValuesAreEqual() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);
            var copy = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var value = JalaliLocalDateTime.of(1403, 1, 1, 3, 4).atZone(ZoneOffset.UTC);

            // when
            var result = value.toString();

            // then
            then(result).as("Render canonical text").isEqualTo("1403-01-01T03:04Z");
        }

        @Test
        @DisplayName("Append region when zone is named")
        void toString_ShouldAppendRegionWhenZoneIsNamed() {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 3, 4).atZone(ZoneId.of("UTC"));

            // when
            var result = value.toString();

            // then
            then(result).as("Append region").isEqualTo("1403-01-01T03:04Z[UTC]");
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15, 123456789).atZone(ZoneOffset.UTC);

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
            var type = JalaliZonedDateTime.class;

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

    private record LocalFields(LocalDateTime dateTime, ZoneOffset offset) implements TemporalAccessor {

        @Override
        public boolean isSupported(TemporalField field) {
            return field == ChronoField.OFFSET_SECONDS || dateTime.isSupported(field);
        }

        @Override
        public long getLong(TemporalField field) {
            return field == ChronoField.OFFSET_SECONDS ? offset.getTotalSeconds() : dateTime.getLong(field);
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
