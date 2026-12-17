package ir.artanpg.commons.utils.time.format;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.JalaliLocalDateTime;
import ir.artanpg.commons.utils.time.JalaliYear;
import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliDateTimeFormatter}.
 *
 * @author Mohammad Yazdian
 */
class JalaliDateTimeFormatterTests {

    @Nested
    class OfPatternTests {

        @Test
        @DisplayName("Reject input when empty")
        void ofPattern_ShouldThrowDateTimeExceptionWhenEmpty() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("", Locale.US))
                    .as("Reject input when empty")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("The pattern cannot be null or blank");
        }

        @Test
        @DisplayName("Reject input when blank")
        void ofPattern_ShouldThrowDateTimeExceptionWhenBlank() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("   ", Locale.US))
                    .as("Reject input when blank")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("The pattern cannot be null or blank");
        }

        @Test
        @DisplayName("Reject input when token is unclosed")
        void ofPattern_ShouldThrowDateTimeExceptionWhenTokenIsUnclosed() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("{WEEK", Locale.US))
                    .as("Reject input when token is unclosed")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unclosed Jalali field token at index 0");
        }

        @Test
        @DisplayName("Reject input when token is unknown")
        void ofPattern_ShouldThrowDateTimeExceptionWhenTokenIsUnknown() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("{BAD}", Locale.US))
                    .as("Reject input when token is unknown")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Unknown Jalali field token: {BAD}");
        }

        @Test
        @DisplayName("Reject input when padding is trailing")
        void ofPattern_ShouldThrowDateTimeExceptionWhenPaddingIsTrailing() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("pp", Locale.US))
                    .as("Reject input when padding is trailing")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Pad modifier must precede a pattern letter at index 0");
        }

        @Test
        @DisplayName("Reject input when padding precedes separator")
        void ofPattern_ShouldThrowDateTimeExceptionWhenPaddingPrecedesSeparator() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("pp-", Locale.US))
                    .as("Reject input when padding precedes separator")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Pad modifier must precede a pattern letter at index 0");
        }

        @Test
        @DisplayName("Reject input when text is too wide")
        void ofPattern_ShouldThrowDateTimeExceptionWhenTextIsTooWide() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("MMMMMM", Locale.US))
                    .as("Reject input when text is too wide")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid pattern width 6 for symbol 'M'");
        }

        @Test
        @DisplayName("Reject input when number is too wide")
        void ofPattern_ShouldThrowDateTimeExceptionWhenNumberIsTooWide() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("JJJJJJJJJJJJJJJJJJJJ", Locale.US))
                    .as("Reject input when number is too wide")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid numeric pattern width: 20");
        }

        @Test
        @DisplayName("Reject input when letter is unknown")
        void ofPattern_ShouldThrowDateTimeExceptionWhenLetterIsUnknown() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("b", Locale.US))
                    .as("Reject input when letter is unknown")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid pattern 'b': Unknown pattern letter: b");
        }

        @Test
        @DisplayName("Reject input when pattern is null")
        void ofPattern_ShouldThrowIllegalArgumentExceptionWhenPatternIsNull() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern(null))
                    .as("Reject input when pattern is null")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The pattern cannot be null");
        }

        @Test
        @DisplayName("Use default locale when locale omitted")
        void ofPattern_ShouldUseDefaultLocaleWhenLocaleOmitted() {
            //give

            // when
            var result = JalaliDateTimeFormatter.ofPattern("u").getLocale();

            // then
            then(result).as("Use default locale").isEqualTo(Locale.getDefault(Locale.Category.FORMAT));
        }

        @Test
        @DisplayName("Reject input when quote is unmatched")
        void ofPattern_ShouldThrowDateTimeExceptionWhenQuoteIsUnmatched() {
            //give

            // when & then
            thenThrownBy(() -> JalaliDateTimeFormatter.ofPattern("uuuu-'bad", Locale.US))
                    .as("Reject input when quote is unmatched")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid pattern 'uuuu-'bad': Pattern ends with an incomplete string literal: 'bad");
        }

        @Test
        @DisplayName("Handle literal runs when pattern has consecutive and trailing literals")
        void ofPattern_ShouldHandleLiteralRunsWhenPatternHasConsecutiveAndTrailingLiterals() {
            // given
            var value = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliDateTimeFormatter.ofPattern("uuuu--MM--dd--", Locale.US).format(value);

            // then
            then(result).as("Format literal runs").isEqualTo("1403--01--01--");
        }
    }

    @Nested
    class OfLocalizedDateTests {

        @Test
        @DisplayName("Rebuild pattern when switching locale")
        void ofLocalizedDate_ShouldRebuildPatternWhenSwitchingLocale() {
            // given
            var style = FormatStyle.SHORT;
            var persian = JalaliDateTimeFormatter.PERSIAN_LOCALE;
            var source = JalaliDateTimeFormatter.ofLocalizedDate(style, Locale.US);
            var target = JalaliDateTimeFormatter.ofLocalizedDate(style, persian);
            var value = JalaliLocalDateTime.of(1403, 1, 1, 15, 30);

            // when
            var result = source.withLocale(persian).format(value);

            // then
            then(result).as("Rebuild pattern").isEqualTo(target.format(value));
        }
    }

    @Nested
    class OfLocalizedTimeTests {

        @Test
        @DisplayName("Rebuild pattern when switching locale")
        void ofLocalizedTime_ShouldRebuildPatternWhenSwitchingLocale() {
            // given
            var style = FormatStyle.SHORT;
            var persian = JalaliDateTimeFormatter.PERSIAN_LOCALE;
            var source = JalaliDateTimeFormatter.ofLocalizedTime(style, Locale.US);
            var target = JalaliDateTimeFormatter.ofLocalizedTime(style, persian);
            var value = JalaliLocalDateTime.of(1403, 1, 1, 15, 30);

            // when
            var result = source.withLocale(persian).format(value);

            // then
            then(result).as("Rebuild pattern").isEqualTo(target.format(value));
        }
    }

    @Nested
    class OfLocalizedDateTimeTests {

        @Test
        @DisplayName("Rebuild pattern when switching locale")
        void ofLocalizedDateTime_ShouldRebuildPatternWhenSwitchingLocale() {
            // given
            var style = FormatStyle.SHORT;
            var persian = JalaliDateTimeFormatter.PERSIAN_LOCALE;
            var source = JalaliDateTimeFormatter.ofLocalizedDateTime(style, style, Locale.US);
            var target = JalaliDateTimeFormatter.ofLocalizedDateTime(style, style, persian);
            var value = JalaliLocalDateTime.of(1403, 1, 1, 15, 30);

            // when
            var result = source.withLocale(persian).format(value);

            // then
            then(result).as("Rebuild pattern").isEqualTo(target.format(value));
        }
    }

    @Nested
    class FormatTests {

        @Test
        @DisplayName("Localize text when formatting persian date")
        void format_ShouldLocalizeTextWhenFormattingPersianDate() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(JalaliDateTimeFormatter.PERSIAN_LONG_DATE.format(date))
                    .as("Persian month and digits")
                    .isEqualTo("۱ فروردین ۱۴۰۳");
            then(JalaliDateTimeFormatter.ENGLISH_LONG_DATE.format(date))
                    .as("English month")
                    .isEqualTo("1 Farvardin 1403");
            then(JalaliDateTimeFormatter.ofPattern("uuuu 'o''clock'", Locale.US).format(JalaliYear.of(1403)))
                    .as("Escaped quote")
                    .isEqualTo("1403 o'clock");
        }

        @ParameterizedTest
        @ValueSource(strings = {"QQQ", "QQQQ", "QQQQQ"})
        @DisplayName("Render quarter names when styles vary")
        void format_ShouldRenderQuarterNamesWhenStylesVary(String pattern) {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            for (var locale : List.of(Locale.US, JalaliDateTimeFormatter.PERSIAN_LOCALE)) {
                var formatter = JalaliDateTimeFormatter.ofPattern(pattern, locale);
                var labels = new ArrayList<String>();

                for (int month = 1; month <= 10; month += 3) {
                    labels.add(formatter.format(date.withMonth(month)));
                }

                then(labels).as("Distinct seasons for %s in %s", pattern, locale).doesNotHaveDuplicates();
            }
        }

        @Test
        @DisplayName("Render named fields when brace tokens are used")
        void format_ShouldRenderNamedFieldsWhenBraceTokensAreUsed() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            var tokens = List.of("QUARTER_OF_YEAR", "DAY_OF_QUARTER", "WEEK_OF_YEAR", "WEEK_OF_MONTH",
                    "ALIGNED_WEEK_OF_YEAR", "ALIGNED_WEEK_OF_MONTH", "DAY_OF_WEEK", "EPOCH_MONTH",
                    "DAYS_SINCE_NOWRUZ", "WEEK_BASED_YEAR", "ALIGNED_DAY_OF_WEEK_IN_YEAR",
                    "ALIGNED_DAY_OF_WEEK_IN_MONTH");

            var pattern = "{" + String.join("}-{", tokens) + "}";
            var formatter = JalaliDateTimeFormatter.ofPattern(pattern, Locale.US);

            then(formatter.format(date))
                    .as("Custom fields at Nowruz")
                    .isEqualTo("1-1-53-1-1-1-5-16824-0-1402-1-1");
        }
    }

    @Nested
    class ParseTests {

        @Test
        @DisplayName("Resolve date and queries when text is valid")
        void parse_ShouldResolveDateAndQueriesWhenTextIsValid() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(JalaliLocalDate.from(formatter.parse("1403-01-01")))
                    .as("Parsed date")
                    .isEqualTo(date);
            then(formatter.parse("1403-01-01", JalaliLocalDate::from))
                    .as("Date query")
                    .isEqualTo(date);
            then(JalaliDateTimeFormatter.ENGLISH_TIME.parse("12:00:00").get(ChronoField.HOUR_OF_DAY))
                    .as("Time only")
                    .isEqualTo(12);
        }
    }

    @Nested
    class ParseDateTests {

        @ParameterizedTest
        @EnumSource(ResolverStyle.class)
        @DisplayName("Restore date when custom patterns cross calendar boundaries")
        void parseDate_ShouldRestoreDateWhenCustomPatternsCrossCalendarBoundaries(ResolverStyle style) {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            var patterns = List.of("uuuu-J", "uuuu-{DAYS_SINCE_NOWRUZ}", "P-d", "uuuu-MM-W-e",
                    "uuuu-MM-W-E", "YYYY-ww-E", "YYYY-ww-eee", "uuuu-I-e", "uuuu-I-E", "uuuu-MM-i-e",
                    "uuuu-MM-i-E", "uuuu-Q-R", "G yyyy-MM-dd", "uuuu-MM-dd E");

            for (var pattern : patterns) {
                var formatter = JalaliDateTimeFormatter.ofPattern(pattern, Locale.US, style);

                for (int offset = -7; offset <= 372; offset++) {
                    var original = date.plusDays(offset);
                    var text = formatter.format(original);

                    then(formatter.parseDate(text)).as("%s %s %s", pattern, style, text).isEqualTo(original);
                }
            }
        }

        @Test
        @DisplayName("Map week year when year is reduced")
        void parseDate_ShouldMapWeekYearWhenYearIsReduced() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);
            var formatter = JalaliDateTimeFormatter.ofPattern("YY-ww-e", Locale.US);

            // when & then
            then(formatter.format(date))
                    .as("Year before week boundary")
                    .isEqualTo("02-53-5");
            then(formatter.parseDate("02-53-5"))
                    .as("Last week")
                    .isEqualTo(date);
            then(formatter.parseDate("03-01-1"))
                    .as("First Saturday")
                    .isEqualTo(date.plusDays(3));
            then(JalaliDateTimeFormatter.ofPattern("YYYY-ww-E-e", Locale.US).parseDate("1402-53-Wed-5"))
                    .as("Consistent weekdays")
                    .isEqualTo(date);
        }

        @Test
        @DisplayName("Reject input when common esfand overflows")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenCommonEsfandOverflows() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when & then
            thenThrownBy(() -> formatter.parseDate("1402-12-30"))
                    .as("Reject input when common esfand overflows")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1402-12-30' could not be parsed: "
                            + "Invalid date: 1402-12-30, valid day range: 1-29");
        }

        @Test
        @DisplayName("Reject input when mehr overflows")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenMehrOverflows() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when & then
            thenThrownBy(() -> formatter.parseDate("1403-07-31"))
                    .as("Reject input when mehr overflows")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1403-07-31' could not be parsed: "
                            + "Invalid date: 1403-7-31, valid day range: 1-30");
        }

        @Test
        @DisplayName("Reject input when weekdays conflict")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenWeekdaysConflict() {
            // given
            var formatter = JalaliDateTimeFormatter.ofPattern("YYYY-ww-E-e", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT);

            // when & then
            thenThrownBy(() -> formatter.parseDate("1402-53-Wed-4"))
                    .as("Reject input when weekdays conflict")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1402-53-Wed-4' could not be parsed: "
                            + "Conflicting weekdays");
        }

        @Test
        @DisplayName("Reject input when narrow month is ambiguous")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenNarrowMonthIsAmbiguous() {
            // given
            var formatter =
                    JalaliDateTimeFormatter
                            .ofPattern("uuuu-MMMMM-dd", Locale.US)
                            .withResolverStyle(ResolverStyle.STRICT);

            // when & then
            thenThrownBy(() -> formatter.parseDate("1403-M-01"))
                    .as("Reject input when narrow month is ambiguous")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1403-M-01' could not be parsed: Ambiguous Jalali month: M");
        }

        @Test
        @DisplayName("Reject input when day offset conflicts")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenDayOffsetConflicts() {
            // given
            var formatter =
                    JalaliDateTimeFormatter
                            .ofPattern("uuuu-MM-dd-J", Locale.US)
                            .withResolverStyle(ResolverStyle.STRICT);

            // when & then
            thenThrownBy(() -> formatter.parseDate("1403-01-01-2"))
                    .as("Reject input when day offset conflicts")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1403-01-01-2' could not be parsed: Conflict found: Field DaysSinceNowruz 0 " +
                            "differs from DaysSinceNowruz 2 derived from 1403-01-01");
        }

        @Test
        @DisplayName("Reject input when epoch month conflicts")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenEpochMonthConflicts() {
            // given
            var formatter =
                    JalaliDateTimeFormatter
                            .ofPattern("uuuu-MM-dd-P", Locale.US)
                            .withResolverStyle(ResolverStyle.STRICT);

            // when & then
            thenThrownBy(() -> formatter.parseDate("1403-01-01-16825"))
                    .as("Reject input when epoch month conflicts")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1403-01-01-16825' could not be parsed: Conflict found: Field EpochMonth 16824 " +
                            "differs from EpochMonth 16825 derived from 1403-01-01");
        }

        @Test
        @DisplayName("Reject input when day exceeds year")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenDayExceedsYear() {
            // given
            var formatter =
                    JalaliDateTimeFormatter
                            .ofPattern("uuuu-J", Locale.US)
                            .withResolverStyle(ResolverStyle.STRICT);

            // when & then
            thenThrownBy(() -> formatter.parseDate("1402-365"))
                    .as("Reject input when day exceeds year")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1402-365' could not be parsed: "
                            + "Invalid value for DayOfYear (valid values 1 - 365): 366");
        }

        @Test
        @DisplayName("Reject input when week spills into previous month")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenWeekSpillsIntoPreviousMonth() {
            // given
            var formatter =
                    JalaliDateTimeFormatter
                            .ofPattern("uuuu-MM-W-e", Locale.US)
                            .withResolverStyle(ResolverStyle.STRICT);

            // when & then
            thenThrownBy(() -> formatter.parseDate("1403-01-1-1"))
                    .as("Reject input when week spills into previous month")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '1403-01-1-1' could not be parsed: "
                            + "Week and weekday fall outside the requested Jalali month");
        }

        @Test
        @DisplayName("Resolve unique initial when months use narrow names")
        void parseDate_ShouldResolveUniqueInitialWhenMonthsUseNarrowNames() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            for (var locale : List.of(Locale.US, Locale.forLanguageTag("fa-IR"))) {
                var formatter = JalaliDateTimeFormatter.ofPattern("uuuu-MMMMM-dd", locale);

                then(formatter.format(date.withMonth(5)))
                        .as("Shared initial in %s", locale)
                        .isEqualTo(formatter.format(date.withMonth(7)));
                then(formatter.parseDate(formatter.format(date)))
                        .as("Unique initial in %s", locale)
                        .isEqualTo(date);
            }
        }

        @Test
        @DisplayName("Reject input when persian initial is ambiguous")
        void parseDate_ShouldThrowDateTimeParseExceptionWhenPersianInitialIsAmbiguous() {
            // given
            var formatter = JalaliDateTimeFormatter.ofPattern("uuuu-MMMMM-dd", Locale.forLanguageTag("fa-IR"));

            // when & then
            thenThrownBy(() -> formatter.parseDate("۱۴۰۳-م-۰۱"))
                    .as("Reject input when persian initial is ambiguous")
                    .isInstanceOf(DateTimeParseException.class)
                    .hasMessage("Text '۱۴۰۳-م-۰۱' could not be parsed: Ambiguous Jalali month: م");
        }
    }

    @Nested
    class ParseDateTimeTests {

        @Test
        @DisplayName("Read value when input matches pattern")
        void parseDateTime_ShouldReadValueWhenInputMatchesPattern() {
            // given
            var formatter = JalaliDateTimeFormatter.ofPattern("uuuu-MM-ppd ppH:mm ppQ", Locale.US);

            // when
            var result = formatter.parseDateTime("1403-01- 1  3:15  1");

            // then
            then(result).as("Read value").isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 3, 15));
        }
    }

    @Nested
    class ParseTimeTests {

        @Test
        @DisplayName("Read value when input matches pattern")
        void parseTime_ShouldReadValueWhenInputMatchesPattern() {
            // given
            var formatter = JalaliDateTimeFormatter.ofPattern("HH:mm", Locale.US);

            // when
            var result = formatter.parseTime("12:30");

            // then
            then(result).as("Read value").isEqualTo(LocalTime.of(12, 30));
        }
    }

    @Nested
    class ParseYearTests {

        @Test
        @DisplayName("Read value when input matches pattern")
        void parseYear_ShouldReadValueWhenInputMatchesPattern() {
            // given
            var formatter = JalaliDateTimeFormatter.ofPattern("uuuu", Locale.US);

            // when
            var result = formatter.parseYear("1403");

            // then
            then(result).as("Read value").isEqualTo(JalaliYear.of(1403));
        }
    }

    @Nested
    class WithLocaleTests {

        @Test
        @DisplayName("Reuse formatter when setting is unchanged")
        void withLocale_ShouldReuseFormatterWhenSettingIsUnchanged() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.withLocale(Locale.ROOT);

            // then
            then(result).as("Reuse formatter").isSameAs(formatter);
        }

        @Test
        @DisplayName("Retain overrides when rebuilding localized pattern")
        void withLocale_ShouldRetainOverridesWhenRebuildingLocalizedPattern() {
            // given
            var style = FormatStyle.SHORT;
            var persian = JalaliDateTimeFormatter.PERSIAN_LOCALE;
            var source = JalaliDateTimeFormatter.ofLocalizedDateTime(style, style, Locale.US);
            var changed =
                    source
                            .withDecimalStyle(DecimalStyle.STANDARD)
                            .withZone(ZoneOffset.UTC)
                            .withResolverStyle(ResolverStyle.STRICT)
                            .withLocale(persian);

            // when & then
            then(changed.getZone())
                    .as("Explicit zone").
                    isEqualTo(ZoneOffset.UTC);
            then(changed.getDecimalStyle())
                    .as("Explicit digits")
                    .isEqualTo(DecimalStyle.STANDARD);
            then(changed.getResolverStyle())
                    .as("Strict parsing")
                    .isEqualTo(ResolverStyle.STRICT);
            then(JalaliDateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.US).withLocale(persian).getPattern())
                    .as("Fixed pattern")
                    .isEqualTo("dd/MM/uuuu");
        }
    }

    @Nested
    class WithResolverStyleTests {

        @Test
        @DisplayName("Normalize overflow when style allows it")
        void withResolverStyle_ShouldNormalizeOverflowWhenStyleAllowsIt() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when
            var actual =
                    JalaliDateTimeFormatter.ISO_DATE
                            .withResolverStyle(ResolverStyle.SMART)
                            .parseDate("1402-12-30");

            var actual2 =
                    JalaliDateTimeFormatter
                            .ofPattern("uuuu-J", Locale.US)
                            .withResolverStyle(ResolverStyle.LENIENT)
                            .parseDate("1402-365");

            var actual3 =
                    JalaliDateTimeFormatter
                            .ofPattern("uuuu-MM-W-e", Locale.US)
                            .withResolverStyle(ResolverStyle.LENIENT)
                            .parseDate("1403-01-1-1");

            // then
            then(actual).as("Smart clamp").isEqualTo(date.minusDays(1));
            then(actual2).as("Day overflow").isEqualTo(date);
            then(actual3).as("Week underflow").isEqualTo(date.minusDays(4));
        }

        @Test
        @DisplayName("Reuse formatter when setting is unchanged")
        void withResolverStyle_ShouldReuseFormatterWhenSettingIsUnchanged() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.withResolverStyle(ResolverStyle.STRICT);

            // then
            then(result).as("Reuse formatter").isSameAs(formatter);
        }
    }

    @Nested
    class WithDecimalStyleTests {

        @Test
        @DisplayName("Reuse formatter when setting is unchanged")
        void withDecimalStyle_ShouldReuseFormatterWhenSettingIsUnchanged() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE.withDecimalStyle(DecimalStyle.STANDARD);

            // when
            var result = formatter.withDecimalStyle(DecimalStyle.STANDARD);

            // then
            then(result).as("Reuse formatter").isSameAs(formatter);
        }

        @Test
        @DisplayName("Create formatter when style differs")
        void withDecimalStyle_ShouldCreateFormatterWhenStyleDiffers() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE.withDecimalStyle(DecimalStyle.STANDARD);
            var different = DecimalStyle.STANDARD.withDecimalSeparator(',');

            // when
            var result = formatter.withDecimalStyle(different);

            // then
            then(result).as("Create formatter").isNotSameAs(formatter);
            then(result.getDecimalStyle()).as("Apply decimal style").isEqualTo(different);
        }
    }

    @Nested
    class WithZoneTests {

        @Test
        @DisplayName("Reuse formatter when setting is unchanged")
        void withZone_ShouldReuseFormatterWhenSettingIsUnchanged() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE.withZone(ZoneOffset.UTC);

            // when
            var result = formatter.withZone(ZoneOffset.UTC);

            // then
            then(result).as("Reuse formatter").isSameAs(formatter);
        }
    }

    @Nested
    class GetChronologyTests {

        @Test
        @DisplayName("Expose configuration when using iso date")
        void getChronology_ShouldExposeConfigurationWhenUsingIsoDate() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.getChronology();

            // then
            then(result).as("Expose configuration").isEqualTo(JalaliChronology.INSTANCE);
        }
    }

    @Nested
    class GetPatternTests {

        @Test
        @DisplayName("Expose configuration when using iso date")
        void getPattern_ShouldExposeConfigurationWhenUsingIsoDate() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.getPattern();

            // then
            then(result).as("Expose configuration").isEqualTo("uuuu-MM-dd");
        }
    }

    @Nested
    class GetLocaleTests {

        @Test
        @DisplayName("Expose configuration when using iso date")
        void getLocale_ShouldExposeConfigurationWhenUsingIsoDate() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.getLocale();

            // then
            then(result).as("Expose configuration").isEqualTo(Locale.ROOT);
        }
    }

    @Nested
    class GetResolverStyleTests {

        @Test
        @DisplayName("Expose configuration when using iso date")
        void getResolverStyle_ShouldExposeConfigurationWhenUsingIsoDate() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.getResolverStyle();

            // then
            then(result).as("Expose configuration").isEqualTo(ResolverStyle.STRICT);
        }
    }

    @Nested
    class GetDecimalStyleTests {

        @Test
        @DisplayName("Expose configuration when using iso date")
        void getDecimalStyle_ShouldExposeConfigurationWhenUsingIsoDate() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.getDecimalStyle();

            // then
            then(result).as("Expose configuration").isEqualTo(DecimalStyle.STANDARD);
        }
    }

    @Nested
    class GetZoneTests {

        @Test
        @DisplayName("Expose configuration when using iso date")
        void getZone_ShouldExposeConfigurationWhenUsingIsoDate() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.getZone();

            // then
            then(result).as("Expose configuration").isNull();
        }
    }

    @Nested
    class ToFormatterTests {

        @Test
        @DisplayName("Expose configuration when using iso date")
        void toFormatter_ShouldExposeConfigurationWhenUsingIsoDate() {
            // given
            var formatter = JalaliDateTimeFormatter.ISO_DATE;

            // when
            var result = formatter.toFormatter();

            // then
            then(result).as("Expose configuration").isInstanceOf(DateTimeFormatter.class);
        }
    }

    @Nested
    class ToStringTests {

        @Test
        @DisplayName("Render canonical text when value is defined")
        void toString_ShouldRenderCanonicalTextWhenValueIsDefined() {
            // given
            var value = JalaliDateTimeFormatter.ofPattern("uuuu", Locale.US, ResolverStyle.STRICT);

            // when
            var result = value.toString();

            // then
            then(result)
                    .as("Render canonical text")
                    .isEqualTo("JalaliDateTimeFormatter[pattern=uuuu, locale=en_US, resolverStyle=STRICT]");
        }
    }

    @Nested
    class EqualsTests {

        @SuppressWarnings({"EqualsWithItself", "EqualsBetweenInconvertibleTypes"})
        @Test
        @DisplayName("Compare configuration when checking equality")
        void equals_ShouldCompareConfigurationWhenCheckingEquality() {
            // given
            var value = JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.US);

            // when & then
            then(value.equals(value))
                    .as("Same instance")
                    .isTrue();
            then(value.equals(JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.US)))
                    .as("Same configuration")
                    .isTrue();
            then(value.equals(null))
                    .as("Null input")
                    .isFalse();
            then(value.equals("uuuu-MM-dd"))
                    .as("Foreign type")
                    .isFalse();
            then(value.equals(JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm", Locale.US)))
                    .as("Different pattern")
                    .isFalse();
            then(value.equals(JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.GERMANY)))
                    .as("Different locale")
                    .isFalse();
            then(value.equals(JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.US, ResolverStyle.STRICT)))
                    .as("Different resolver style")
                    .isFalse();
            then(value.equals(value.withDecimalStyle(DecimalStyle.STANDARD.withDecimalSeparator(','))))
                    .as("Different decimal style")
                    .isFalse();
            then(value.equals(value.withDecimalStyle(DecimalStyle.of(Locale.US))))
                    .as("Different decimal style override")
                    .isFalse();
            then(value.equals(value.withZone(ZoneOffset.UTC)))
                    .as("Different zone")
                    .isFalse();
        }
    }

    @Nested
    class HashCodeTests {

        @Test
        @DisplayName("Return matching hash code when formatters are equal")
        void hashCode_ShouldReturnMatchingHashCodeWhenFormattersAreEqual() {
            // given
            var value = JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.US);
            var copy = JalaliDateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.US);

            // when
            var result = value.hashCode();

            // then
            then(result).as("Match hash code").isEqualTo(copy.hashCode());
        }
    }
}
