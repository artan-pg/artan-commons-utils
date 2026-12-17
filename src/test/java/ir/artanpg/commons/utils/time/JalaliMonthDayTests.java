package ir.artanpg.commons.utils.time;

import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import ir.artanpg.commons.utils.time.temporal.JalaliFields;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliMonthDay}.
 *
 * @author Mohammad Yazdian
 */
class JalaliMonthDayTests {

    @Nested
    class AdjustIntoTests {

        @Test
        @DisplayName("Adjust Jalali date when chronology matches")
        void adjustInto_ShouldAdjustJalaliDateWhenChronologyMatches() {
            // given
            var leapDay = JalaliMonthDay.of(12, 30);

            // when & then
            then(leapDay.adjustInto(JalaliLocalDate.of(1403, 1, 1)))
                    .as("Adjust leap year date")
                    .isEqualTo(JalaliLocalDate.of(1403, 12, 30));
            then(leapDay.adjustInto(JalaliLocalDate.of(1402, 1, 1)))
                    .as("Adjust common year date")
                    .isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Reject non-Jalali temporal when chronology differs")
        void adjustInto_ShouldThrowDateTimeExceptionWhenChronologyDiffers() {
            // given
            var value = JalaliMonthDay.of(1, 1);
            var date = LocalDate.of(2024, 3, 20);

            // when & then
            thenThrownBy(() -> value.adjustInto(date))
                    .as("Reject non-Jalali temporal")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Adjustment only supported on Jalali chronology");
        }
    }

    @Nested
    class AtYearTests {

        @Test
        @DisplayName("Create date when year is leap or common")
        void atYear_ShouldCreateDateWhenYearIsLeapOrCommon() {
            // given
            var leapDay = JalaliMonthDay.of(12, 30);

            // when & then
            then(leapDay.atYear(1403)).as("Leap year date").isEqualTo(JalaliLocalDate.of(1403, 12, 30));
            then(leapDay.atYear(1402)).as("Common year date").isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Create date when month-day is always valid")
        void atYear_ShouldCreateDateWhenMonthDayIsAlwaysValid() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.atYear(1402);

            // then
            then(result).as("Create date for valid month-day").isEqualTo(JalaliLocalDate.of(1402, 1, 31));
        }

        @Test
        @DisplayName("Reject year when out of range")
        void atYear_ShouldThrowDateTimeExceptionWhenYearIsOutOfRange() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            thenThrownBy(() -> value.atYear(0))
                    .as("Reject year out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): 0");
        }
    }

    @Nested
    class CompareToTests {

        @Test
        @DisplayName("Compare months and days when values differ")
        void compareTo_ShouldCompareMonthsAndDaysWhenValuesDiffer() {
            // given
            var value = JalaliMonthDay.of(1, 1);

            // when & then
            then(value.compareTo(JalaliMonthDay.of(1, 2))).as("Different day").isNegative();
            then(value.compareTo(JalaliMonthDay.of(2, 1))).as("Different month").isNegative();
            then(value.compareTo(JalaliMonthDay.of(1, 1))).as("Equal value").isZero();
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Reject null other")
        void compareTo_ShouldThrowIllegalArgumentExceptionWhenOtherIsNull() {
            // given
            var value = JalaliMonthDay.of(1, 1);

            // when & then
            thenThrownBy(() -> value.compareTo(null))
                    .as("Reject null other")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The other cannot be null");
        }
    }

    @Nested
    class EqualsTests {

        @SuppressWarnings({"EqualsWithItself", "EqualsBetweenInconvertibleTypes"})
        @Test
        @DisplayName("Compare equality when objects match or differ")
        void equals_ShouldCompareEqualityWhenObjectsMatchOrDiffer() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            then(value.equals(value)).as("Same instance").isTrue();
            then(value.equals(JalaliMonthDay.of(1, 31))).as("Equal value").isTrue();
            then(value.equals("--01-31")).as("Different type").isFalse();
            then(value.equals(JalaliMonthDay.of(2, 31))).as("Different month").isFalse();
            then(value.equals(JalaliMonthDay.of(1, 30))).as("Different day").isFalse();
        }
    }

