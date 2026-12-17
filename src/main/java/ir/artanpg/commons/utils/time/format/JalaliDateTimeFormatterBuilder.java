/*
 * Copyright (c) 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ir.artanpg.commons.utils.time.format;

import ir.artanpg.commons.utils.ObjectUtils;
import ir.artanpg.commons.utils.StringUtils;
import ir.artanpg.commons.utils.time.JalaliDayOfWeek;
import ir.artanpg.commons.utils.time.JalaliMonth;
import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import ir.artanpg.commons.utils.time.chrono.JalaliEra;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.chrono.ChronoLocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.time.format.ResolverStyle;
import java.time.format.SignStyle;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;
import java.time.temporal.ValueRange;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static ir.artanpg.commons.utils.time.temporal.JalaliFields.ALIGNED_WEEK_OF_MONTH;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.ALIGNED_WEEK_OF_YEAR;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.DAYS_SINCE_NOWRUZ;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.DAY_OF_QUARTER;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.DAY_OF_WEEK;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.EPOCH_MONTH;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.QUARTER_OF_YEAR;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.WEEK_BASED_YEAR;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.WEEK_OF_MONTH;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.WEEK_OF_YEAR;

/**
 * A builder for creating {@link JalaliDateTimeFormatter} instances.
 *
 * <p>This class mirrors {@link DateTimeFormatterBuilder} and adds Jalali
 * specific conveniences. The produced formatter always uses
 * {@link JalaliChronology#INSTANCE} and supplies Jalali month, weekday, era
 * and quarter text, so callers do not have to build text lookup maps by
 * hand. The {@link #appendPattern(String)} method accepts the same Jalali
 * pattern letters and brace tokens as {@link JalaliDateTimeFormatter}.
 *
 * <p>Parsing is case-insensitive by default, matching
 * {@link JalaliDateTimeFormatter}; call {@link #parseCaseSensitive()} to
 * opt out. The resolver style defaults to {@link ResolverStyle#SMART}. The
 * default decimal style is derived from the locale passed to
 * {@link #toFormatter(Locale)}, matching {@link JalaliDateTimeFormatter};
 * use {@link #withDecimalStyle(DecimalStyle)} to override it.
 *
 * <p>For example:
 * <pre>
 *  DateTimeFormatter formatter = new JalaliDateTimeFormatterBuilder()
 *          .appendWeekdayText(TextStyle.FULL)
 *          .appendLiteral(", ")
 *          .appendValue(ChronoField.DAY_OF_MONTH, 2)
 *          .appendLiteral(' ')
 *          .appendMonthText(TextStyle.FULL)
 *          .appendLiteral(' ')
 *          .appendValue(ChronoField.YEAR, 4)
 *          .toFormatter(JalaliDateTimeFormatter.PERSIAN_LOCALE);
 * </pre>
 *
 * <p>Instances of this class are mutable and not thread-safe. The
 * {@link DateTimeFormatter} returned by {@code toFormatter} is immutable and
 * thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliDateTimeFormatterBuilder {

    private static final String LOCALE_MSG_EXCEPTION = "The locale cannot be null";
    private static final String STYLE_MSG_EXCEPTION = "The text style cannot be null";
    private static final String RESOLVER_STYLE_MSG_EXCEPTION = "The resolver style cannot be null";
    private static final String DECIMAL_STYLE_MSG_EXCEPTION = "The decimal style cannot be null";

    private static final int TWO_DIGIT_PATTERN_WIDTH = 2;
    private static final int TEXT_STYLE_MIN_WIDTH = 3;
    private static final int FULL_TEXT_WIDTH = 4;
    private static final int MAX_TEXT_WIDTH = 5;
    private static final int MAX_NUMERIC_WIDTH = 19;
    private static final int DAYS_IN_WEEK = 7;
    private static final int QUARTERS_PER_YEAR = 4;
    private static final int REDUCED_YEAR_BASE_YEAR = 2000;
    private static final String SPRING = "بهار";

    private final DateTimeFormatterBuilder validation = new DateTimeFormatterBuilder();
    private final List<Operation> operations = new ArrayList<>();

    private ResolverStyle resolverStyle = ResolverStyle.SMART;
    private DecimalStyle decimalStyle;
    private ZoneId zone;

    /**
     * Creates a new builder with case-insensitive parsing enabled.
     */
    public JalaliDateTimeFormatterBuilder() {
        validation.parseCaseInsensitive();
    }

    /**
     * Gets the localized Jalali date-time pattern for the supplied styles.
     *
     * @param dateStyle the date style, may be null
     * @param timeStyle the time style, may be null
     * @param locale    the locale controlling the pattern
     * @return the localized pattern
     * @throws IllegalArgumentException if both dateStyle and timeStyle are null
     */
    public static String getLocalizedDateTimePattern(FormatStyle dateStyle, FormatStyle timeStyle, Locale locale) {
        return DateTimeFormatterBuilder.getLocalizedDateTimePattern(
                dateStyle, timeStyle, JalaliChronology.INSTANCE, locale);
    }

    /**
     * Changes the parse style to be case-insensitive.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder parseCaseInsensitive() {
        return appendOperation(DateTimeFormatterBuilder::parseCaseInsensitive,
                (builder, _, _) -> builder.parseCaseInsensitive());
    }

    /**
     * Changes the parse style to be case-sensitive.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder parseCaseSensitive() {
        return appendOperation(DateTimeFormatterBuilder::parseCaseSensitive,
                (builder, _, _) -> builder.parseCaseSensitive());
    }

    /**
     * Changes the parse style to be strict.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder parseStrict() {
        return appendOperation(DateTimeFormatterBuilder::parseStrict, (builder, _, _) -> builder.parseStrict());
    }

    /**
     * Changes the parse style to be lenient.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder parseLenient() {
        return appendOperation(DateTimeFormatterBuilder::parseLenient, (builder, _, _) -> builder.parseLenient());
    }

    /**
     * Appends a default value for a field to the formatter.
     *
     * @param field the field to default
     * @param value the default value
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder parseDefaulting(TemporalField field, long value) {
        return appendOperation(builder ->
                builder.parseDefaulting(field, value), (builder, _, _) -> builder.parseDefaulting(field, value));
    }

    /**
     * Appends the value of a field to the formatter.
     *
     * @param field the field to append
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendValue(TemporalField field) {
        return appendOperation(builder -> builder.appendValue(field), (builder, _, _) -> builder.appendValue(field));
    }

    /**
     * Appends the value of a field with a fixed width to the formatter.
     *
     * @param field the field to append
     * @param width the fixed width
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendValue(TemporalField field, int width) {
        return appendOperation(
                builder -> builder.appendValue(field, width), (builder, _, _) -> builder.appendValue(field, width));
    }

    /**
     * Appends the value of a field with a variable width to the formatter.
     *
     * @param field     the field to append
     * @param minWidth  the minimum width
     * @param maxWidth  the maximum width
     * @param signStyle the sign style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendValue(TemporalField field,
                                                      int minWidth,
                                                      int maxWidth,
                                                      SignStyle signStyle) {
        return appendOperation(
                builder -> builder.appendValue(field, minWidth, maxWidth, signStyle),
                (builder, _, _) -> builder.appendValue(field, minWidth, maxWidth, signStyle));
    }

    /**
     * Appends the reduced value of a field using a base value.
     *
     * @param field     the field to append
     * @param width     the output width
     * @param maxWidth  the maximum width
     * @param baseValue the base value
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendValueReduced(TemporalField field,
                                                             int width,
                                                             int maxWidth,
                                                             int baseValue) {
        return appendOperation(
                builder -> builder.appendValueReduced(field, width, maxWidth, baseValue),
                (builder, _, _) -> builder.appendValueReduced(field, width, maxWidth, baseValue));
    }

    /**
     * Appends the reduced value of a field using a base date.
     *
     * @param field    the field to append
     * @param width    the output width
     * @param maxWidth the maximum width
     * @param baseDate the base date
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendValueReduced(TemporalField field,
                                                             int width,
                                                             int maxWidth,
                                                             ChronoLocalDate baseDate) {
        return appendOperation(
                builder -> builder.appendValueReduced(field, width, maxWidth, baseDate),
                (builder, _, _) -> builder.appendValueReduced(field, width, maxWidth, baseDate));
    }

    /**
     * Appends the text of a field to the formatter.
     *
     * @param field the field to append
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendText(TemporalField field) {
        return appendOperation(builder -> builder.appendText(field), (builder, _, _) -> builder.appendText(field));
    }

    /**
     * Appends the text of a field with the specified style to the formatter.
     *
     * @param field     the field to append
     * @param textStyle the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendText(TemporalField field, TextStyle textStyle) {
        return appendOperation(
                builder -> builder.appendText(field, textStyle),
                (builder, _, _) -> builder.appendText(field, textStyle));
    }

    /**
     * Appends the text of a field using a lookup map to the formatter.
     *
     * @param field      the field to append
     * @param textLookup the text lookup map
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendText(TemporalField field, Map<Long, String> textLookup) {
        return appendOperation(
                builder -> builder.appendText(field, textLookup),
                (builder, _, _) -> builder.appendText(field, textLookup));
    }

    /**
     * Appends the Jalali month number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendMonthNumber(int width) {
        return appendNumericField(ChronoField.MONTH_OF_YEAR, width);
    }

    /**
     * Appends the Jalali month text using the specified style to the formatter.
     *
     * @param style the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendMonthText(TextStyle style) {
        ObjectUtils.requireNonNull(style, STYLE_MSG_EXCEPTION);

        return appendOperation(
                builder -> appendMonthTextTo(builder, Locale.ROOT, style),
                (builder, locale, _) -> appendMonthTextTo(builder, locale, style));
    }

    /**
     * Appends the Saturday-based Jalali day-of-week number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendWeekdayNumber(int width) {
        return appendNumericField(DAY_OF_WEEK, width);
    }

    /**
     * Appends the Saturday-based Jalali day-of-week text to the formatter.
     *
     * @param style the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendWeekdayText(TextStyle style) {
        ObjectUtils.requireNonNull(style, STYLE_MSG_EXCEPTION);

        return appendOperation(
                builder -> appendJalaliWeekdayTextTo(builder, Locale.ROOT, style),
                (builder, locale, _) -> appendJalaliWeekdayTextTo(builder, locale, style));
    }

    /**
     * Appends the ISO day-of-week text using Jalali weekday names to the formatter.
     *
     * @param style the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendIsoWeekdayText(TextStyle style) {
        ObjectUtils.requireNonNull(style, STYLE_MSG_EXCEPTION);

        return appendOperation(
                builder -> appendIsoWeekdayTextTo(builder, Locale.ROOT, style),
                (builder, locale, _) -> appendIsoWeekdayTextTo(builder, locale, style));
    }

    /**
     * Appends the Jalali era text to the formatter.
     *
     * @param style the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendEraText(TextStyle style) {
        ObjectUtils.requireNonNull(style, STYLE_MSG_EXCEPTION);

        return appendOperation(
                builder -> appendEraTextTo(builder, Locale.ROOT, style),
                (builder, locale, _) -> appendEraTextTo(builder, locale, style));
    }

    /**
     * Appends the Jalali quarter-of-year number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendQuarterNumber(int width) {
        return appendNumericField(QUARTER_OF_YEAR, width);
    }

    /**
     * Appends the Jalali quarter-of-year text to the formatter.
     *
     * @param style the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendQuarterText(TextStyle style) {
        ObjectUtils.requireNonNull(style, STYLE_MSG_EXCEPTION);

        Consumer<DateTimeFormatterBuilder> builderConsumer =
                builder -> appendQuarterTextTo(builder, Locale.ROOT, style, DecimalStyle.STANDARD);

        Operation operation =
                (builder, locale, decimalStyle) ->
                        appendQuarterTextTo(builder, locale, style, decimalStyle);

        return appendOperation(builderConsumer, operation);
    }

    /**
     * Appends the Jalali day-of-quarter number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendDayOfQuarter(int width) {
        return appendNumericField(DAY_OF_QUARTER, width);
    }

    /**
     * Appends the Jalali week-of-year number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendWeekOfYear(int width) {
        return appendNumericField(WEEK_OF_YEAR, width);
    }

    /**
     * Appends the Jalali week-of-month number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendWeekOfMonth(int width) {
        return appendNumericField(WEEK_OF_MONTH, width);
    }

    /**
     * Appends the Jalali week-based-year number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendWeekBasedYear(int width) {
        return appendNumericField(WEEK_BASED_YEAR, width);
    }

    /**
     * Appends the Jalali aligned week-of-year number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendAlignedWeekOfYear(int width) {
        return appendNumericField(ALIGNED_WEEK_OF_YEAR, width);
    }

    /**
     * Appends the Jalali aligned week-of-month number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendAlignedWeekOfMonth(int width) {
        return appendNumericField(ALIGNED_WEEK_OF_MONTH, width);
    }

    /**
     * Appends the Jalali zero-based days-since-Nowruz number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendDaysSinceNowruz(int width) {
        return appendNumericField(DAYS_SINCE_NOWRUZ, width);
    }

    /**
     * Appends the Jalali zero-based epoch-month number to the formatter.
     *
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendEpochMonth(int width) {
        return appendNumericField(EPOCH_MONTH, width);
    }

    /**
     * Appends an instant to the formatter using ISO-8601 format.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendInstant() {
        return appendOperation(DateTimeFormatterBuilder::appendInstant, (builder, _, _) -> builder.appendInstant());
    }

    /**
     * Appends an instant to the formatter with the specified fractional digits.
     *
     * @param fractionalDigits the fractional digits, from 0 to 9
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendInstant(int fractionalDigits) {
        return appendOperation(builder ->
                builder.appendInstant(fractionalDigits), (builder, _, _) -> builder.appendInstant(fractionalDigits));
    }

    /**
     * Appends the localized offset using the standard format.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendOffsetId() {
        return appendOperation(DateTimeFormatterBuilder::appendOffsetId, (builder, _, _) -> builder.appendOffsetId());
    }

    /**
     * Appends an offset using the supplied pattern.
     *
     * @param pattern      the offset pattern
     * @param noOffsetText the text to use when there is no offset
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendOffset(String pattern, String noOffsetText) {
        return appendOperation(
                builder -> builder.appendOffset(pattern, noOffsetText),
                (builder, _, _) -> builder.appendOffset(pattern, noOffsetText));
    }

    /**
     * Appends a localized offset using the specified style.
     *
     * @param style the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendLocalizedOffset(TextStyle style) {
        return appendOperation(
                builder -> builder.appendLocalizedOffset(style),
                (builder, _, _) -> builder.appendLocalizedOffset(style));
    }

    /**
     * Appends the zone ID to the formatter.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendZoneId() {
        return appendOperation(DateTimeFormatterBuilder::appendZoneId, (builder, _, _) -> builder.appendZoneId());
    }

    /**
     * Appends the zone region ID to the formatter.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendZoneRegionId() {
        return appendOperation(
                DateTimeFormatterBuilder::appendZoneRegionId, (builder, _, _) -> builder.appendZoneRegionId());
    }

    /**
     * Appends the zone ID or offset to the formatter.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendZoneOrOffsetId() {
        return appendOperation(
                DateTimeFormatterBuilder::appendZoneOrOffsetId, (builder, _, _) -> builder.appendZoneOrOffsetId());
    }

    /**
     * Appends the zone text using the specified style to the formatter.
     *
     * @param textStyle the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendZoneText(TextStyle textStyle) {
        return appendOperation(
                builder -> builder.appendZoneText(textStyle), (builder, _, _) -> builder.appendZoneText(textStyle));
    }

    /**
     * Appends the zone text using the specified style and preferred zones.
     *
     * @param textStyle      the text style
     * @param preferredZones the preferred zones
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendZoneText(TextStyle textStyle, Set<ZoneId> preferredZones) {
        return appendOperation(
                builder -> builder.appendZoneText(textStyle, preferredZones),
                (builder, _, _) -> builder.appendZoneText(textStyle, preferredZones));
    }

    /**
     * Appends the chronology ID to the formatter.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendChronologyId() {
        return appendOperation(
                DateTimeFormatterBuilder::appendChronologyId, (builder, _, _) -> builder.appendChronologyId());
    }

    /**
     * Appends the chronology text to the formatter.
     *
     * @param textStyle the text style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendChronologyText(TextStyle textStyle) {
        return appendOperation(
                builder -> builder.appendChronologyText(textStyle),
                (builder, _, _) -> builder.appendChronologyText(textStyle));
    }

    /**
     * Appends a localized date-time pattern to the formatter.
     *
     * @param dateStyle the date style, may be null
     * @param timeStyle the time style, may be null
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendLocalized(FormatStyle dateStyle, FormatStyle timeStyle) {
        Consumer<DateTimeFormatterBuilder> builderConsumer =
                builder -> appendLocalizedPattern(builder, dateStyle, timeStyle, Locale.ROOT, DecimalStyle.STANDARD);

        Operation operation =
                (builder, locale, decimalStyle) ->
                        appendLocalizedPattern(builder, dateStyle, timeStyle, locale, decimalStyle);

        return appendOperation(builderConsumer, operation);
    }

    /**
     * Appends a literal character to the formatter.
     *
     * @param literal the literal character
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendLiteral(char literal) {
        return appendOperation(
                builder -> builder.appendLiteral(literal), (builder, _, _) -> builder.appendLiteral(literal));
    }

    /**
     * Appends a literal string to the formatter.
     *
     * @param literal the literal string
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder appendLiteral(String literal) {
        return appendOperation(
                builder -> builder.appendLiteral(literal), (builder, _, _) -> builder.appendLiteral(literal));
    }

    /**
     * Appends a Jalali pattern to the formatter.
     *
     * <p>The pattern may contain standard pattern letters and the Jalali
     * pattern letters and brace tokens supported by
     * {@link JalaliDateTimeFormatter}.
     *
     * @param pattern the pattern to append
     * @return this builder
     * @throws DateTimeException if the pattern is invalid
     */
    public JalaliDateTimeFormatterBuilder appendPattern(String pattern) {
        Consumer<DateTimeFormatterBuilder> builderConsumer =
                builder -> compilePattern(builder, pattern, Locale.ROOT, DecimalStyle.STANDARD);

        Operation operation =
                (builder, locale, decimalStyle) ->
                        compilePattern(builder, pattern, locale, decimalStyle);

        return appendOperation(builderConsumer, operation);
    }

    /**
     * Pads the next element to the specified width using spaces.
     *
     * @param padWidth the pad width
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder padNext(int padWidth) {
        return appendOperation(builder -> builder.padNext(padWidth), (builder, _, _) -> builder.padNext(padWidth));
    }

    /**
     * Pads the next element to the specified width using the given character.
     *
     * @param padWidth the pad width
     * @param padChar  the pad character
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder padNext(int padWidth, char padChar) {
        return appendOperation(
                builder -> builder.padNext(padWidth, padChar), (builder, _, _) -> builder.padNext(padWidth, padChar));
    }

    /**
     * Starts an optional section.
     *
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder optionalStart() {
        return appendOperation(DateTimeFormatterBuilder::optionalStart,
                (builder, _, _) -> builder.optionalStart());
    }

    /**
     * Ends an optional section.
     *
     * @return this builder
     * @throws IllegalStateException if there was no previous call to {@code optionalStart}
     */
    public JalaliDateTimeFormatterBuilder optionalEnd() {
        return appendOperation(DateTimeFormatterBuilder::optionalEnd, (builder, _, _) -> builder.optionalEnd());
    }

    /**
     * Sets the resolver style used during parsing.
     *
     * @param resolverStyle the resolver style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder withResolverStyle(ResolverStyle resolverStyle) {
        this.resolverStyle = ObjectUtils.requireNonNull(resolverStyle, RESOLVER_STYLE_MSG_EXCEPTION);
        return this;
    }

    /**
     * Sets the decimal style used for numeric fields.
     *
     * @param decimalStyle the decimal style
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder withDecimalStyle(DecimalStyle decimalStyle) {
        this.decimalStyle = ObjectUtils.requireNonNull(decimalStyle, DECIMAL_STYLE_MSG_EXCEPTION);
        return this;
    }

    /**
     * Sets the time-zone used for formatting zonal fields.
     *
     * @param zone the zone to use, or null to remove the override
     * @return this builder
     */
    public JalaliDateTimeFormatterBuilder withZone(ZoneId zone) {
        this.zone = zone;
        return this;
    }

    /**
     * Builds a formatter using the default FORMAT locale.
     *
     * @return the immutable formatter
     */
    public DateTimeFormatter toFormatter() {
        return toFormatter(Locale.getDefault(Locale.Category.FORMAT));
    }

    /**
     * Builds a formatter using the supplied locale.
     *
     * @param locale the locale controlling language and numeric symbols
     * @return the immutable formatter
     */
    public DateTimeFormatter toFormatter(Locale locale) {
        ObjectUtils.requireNonNull(locale, LOCALE_MSG_EXCEPTION);

        DecimalStyle resolvedDecimalStyle = decimalStyle != null ? decimalStyle : DecimalStyle.of(locale);
        DateTimeFormatterBuilder delegate = new DateTimeFormatterBuilder();
        delegate.parseCaseInsensitive();

        for (Operation operation : operations) {
            operation.apply(delegate, locale, resolvedDecimalStyle);
        }

        DateTimeFormatter formatter =
                delegate.toFormatter(locale)
                        .withChronology(JalaliChronology.INSTANCE)
                        .withResolverStyle(resolverStyle)
                        .withDecimalStyle(resolvedDecimalStyle);

        return zone != null ? formatter.withZone(zone) : formatter;
    }

    /**
     * Appends the localized Jalali pattern for the supplied styles to the builder.
     *
     * @param builder      the underlying formatter builder
     * @param dateStyle    the date style, may be null
     * @param timeStyle    the time style, may be null
     * @param locale       the locale controlling the pattern and text
     * @param decimalStyle the decimal style for numeric fields
     */
    private static void appendLocalizedPattern(DateTimeFormatterBuilder builder,
                                               FormatStyle dateStyle,
                                               FormatStyle timeStyle,
                                               Locale locale,
                                               DecimalStyle decimalStyle) {
        String pattern = getLocalizedDateTimePattern(dateStyle, timeStyle, locale);

        compilePattern(builder, pattern, locale, decimalStyle);
    }

    /**
     * Appends a Jalali numeric field using the pattern width semantics.
     *
     * @param field the field to append
     * @param width the pattern width, from 1 to 19
     * @return this builder
     */
    private JalaliDateTimeFormatterBuilder appendNumericField(TemporalField field, int width) {
        return appendOperation(
                builder -> appendNumericFieldTo(builder, field, width),
                (builder, _, _) -> appendNumericFieldTo(builder, field, width));
    }

    /**
     * Validates an operation eagerly and records it for locale-aware replay.
     *
     * @param validationAction the action applied immediately to the validation delegate
     * @param operation        the operation replayed when the formatter is built
     * @return this builder
     */
    private JalaliDateTimeFormatterBuilder appendOperation(Consumer<DateTimeFormatterBuilder> validationAction,
                                                           Operation operation) {
        validationAction.accept(validation);
        operations.add(operation);
        return this;
    }

    /**
     * Compiles a Jalali pattern into the supplied builder.
     *
     * @param builder      the underlying formatter builder
     * @param pattern      the pattern to compile
     * @param locale       the locale controlling Jalali text
     * @param decimalStyle the decimal style for numeric fields
     */
    private static void compilePattern(DateTimeFormatterBuilder builder,
                                       String pattern,
                                       Locale locale,
                                       DecimalStyle decimalStyle) {
        if (!StringUtils.hasText(pattern)) throw new DateTimeException("The pattern cannot be null or blank");

        int index = 0;
        while (index < pattern.length()) {
            char current = pattern.charAt(index);

            if (current == '\'') {
                index = appendQuotedPattern(builder, pattern, index);
            } else if (current == '{') {
                index = appendCustomFieldToken(builder, pattern, index);
            } else if (Character.isLetter(current)) {
                index = appendLetterRun(builder, pattern, index, locale, decimalStyle);
            } else {
                index = appendLiteralRun(builder, pattern, index);
            }
        }
    }

    /**
     * Appends Jalali month text to the supplied builder.
     *
     * @param builder the underlying formatter builder
     * @param locale  the locale controlling the month names
     * @param style   the text style
     */
    private static void appendMonthTextTo(DateTimeFormatterBuilder builder, Locale locale, TextStyle style) {
        Map<Long, String> names = monthText(locale, style);
        TemporalField field = (style == TextStyle.NARROW) ? new NarrowMonth(names) : ChronoField.MONTH_OF_YEAR;
        builder.appendText(field, names);
    }

    /**
     * Appends ISO day-of-week text using Jalali weekday names to the supplied builder.
     *
     * @param builder the underlying formatter builder
     * @param locale  the locale controlling the weekday names
     * @param style   the text style
     */
    private static void appendIsoWeekdayTextTo(DateTimeFormatterBuilder builder, Locale locale, TextStyle style) {
        builder.appendText(ChronoField.DAY_OF_WEEK, weekdayText(locale, style));
    }

    /**
     * Appends Saturday-based Jalali day-of-week text to the supplied builder.
     *
     * @param builder the underlying formatter builder
     * @param locale  the locale controlling the weekday names
     * @param style   the text style
     */
    private static void appendJalaliWeekdayTextTo(DateTimeFormatterBuilder builder, Locale locale, TextStyle style) {
        builder.appendText(DAY_OF_WEEK, jalaliWeekdayText(locale, style));
    }

    /**
     * Appends Jalali era text to the supplied builder.
     *
     * @param builder the underlying formatter builder
     * @param locale  the locale controlling the era name
     * @param style   the text style
     */
    private static void appendEraTextTo(DateTimeFormatterBuilder builder, Locale locale, TextStyle style) {
        builder.appendText(ChronoField.ERA, eraText(locale, style));
    }

    /**
     * Appends Jalali quarter text to the supplied builder.
     *
     * @param builder      the underlying formatter builder
     * @param locale       the locale controlling the quarter names
     * @param style        the text style
     * @param decimalStyle the decimal style used for narrow quarter text
     */
    private static void appendQuarterTextTo(DateTimeFormatterBuilder builder,
                                            Locale locale,
                                            TextStyle style,
                                            DecimalStyle decimalStyle) {
        builder.appendText(QUARTER_OF_YEAR, quarterText(locale, style, decimalStyle));
    }

    /**
     * Appends a Jalali numeric field to the supplied builder using pattern width semantics.
     *
     * @param builder the underlying formatter builder
     * @param field   the field to append
     * @param width   the pattern width, from 1 to 19
     */
    private static void appendNumericFieldTo(DateTimeFormatterBuilder builder, TemporalField field, int width) {
        if (width < 1 || width > MAX_NUMERIC_WIDTH) {
            throw new DateTimeException("Invalid numeric pattern width: " + width);
        }

        if (width == 1) {
            builder.appendValue(field);
        } else if (field == WEEK_BASED_YEAR && width == TWO_DIGIT_PATTERN_WIDTH) {
            LocalDate baseDate = LocalDate.of(REDUCED_YEAR_BASE_YEAR, 1, 1);
            builder.appendValueReduced(field, TWO_DIGIT_PATTERN_WIDTH, TWO_DIGIT_PATTERN_WIDTH, baseDate);
        } else if (field == WEEK_BASED_YEAR) {
            builder.appendValue(field, width, MAX_NUMERIC_WIDTH, SignStyle.EXCEEDS_PAD);
        } else {
            builder.appendValue(field, width);
        }
    }

    /**
     * Appends a quoted pattern fragment to the supplied builder.
     *
     * @param builder the underlying formatter builder
     * @param pattern the full pattern
     * @param start   the index of the opening quote
     * @return the index after the quoted fragment
     */
    private static int appendQuotedPattern(DateTimeFormatterBuilder builder, String pattern, int start) {
        int end = quotedPatternEnd(pattern, start);
        builder.appendPattern(pattern.substring(start, end));
        return end;
    }

    /**
     * Appends a brace-delimited Jalali field token to the supplied builder.
     *
     * @param builder the underlying formatter builder
     * @param pattern the full pattern
     * @param start   the index of the opening brace
     * @return the index after the closing brace
     */
    private static int appendCustomFieldToken(DateTimeFormatterBuilder builder, String pattern, int start) {
        int end = pattern.indexOf('}', start + 1);

        if (end < 0) throw new DateTimeException("Unclosed Jalali field token at index " + start);

        String token = pattern.substring(start + 1, end).trim();
        TemporalField field = customField(token);
        builder.appendValue(field, 1, MAX_NUMERIC_WIDTH, SignStyle.NORMAL);

        return end + 1;
    }

    /**
     * Appends a run of identical pattern letters to the supplied builder.
     *
     * @param builder      the underlying formatter builder
     * @param pattern      the full pattern
     * @param start        the index of the first letter
     * @param locale       the locale controlling Jalali text
     * @param decimalStyle the decimal style for numeric fields
     * @return the index after the letter run
     */
    private static int appendLetterRun(DateTimeFormatterBuilder builder,
                                       String pattern,
                                       int start,
                                       Locale locale,
                                       DecimalStyle decimalStyle) {
        char current = pattern.charAt(start);
        int end = start + 1;

        while (end < pattern.length() && pattern.charAt(end) == current) {
            end++;
        }

        int width = end - start;
        if (current == 'p') {
            if (end == pattern.length() || !Character.isLetter(pattern.charAt(end))) {
                throw new DateTimeException("Pad modifier must precede a pattern letter at index " + start);
            }
            builder.padNext(width);
            return end;
        }
        appendPatternLetter(builder, current, width, locale, decimalStyle, pattern.substring(start, end));

        return end;
    }

    /**
     * Appends a run of literal characters to the supplied builder.
     *
     * @param builder the underlying formatter builder
     * @param pattern the full pattern
     * @param start   the index of the first literal character
     * @return the index after the literal run
     */
    private static int appendLiteralRun(DateTimeFormatterBuilder builder, String pattern, int start) {
        int end = start + 1;

        while (end < pattern.length() && isLiteralCharacter(pattern.charAt(end))) {
            end++;
        }

        builder.appendPattern(pattern.substring(start, end));

        return end;
    }

    /**
     * Checks whether the supplied character is a literal pattern character.
     *
     * @param ch the character to check
     * @return {@code true} when the character is a literal
     */
    private static boolean isLiteralCharacter(char ch) {
        return !Character.isLetter(ch) && ch != '\'' && ch != '{';
    }

    /**
     * Finds the end index of a quoted pattern fragment.
     *
     * @param pattern the full pattern
     * @param start   the index of the opening quote
     * @return the index after the closing quote, or the pattern length when unclosed
     */
    private static int quotedPatternEnd(String pattern, int start) {
        int index = start + 1;

        while (index < pattern.length()) {
            if (pattern.charAt(index) == '\'') {
                if (index + 1 < pattern.length() && pattern.charAt(index + 1) == '\'') {
                    index += TWO_DIGIT_PATTERN_WIDTH;
                } else {
                    return index + 1;
                }
            } else {
                index++;
            }
        }

        // Let DateTimeFormatterBuilder produce the standard unmatched-quote error.
        return pattern.length();
    }

    /**
     * Appends the printer-parser for a single Jalali pattern letter.
     *
     * @param builder       the underlying formatter builder
     * @param symbol        the pattern letter
     * @param width         the letter run width
     * @param locale        the locale controlling Jalali text
     * @param decimalStyle  the decimal style for numeric fields
     * @param originalToken the original pattern token
     */
    private static void appendPatternLetter(DateTimeFormatterBuilder builder,
                                            char symbol,
                                            int width,
                                            Locale locale,
                                            DecimalStyle decimalStyle,
                                            String originalToken) {
        switch (symbol) {
            case 'M', 'L' -> {
                if (width <= TWO_DIGIT_PATTERN_WIDTH) {
                    builder.appendPattern(originalToken);
                } else {
                    appendMonthTextTo(builder, locale, textStyle(width, symbol));
                }
            }
            case 'E' -> appendIsoWeekdayTextTo(builder, locale, textStyle(width, symbol));
            case 'G' -> appendEraTextTo(builder, locale, textStyle(width, symbol));
            case 'Q', 'q' -> {
                if (width <= TWO_DIGIT_PATTERN_WIDTH) {
                    appendNumericFieldTo(builder, QUARTER_OF_YEAR, width);
                } else {
                    appendQuarterTextTo(builder, locale, textStyle(width, symbol), decimalStyle);
                }
            }
            case 'R' -> appendNumericFieldTo(builder, DAY_OF_QUARTER, width);
            case 'w' -> appendNumericFieldTo(builder, WEEK_OF_YEAR, width);
            case 'W' -> appendNumericFieldTo(builder, WEEK_OF_MONTH, width);
            case 'Y' -> appendNumericFieldTo(builder, WEEK_BASED_YEAR, width);
            case 'e', 'c' -> {
                if (width <= TWO_DIGIT_PATTERN_WIDTH) {
                    appendNumericFieldTo(builder, DAY_OF_WEEK, width);
                } else {
                    appendJalaliWeekdayTextTo(builder, locale, textStyle(width, symbol));
                }
            }
            case 'I' -> appendNumericFieldTo(builder, ALIGNED_WEEK_OF_YEAR, width);
            case 'i' -> appendNumericFieldTo(builder, ALIGNED_WEEK_OF_MONTH, width);
            case 'J' -> appendNumericFieldTo(builder, DAYS_SINCE_NOWRUZ, width);
            case 'P' -> appendNumericFieldTo(builder, EPOCH_MONTH, width);
            default -> builder.appendPattern(originalToken);
        }
    }

    /**
     * Resolves a brace-delimited Jalali field token to its field.
     *
     * @param token the token name
     * @return the matching field
     */
    private static TemporalField customField(String token) {
        return switch (token.toUpperCase(Locale.ROOT)) {
            case "QUARTER_OF_YEAR" -> QUARTER_OF_YEAR;
            case "DAY_OF_QUARTER" -> DAY_OF_QUARTER;
            case "WEEK_OF_YEAR" -> WEEK_OF_YEAR;
            case "WEEK_OF_MONTH" -> WEEK_OF_MONTH;
            case "ALIGNED_WEEK_OF_YEAR" -> ALIGNED_WEEK_OF_YEAR;
            case "ALIGNED_WEEK_OF_MONTH" -> ALIGNED_WEEK_OF_MONTH;
            case "DAY_OF_WEEK" -> DAY_OF_WEEK;
            case "EPOCH_MONTH" -> EPOCH_MONTH;
            case "DAYS_SINCE_NOWRUZ" -> DAYS_SINCE_NOWRUZ;
            case "WEEK_BASED_YEAR" -> WEEK_BASED_YEAR;
            case "ALIGNED_DAY_OF_WEEK_IN_YEAR" -> ChronoField.ALIGNED_DAY_OF_WEEK_IN_YEAR;
            case "ALIGNED_DAY_OF_WEEK_IN_MONTH" -> ChronoField.ALIGNED_DAY_OF_WEEK_IN_MONTH;
            default -> throw new DateTimeException("Unknown Jalali field token: {" + token + "}");
        };
    }

    /**
     * Resolves the text style for a pattern letter run width.
     *
     * @param width  the letter run width
     * @param symbol the pattern letter
     * @return the text style
     */
    private static TextStyle textStyle(int width, char symbol) {
        if (width > MAX_TEXT_WIDTH) {
            throw new DateTimeException("Invalid pattern width " + width + " for symbol '" + symbol + "'");
        }
        if (width <= TEXT_STYLE_MIN_WIDTH) return TextStyle.SHORT;
        return width == FULL_TEXT_WIDTH ? TextStyle.FULL : TextStyle.NARROW;
    }

    /**
     * Builds the lookup map of Jalali month names.
     *
     * @param locale the locale controlling the names
     * @param style  the text style
     * @return the lookup map
     */
    private static Map<Long, String> monthText(Locale locale, TextStyle style) {
        Map<Long, String> text = new LinkedHashMap<>();

        for (JalaliMonth month : JalaliMonth.values()) {
            text.put((long) month.getValue(), month.getDisplayName(style, locale));
        }

        return Map.copyOf(text);
    }

    /**
     * Builds the lookup map of ISO day-of-week numbers to Jalali weekday names.
     *
     * @param locale the locale controlling the names
     * @param style  the text style
     * @return the lookup map
     */
    private static Map<Long, String> weekdayText(Locale locale, TextStyle style) {
        Map<Long, String> text = new LinkedHashMap<>();

        for (int isoDay = 1; isoDay <= DAYS_IN_WEEK; isoDay++) {
            text.put((long) isoDay, JalaliDayOfWeek.fromIso(DayOfWeek.of(isoDay)).getDisplayName(style, locale));
        }

        return Map.copyOf(text);
    }

    /**
     * Builds the lookup map of Jalali quarter names.
     *
     * @param locale       the locale controlling the names
     * @param style        the text style
     * @param decimalStyle the decimal style used for narrow quarter text
     * @return the lookup map
     */
    private static Map<Long, String> quarterText(Locale locale, TextStyle style, DecimalStyle decimalStyle) {
        boolean persian = "fa".equals(locale.getLanguage());

        String[] names;
        if (style.asNormal() == TextStyle.FULL) {
            names = persian ?
                    new String[]{SPRING, "تابستان", "پاییز", "زمستان"} :
                    new String[]{"1st quarter", "2nd quarter", "3rd quarter", "4th quarter"};
        } else if (style.asNormal() == TextStyle.SHORT) {
            names = persian ?
                    new String[]{SPRING, "تاب", "پای", "زم"} :
                    new String[]{"Q1", "Q2", "Q3", "Q4"};
        } else {
            char zero = decimalStyle.getZeroDigit();
            names = new String[QUARTERS_PER_YEAR];
            for (int quarter = 1; quarter <= QUARTERS_PER_YEAR; quarter++) {
                names[quarter - 1] = String.valueOf((char) (zero + quarter));
            }
        }

        Map<Long, String> text = new LinkedHashMap<>();
        for (int quarter = 1; quarter <= QUARTERS_PER_YEAR; quarter++) {
            text.put((long) quarter, names[quarter - 1]);
        }

        return Map.copyOf(text);
    }

    /**
     * Builds the lookup map of Saturday-based Jalali weekday names.
     *
     * @param locale the locale controlling the names
     * @param style  the text style
     * @return the lookup map
     */
    private static Map<Long, String> jalaliWeekdayText(Locale locale, TextStyle style) {
        Map<Long, String> text = new LinkedHashMap<>();

        for (JalaliDayOfWeek day : JalaliDayOfWeek.values()) {
            text.put((long) day.getValue(), day.getDisplayName(style, locale));
        }

        return Map.copyOf(text);
    }

    /**
     * Builds the lookup map of Jalali era names.
     *
     * @param locale the locale controlling the names
     * @param style  the text style
     * @return the lookup map
     */
    private static Map<Long, String> eraText(Locale locale, TextStyle style) {
        return Map.of((long) JalaliEra.AHS.getValue(), JalaliEra.AHS.getDisplayName(style, locale));
    }

    /**
     * A locale-aware operation recorded by the builder and replayed onto a
     * fresh {@link DateTimeFormatterBuilder} when the formatter is created.
     */
    @FunctionalInterface
    private interface Operation {

        /**
         * Applies this operation to the supplied builder.
         *
         * @param builder      the underlying formatter builder
         * @param locale       the locale controlling Jalali text
         * @param decimalStyle the decimal style for numeric fields
         */
        void apply(DateTimeFormatterBuilder builder, Locale locale, DecimalStyle decimalStyle);
    }

    private record NarrowMonth(Map<Long, String> names) implements TemporalField {

        @Override
        public TemporalAccessor resolve(Map<TemporalField, Long> fields,
                                        TemporalAccessor partial,
                                        ResolverStyle style) {
            long month = fields.get(this);
            String name = names.get(month);

            if (Collections.frequency(names.values(), name) != 1) {
                throw new DateTimeException("Ambiguous Jalali month: " + name);
            }

            Long previous = fields.putIfAbsent(ChronoField.MONTH_OF_YEAR, month);
            if (previous != null && previous != month) throw new DateTimeException("Conflicting Jalali months");

            fields.remove(this);
            return null;
        }

        @Override
        public TemporalUnit getBaseUnit() {
            return ChronoField.MONTH_OF_YEAR.getBaseUnit();
        }

        @Override
        public TemporalUnit getRangeUnit() {
            return ChronoField.MONTH_OF_YEAR.getRangeUnit();
        }

        @Override
        public ValueRange range() {
            return ChronoField.MONTH_OF_YEAR.range();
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
            return temporal.isSupported(ChronoField.MONTH_OF_YEAR);
        }

        @Override
        public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
            return temporal.range(ChronoField.MONTH_OF_YEAR);
        }

        @Override
        public long getFrom(TemporalAccessor temporal) {
            return temporal.getLong(ChronoField.MONTH_OF_YEAR);
        }

        @Override
        public <R extends Temporal> R adjustInto(R temporal, long newValue) {
            return ChronoField.MONTH_OF_YEAR.adjustInto(temporal, newValue);
        }
    }
}
