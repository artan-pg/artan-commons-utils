package ir.artanpg.commons.utils.time.format;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.time.format.ResolverStyle;
import java.time.format.SignStyle;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliDateTimeFormatterBuilder}.
 *
 * @author Mohammad Yazdian
 */
class JalaliDateTimeFormatterBuilderTests {

    private static final JalaliLocalDate SAMPLE_DATE = JalaliLocalDate.of(1403, 1, 15);
    private static final Locale PERSIAN_LOCALE = Locale.forLanguageTag("fa-IR");
    private static final Locale ENGLISH_LOCALE = Locale.US;

    @Nested
    class ConstructorTests {

        @Test
        @DisplayName("Parse month names case-insensitively by default")
        void constructor_ShouldParseCaseInsensitivelyByDefault_WhenCreated() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendValue(ChronoField.DAY_OF_MONTH, 2)
                            .appendLiteral(' ')
                            .appendMonthText(TextStyle.FULL)
                            .appendLiteral(' ')
                            .appendValue(ChronoField.YEAR, 4)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            JalaliLocalDate result = JalaliLocalDate.from(formatter.parse("15 farvardin 1403"));

            // then
            then(result).as("Parse month name ignoring case").isEqualTo(SAMPLE_DATE);
        }

        @Test
        @DisplayName("Use SMART resolver style by default")
        void constructor_ShouldUseSmartResolverStyleByDefault_WhenCreated() {
            // given
            JalaliDateTimeFormatterBuilder builder = new JalaliDateTimeFormatterBuilder();

            // when
            ResolverStyle result = builder.toFormatter(ENGLISH_LOCALE).getResolverStyle();

            // then
            then(result).as("Default resolver style").isEqualTo(ResolverStyle.SMART);
        }
    }

    @Nested
    class ParseCaseInsensitiveTests {

        @Test
        @DisplayName("Parse month names ignoring case after enabling it")
        void parseCaseInsensitive_ShouldParseIgnoringCase_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .parseCaseSensitive()
                            .parseCaseInsensitive()
                            .appendValue(ChronoField.DAY_OF_MONTH, 2)
                            .appendLiteral(' ')
                            .appendMonthText(TextStyle.FULL)
                            .appendLiteral(' ')
                            .appendValue(ChronoField.YEAR, 4)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            JalaliLocalDate result = JalaliLocalDate.from(formatter.parse("15 farvardin 1403"));

            // then
            then(result).as("Parse month name ignoring case").isEqualTo(SAMPLE_DATE);
        }
    }

    @Nested
    class ParseCaseSensitiveTests {

        @Test
        @DisplayName("Reject month names with different case")
        void parseCaseSensitive_ShouldThrowDateTimeParseException_WhenCaseDiffers() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .parseCaseSensitive()
                            .appendValue(ChronoField.DAY_OF_MONTH, 2)
                            .appendLiteral(' ')
                            .appendMonthText(TextStyle.FULL)
                            .appendLiteral(' ')
                            .appendValue(ChronoField.YEAR, 4)
                            .toFormatter(ENGLISH_LOCALE);

            // when & then
            //noinspection ResultOfMethodCallIgnored
            thenThrownBy(() -> formatter.parse("15 farvardin 1403"))
                    .as("Reject month name with different case")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '15 farvardin 1403' could not be parsed at index 3");
        }
    }

    @Nested
    class ParseStrictTests {

        @Test
        @DisplayName("Reject signed number during strict parsing")
        void parseStrict_ShouldThrowDateTimeParseException_WhenValueHasPlusSign() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .parseStrict()
                            .appendValue(ChronoField.YEAR)
                            .toFormatter(ENGLISH_LOCALE);

            // when & then
            //noinspection ResultOfMethodCallIgnored
            thenThrownBy(() -> formatter.parse("+1403"))
                    .as("Reject signed number during strict parsing")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '+1403' could not be parsed at index 0");
        }
    }

    @Nested
    class ParseLenientTests {

        @Test
        @DisplayName("Accept signed number during lenient parsing")
        void parseLenient_ShouldAcceptValueWithPlusSign_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .parseLenient()
                            .appendValue(ChronoField.YEAR)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            long result = formatter.parse("+1403").getLong(ChronoField.YEAR);

            // then
            then(result).as("Accept signed number during lenient parsing").isEqualTo(1403L);
        }
    }

    @Nested
    class ParseDefaultingTests {

        @Test
        @DisplayName("Apply default value when field is missing")
        void parseDefaulting_ShouldUseDefaultValue_WhenFieldIsMissing() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendValue(ChronoField.DAY_OF_MONTH, 2)
                            .appendLiteral('/')
                            .appendValue(ChronoField.MONTH_OF_YEAR, 2)
                            .parseDefaulting(ChronoField.YEAR, 1403)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            JalaliLocalDate result = JalaliLocalDate.from(formatter.parse("15/01"));

            // then
            then(result).as("Apply default year").isEqualTo(SAMPLE_DATE);
        }
    }

    @Nested
    class AppendValueTests {

        @Test
        @DisplayName("Format field value with variable width")
        void appendValue_ShouldFormatFieldValue_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendValue(ChronoField.YEAR)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format year value").isEqualTo("1403");
        }
    }

    @Nested
    class AppendValueWithWidthTests {

        @Test
        @DisplayName("Format field value with fixed width")
        void appendValue_ShouldFormatWithFixedWidth_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendValue(ChronoField.DAY_OF_MONTH, 3)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format day with fixed width").isEqualTo("015");
        }
    }

    @Nested
    class AppendValueWithRangeTests {

        @Test
        @DisplayName("Format field value with sign style")
        void appendValue_ShouldFormatWithSignStyle_WhenRangeGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendValue(ChronoField.YEAR, 4, 19, SignStyle.EXCEEDS_PAD)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format year with sign style").isEqualTo("1403");
        }
    }

    @Nested
    class AppendValueReducedWithBaseValueTests {

        @Test
        @DisplayName("Format reduced year using base value")
        void appendValueReduced_ShouldFormatReducedYear_WhenBaseValueGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendValueReduced(ChronoField.YEAR, 2, 2, 1400)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format reduced year").isEqualTo("03");
        }
    }

    @Nested
    class AppendValueReducedWithBaseDateTests {

        @Test
        @DisplayName("Format reduced year using base date")
        void appendValueReduced_ShouldFormatReducedYear_WhenBaseDateGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendValueReduced(ChronoField.YEAR, 2, 2, JalaliLocalDate.of(1400, 1, 1))
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format reduced year from base date").isEqualTo("03");
        }
    }

    @Nested
    class AppendTextTests {

        @Test
        @DisplayName("Format field text using full style")
        void appendText_ShouldFormatFieldText_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendText(ChronoField.DAY_OF_WEEK)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format weekday text").isEqualTo("Wednesday");
        }
    }

    @Nested
    class AppendTextWithStyleTests {

        @Test
        @DisplayName("Format field text using given style")
        void appendText_ShouldFormatFieldTextWithStyle_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendText(ChronoField.DAY_OF_WEEK, TextStyle.SHORT)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format short weekday text").isEqualTo("Wed");
        }
    }

    @Nested
    class AppendTextWithLookupTests {

        @Test
        @DisplayName("Format field text using lookup map")
        void appendText_ShouldFormatFieldTextWithLookup_WhenLookupGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendText(ChronoField.MONTH_OF_YEAR, Map.of(1L, "Farvardin"))
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format month text from lookup").isEqualTo("Farvardin");
        }
    }

    @Nested
    class AppendMonthNumberTests {

        @Test
        @DisplayName("Format Jalali month number")
        void appendMonthNumber_ShouldFormatMonthNumber_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendMonthNumber(2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format month number").isEqualTo("01");
        }

        @Test
        @DisplayName("Reject invalid numeric width")
        void appendMonthNumber_ShouldThrowDateTimeException_WhenWidthIsInvalid() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendMonthNumber(0))
                    .as("Reject invalid month width")
                    .isInstanceOf(java.time.DateTimeException.class)
                    .hasMessage("Invalid numeric pattern width: 0");
        }
    }

    @Nested
    class AppendMonthTextTests {

        @Test
        @DisplayName("Format Jalali month name")
        void appendMonthText_ShouldFormatMonthName_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendMonthText(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format Jalali month name").isEqualTo("Farvardin");
        }

        @Test
        @DisplayName("Reject null text style")
        void appendMonthText_ShouldThrowIllegalArgumentException_WhenStyleIsNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendMonthText(null))
                    .as("Reject null text style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The text style cannot be null");
        }
    }

    @Nested
    class AppendWeekdayNumberTests {

        @Test
        @DisplayName("Format Saturday-based day-of-week number")
        void appendWeekdayNumber_ShouldFormatSaturdayBasedDayOfWeek_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendWeekdayNumber(1)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format Saturday-based weekday number").isEqualTo("5");
        }
    }

    @Nested
    class AppendWeekdayTextTests {

        @Test
        @DisplayName("Format Saturday-based day-of-week name")
        void appendWeekdayText_ShouldFormatSaturdayBasedWeekdayName_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendWeekdayText(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format Saturday-based weekday name").isEqualTo("Wednesday");
        }

        @Test
        @DisplayName("Reject null text style")
        void appendWeekdayText_ShouldThrowIllegalArgumentException_WhenStyleIsNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendWeekdayText(null))
                    .as("Reject null text style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The text style cannot be null");
        }
    }

    @Nested
    class AppendIsoWeekdayTextTests {

        @Test
        @DisplayName("Format ISO day-of-week name using Jalali names")
        void appendIsoWeekdayText_ShouldFormatIsoWeekdayName_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendIsoWeekdayText(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format ISO weekday name").isEqualTo("Wednesday");
        }

        @Test
        @DisplayName("Reject null text style")
        void appendIsoWeekdayText_ShouldThrowIllegalArgumentException_WhenStyleIsNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendIsoWeekdayText(null))
                    .as("Reject null text style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The text style cannot be null");
        }
    }

    @Nested
    class AppendEraTextTests {

        @Test
        @DisplayName("Format Jalali era name")
        void appendEraText_ShouldFormatEraName_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendEraText(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format Jalali era name").isEqualTo("Anno Hegirae Solar");
        }

        @Test
        @DisplayName("Reject null text style")
        void appendEraText_ShouldThrowIllegalArgumentException_WhenStyleIsNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendEraText(null))
                    .as("Reject null text style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The text style cannot be null");
        }
    }

    @Nested
    class AppendQuarterNumberTests {

        @Test
        @DisplayName("Format Jalali quarter number")
        void appendQuarterNumber_ShouldFormatQuarterNumber_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendQuarterNumber(1)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format quarter number").isEqualTo("1");
        }
    }

    @Nested
    class AppendQuarterTextTests {

        @Test
        @DisplayName("Format Jalali quarter name")
        void appendQuarterText_ShouldFormatQuarterName_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendQuarterText(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format quarter name").isEqualTo("1st quarter");
        }

        @Test
        @DisplayName("Reject null text style")
        void appendQuarterText_ShouldThrowIllegalArgumentException_WhenStyleIsNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendQuarterText(null))
                    .as("Reject null text style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The text style cannot be null");
        }
    }

    @Nested
    class AppendDayOfQuarterTests {

        @Test
        @DisplayName("Format Jalali day-of-quarter")
        void appendDayOfQuarter_ShouldFormatDayOfQuarter_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendDayOfQuarter(2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format day of quarter").isEqualTo("15");
        }
    }

    @Nested
    class AppendWeekOfYearTests {

        @Test
        @DisplayName("Format Jalali week-of-year")
        void appendWeekOfYear_ShouldFormatWeekOfYear_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendWeekOfYear(2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format week of year").isEqualTo("02");
        }
    }

    @Nested
    class AppendWeekOfMonthTests {

        @Test
        @DisplayName("Format Jalali week-of-month")
        void appendWeekOfMonth_ShouldFormatWeekOfMonth_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendWeekOfMonth(2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format week of month").isEqualTo("03");
        }
    }

    @Nested
    class AppendWeekBasedYearTests {

        @Test
        @DisplayName("Format Jalali week-based year")
        void appendWeekBasedYear_ShouldFormatWeekBasedYear_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendWeekBasedYear(4)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format week-based year").isEqualTo("1403");
        }

        @Test
        @DisplayName("Format reduced Jalali week-based year")
        void appendWeekBasedYear_ShouldFormatReducedWeekBasedYear_WhenWidthIsTwo() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendWeekBasedYear(2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format reduced week-based year").isEqualTo("03");
        }
    }

    @Nested
    class AppendAlignedWeekOfYearTests {

        @Test
        @DisplayName("Format Jalali aligned week-of-year")
        void appendAlignedWeekOfYear_ShouldFormatAlignedWeekOfYear_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendAlignedWeekOfYear(1)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format aligned week of year").isEqualTo("3");
        }
    }

    @Nested
    class AppendAlignedWeekOfMonthTests {

        @Test
        @DisplayName("Format Jalali aligned week-of-month")
        void appendAlignedWeekOfMonth_ShouldFormatAlignedWeekOfMonth_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendAlignedWeekOfMonth(1)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format aligned week of month").isEqualTo("3");
        }
    }

    @Nested
    class AppendDaysSinceNowruzTests {

        @Test
        @DisplayName("Format Jalali days since Nowruz")
        void appendDaysSinceNowruz_ShouldFormatDaysSinceNowruz_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendDaysSinceNowruz(2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format days since Nowruz").isEqualTo("14");
        }
    }

    @Nested
    class AppendEpochMonthTests {

        @Test
        @DisplayName("Format Jalali epoch-month")
        void appendEpochMonth_ShouldFormatEpochMonth_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendEpochMonth(1)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format epoch month").isEqualTo("16824");
        }
    }

    @Nested
    class AppendInstantTests {

        @Test
        @DisplayName("Format instant using ISO-8601")
        void appendInstant_ShouldFormatInstant_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendInstant()
                            .toFormatter(ENGLISH_LOCALE);
            Instant instant = Instant.parse("2024-04-03T10:15:30Z");

            // when
            String result = formatter.format(instant);

            // then
            then(result).as("Format instant").isEqualTo("2024-04-03T10:15:30Z");
        }
    }

    @Nested
    class AppendInstantWithFractionalDigitsTests {

        @Test
        @DisplayName("Format instant with fractional digits")
        void appendInstant_ShouldFormatInstantWithFractionalDigits_WhenDigitsGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendInstant(3)
                            .toFormatter(ENGLISH_LOCALE);
            Instant instant = Instant.parse("2024-04-03T10:15:30Z");

            // when
            String result = formatter.format(instant);

            // then
            then(result).as("Format instant with fractional digits").isEqualTo("2024-04-03T10:15:30.000Z");
        }
    }

    @Nested
    class AppendOffsetIdTests {

        @Test
        @DisplayName("Format offset using standard pattern")
        void appendOffsetId_ShouldFormatOffset_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendOffsetId()
                            .toFormatter(ENGLISH_LOCALE);
            OffsetDateTime dateTime = OffsetDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneOffset.ofHoursMinutes(3, 30));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format offset").isEqualTo("+03:30");
        }
    }

    @Nested
    class AppendOffsetTests {

        @Test
        @DisplayName("Format offset using custom pattern")
        void appendOffset_ShouldFormatOffsetWithPattern_WhenPatternGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendOffset("+HH:MM", "Z")
                            .toFormatter(ENGLISH_LOCALE);
            OffsetDateTime dateTime = OffsetDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneOffset.ofHoursMinutes(3, 30));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format offset with pattern").isEqualTo("+03:30");
        }
    }

    @Nested
    class AppendLocalizedOffsetTests {

        @Test
        @DisplayName("Format localized offset")
        void appendLocalizedOffset_ShouldFormatLocalizedOffset_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendLocalizedOffset(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);
            OffsetDateTime dateTime = OffsetDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneOffset.ofHoursMinutes(3, 30));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format localized offset").isEqualTo("GMT+03:30");
        }
    }

    @Nested
    class AppendZoneIdTests {

        @Test
        @DisplayName("Format zone ID")
        void appendZoneId_ShouldFormatZoneId_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendZoneId()
                            .toFormatter(ENGLISH_LOCALE);
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneId.of("Asia/Tehran"));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format zone ID").isEqualTo("Asia/Tehran");
        }
    }

    @Nested
    class AppendZoneRegionIdTests {

        @Test
        @DisplayName("Format zone region ID")
        void appendZoneRegionId_ShouldFormatZoneRegionId_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendZoneRegionId()
                            .toFormatter(ENGLISH_LOCALE);
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneId.of("Asia/Tehran"));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format zone region ID").isEqualTo("Asia/Tehran");
        }
    }

    @Nested
    class AppendZoneOrOffsetIdTests {

        @Test
        @DisplayName("Format zone or offset ID")
        void appendZoneOrOffsetId_ShouldFormatZoneOrOffset_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendZoneOrOffsetId()
                            .toFormatter(ENGLISH_LOCALE);
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneId.of("Asia/Tehran"));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format zone or offset ID").isEqualTo("Asia/Tehran");
        }
    }

    @Nested
    class AppendZoneTextTests {

        @Test
        @DisplayName("Format zone name")
        void appendZoneText_ShouldFormatZoneName_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendZoneText(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneId.of("Asia/Tehran"));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format zone name").isEqualTo("Iran Standard Time");
        }
    }

    @Nested
    class AppendZoneTextWithPreferredZonesTests {

        @Test
        @DisplayName("Format zone name using preferred zones")
        void appendZoneText_ShouldFormatPreferredZoneName_WhenPreferredZonesGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendZoneText(TextStyle.FULL, Set.of(ZoneId.of("Asia/Tehran")))
                            .toFormatter(ENGLISH_LOCALE);
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneId.of("Asia/Tehran"));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Format preferred zone name").isEqualTo("Iran Standard Time");
        }
    }

    @Nested
    class AppendChronologyIdTests {

        @Test
        @DisplayName("Format chronology ID")
        void appendChronologyId_ShouldFormatChronologyId_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendChronologyId()
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format chronology ID").isEqualTo("Jalali");
        }
    }

    @Nested
    class AppendChronologyTextTests {

        @Test
        @DisplayName("Format chronology text")
        void appendChronologyText_ShouldFormatChronologyText_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendChronologyText(TextStyle.FULL)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format chronology text").isEqualTo("Jalali");
        }
    }

    @Nested
    class AppendLocalizedTests {

        @Test
        @DisplayName("Format localized Jalali date")
        void appendLocalized_ShouldFormatLocalizedDate_WhenStyleGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendLocalized(FormatStyle.MEDIUM, null)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format localized Jalali date").isEqualTo("Far 15, 1403");
        }

        @Test
        @DisplayName("Reject null date and time styles")
        void appendLocalized_ShouldThrowIllegalArgumentException_WhenBothStylesAreNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendLocalized(null, null))
                    .as("Reject null date and time styles")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Either dateStyle or timeStyle must be non-null");
        }
    }

    @Nested
    class AppendLiteralCharTests {

        @Test
        @DisplayName("Format literal character")
        void appendLiteral_ShouldFormatCharacter_WhenCharacterGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendLiteral('/')
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format literal character").isEqualTo("/");
        }
    }

    @Nested
    class AppendLiteralStringTests {

        @Test
        @DisplayName("Format literal string")
        void appendLiteral_ShouldFormatString_WhenStringGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendLiteral("Date: ")
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format literal string").isEqualTo("Date: ");
        }
    }

    @Nested
    class AppendPatternTests {

        @Test
        @DisplayName("Format Jalali pattern")
        void appendPattern_ShouldFormatJalaliPattern_WhenPatternGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendPattern("yyyy/MM/dd")
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Format Jalali pattern").isEqualTo("1403/01/15");
        }

        @Test
        @DisplayName("Reject null pattern")
        void appendPattern_ShouldThrowDateTimeException_WhenPatternIsNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendPattern(null))
                    .as("Reject null pattern")
                    .isInstanceOf(java.time.DateTimeException.class)
                    .hasMessage("The pattern cannot be null or blank");
        }

        @Test
        @DisplayName("Reject blank pattern")
        void appendPattern_ShouldThrowDateTimeException_WhenPatternIsBlank() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendPattern("   "))
                    .as("Reject blank pattern")
                    .isInstanceOf(java.time.DateTimeException.class)
                    .hasMessage("The pattern cannot be null or blank");
        }

        @Test
        @DisplayName("Reject empty pattern")
        void appendPattern_ShouldThrowDateTimeException_WhenPatternIsEmpty() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().appendPattern(""))
                    .as("Reject empty pattern")
                    .isInstanceOf(java.time.DateTimeException.class)
                    .hasMessage("The pattern cannot be null or blank");
        }
    }

    @Nested
    class PadNextTests {

        @Test
        @DisplayName("Pad next field with spaces")
        void padNext_ShouldPadNextFieldWithSpaces_WhenWidthGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .padNext(5)
                            .appendValue(ChronoField.DAY_OF_MONTH, 2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Pad next field with spaces").isEqualTo("   15");
        }
    }

    @Nested
    class PadNextWithCharTests {

        @Test
        @DisplayName("Pad next field with custom character")
        void padNext_ShouldPadNextFieldWithCharacter_WhenCharGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .padNext(5, '0')
                            .appendValue(ChronoField.DAY_OF_MONTH, 2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Pad next field with custom character").isEqualTo("00015");
        }
    }

    @Nested
    class OptionalStartTests {

        @Test
        @DisplayName("Omit optional section when field is unavailable")
        void optionalStart_ShouldOmitSection_WhenFieldIsUnavailable() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .optionalStart()
                            .appendValue(ChronoField.HOUR_OF_DAY, 2)
                            .optionalEnd()
                            .appendValue(ChronoField.DAY_OF_MONTH, 2)
                            .toFormatter(ENGLISH_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Omit optional section").isEqualTo("15");
        }
    }

    @Nested
    class OptionalEndTests {

        @Test
        @DisplayName("Reject end without matching start")
        void optionalEnd_ShouldThrowIllegalStateException_WhenNoSectionStarted() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().optionalEnd())
                    .as("Reject optional end without start")
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Cannot call optionalEnd() as there was no previous call to optionalStart()");
        }
    }

    @Nested
    class WithResolverStyleTests {

        @Test
        @DisplayName("Apply configured resolver style")
        void withResolverStyle_ShouldUseConfiguredResolverStyle_WhenCalled() {
            // given
            JalaliDateTimeFormatterBuilder builder =
                    new JalaliDateTimeFormatterBuilder()
                            .withResolverStyle(ResolverStyle.STRICT);

            // when
            ResolverStyle result = builder.toFormatter(ENGLISH_LOCALE).getResolverStyle();

            // then
            then(result).as("Apply configured resolver style").isEqualTo(ResolverStyle.STRICT);
        }

        @Test
        @DisplayName("Reject null resolver style")
        void withResolverStyle_ShouldThrowIllegalArgumentException_WhenNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().withResolverStyle(null))
                    .as("Reject null resolver style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The resolver style cannot be null");
        }
    }

    @Nested
    class WithDecimalStyleTests {

        @Test
        @DisplayName("Apply configured decimal style")
        void withDecimalStyle_ShouldUseConfiguredDecimalStyle_WhenCalled() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendPattern("yyyy/MM/dd")
                            .withDecimalStyle(DecimalStyle.STANDARD)
                            .toFormatter(PERSIAN_LOCALE);

            // when
            String result = formatter.format(SAMPLE_DATE);

            // then
            then(result).as("Apply configured decimal style").isEqualTo("1403/01/15");
        }

        @Test
        @DisplayName("Reject null decimal style")
        void withDecimalStyle_ShouldThrowIllegalArgumentException_WhenNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().withDecimalStyle(null))
                    .as("Reject null decimal style")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The decimal style cannot be null");
        }
    }

    @Nested
    class WithZoneTests {

        @Test
        @DisplayName("Apply zone override when formatting")
        void withZone_ShouldApplyZoneOverride_WhenZoneGiven() {
            // given
            DateTimeFormatter formatter =
                    new JalaliDateTimeFormatterBuilder()
                            .appendPattern("HH:mm")
                            .withZone(ZoneOffset.UTC)
                            .toFormatter(ENGLISH_LOCALE);
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 4, 3, 10, 15, 30, 0, ZoneId.of("Asia/Tehran"));

            // when
            String result = formatter.format(dateTime);

            // then
            then(result).as("Apply zone override").isEqualTo("06:45");
        }

        @Test
        @DisplayName("Remove zone override when null given")
        void withZone_ShouldRemoveZoneOverride_WhenNullGiven() {
            // given
            JalaliDateTimeFormatterBuilder builder =
                    new JalaliDateTimeFormatterBuilder()
                            .withZone(ZoneOffset.UTC)
                            .withZone(null);

            // when
            ZoneId result = builder.toFormatter(ENGLISH_LOCALE).getZone();

            // then
            then(result).as("Remove zone override").isNull();
        }
    }

    @Nested
    class ToFormatterTests {

        @Test
        @DisplayName("Use default locale when locale omitted")
        void toFormatter_ShouldUseDefaultLocale_WhenLocaleOmitted() {
            // given
            JalaliDateTimeFormatterBuilder builder =
                    new JalaliDateTimeFormatterBuilder()
                            .appendPattern("yyyy");

            // when
            Locale result = builder.toFormatter().getLocale();

            // then
            then(result).as("Use default FORMAT locale").isEqualTo(Locale.getDefault(Locale.Category.FORMAT));
        }
    }

    @Nested
    class ToFormatterWithLocaleTests {

        @Test
        @DisplayName("Use given locale and Jalali chronology")
        void toFormatter_ShouldUseGivenLocaleAndChronology_WhenLocaleGiven() {
            // given
            JalaliDateTimeFormatterBuilder builder =
                    new JalaliDateTimeFormatterBuilder()
                            .appendPattern("yyyy");

            // when
            DateTimeFormatter result = builder.toFormatter(ENGLISH_LOCALE);

            // then
            then(result.getLocale()).as("Use given locale").isEqualTo(ENGLISH_LOCALE);
            then(result.getChronology()).as("Use Jalali chronology").isEqualTo(JalaliChronology.INSTANCE);
        }

        @Test
        @DisplayName("Reject null locale")
        void toFormatter_ShouldThrowIllegalArgumentException_WhenLocaleIsNull() {
            //given

            // when & then
            thenThrownBy(() -> new JalaliDateTimeFormatterBuilder().toFormatter(null))
                    .as("Reject null locale")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The locale cannot be null");
        }
    }
}