    @Nested
    class FormatTests {

        @Test
        @DisplayName("Format month-day when formatter is valid")
        void format_ShouldFormatMonthDayWhenFormatterIsValid() {
            // given
            var value = JalaliMonthDay.of(1, 31);
            var formatter = DateTimeFormatter.ofPattern("MM-dd");

            // when
            var result = value.format(formatter);

            // then
            then(result).as("Format month-day").isEqualTo("01-31");
        }

        @Test
        @DisplayName("Reject null formatter")
        void format_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            thenThrownBy(() -> value.format(null))
                    .as("Reject null formatter")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The formatter cannot be null");
        }
    }

    @Nested
    class FromTests {

        @Test
        @DisplayName("Reuse month-day when input is valid")
        void from_ShouldReuseMonthDayWhenInputIsValid() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = JalaliMonthDay.from(value);

            // then
            then(result).as("Reuse month-day").isSameAs(value);
        }

        @Test
        @DisplayName("Extract month-day when temporal uses Jalali chronology")
        void from_ShouldExtractMonthDayWhenTemporalUsesJalaliChronology() {
            // given
            var date = JalaliLocalDate.of(1403, 2, 3);

            // when
            var result = JalaliMonthDay.from(date);

            // then
            then(result).as("Extract month-day").isEqualTo(JalaliMonthDay.of(2, 3));
        }

        @Test
        @DisplayName("Convert epoch day when temporal uses iso chronology")
        void from_ShouldConvertEpochDayWhenTemporalUsesIsoChronology() {
            // given
            var date = LocalDate.of(2024, 3, 20);

            // when
            var result = JalaliMonthDay.from(date);

            // then
            then(result).as("Convert epoch day").isEqualTo(JalaliMonthDay.of(1, 1));
        }

        @Test
        @DisplayName("Reject null temporal")
        void from_ShouldThrowIllegalArgumentExceptionWhenTemporalIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.from(null))
                    .as("Reject null temporal")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The temporal accessor cannot be null");
        }

        @Test
        @DisplayName("Reject iso month-day without epoch day")
        void from_ShouldThrowDateTimeExceptionWhenIsoMonthDayHasNoEpochDay() {
            // given
            var temporal = java.time.MonthDay.of(3, 20);

            // when & then
            thenThrownBy(() -> JalaliMonthDay.from(temporal))
                    .as("Reject iso month-day")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliMonthDay from TemporalAccessor: --03-20 of type " +
                            "java.time.MonthDay");
        }

        @Test
        @DisplayName("Reject temporal when day is missing")
        void from_ShouldThrowDateTimeExceptionWhenDayIsMissing() {
            // given
            var temporal = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> JalaliMonthDay.from(temporal))
                    .as("Reject temporal without day")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliMonthDay from TemporalAccessor: 1403-01 of type " +
                            "ir.artanpg.commons.utils.time.JalaliYearMonth");
        }
    }

    @Nested
    class GetTests {

        @Test
        @DisplayName("Return supported field values as int when queried")
        void get_ShouldReturnSupportedFieldValuesWhenQueried() {
            // given
            var value = JalaliMonthDay.of(4, 1);

            // when & then
            then(value.get(ChronoField.MONTH_OF_YEAR)).as("Month").isEqualTo(4);
            then(value.get(ChronoField.DAY_OF_MONTH)).as("Day").isEqualTo(1);
            then(value.get(JalaliFields.QUARTER_OF_YEAR)).as("Quarter").isEqualTo(2);
        }

        @Test
        @DisplayName("Reject unsupported field when queried")
        void get_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliMonthDay.of(4, 1);

            // when & then
            thenThrownBy(() -> value.get(ChronoField.YEAR))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: Year");
        }
    }

    @Nested
    class GetChronologyTests {

        @Test
        @DisplayName("Return Jalali chronology when called")
        void getChronology_ShouldReturnJalaliChronologyWhenCalled() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.getChronology();

            // then
            then(result).as("Return chronology").isEqualTo(JalaliChronology.INSTANCE);
        }
    }

    @Nested
    class GetDayOfMonthTests {

        @Test
        @DisplayName("Return day number when input is valid")
        void getDayOfMonth_ShouldReturnDayNumberWhenInputIsValid() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.getDayOfMonth();

            // then
            then(result).as("Return day number").isEqualTo(31);
        }
    }

    @Nested
    class GetLongTests {

        @Test
        @DisplayName("Return supported field values as long when queried")
        void getLong_ShouldReturnSupportedFieldValuesWhenQueried() {
            // given
            var value = JalaliMonthDay.of(4, 1);

            // when & then
            then(value.getLong(ChronoField.MONTH_OF_YEAR)).as("Month").isEqualTo(4L);
            then(value.getLong(ChronoField.DAY_OF_MONTH)).as("Day").isEqualTo(1L);
            then(value.getLong(JalaliFields.QUARTER_OF_YEAR)).as("Quarter").isEqualTo(2L);
        }

        @Test
        @DisplayName("Reject unsupported Chrono field")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenChronoFieldIsUnsupported() {
            // given
            var value = JalaliMonthDay.of(4, 1);

            // when & then
            thenThrownBy(() -> value.getLong(ChronoField.YEAR))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: Year");
        }
    }

    @Nested
    class GetMonthTests {

        @Test
        @DisplayName("Return month enum when input is valid")
        void getMonth_ShouldReturnMonthEnumWhenInputIsValid() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.getMonth();

            // then
            then(result).as("Return month enum").isEqualTo(JalaliMonth.FARVARDIN);
        }
    }

    @Nested
    class GetMonthValueTests {

        @Test
        @DisplayName("Return month number when input is valid")
        void getMonthValue_ShouldReturnMonthNumberWhenInputIsValid() {
            // given
            var value = JalaliMonthDay.of(2, 3);

            // when
            var result = value.getMonthValue();

            // then
            then(result).as("Return month number").isEqualTo(2);
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Return same hash code when values are equal")
        void hashCode_ShouldReturnSameHashCodeWhenValuesAreEqual() {
            // given
            var first = JalaliMonthDay.of(1, 31);
            var second = JalaliMonthDay.of(1, 31);

            // when & then
            then(first.hashCode()).as("Equal hash codes").isEqualTo(second.hashCode());
        }
    }

    @Nested
    class IsAfterTests {

        @Test
        @DisplayName("Compare order when other is valid")
        void isAfter_ShouldCompareOrderWhenOtherIsValid() {
            // given
            var value = JalaliMonthDay.of(2, 1);

            // when & then
            then(value.isAfter(JalaliMonthDay.of(1, 31))).as("Later month-day").isTrue();
            then(value.isAfter(JalaliMonthDay.of(2, 2))).as("Earlier month-day").isFalse();
        }

        @Test
        @DisplayName("Reject null other")
        void isAfter_ShouldThrowIllegalArgumentExceptionWhenOtherIsNull() {
            // given
            var value = JalaliMonthDay.of(2, 1);

            // when & then
            thenThrownBy(() -> value.isAfter(null))
                    .as("Reject null other")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The other cannot be null");
        }
    }

    @Nested
    class IsBeforeTests {

        @Test
        @DisplayName("Compare order when other is valid")
        void isBefore_ShouldCompareOrderWhenOtherIsValid() {
            // given
            var value = JalaliMonthDay.of(2, 1);

            // when & then
            then(value.isBefore(JalaliMonthDay.of(3, 1))).as("Earlier month-day").isTrue();
            then(value.isBefore(JalaliMonthDay.of(1, 31))).as("Later month-day").isFalse();
        }

        @Test
        @DisplayName("Reject null other")
        void isBefore_ShouldThrowIllegalArgumentExceptionWhenOtherIsNull() {
            // given
            var value = JalaliMonthDay.of(1, 1);

            // when & then
            thenThrownBy(() -> value.isBefore(null))
                    .as("Reject null other")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The other cannot be null");
        }
    }

    @Nested
    class IsSupportedTests {

        @Test
        @DisplayName("Recognize only month-day fields when enumerated")
        void isSupported_ShouldRecognizeOnlyMonthDayFieldsWhenEnumerated() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            for (var field : ChronoField.values()) {
                var supported = List.of(ChronoField.MONTH_OF_YEAR, ChronoField.DAY_OF_MONTH);
                then(value.isSupported(field)).as("Support for %s", field).isEqualTo(supported.contains(field));
            }
        }

        @Test
        @DisplayName("Return false when field is null")
        void isSupported_ShouldReturnFalseWhenFieldIsNull() {
            // given
            var value = JalaliMonthDay.of(1, 31);
            TemporalField field = null;

            // when & then
            then(value.isSupported(field)).as("Null field").isFalse();
        }

        @Test
        @DisplayName("Accept custom field when supported by month-day")
        void isSupported_ShouldAcceptCustomFieldWhenSupportedByMonthDay() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            then(value.isSupported(JalaliFields.QUARTER_OF_YEAR)).as("Quarter field").isTrue();
            then(value.isSupported(JalaliFields.DAY_OF_QUARTER)).as("Day of quarter field").isFalse();
        }
    }

    @Nested
    class IsValidYearTests {

        @Test
        @DisplayName("Validate leap day when year is leap or common")
        void isValidYear_ShouldValidateLeapDayWhenYearIsLeapOrCommon() {
            // given
            var leapDay = JalaliMonthDay.of(12, 30);

            // when & then
            then(leapDay.isValidYear(1403)).as("Leap year").isTrue();
            then(leapDay.isValidYear(1402)).as("Common year").isFalse();
            then(leapDay.isValidYear(0)).as("Unsupported year").isFalse();
        }

        @Test
        @DisplayName("Accept non-leap day when year is common")
        void isValidYear_ShouldAcceptNonLeapDayWhenYearIsCommon() {
            // given
            var farvardinDay = JalaliMonthDay.of(1, 31);
            var esfandDay = JalaliMonthDay.of(12, 29);

            // when & then
            then(farvardinDay.isValidYear(1402)).as("Farvardin day").isTrue();
            then(esfandDay.isValidYear(1402)).as("Esfand non-leap day").isTrue();
        }

        @Test
        @DisplayName("Accept day thirty when month is not Esfand")
        void isValidYear_ShouldAcceptDayThirtyWhenMonthIsNotEsfand() {
            // given
            var farvardinDay = JalaliMonthDay.of(1, 30);

            // when & then
            then(farvardinDay.isValidYear(1402)).as("Farvardin day thirty").isTrue();
        }
    }

    @Nested
    class NowTests {

        @Test
        @DisplayName("Read current value when using system zone")
        void now_ShouldReadCurrentValueWhenUsingSystemZone() {
            // given
            var zone = ZoneId.systemDefault();
            var beforeDate = JalaliLocalDate.now(zone);
            var before = JalaliMonthDay.of(beforeDate.getMonthValue(), beforeDate.getDayOfMonth());

            // when
            var result = JalaliMonthDay.now();

            // then
            var afterDate = JalaliLocalDate.now(zone);
            var after = JalaliMonthDay.of(afterDate.getMonthValue(), afterDate.getDayOfMonth());
            then(result).as("Current month-day").isBetween(before, after);
        }

        @Test
        @DisplayName("Use clock zone when instant precedes nowruz")
        void now_ShouldUseClockZoneWhenInstantPrecedesNowruz() {
            // given
            var zone = ZoneId.of("Asia/Tehran");
            var clock = Clock.fixed(Instant.parse("2024-03-19T21:00:00Z"), zone);

            // when
            var result = JalaliMonthDay.now(clock);

            // then
            then(result).as("Use clock zone").isEqualTo(JalaliMonthDay.of(1, 1));
        }

        @Test
        @DisplayName("Read current value when using utc")
        void now_ShouldReadCurrentValueWhenUsingUtc() {
            // given
            var zone = ZoneOffset.UTC;
            var beforeDate = JalaliLocalDate.now(zone);
            var before = JalaliMonthDay.of(beforeDate.getMonthValue(), beforeDate.getDayOfMonth());

            // when
            var result = JalaliMonthDay.now(zone);

            // then
            var afterDate = JalaliLocalDate.now(zone);
            var after = JalaliMonthDay.of(afterDate.getMonthValue(), afterDate.getDayOfMonth());
            then(result).as("Current month-day in utc").isBetween(before, after);
        }

        @Test
        @DisplayName("Reject null zone")
        void now_ShouldThrowIllegalArgumentExceptionWhenZoneIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.now((ZoneId) null))
                    .as("Reject null zone")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The zone cannot be null");
        }

        @Test
        @DisplayName("Reject null clock")
        void now_ShouldThrowIllegalArgumentExceptionWhenClockIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.now((Clock) null))
                    .as("Reject null clock")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The clock cannot be null");
        }
    }

    @Nested
    class OfTests {

        @Test
        @DisplayName("Create month-day when input is valid")
        void of_ShouldCreateMonthDayWhenInputIsValid() {
            //give

            // when
            var result = JalaliMonthDay.of(1, 31);

            // then
            then(result.getMonthValue()).as("Month value").isEqualTo(1);
            then(result.getDayOfMonth()).as("Day value").isEqualTo(31);
        }

        @Test
        @DisplayName("Create month-day when month enum is valid")
        void of_ShouldCreateMonthDayWhenMonthEnumIsValid() {
            //give

            // when
            var result = JalaliMonthDay.of(JalaliMonth.FARVARDIN, 31);

            // then
            then(result).as("Month-day from month enum").isEqualTo(JalaliMonthDay.of(1, 31));
        }

        @Test
        @DisplayName("Accept leap day when month is esfand")
        void of_ShouldAcceptLeapDayWhenMonthIsEsfand() {
            //give

            // when
            var result = JalaliMonthDay.of(12, 30);

            // then
            then(result).as("Esfand leap day").isEqualTo(JalaliMonthDay.of(JalaliMonth.ESFAND, 30));
        }

        @Test
        @DisplayName("Reject month when out of range")
        void of_ShouldThrowDateTimeExceptionWhenMonthIsOutOfRange() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.of(0, 1))
                    .as("Reject month out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear: 0");
        }

        @Test
        @DisplayName("Reject day when out of generic range")
        void of_ShouldThrowDateTimeExceptionWhenDayIsOutOfGenericRange() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.of(1, 0))
                    .as("Reject zero day")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfMonth (valid values 1 - 28/31): 0");

            thenThrownBy(() -> JalaliMonthDay.of(1, 32))
                    .as("Reject day above generic range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfMonth (valid values 1 - 28/31): 32");
        }

        @Test
        @DisplayName("Reject day when it exceeds month length")
        void of_ShouldThrowDateTimeExceptionWhenDayExceedsMonthLength() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.of(7, 31))
                    .as("Reject day above autumn month length")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Illegal value for DayOfMonth field, value 31 is not valid for month MEHR");

            thenThrownBy(() -> JalaliMonthDay.of(12, 31))
                    .as("Reject day above esfand length")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Illegal value for DayOfMonth field, value 31 is not valid for month ESFAND");
        }

        @Test
        @DisplayName("Reject null month enum")
        void of_ShouldThrowIllegalArgumentExceptionWhenMonthEnumIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.of(null, 1))
                    .as("Reject null month enum")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The month cannot be null");
        }
    }

    @Nested
    class ParseTests {

        @Test
        @DisplayName("Parse canonical text when input is valid")
        void parse_ShouldParseCanonicalTextWhenInputIsValid() {
            //give

            // when
            var result = JalaliMonthDay.parse("--01-01");

            // then
            then(result).as("Parse canonical text").isEqualTo(JalaliMonthDay.of(1, 1));
        }

        @Test
        @DisplayName("Parse text when custom formatter is valid")
        void parse_ShouldParseTextWhenCustomFormatterIsValid() {
            // given
            var formatter = DateTimeFormatter.ofPattern("MM-dd");

            // when
            var result = JalaliMonthDay.parse("01-01", formatter);

            // then
            then(result).as("Parse with custom formatter").isEqualTo(JalaliMonthDay.of(1, 1));
        }

        @Test
        @DisplayName("Reject malformed text when parsing fails")
        void parse_ShouldThrowDateTimeParseExceptionWhenTextIsMalformed() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.parse("--1-01"))
                    .as("Reject malformed text")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '--1-01' could not be parsed at index 2");
        }

        @Test
        @DisplayName("Reject null formatter")
        void parse_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliMonthDay.parse("--01-01", null))
                    .as("Reject null formatter")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The formatter cannot be null");
        }
    }

    @Nested
    class QueryTests {

        @Test
        @DisplayName("Answer chronology query when queried")
        void query_ShouldAnswerChronologyQueryWhenQueried() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.query(TemporalQueries.chronology());

            // then
            then(result).as("Chronology query").isEqualTo(JalaliChronology.INSTANCE);
        }

        @Test
        @DisplayName("Return null when query is not handled")
        void query_ShouldReturnNullWhenQueryIsNotHandled() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            then(value.query(TemporalQueries.precision())).as("Precision query").isNull();
            then(value.query(TemporalQueries.zone())).as("Zone query").isNull();
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Return month and day ranges when fields are supported")
        void range_ShouldReturnMonthAndDayRangesWhenFieldsAreSupported() {
            // given
            var leapDay = JalaliMonthDay.of(12, 30);
            var farvardinDay = JalaliMonthDay.of(1, 31);

            // when & then
            then(leapDay.range(ChronoField.MONTH_OF_YEAR))
                    .as("Month range")
                    .isEqualTo(ValueRange.of(1, 12));
            then(leapDay.range(ChronoField.DAY_OF_MONTH))
                    .as("Esfand day range")
                    .isEqualTo(ValueRange.of(1, 29, 30));
            then(farvardinDay.range(ChronoField.DAY_OF_MONTH))
                    .as("Farvardin day range")
                    .isEqualTo(ValueRange.of(1, 31));
        }

        @Test
        @DisplayName("Reject unsupported Chrono field when range is queried")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenChronoFieldIsUnsupported() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            thenThrownBy(() -> value.range(ChronoField.YEAR))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: Year");
        }

        @Test
        @DisplayName("Refine custom field range when field is not Chrono field")
        void range_ShouldRefineCustomFieldRangeWhenFieldIsNotChronoField() {
            // given
            var value = JalaliMonthDay.of(4, 1);

            // when & then
            then(value.range(JalaliFields.QUARTER_OF_YEAR))
                    .as("Custom quarter range")
                    .isEqualTo(ValueRange.of(1, 4));

            thenThrownBy(() -> value.range(JalaliFields.DAY_OF_QUARTER))
                    .as("Reject unsupported custom field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfQuarter");
        }
    }

    @Nested
    class ToStringTests {

        @Test
        @DisplayName("Render canonical text when month and day vary")
        void toString_ShouldRenderCanonicalTextWhenMonthAndDayVary() {
            // given
            var singleDigits = JalaliMonthDay.of(1, 1);
            var doubleDigits = JalaliMonthDay.of(12, 30);

            // when & then
            then(singleDigits.toString()).as("Single digit month and day").isEqualTo("--01-01");
            then(doubleDigits.toString()).as("Double digit month and day").isEqualTo("--12-30");
        }
    }

    @Nested
    class WithMonthEnumTests {

        @Test
        @DisplayName("Reject null month enum")
        void with_ShouldThrowIllegalArgumentExceptionWhenMonthEnumIsNull() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            thenThrownBy(() -> value.with(null))
                    .as("Reject null month enum")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The month cannot be null");
        }

        @Test
        @DisplayName("Reuse value when month enum is unchanged")
        void with_ShouldReuseValueWhenMonthEnumIsUnchanged() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.with(JalaliMonth.FARVARDIN);

            // then
            then(result).as("Reuse unchanged month enum").isSameAs(value);
        }

        @Test
        @DisplayName("Clamp day when month enum is shorter")
        void with_ShouldClampDayWhenMonthEnumIsShorter() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.with(JalaliMonth.MEHR);

            // then
            then(result).as("Clamp day for shorter month enum").isEqualTo(JalaliMonthDay.of(7, 30));
        }
    }

    @Nested
    class WithDayOfMonthTests {

        @Test
        @DisplayName("Reuse value when day is unchanged")
        void withDayOfMonth_ShouldReuseValueWhenDayIsUnchanged() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.withDayOfMonth(31);

            // then
            then(result).as("Reuse unchanged day").isSameAs(value);
        }

        @Test
        @DisplayName("Set day when day is valid")
        void withDayOfMonth_ShouldSetDayWhenDayIsValid() {
            // given
            var value = JalaliMonthDay.of(1, 1);

            // when
            var result = value.withDayOfMonth(31);

            // then
            then(result).as("Set valid day").isEqualTo(JalaliMonthDay.of(1, 31));
        }

        @Test
        @DisplayName("Reject day when it exceeds month length")
        void withDayOfMonth_ShouldThrowDateTimeExceptionWhenDayExceedsMonthLength() {
            // given
            var value = JalaliMonthDay.of(7, 1);

            // when & then
            thenThrownBy(() -> value.withDayOfMonth(31))
                    .as("Reject day above month length")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Illegal value for DayOfMonth field, value 31 is not valid for month MEHR");
        }

        @Test
        @DisplayName("Reject day when out of generic range")
        void withDayOfMonth_ShouldThrowDateTimeExceptionWhenDayIsOutOfGenericRange() {
            // given
            var value = JalaliMonthDay.of(7, 1);

            // when & then
            thenThrownBy(() -> value.withDayOfMonth(0))
                    .as("Reject zero day")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for DayOfMonth (valid values 1 - 28/31): 0");
        }
    }

    @Nested
    class WithMonthTests {

        @Test
        @DisplayName("Reuse value when month is unchanged")
        void withMonth_ShouldReuseValueWhenMonthIsUnchanged() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.withMonth(1);

            // then
            then(result).as("Reuse unchanged month").isSameAs(value);
        }

        @Test
        @DisplayName("Clamp day when new month is shorter")
        void withMonth_ShouldClampDayWhenNewMonthIsShorter() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when
            var result = value.withMonth(7);

            // then
            then(result).as("Clamp day for shorter month").isEqualTo(JalaliMonthDay.of(7, 30));
        }

        @Test
        @DisplayName("Keep day when new month allows it")
        void withMonth_ShouldKeepDayWhenNewMonthAllowsIt() {
            // given
            var value = JalaliMonthDay.of(1, 15);

            // when
            var result = value.withMonth(7);

            // then
            then(result).as("Keep day for new month").isEqualTo(JalaliMonthDay.of(7, 15));
        }

        @Test
        @DisplayName("Reject month when out of range")
        void withMonth_ShouldThrowDateTimeExceptionWhenMonthIsOutOfRange() {
            // given
            var value = JalaliMonthDay.of(1, 31);

            // when & then
            thenThrownBy(() -> value.withMonth(13))
                    .as("Reject month out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear: 13");
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliMonthDay.of(1, 31);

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
            var type = JalaliMonthDay.class;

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
