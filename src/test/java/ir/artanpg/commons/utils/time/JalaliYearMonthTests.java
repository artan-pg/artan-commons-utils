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
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.List;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliYearMonth}.
 *
 * @author Mohammad Yazdian
 */
class JalaliYearMonthTests {

    @Nested
    class AdjustIntoTests {

        @Test
        @DisplayName("Adjust Jalali date when chronology matches")
        void adjustInto_ShouldAdjustJalaliDateWhenChronologyMatches() {
            // given
            var value = JalaliYearMonth.of(1403, 7);
            var date = JalaliLocalDate.of(1403, 1, 31);

            // when
            var result = value.adjustInto(date);

            // then
            then(result).as("Adjust Jalali date").isEqualTo(JalaliLocalDate.of(1403, 7, 30));
        }

        @Test
        @DisplayName("Reject non-Jalali temporal when chronology differs")
        void adjustInto_ShouldThrowDateTimeExceptionWhenChronologyDiffers() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            var date = LocalDate.of(2024, 3, 20);

            // when & then
            thenThrownBy(() -> value.adjustInto(date))
                    .as("Reject non-Jalali temporal")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Adjustment only supported on Jalali chronology");
        }
    }

    @Nested
    class AtDayTests {

        @Test
        @DisplayName("Create date when day is valid")
        void atDay_ShouldCreateDateWhenDayIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.atDay(31);

            // then
            then(result).as("Create date").isEqualTo(JalaliLocalDate.of(1403, 1, 31));
        }

        @Test
        @DisplayName("Reject day when out of month range")
        void atDay_ShouldThrowDateTimeExceptionWhenDayIsOutOfRange() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.atDay(32))
                    .as("Reject day out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid date FARVARDIN 32");
        }
    }

    @Nested
    class AtEndOfMonthTests {

        @Test
        @DisplayName("Return last day when year is leap or common")
        void atEndOfMonth_ShouldReturnLastDayWhenYearIsLeapOrCommon() {
            // given
            var leap = JalaliYearMonth.of(1403, 12);
            var common = JalaliYearMonth.of(1402, 12);

            // when & then
            then(leap.atEndOfMonth()).as("Leap esfand end").isEqualTo(JalaliLocalDate.of(1403, 12, 30));
            then(common.atEndOfMonth()).as("Common esfand end").isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }
    }

    @Nested
    class CompareToTests {

        @Test
        @DisplayName("Compare years and months when values differ")
        void compareTo_ShouldCompareYearsAndMonthsWhenValuesDiffer() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.compareTo(JalaliYearMonth.of(1404, 1))).as("Different year").isNegative();
            then(value.compareTo(JalaliYearMonth.of(1403, 2))).as("Different month").isNegative();
            then(value.compareTo(JalaliYearMonth.of(1403, 1))).as("Equal value").isZero();
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Reject null other")
        void compareTo_ShouldThrowIllegalArgumentExceptionWhenOtherIsNull() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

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
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.equals(value)).as("Same instance").isTrue();
            then(value.equals(JalaliYearMonth.of(1403, 1))).as("Equal value").isTrue();
            then(value.equals("1403-01")).as("Different type").isFalse();
            then(value.equals(JalaliYearMonth.of(1404, 1))).as("Different year").isFalse();
            then(value.equals(JalaliYearMonth.of(1403, 2))).as("Different month").isFalse();
        }
    }

    @Nested
    class FormatTests {

        @Test
        @DisplayName("Format year-month when formatter is valid")
        void format_ShouldFormatYearMonthWhenFormatterIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            var formatter = DateTimeFormatter.ofPattern("uuuu/MM");

            // when
            var result = value.format(formatter);

            // then
            then(result).as("Format year-month").isEqualTo("1403/01");
        }

        @Test
        @DisplayName("Reject null formatter")
        void format_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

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
        @DisplayName("Reuse year-month when input is valid")
        void from_ShouldReuseYearMonthWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = JalaliYearMonth.from(value);

            // then
            then(result).as("Reuse year-month").isSameAs(value);
        }

        @Test
        @DisplayName("Extract year-month when temporal uses Jalali chronology")
        void from_ShouldExtractYearMonthWhenTemporalUsesJalaliChronology() {
            // given
            var date = JalaliLocalDate.of(1403, 2, 3);

            // when
            var result = JalaliYearMonth.from(date);

            // then
            then(result).as("Extract year-month").isEqualTo(JalaliYearMonth.of(1403, 2));
        }

        @Test
        @DisplayName("Convert epoch day when temporal uses iso chronology")
        void from_ShouldConvertEpochDayWhenTemporalUsesIsoChronology() {
            // given
            var date = LocalDate.of(2024, 3, 20);

            // when
            var result = JalaliYearMonth.from(date);

            // then
            then(result).as("Convert epoch day").isEqualTo(JalaliYearMonth.of(1403, 1));
        }

        @Test
        @DisplayName("Reject null temporal")
        void from_ShouldThrowIllegalArgumentExceptionWhenTemporalIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.from(null))
                    .as("Reject null temporal")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The temporal accessor cannot be null");
        }

        @Test
        @DisplayName("Reject iso year-month without epoch day")
        void from_ShouldThrowDateTimeExceptionWhenIsoYearMonthHasNoEpochDay() {
            // given
            var temporal = java.time.YearMonth.of(2024, 3);

            // when & then
            thenThrownBy(() -> JalaliYearMonth.from(temporal))
                    .as("Reject iso year-month")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliYearMonth from TemporalAccessor: 2024-03 of type " +
                            "java.time.YearMonth");
        }

        @Test
        @DisplayName("Reject temporal when month is missing")
        void from_ShouldThrowDateTimeExceptionWhenMonthIsMissing() {
            // given
            var temporal = JalaliYear.of(1403);

            // when & then
            thenThrownBy(() -> JalaliYearMonth.from(temporal))
                    .as("Reject temporal without month")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unable to obtain JalaliYearMonth from TemporalAccessor: 1403 of type " +
                            "ir.artanpg.commons.utils.time.JalaliYear");
        }
    }

    @Nested
    class GetTests {

        @Test
        @DisplayName("Return supported field values as int when queried")
        void get_ShouldReturnSupportedFieldValuesWhenQueried() {
            // given
            var value = JalaliYearMonth.of(1403, 4);

            // when & then
            then(value.get(ChronoField.YEAR)).as("Year").isEqualTo(1403);
            then(value.get(ChronoField.MONTH_OF_YEAR)).as("Month").isEqualTo(4);
            then(value.get(JalaliFields.QUARTER_OF_YEAR)).as("Quarter").isEqualTo(2);
        }

        @Test
        @DisplayName("Reject unsupported field when queried")
        void get_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliYearMonth.of(1403, 4);

            // when & then
            thenThrownBy(() -> value.get(ChronoField.DAY_OF_MONTH))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }
    }

    @Nested
    class GetChronologyTests {

        @Test
        @DisplayName("Return Jalali chronology when called")
        void getChronology_ShouldReturnJalaliChronologyWhenCalled() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.getChronology();

            // then
            then(result).as("Return chronology").isEqualTo(JalaliChronology.INSTANCE);
        }
    }

    @Nested
    class GetLongTests {

        @Test
        @DisplayName("Return supported field values when queried")
        void getLong_ShouldReturnSupportedFieldValuesWhenQueried() {
            // given
            var value = JalaliYearMonth.of(1403, 4);

            // when & then
            then(value.getLong(ChronoField.YEAR)).as("Year").isEqualTo(1403);
            then(value.getLong(ChronoField.YEAR_OF_ERA)).as("Year of era").isEqualTo(1403);
            then(value.getLong(ChronoField.MONTH_OF_YEAR)).as("Month").isEqualTo(4);
            then(value.getLong(ChronoField.PROLEPTIC_MONTH)).as("Proleptic month").isEqualTo(16839L);
            then(value.getLong(ChronoField.ERA)).as("Era").isEqualTo(1);
        }

        @Test
        @DisplayName("Reject unsupported Chrono field")
        void getLong_ShouldThrowUnsupportedTemporalTypeExceptionWhenChronoFieldIsUnsupported() {
            // given
            var value = JalaliYearMonth.of(1403, 4);

            // when & then
            thenThrownBy(() -> value.getLong(ChronoField.DAY_OF_MONTH))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }

        @Test
        @DisplayName("Delegate custom field when field is not Chrono field")
        void getLong_ShouldDelegateCustomFieldWhenFieldIsNotChronoField() {
            // given
            var value = JalaliYearMonth.of(1403, 4);

            // when
            var result = value.getLong(JalaliFields.QUARTER_OF_YEAR);

            // then
            then(result).as("Delegate custom quarter field").isEqualTo(2L);
        }
    }

    @Nested
    class GetMonthTests {

        @Test
        @DisplayName("Return month enum when input is valid")
        void getMonth_ShouldReturnMonthEnumWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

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
            var value = JalaliYearMonth.of(1403, 2);

            // when
            var result = value.getMonthValue();

            // then
            then(result).as("Return month number").isEqualTo(2);
        }
    }

    @Nested
    class GetYearTests {

        @Test
        @DisplayName("Return year number when input is valid")
        void getYear_ShouldReturnYearNumberWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.getYear();

            // then
            then(result).as("Return year number").isEqualTo(1403);
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Return same hash code when values are equal")
        void hashCode_ShouldReturnSameHashCodeWhenValuesAreEqual() {
            // given
            var first = JalaliYearMonth.of(1403, 1);
            var second = JalaliYearMonth.of(1403, 1);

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
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.isAfter(JalaliYearMonth.of(1402, 12))).as("Later year-month").isTrue();
            then(value.isAfter(JalaliYearMonth.of(1403, 2))).as("Earlier year-month").isFalse();
        }

        @Test
        @DisplayName("Reject null other")
        void isAfter_ShouldThrowIllegalArgumentExceptionWhenOtherIsNull() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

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
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.isBefore(JalaliYearMonth.of(1403, 2))).as("Earlier year-month").isTrue();
            then(value.isBefore(JalaliYearMonth.of(1402, 12))).as("Later year-month").isFalse();
        }

        @Test
        @DisplayName("Reject null other")
        void isBefore_ShouldThrowIllegalArgumentExceptionWhenOtherIsNull() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.isBefore(null))
                    .as("Reject null other")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The other cannot be null");
        }
    }

    @Nested
    class IsLeapYearTests {

        @Test
        @DisplayName("Identify leap year when input is valid")
        void isLeapYear_ShouldIdentifyLeapYearWhenInputIsValid() {
            // given
            var leap = JalaliYearMonth.of(1403, 1);
            var common = JalaliYearMonth.of(1402, 1);

            // when & then
            then(leap.isLeapYear()).as("Leap year").isTrue();
            then(common.isLeapYear()).as("Common year").isFalse();
        }
    }

    @Nested
    class IsSupportedFieldTests {

        @Test
        @DisplayName("Recognize only year-month fields when enumerated")
        void isSupported_ShouldRecognizeOnlyYearMonthFieldsWhenEnumerated() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            for (var field : ChronoField.values()) {
                var supported = List.of(ChronoField.YEAR, ChronoField.YEAR_OF_ERA, ChronoField.MONTH_OF_YEAR,
                        ChronoField.PROLEPTIC_MONTH, ChronoField.ERA);
                then(value.isSupported(field)).as("Support for %s", field).isEqualTo(supported.contains(field));
            }
        }

        @Test
        @DisplayName("Return false when field is null")
        void isSupported_ShouldReturnFalseWhenFieldIsNull() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            TemporalField field = null;

            // when & then
            then(value.isSupported(field)).as("Null field").isFalse();
        }

        @Test
        @DisplayName("Accept custom field when supported by year-month")
        void isSupported_ShouldAcceptCustomFieldWhenSupportedByYearMonth() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.isSupported(JalaliFields.QUARTER_OF_YEAR)).as("Quarter field").isTrue();
            then(value.isSupported(JalaliFields.DAY_OF_QUARTER)).as("Day of quarter field").isFalse();
        }
    }

    @Nested
    class IsSupportedUnitTests {

        @Test
        @DisplayName("Recognize only year-month units when enumerated")
        void isSupported_ShouldRecognizeOnlyYearMonthUnitsWhenEnumerated() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            for (var unit : ChronoUnit.values()) {
                var supported =
                        List.of(
                                ChronoUnit.MONTHS,
                                ChronoUnit.YEARS,
                                ChronoUnit.DECADES,
                                ChronoUnit.CENTURIES,
                                ChronoUnit.MILLENNIA,
                                ChronoUnit.ERAS);

                then(value.isSupported(unit)).as("Support for %s", unit).isEqualTo(supported.contains(unit));
            }
        }

        @Test
        @DisplayName("Return false when unit is null")
        void isSupported_ShouldReturnFalseWhenUnitIsNull() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            TemporalUnit unit = null;

            // when & then
            then(value.isSupported(unit)).as("Null unit").isFalse();
        }

        @Test
        @DisplayName("Accept custom unit when supported by year-month")
        void isSupported_ShouldAcceptCustomUnitWhenSupportedByYearMonth() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.isSupported(JalaliUnits.QUARTER_YEARS)).as("Quarter unit").isTrue();
        }

        @Test
        @DisplayName("Reject custom unit when not supported by year-month")
        void isSupported_ShouldRejectCustomUnitWhenNotSupportedByYearMonth() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.isSupported(JalaliUnits.WEEK_BASED_YEARS)).as("Week-based year unit").isFalse();
        }
    }

    @Nested
    class IsValidDayTests {

        @Test
        @DisplayName("Check day bounds when day is at limit")
        void isValidDay_ShouldCheckDayBoundsWhenDayIsAtLimit() {
            // given
            var value = JalaliYearMonth.of(1403, 12);

            // when & then
            then(value.isValidDay(0)).as("Zero day").isFalse();
            then(value.isValidDay(30)).as("Leap day").isTrue();
            then(value.isValidDay(31)).as("Overflow day").isFalse();
        }
    }

    @Nested
    class LengthOfMonthTests {

        @Test
        @DisplayName("Return month length when year is leap or common")
        void lengthOfMonth_ShouldReturnMonthLengthWhenYearIsLeapOrCommon() {
            // given
            var leap = JalaliYearMonth.of(1403, 12);
            var common = JalaliYearMonth.of(1402, 12);

            // when & then
            then(leap.lengthOfMonth()).as("Leap esfand length").isEqualTo(30);
            then(common.lengthOfMonth()).as("Common esfand length").isEqualTo(29);
        }
    }

    @Nested
    class LengthOfYearTests {

        @Test
        @DisplayName("Return year length when year is leap or common")
        void lengthOfYear_ShouldReturnYearLengthWhenYearIsLeapOrCommon() {
            // given
            var leap = JalaliYearMonth.of(1403, 1);
            var common = JalaliYearMonth.of(1402, 1);

            // when & then
            then(leap.lengthOfYear()).as("Leap year length").isEqualTo(366);
            then(common.lengthOfYear()).as("Common year length").isEqualTo(365);
        }
    }

    @Nested
    class MinusAmountTests {

        @Test
        @DisplayName("Subtract period when input is valid")
        void minus_ShouldSubtractPeriodWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            var period = JalaliPeriod.of(1, 2, 0);

            // when
            var result = value.minus(period);

            // then
            then(result).as("Subtract period").isEqualTo(JalaliYearMonth.of(1401, 11));
        }

        @Test
        @DisplayName("Reject period when it contains days")
        void minus_ShouldThrowUnsupportedTemporalTypeExceptionWhenPeriodContainsDays() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            var period = JalaliPeriod.ofDays(1);

            // when & then
            thenThrownBy(() -> value.minus(period))
                    .as("Reject period with days")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Days");
        }
    }

    @Nested
    class MinusUnitTests {

        @Test
        @DisplayName("Subtract Chrono unit when unit is supported")
        void minus_ShouldSubtractChronoUnitWhenUnitIsSupported() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.minus(1, ChronoUnit.MONTHS);

            // then
            then(result).as("Subtract months").isEqualTo(JalaliYearMonth.of(1402, 12));
        }

        @Test
        @DisplayName("Reject minimum amount when result exceeds range")
        void minus_ShouldThrowDateTimeExceptionWhenAmountIsMinimum() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.minus(Long.MIN_VALUE, ChronoUnit.MONTHS))
                    .as("Reject minimum amount")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -768614336404563248");
        }

        @Test
        @DisplayName("Delegate to unit when amount is long minimum")
        void minus_ShouldDelegateToUnitWhenAmountIsLongMinimum() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.minus(Long.MIN_VALUE, NoOpUnit.INSTANCE);

            // then
            then(result).as("Delegate to unit").isSameAs(value);
        }
    }

    @Nested
    class MinusMonthsTests {

        @Test
        @DisplayName("Subtract months when input is valid")
        void minusMonths_ShouldSubtractMonthsWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.minusMonths(1);

            // then
            then(result).as("Subtract months").isEqualTo(JalaliYearMonth.of(1402, 12));
        }

        @Test
        @DisplayName("Reject minimum amount when result exceeds range")
        void minusMonths_ShouldThrowDateTimeExceptionWhenAmountIsMinimum() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.minusMonths(Long.MIN_VALUE))
                    .as("Reject minimum months")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -768614336404563248");
        }
    }

    @Nested
    class MinusYearsTests {

        @Test
        @DisplayName("Subtract years when input is valid")
        void minusYears_ShouldSubtractYearsWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.minusYears(1);

            // then
            then(result).as("Subtract years").isEqualTo(JalaliYearMonth.of(1402, 1));
        }

        @Test
        @DisplayName("Reject minimum amount when result exceeds range")
        void minusYears_ShouldThrowDateTimeExceptionWhenAmountIsMinimum() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.minusYears(Long.MIN_VALUE))
                    .as("Reject minimum years")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -9223372036854774406");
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
            var before = JalaliYearMonth.of(beforeDate.getYear(), beforeDate.getMonthValue());

            // when
            var result = JalaliYearMonth.now();

            // then
            var afterDate = JalaliLocalDate.now(zone);
            var after = JalaliYearMonth.of(afterDate.getYear(), afterDate.getMonthValue());
            then(result).as("Current year-month").isBetween(before, after);
        }

        @Test
        @DisplayName("Use clock zone when instant precedes nowruz")
        void now_ShouldUseClockZoneWhenInstantPrecedesNowruz() {
            // given
            var zone = ZoneId.of("Asia/Tehran");
            var clock = Clock.fixed(Instant.parse("2024-03-19T21:00:00Z"), zone);

            // when
            var result = JalaliYearMonth.now(clock);

            // then
            then(result).as("Use clock zone").isEqualTo(JalaliYearMonth.of(1403, 1));
        }

        @Test
        @DisplayName("Read current value when using utc")
        void now_ShouldReadCurrentValueWhenUsingUtc() {
            // given
            var zone = ZoneOffset.UTC;
            var beforeDate = JalaliLocalDate.now(zone);
            var before = JalaliYearMonth.of(beforeDate.getYear(), beforeDate.getMonthValue());

            // when
            var result = JalaliYearMonth.now(zone);

            // then
            var afterDate = JalaliLocalDate.now(zone);
            var after = JalaliYearMonth.of(afterDate.getYear(), afterDate.getMonthValue());
            then(result).as("Current year-month in utc").isBetween(before, after);
        }

        @Test
        @DisplayName("Reject null zone")
        void now_ShouldThrowIllegalArgumentExceptionWhenZoneIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.now((ZoneId) null))
                    .as("Reject null zone")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The zone cannot be null");
        }

        @Test
        @DisplayName("Reject null clock")
        void now_ShouldThrowIllegalArgumentExceptionWhenClockIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.now((Clock) null))
                    .as("Reject null clock")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The clock cannot be null");
        }
    }

    @Nested
    class OfTests {

        @Test
        @DisplayName("Create year-month when input is valid")
        void of_ShouldCreateYearMonthWhenInputIsValid() {
            //give

            // when
            var result = JalaliYearMonth.of(1403, 1);

            // then
            then(result.getYear()).as("Year value").isEqualTo(1403);
            then(result.getMonthValue()).as("Month value").isEqualTo(1);
        }

        @Test
        @DisplayName("Create year-month when month enum is valid")
        void of_ShouldCreateYearMonthWhenMonthEnumIsValid() {
            //give

            // when
            var result = JalaliYearMonth.of(1403, JalaliMonth.FARVARDIN);

            // then
            then(result).as("Year-month from month enum").isEqualTo(JalaliYearMonth.of(1403, 1));
        }

        @Test
        @DisplayName("Reject year when below minimum")
        void of_ShouldThrowDateTimeExceptionWhenYearIsBelowMinimum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.of(0, 1))
                    .as("Reject year below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): 0");
        }

        @Test
        @DisplayName("Reject year when above maximum")
        void of_ShouldThrowDateTimeExceptionWhenYearIsAboveMaximum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.of(3178, 1))
                    .as("Reject year above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): 3178");
        }

        @Test
        @DisplayName("Reject month when out of range")
        void of_ShouldThrowDateTimeExceptionWhenMonthIsOutOfRange() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.of(1403, 13))
                    .as("Reject month out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear (valid values 1 - 12): 13");
        }

        @Test
        @DisplayName("Reject null month enum")
        void of_ShouldThrowIllegalArgumentExceptionWhenMonthEnumIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.of(1403, null))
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
            var result = JalaliYearMonth.parse("1403-01");

            // then
            then(result).as("Parse canonical text").isEqualTo(JalaliYearMonth.of(1403, 1));
        }

        @Test
        @DisplayName("Parse text when custom formatter is valid")
        void parse_ShouldParseTextWhenCustomFormatterIsValid() {
            // given
            var formatter = DateTimeFormatter.ofPattern("uuuu/MM");

            // when
            var result = JalaliYearMonth.parse("1403/01", formatter);

            // then
            then(result).as("Parse with custom formatter").isEqualTo(JalaliYearMonth.of(1403, 1));
        }

        @Test
        @DisplayName("Reject malformed text when parsing fails")
        void parse_ShouldThrowDateTimeParseExceptionWhenTextIsMalformed() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.parse("1403-1"))
                    .as("Reject malformed text")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1403-1' could not be parsed at index 5");
        }

        @Test
        @DisplayName("Reject null formatter")
        void parse_ShouldThrowIllegalArgumentExceptionWhenFormatterIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliYearMonth.parse("1403-01", null))
                    .as("Reject null formatter")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The formatter cannot be null");
        }
    }

    @Nested
    class PlusAmountTests {

        @Test
        @DisplayName("Add period when input is valid")
        void plus_ShouldAddPeriodWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            var period = JalaliPeriod.of(1, 2, 0);

            // when
            var result = value.plus(period);

            // then
            then(result).as("Add period").isEqualTo(JalaliYearMonth.of(1404, 3));
        }

        @Test
        @DisplayName("Reject period when it contains days")
        void plus_ShouldThrowUnsupportedTemporalTypeExceptionWhenPeriodContainsDays() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            var period = JalaliPeriod.ofDays(1);

            // when & then
            thenThrownBy(() -> value.plus(period))
                    .as("Reject period with days")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Days");
        }
    }

    @Nested
    class PlusUnitTests {

        @Test
        @DisplayName("Add Chrono unit when unit is supported")
        void plus_ShouldAddChronoUnitWhenUnitIsSupported() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.plus(1, ChronoUnit.MONTHS))
                    .as("Add months")
                    .isEqualTo(JalaliYearMonth.of(1403, 2));
            then(value.plus(1, ChronoUnit.YEARS))
                    .as("Add years")
                    .isEqualTo(JalaliYearMonth.of(1404, 1));
            then(value.plus(1, ChronoUnit.DECADES))
                    .as("Add decades")
                    .isEqualTo(JalaliYearMonth.of(1413, 1));
            then(value.plus(1, ChronoUnit.CENTURIES))
                    .as("Add centuries")
                    .isEqualTo(JalaliYearMonth.of(1503, 1));
            then(value.plus(1, ChronoUnit.MILLENNIA))
                    .as("Add millennia")
                    .isEqualTo(JalaliYearMonth.of(2403, 1));
        }

        @Test
        @DisplayName("Keep value when era amount is zero")
        void plus_ShouldKeepValueWhenEraAmountIsZero() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.plus(0, ChronoUnit.ERAS);

            // then
            then(result).as("Keep value for zero era").isSameAs(value);
        }

        @Test
        @DisplayName("Reject era amount when it changes era")
        void plus_ShouldThrowDateTimeExceptionWhenEraAmountChangesEra() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.plus(1, ChronoUnit.ERAS))
                    .as("Reject era change")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Era (valid values 0 - 1): 2");
        }

        @Test
        @DisplayName("Reject unsupported Chrono unit")
        void plus_ShouldThrowUnsupportedTemporalTypeExceptionWhenChronoUnitIsUnsupported() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.plus(1, ChronoUnit.DAYS))
                    .as("Reject unsupported unit")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Days");
        }

        @Test
        @DisplayName("Delegate custom unit when unit is not Chrono unit")
        void plus_ShouldDelegateCustomUnitWhenUnitIsNotChronoUnit() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.plus(1, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate custom unit").isEqualTo(JalaliYearMonth.of(1403, 4));
        }
    }

    @Nested
    class PlusMonthsTests {

        @Test
        @DisplayName("Reuse unchanged year-month when amount is zero")
        void plusMonths_ShouldReuseYearMonthWhenAmountIsZero() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.plusMonths(0);

            // then
            then(result).as("Reuse unchanged year-month").isSameAs(value);
        }

        @Test
        @DisplayName("Add months when crossing year boundary")
        void plusMonths_ShouldAddMonthsWhenCrossingYearBoundary() {
            // given
            var value = JalaliYearMonth.of(1403, 12);

            // when
            var result = value.plusMonths(1);

            // then
            then(result).as("Add months across year").isEqualTo(JalaliYearMonth.of(1404, 1));
        }

        @Test
        @DisplayName("Subtract months when crossing year boundary")
        void plusMonths_ShouldSubtractMonthsWhenCrossingYearBoundary() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.plusMonths(-1);

            // then
            then(result).as("Subtract months across year").isEqualTo(JalaliYearMonth.of(1402, 12));
        }

        @Test
        @DisplayName("Reject result when month count exceeds range")
        void plusMonths_ShouldThrowDateTimeExceptionWhenResultExceedsRange() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.plusMonths(Long.MAX_VALUE))
                    .as("Reject overflowing months")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -768614336404563248");
        }
    }

    @Nested
    class PlusYearsTests {

        @Test
        @DisplayName("Reuse unchanged year-month when amount is zero")
        void plusYears_ShouldReuseYearMonthWhenAmountIsZero() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.plusYears(0);

            // then
            then(result).as("Reuse unchanged year-month").isSameAs(value);
        }

        @Test
        @DisplayName("Add years when input is valid")
        void plusYears_ShouldAddYearsWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.plusYears(1)).as("Add years").isEqualTo(JalaliYearMonth.of(1404, 1));
            then(value.plusYears(-1)).as("Subtract years").isEqualTo(JalaliYearMonth.of(1402, 1));
        }

        @Test
        @DisplayName("Reject result when year exceeds range")
        void plusYears_ShouldThrowDateTimeExceptionWhenResultExceedsRange() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.plusYears(Long.MAX_VALUE))
                    .as("Reject overflowing years")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): -9223372036854774406");
        }
    }

    @Nested
    class QueryTests {

        @Test
        @DisplayName("Answer chronology query when queried")
        void query_ShouldAnswerChronologyQueryWhenQueried() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.query(TemporalQueries.chronology());

            // then
            then(result).as("Chronology query").isEqualTo(JalaliChronology.INSTANCE);
        }

        @Test
        @DisplayName("Answer precision query when queried")
        void query_ShouldAnswerPrecisionQueryWhenQueried() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.query(TemporalQueries.precision());

            // then
            then(result).as("Precision query").isEqualTo(ChronoUnit.MONTHS);
        }

        @Test
        @DisplayName("Return null when query is not handled")
        void query_ShouldReturnNullWhenQueryIsNotHandled() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.query(TemporalQueries.zone());

            // then
            then(result).as("Unhandled query").isNull();
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Return field ranges when Chrono field is supported")
        void range_ShouldReturnFieldRangesWhenChronoFieldIsSupported() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.range(ChronoField.MONTH_OF_YEAR))
                    .as("Month range")
                    .isEqualTo(ValueRange.of(1, 12));
            then(value.range(ChronoField.PROLEPTIC_MONTH))
                    .as("Proleptic month range")
                    .isEqualTo(ValueRange.of(12, 38135));
            then(value.range(ChronoField.YEAR))
                    .as("Year range")
                    .isEqualTo(ValueRange.of(1, 3177));
            then(value.range(ChronoField.YEAR_OF_ERA))
                    .as("Year of era range")
                    .isEqualTo(ValueRange.of(1, 3177));
            then(value.range(ChronoField.ERA))
                    .as("Era range")
                    .isEqualTo(ValueRange.of(1, 1));
        }

        @Test
        @DisplayName("Reject unsupported Chrono field when range is queried")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenChronoFieldIsUnsupported() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.range(ChronoField.DAY_OF_MONTH))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }

        @Test
        @DisplayName("Refine custom field range when field is not Chrono field")
        void range_ShouldRefineCustomFieldRangeWhenFieldIsNotChronoField() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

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
        @DisplayName("Render canonical text when year and month vary")
        void toString_ShouldRenderCanonicalTextWhenYearAndMonthVary() {
            // given
            var shortYear = JalaliYearMonth.of(7, 1);
            var fullYear = JalaliYearMonth.of(1403, 12);

            // when & then
            then(shortYear.toString()).as("Padded year").isEqualTo("0007-01");
            then(fullYear.toString()).as("Two digit month").isEqualTo("1403-12");
        }
    }

    @Nested
    class UntilTests {

        @Test
        @DisplayName("Calculate Chrono unit amount when unit is supported")
        void until_ShouldCalculateChronoUnitAmountWhenUnitIsSupported() {
            // given
            var start = JalaliYearMonth.of(1403, 1);

            // when & then
            then(start.until(JalaliYearMonth.of(1404, 3), ChronoUnit.MONTHS))
                    .as("Months until")
                    .isEqualTo(14L);
            then(start.until(JalaliYearMonth.of(1406, 1), ChronoUnit.YEARS))
                    .as("Years until")
                    .isEqualTo(3L);
            then(start.until(JalaliYearMonth.of(1423, 1), ChronoUnit.DECADES))
                    .as("Decades until")
                    .isEqualTo(2L);
            then(start.until(JalaliYearMonth.of(1603, 1), ChronoUnit.CENTURIES))
                    .as("Centuries until")
                    .isEqualTo(2L);
            then(start.until(JalaliYearMonth.of(2403, 1), ChronoUnit.MILLENNIA))
                    .as("Millennia until")
                    .isEqualTo(1L);
            then(start.until(JalaliYearMonth.of(1404, 1), ChronoUnit.ERAS))
                    .as("Eras until")
                    .isEqualTo(0L);
        }

        @Test
        @DisplayName("Reject unsupported Chrono unit")
        void until_ShouldThrowUnsupportedTemporalTypeExceptionWhenChronoUnitIsUnsupported() {
            // given
            var start = JalaliYearMonth.of(1403, 1);
            var end = JalaliYearMonth.of(1403, 2);

            // when & then
            thenThrownBy(() -> start.until(end, ChronoUnit.DAYS))
                    .as("Reject unsupported unit")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: Days");
        }

        @Test
        @DisplayName("Delegate custom unit when unit is not Chrono unit")
        void until_ShouldDelegateCustomUnitWhenUnitIsNotChronoUnit() {
            // given
            var start = JalaliYearMonth.of(1403, 1);
            var end = JalaliYearMonth.of(1403, 7);

            // when
            var result = start.until(end, JalaliUnits.QUARTER_YEARS);

            // then
            then(result).as("Delegate custom unit").isEqualTo(2L);
        }

        @Test
        @DisplayName("Reject null arguments when provided")
        void until_ShouldThrowIllegalArgumentExceptionWhenArgumentsAreNull() {
            // given
            var start = JalaliYearMonth.of(1403, 1);
            var end = JalaliYearMonth.of(1403, 2);

            // when & then
            thenThrownBy(() -> start.until(null, ChronoUnit.MONTHS))
                    .as("Reject null end")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The endExclusive cannot be null");

            thenThrownBy(() -> start.until(end, null))
                    .as("Reject null unit")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The temporal unit cannot be null");
        }
    }

    @Nested
    class WithAdjusterTests {

        @Test
        @DisplayName("Apply adjuster when input is valid")
        void with_ShouldApplyAdjusterWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);
            var adjuster = JalaliYearMonth.of(1404, 2);

            // when
            var result = value.with(adjuster);

            // then
            then(result).as("Apply adjuster").isEqualTo(JalaliYearMonth.of(1404, 2));
        }
    }

    @Nested
    class WithFieldTests {

        @Test
        @DisplayName("Set month field when input is valid")
        void with_ShouldSetMonthFieldWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.with(ChronoField.MONTH_OF_YEAR, 2);

            // then
            then(result).as("Set month field").isEqualTo(JalaliYearMonth.of(1403, 2));
        }

        @Test
        @DisplayName("Set proleptic month field when input is valid")
        void with_ShouldSetProlepticMonthFieldWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.with(ChronoField.PROLEPTIC_MONTH, 16837L);

            // then
            then(result).as("Set proleptic month field").isEqualTo(JalaliYearMonth.of(1403, 2));
        }

        @Test
        @DisplayName("Set year fields when input is valid")
        void with_ShouldSetYearFieldsWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            then(value.with(ChronoField.YEAR, 1404))
                    .as("Set year")
                    .isEqualTo(JalaliYearMonth.of(1404, 1));
            then(value.with(ChronoField.YEAR_OF_ERA, 1404))
                    .as("Set year of era")
                    .isEqualTo(JalaliYearMonth.of(1404, 1));
        }

        @Test
        @DisplayName("Keep value when era field is valid")
        void with_ShouldKeepValueWhenEraFieldIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.with(ChronoField.ERA, 1);

            // then
            then(result).as("Keep value for valid era").isSameAs(value);
        }

        @Test
        @DisplayName("Reject era field when out of range")
        void with_ShouldThrowDateTimeExceptionWhenEraFieldIsOutOfRange() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.with(ChronoField.ERA, 0))
                    .as("Reject era below range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Era (valid values 1 - 1): 0");

            thenThrownBy(() -> value.with(ChronoField.ERA, 2))
                    .as("Reject era above generic range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Era (valid values 0 - 1): 2");
        }

        @Test
        @DisplayName("Reject unsupported Chrono field")
        void with_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsUnsupported() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.with(ChronoField.DAY_OF_MONTH, 1))
                    .as("Reject unsupported field")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: DayOfMonth");
        }

        @Test
        @DisplayName("Delegate custom field when field is not Chrono field")
        void with_ShouldDelegateCustomFieldWhenFieldIsNotChronoField() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.with(JalaliFields.QUARTER_OF_YEAR, 2);

            // then
            then(result).as("Delegate custom quarter field").isEqualTo(JalaliYearMonth.of(1403, 4));
        }

        @Test
        @DisplayName("Reject month field when out of range")
        void with_ShouldThrowDateTimeExceptionWhenMonthFieldIsOutOfRange() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.with(ChronoField.MONTH_OF_YEAR, 13))
                    .as("Reject month out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear (valid values 1 - 12): 13");
        }

        @Test
        @DisplayName("Reject year field when out of Jalali range")
        void with_ShouldThrowDateTimeExceptionWhenYearFieldIsOutOfJalaliRange() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.with(ChronoField.YEAR, 3178))
                    .as("Reject year out of Jalali range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): 3178");
        }
    }

    @Nested
    class WithMonthTests {

        @Test
        @DisplayName("Set month when input is valid")
        void withMonth_ShouldSetMonthWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when
            var result = value.withMonth(2);

            // then
            then(result).as("Set month").isEqualTo(JalaliYearMonth.of(1403, 2));
        }

        @Test
        @DisplayName("Reject month when out of range")
        void withMonth_ShouldThrowDateTimeExceptionWhenMonthIsOutOfRange() {
            // given
            var value = JalaliYearMonth.of(1403, 1);

            // when & then
            thenThrownBy(() -> value.withMonth(13))
                    .as("Reject month out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for MonthOfYear (valid values 1 - 12): 13");
        }
    }

    @Nested
    class WithYearTests {

        @Test
        @DisplayName("Set year when input is valid")
        void withYear_ShouldSetYearWhenInputIsValid() {
            // given
            var value = JalaliYearMonth.of(1403, 2);

            // when
            var result = value.withYear(1404);

            // then
            then(result).as("Set year").isEqualTo(JalaliYearMonth.of(1404, 2));
        }

        @Test
        @DisplayName("Reject year when out of range")
        void withYear_ShouldThrowDateTimeExceptionWhenYearIsOutOfRange() {
            // given
            var value = JalaliYearMonth.of(1403, 2);

            // when & then
            thenThrownBy(() -> value.withYear(0))
                    .as("Reject year out of range")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid value for Year (valid values 1 - 3177): 0");
        }
    }

    @Nested
    class SerializationTests {

        @Test
        @DisplayName("Preserve value when round tripped")
        void serialization_ShouldPreserveValueWhenRoundTripped() throws IOException, ClassNotFoundException {
            // given
            var value = JalaliYearMonth.of(1403, 1);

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
            var type = JalaliYearMonth.class;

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
}
