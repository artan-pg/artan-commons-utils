package ir.artanpg.commons.utils.time.chrono;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.JalaliPeriod;
import ir.artanpg.commons.utils.time.JalaliYear;
import ir.artanpg.commons.utils.time.format.JalaliDateTimeFormatter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.text.ParsePosition;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.chrono.Chronology;
import java.time.chrono.IsoEra;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalField;
import java.time.temporal.ValueRange;
import java.util.HashMap;
import java.util.Locale;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliChronology}.
 *
 * @author Mohammad Yazdian
 */
class JalaliChronologyTests {

    @Nested
    class DateTests {

        @Test
        @DisplayName("Resolve era date when input is valid")
        void date_ShouldResolveEraDateWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.date(JalaliEra.AHS, 1403, 1, 1);

            // then
            then(result).as("Resolve era date").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Reject input when year is zero")
        void date_ShouldThrowDateTimeExceptionWhenYearIsZero() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.date(0, 1, 1))
                    .as("Reject input when year is zero")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): 0");
        }

        @Test
        @DisplayName("Reject input when year is too large")
        void date_ShouldThrowDateTimeExceptionWhenYearIsTooLarge() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.date(3178, 1, 1))
                    .as("Reject input when year is too large")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): 3178");
        }

        @Test
        @DisplayName("Reject input when month is zero")
        void date_ShouldThrowDateTimeExceptionWhenMonthIsZero() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.date(1403, 0, 1))
                    .as("Reject input when month is zero")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear (valid values 1 - 12): 0");
        }

        @Test
        @DisplayName("Reject input when month is too large")
        void date_ShouldThrowDateTimeExceptionWhenMonthIsTooLarge() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.date(1403, 13, 1))
                    .as("Reject input when month is too large")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear (valid values 1 - 12): 13");
        }

        @Test
        @DisplayName("Read raw fields when using year")
        void date_ShouldReadRawFieldsWhenUsingYear() {
            // given
            var fields = JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.US).toFormatter();
            var formatter = new DateTimeFormatterBuilder().appendChronologyId().append(fields).toFormatter(Locale.US);
            var raw = formatter.parseUnresolved("Jalali1403-01-01", new ParsePosition(0));

            // when
            var result = JalaliChronology.INSTANCE.date(raw);

            // then
            then(result).as("Read raw fields").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Read raw fields when using era year")
        void date_ShouldReadRawFieldsWhenUsingEraYear() {
            // given
            var fields = JalaliDateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US).toFormatter();
            var formatter = new DateTimeFormatterBuilder().appendChronologyId().append(fields).toFormatter(Locale.US);
            var raw = formatter.parseUnresolved("Jalali1403-01-01", new ParsePosition(0));

            // when
            var result = JalaliChronology.INSTANCE.date(raw);

            // then
            then(result).as("Read raw fields").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Read raw fields when using explicit era")
        void date_ShouldReadRawFieldsWhenUsingExplicitEra() {
            // given
            var fields = JalaliDateTimeFormatter.ofPattern("G yyyy-MM-dd", Locale.US).toFormatter();
            var formatter = new DateTimeFormatterBuilder().appendChronologyId().append(fields).toFormatter(Locale.US);
            var raw = formatter.parseUnresolved("JalaliAHS 1403-01-01", new ParsePosition(0));

            // when
            var result = JalaliChronology.INSTANCE.date(raw);

            // then
            then(result).as("Read raw fields").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Read raw fields when using proleptic era")
        void date_ShouldReadRawFieldsWhenUsingProlepticEra() {
            // given
            var fields = JalaliDateTimeFormatter.ofPattern("G uuuu-MM-dd", Locale.US).toFormatter();
            var formatter = new DateTimeFormatterBuilder().appendChronologyId().append(fields).toFormatter(Locale.US);
            var raw = formatter.parseUnresolved("JalaliAHS 1403-01-01", new ParsePosition(0));

            // when
            var result = JalaliChronology.INSTANCE.date(raw);

            // then
            then(result).as("Read raw fields").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Reject input when raw fields are iso")
        void date_ShouldThrowDateTimeExceptionWhenRawFieldsAreIso() {
            // given
            var raw = DateTimeFormatter.ISO_LOCAL_DATE.parseUnresolved("2024-03-20", new ParsePosition(0));

            // when & then
            thenThrownBy(() -> JalaliChronology.INSTANCE.date(raw))
                    .as("Reject input when raw fields are iso")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("A non-Jalali or unspecified chronology requires an epoch day: " + raw);
        }

        @Test
        @DisplayName("Reject input when only year is present")
        void date_ShouldThrowDateTimeExceptionWhenOnlyYearIsPresent() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            String name = JalaliYear.class.getName();
            thenThrownBy(() -> value.date(JalaliYear.of(1403)))
                    .as("Reject input when only year is present")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain Jalali date from TemporalAccessor: 1403 of type " + name);
        }

        @Test
        @DisplayName("Reject input when day is missing with year")
        void date_ShouldThrowDateTimeExceptionWhenDayIsMissingWithYear() {
            // given
            var fields = JalaliDateTimeFormatter.ofPattern("uuuu-MM", Locale.US).toFormatter();
            var formatter = new DateTimeFormatterBuilder().appendChronologyId().append(fields).toFormatter(Locale.US);
            var raw = formatter.parseUnresolved("Jalali1403-01", new ParsePosition(0));

            // when & then
            String name = raw.getClass().getName();
            thenThrownBy(() -> JalaliChronology.INSTANCE.date(raw))
                    .as("Reject input when day is missing with year")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain Jalali date from TemporalAccessor: " + raw + " of type " + name);
        }

        @Test
        @DisplayName("Reject input when day is missing with era year")
        void date_ShouldThrowDateTimeExceptionWhenDayIsMissingWithEraYear() {
            // given
            var fields = JalaliDateTimeFormatter.ofPattern("yyyy-MM", Locale.US).toFormatter();
            var formatter = new DateTimeFormatterBuilder().appendChronologyId().append(fields).toFormatter(Locale.US);
            var raw = formatter.parseUnresolved("Jalali1403-01", new ParsePosition(0));

            // when & then
            String name = raw.getClass().getName();
            thenThrownBy(() -> JalaliChronology.INSTANCE.date(raw))
                    .as("Reject input when day is missing with era year")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain Jalali date from TemporalAccessor: " + raw + " of type " + name);
        }
    }

    @Nested
    class DateEpochDayTests {

        @Test
        @DisplayName("Resolve nowruz when input is valid")
        void dateEpochDay_ShouldResolveNowruzWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.dateEpochDay(19802);

            // then
            then(result).as("Resolve nowruz").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }
    }

    @Nested
    class DateNowTests {

        @Test
        @DisplayName("Use clock zone when instant precedes nowruz")
        void dateNow_ShouldUseClockZoneWhenInstantPrecedesNowruz() {
            // given
            var zone = ZoneId.of("Asia/Tehran");
            var clock = Clock.fixed(Instant.parse("2024-03-19T21:00:00Z"), zone);

            // when
            var result = JalaliChronology.INSTANCE.dateNow(clock);

            // then
            then(result).as("Use clock zone").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Read current value when using system zone")
        void dateNow_ShouldReadCurrentValueWhenUsingSystemZone() {
            // given
            var zone = ZoneId.systemDefault();
            var before = LocalDate.now(zone);

            // when
            var result = JalaliChronology.INSTANCE.dateNow().toGregorian();

            // then
            var after = LocalDate.now(zone);
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }

        @Test
        @DisplayName("Read current value when using utc")
        void dateNow_ShouldReadCurrentValueWhenUsingUtc() {
            // given
            var zone = ZoneOffset.UTC;
            var before = LocalDate.now(zone);

            // when
            var result = JalaliChronology.INSTANCE.dateNow(zone).toGregorian();

            // then
            var after = LocalDate.now(zone);
            then(result).as("Time between surrounding clock reads").isBetween(before, after);
        }
    }

    @Nested
    class DateYearDayTests {

        @Test
        @DisplayName("Resolve leap day when input is valid")
        void dateYearDay_ShouldResolveLeapDayWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.dateYearDay(JalaliEra.AHS, 1403, 366);

            // then
            then(result).as("Resolve leap day").isEqualTo(JalaliLocalDate.of(1403, 12, 30));
        }

        @Test
        @DisplayName("Reject input when common year overflows")
        void dateYearDay_ShouldThrowDateTimeExceptionWhenCommonYearOverflows() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.dateYearDay(1402, 366))
                    .as("Reject input when common year overflows")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfYear (valid values 1 - 365): 366");
        }

        @Test
        @DisplayName("Reject input when leap year overflows")
        void dateYearDay_ShouldThrowDateTimeExceptionWhenLeapYearOverflows() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.dateYearDay(1403, 367))
                    .as("Reject input when leap year overflows")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfYear (valid values 1 - 366): 367");
        }

        @Test
        @DisplayName("Reject input when day is zero")
        void dateYearDay_ShouldThrowDateTimeExceptionWhenDayIsZero() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.dateYearDay(1403, 0))
                    .as("Reject input when day is zero")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfYear (valid values 1 - 366): 0");
        }

        @Test
        @DisplayName("Resolve final day when year is common")
        void dateYearDay_ShouldResolveFinalDayWhenYearIsCommon() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.dateYearDay(1402, 365);

            // then
            then(result).as("Resolve final day").isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }
    }

    @Nested
    class EraOfTests {

        @Test
        @DisplayName("Find only era when input is valid")
        void eraOf_ShouldFindOnlyEraWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.eraOf(1);

            // then
            then(result).as("Find only era").isEqualTo(JalaliEra.AHS);
        }
    }

    @Nested
    class ErasTests {

        @Test
        @DisplayName("List only era when input is valid")
        void eras_ShouldListOnlyEraWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.eras();

            // then
            then(result).as("List only era").containsExactly(JalaliEra.AHS);
        }
    }

    @Nested
    class GetCalendarTypeTests {

        @Test
        @DisplayName("Use calendar tag when input is valid")
        void getCalendarType_ShouldUseCalendarTagWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.getCalendarType();

            // then
            then(result).as("Use calendar tag").isEqualTo("persian");
        }
    }

    @Nested
    class GetIdTests {

        @Test
        @DisplayName("Use stable identifier when input is valid")
        void getId_ShouldUseStableIdentifierWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.getId();

            // then
            then(result).as("Use stable identifier").isEqualTo("Jalali");
        }

        @Test
        @DisplayName("Discover provider when using java service loader")
        void getId_ShouldDiscoverProviderWhenUsingJavaServiceLoader() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            then(Chronology.of("Jalali")).as("Provider id").isEqualTo(value);
            then(Chronology.ofLocale(Locale.forLanguageTag("fa-IR-u-ca-Persian")))
                    .as("Unicode calendar tag")
                    .isEqualTo(value);
            then(Chronology.getAvailableChronologies()).as("Registered service").contains(value);
        }
    }

    @Nested
    class GetDisplayNameTests {

        @Test
        @DisplayName("Select localized text when locale is persian")
        void getDisplayName_ShouldSelectLocalizedTextWhenLocaleIsPersian() {
            // given
            var value = JalaliChronology.INSTANCE;
            var locale = Locale.forLanguageTag("fa-IR");

            // when & then
            then(value.getDisplayName(TextStyle.FULL, locale))
                    .as("FULL label")
                    .isEqualTo("تقویم هجری شمسی");
            then(value.getDisplayName(TextStyle.FULL_STANDALONE, locale))
                    .as("FULL_STANDALONE label")
                    .isEqualTo("تقویم هجری شمسی");
            then(value.getDisplayName(TextStyle.SHORT, locale))
                    .as("SHORT label")
                    .isEqualTo("ه.ش.");
            then(value.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                    .as("SHORT_STANDALONE label")
                    .isEqualTo("ه.ش.");
            then(value.getDisplayName(TextStyle.NARROW, locale))
                    .as("NARROW label")
                    .isEqualTo("ش");
            then(value.getDisplayName(TextStyle.NARROW_STANDALONE, locale))
                    .as("NARROW_STANDALONE label")
                    .isEqualTo("ش");
        }

        @Test
        @DisplayName("Use default text when locale is not persian")
        void getDisplayName_ShouldUseDefaultTextWhenLocaleIsNotPersian() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            // then
            then(result).as("Default chronology text").isEqualTo("Jalali");
        }

        @Test
        @SuppressWarnings("DataFlowIssue")
        @DisplayName("Reject null style")
        void getDisplayName_ShouldThrowIllegalArgumentExceptionWhenStyleIsNull() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.getDisplayName(null, Locale.ENGLISH))
                    .as("Reject null style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The text style cannot be null");
        }

        @Test
        @SuppressWarnings("DataFlowIssue")
        @DisplayName("Reject null locale")
        void getDisplayName_ShouldThrowIllegalArgumentExceptionWhenLocaleIsNull() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.getDisplayName(TextStyle.FULL, null))
                    .as("Reject null locale")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The locale cannot be null");
        }
    }

    @Nested
    class IsLeapYearTests {

        @Test
        @DisplayName("Return false when year is outside range")
        void isLeapYear_ShouldReturnFalseWhenYearIsOutsideRange() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            then(value.isLeapYear(0)).as("Leap status for 0").isFalse();
            then(value.isLeapYear(3178)).as("Leap status for 3178").isFalse();
            then(value.isLeapYear(1402)).as("Leap status for 1402").isFalse();
            then(value.isLeapYear(1403)).as("Leap status for 1403").isTrue();
            then(value.isLeapYear(1502)).as("Leap status for 1403").isTrue();
        }
    }

    @Nested
    class LocalDateTimeTests {

        @Test
        @DisplayName("Convert local timestamp when input is valid")
        void localDateTime_ShouldConvertLocalTimestampWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.localDateTime(LocalDateTime.of(2024, 3, 20, 12, 0));

            // then
            then(result).as("Convert local timestamp").isEqualTo(JalaliLocalDate.of(1403, 1, 1).atTime(LocalTime.NOON));
        }
    }

    @Nested
    class PeriodTests {

        @Test
        @DisplayName("Retain signed components when input is valid")
        void period_ShouldRetainSignedComponentsWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.period(1, -2, 3);

            // then
            then(result).as("Retain signed components").isEqualTo(JalaliPeriod.of(1, -2, 3));
        }
    }

    @Nested
    class ProlepticYearTests {

        @Test
        @DisplayName("Keep year of era when input is valid")
        void prolepticYear_ShouldKeepYearOfEraWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.prolepticYear(JalaliEra.AHS, 1403);

            // then
            then(result).as("Keep year of era").isEqualTo(1403);
        }

        @Test
        @DisplayName("Reject input when era is foreign")
        void prolepticYear_ShouldThrowClassCastExceptionWhenEraIsForeign() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            thenThrownBy(() -> value.prolepticYear(IsoEra.CE, 1))
                    .as("Reject input when era is foreign")
                    .isInstanceOf(ClassCastException.class)
                    .hasMessage("Era must be JalaliEra");
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Report bounds when field varies")
        void range_ShouldReportBoundsWhenFieldVaries() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when & then
            then(value.range(ChronoField.DAY_OF_MONTH))
                    .as("DAY_OF_MONTH bounds")
                    .isEqualTo(ValueRange.of(1, 29, 31));
            then(value.range(ChronoField.DAY_OF_YEAR))
                    .as("DAY_OF_YEAR bounds")
                    .isEqualTo(ValueRange.of(1, 365, 366));
            then(value.range(ChronoField.ALIGNED_WEEK_OF_MONTH))
                    .as("ALIGNED_WEEK_OF_MONTH bounds")
                    .isEqualTo(ValueRange.of(1, 5));
            then(value.range(ChronoField.YEAR))
                    .as("YEAR bounds")
                    .isEqualTo(ValueRange.of(1, 3177));
            then(value.range(ChronoField.YEAR_OF_ERA))
                    .as("YEAR_OF_ERA bounds")
                    .isEqualTo(ValueRange.of(1, 3177));
            then(value.range(ChronoField.MONTH_OF_YEAR))
                    .as("MONTH_OF_YEAR bounds")
                    .isEqualTo(ValueRange.of(1, 12));
            then(value.range(ChronoField.PROLEPTIC_MONTH))
                    .as("PROLEPTIC_MONTH bounds")
                    .isEqualTo(ValueRange.of(12, 38135));
            then(value.range(ChronoField.ERA))
                    .as("ERA bounds")
                    .isEqualTo(ValueRange.of(1, 1));
            then(value.range(ChronoField.EPOCH_DAY))
                    .as("EPOCH_DAY bounds")
                    .isEqualTo(ValueRange.of(-492267, 668106));
        }
    }

    @Nested
    class ResolveDateTests {

        @Test
        @DisplayName("Consume fields when style is lenient")
        void resolveDate_ShouldConsumeFieldsWhenStyleIsLenient() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR, 1402L);
            fields.put(ChronoField.ERA, 1L);
            fields.put(ChronoField.MONTH_OF_YEAR, 13L);
            fields.put(ChronoField.DAY_OF_MONTH, 1L);

            // when
            var result = JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.LENIENT);

            // then
            then(result).as("Resolved date").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
            then(fields).as("Consumed fields").isEmpty();
        }

        @Test
        @DisplayName("Consume fields when style is smart")
        void resolveDate_ShouldConsumeFieldsWhenStyleIsSmart() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR, 1402L);
            fields.put(ChronoField.ERA, 1L);
            fields.put(ChronoField.MONTH_OF_YEAR, 12L);
            fields.put(ChronoField.DAY_OF_MONTH, 30L);

            // when
            var result = JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.SMART);

            // then
            then(result).as("Resolved date").isEqualTo(JalaliLocalDate.of(1402, 12, 29));
            then(fields).as("Consumed fields").isEmpty();
        }

        @Test
        @DisplayName("Consume fields when style is strict")
        void resolveDate_ShouldConsumeFieldsWhenStyleIsStrict() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR, 1403L);
            fields.put(ChronoField.ERA, 1L);
            fields.put(ChronoField.MONTH_OF_YEAR, 12L);
            fields.put(ChronoField.DAY_OF_MONTH, 30L);

            // when
            var result = JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.STRICT);

            // then
            then(result).as("Resolved date").isEqualTo(JalaliLocalDate.of(1403, 12, 30));
            then(fields).as("Consumed fields").isEmpty();
        }

        @Test
        @DisplayName("Reject input when strict day is zero")
        void resolveDate_ShouldThrowDateTimeExceptionWhenStrictDayIsZero() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR, 1403L);
            fields.put(ChronoField.MONTH_OF_YEAR, 1L);
            fields.put(ChronoField.DAY_OF_MONTH, 0L);

            // when & then
            thenThrownBy(() -> JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.STRICT))
                    .as("Reject input when strict day is zero")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid date: 1403-1-0, valid day range: 1-31");
        }

        @Test
        @DisplayName("Consume era year fields when era is present")
        void resolveDate_ShouldConsumeEraYearFieldsWhenEraIsPresent() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR_OF_ERA, 1403L);
            fields.put(ChronoField.ERA, 1L);
            fields.put(ChronoField.MONTH_OF_YEAR, 1L);
            fields.put(ChronoField.DAY_OF_MONTH, 1L);

            // when
            var result = JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.STRICT);

            // then
            then(result).as("Resolved date").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
            then(fields).as("Consumed fields").isEmpty();
        }

        @Test
        @DisplayName("Consume era year fields when era is absent")
        void resolveDate_ShouldConsumeEraYearFieldsWhenEraIsAbsent() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR_OF_ERA, 1403L);
            fields.put(ChronoField.MONTH_OF_YEAR, 1L);
            fields.put(ChronoField.DAY_OF_MONTH, 1L);

            // when
            var result = JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.STRICT);

            // then
            then(result).as("Resolved date").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
            then(fields).as("Consumed fields").isEmpty();
        }

        @Test
        @DisplayName("Consume year fields when year and year-of-era match")
        void resolveDate_ShouldConsumeYearFieldsWhenYearAndYearOfEraMatch() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR, 1403L);
            fields.put(ChronoField.YEAR_OF_ERA, 1403L);
            fields.put(ChronoField.MONTH_OF_YEAR, 1L);
            fields.put(ChronoField.DAY_OF_MONTH, 1L);

            // when
            var result = JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.STRICT);

            // then
            then(result).as("Resolved date").isEqualTo(JalaliLocalDate.of(1403, 1, 1));
            then(fields).as("Consumed fields").isEmpty();
        }

        @Test
        @DisplayName("Reject input when year and year-of-era conflict")
        void resolveDate_ShouldThrowDateTimeExceptionWhenYearAndYearOfEraConflict() {
            // given
            var fields = new HashMap<TemporalField, Long>();
            fields.put(ChronoField.YEAR, 1403L);
            fields.put(ChronoField.YEAR_OF_ERA, 1402L);
            fields.put(ChronoField.MONTH_OF_YEAR, 1L);
            fields.put(ChronoField.DAY_OF_MONTH, 1L);

            // when & then
            thenThrownBy(() -> JalaliChronology.INSTANCE.resolveDate(fields, ResolverStyle.STRICT))
                    .as("Reject input when year and year-of-era conflict")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Conflict found: Year 1403 differs from Year 1402");
        }
    }

    @Nested
    class ZonedDateTimeTests {

        @Test
        @DisplayName("Preserve instant when input is valid")
        void zonedDateTime_ShouldPreserveInstantWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.zonedDateTime(Instant.EPOCH, ZoneOffset.UTC).toInstant();

            // then
            then(result).as("Preserve instant").isEqualTo(Instant.EPOCH);
        }

        @Test
        @DisplayName("Convert zoned source when input is valid")
        void zonedDateTime_ShouldConvertZonedSourceWhenInputIsValid() {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = value.zonedDateTime(Instant.EPOCH.atZone(ZoneOffset.UTC)).toInstant();

            // then
            then(result).as("Convert zoned source").isEqualTo(Instant.EPOCH);
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliChronology.INSTANCE;

            // when
            var result = roundTrip(value);

            // then
            then(result).as("Preserve value").isSameAs(value);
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
