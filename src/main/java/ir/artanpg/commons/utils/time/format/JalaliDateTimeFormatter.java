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
import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.JalaliLocalDateTime;
import ir.artanpg.commons.utils.time.JalaliYear;
import ir.artanpg.commons.utils.time.chrono.JalaliChronology;

import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.chrono.Chronology;
import java.time.format.DateTimeFormatter;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.time.format.ResolverStyle;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQuery;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/**
 * A locale-aware formatter and parser for dates and date-times in the
 * Jalali (Persian) calendar system.
 *
 * <p>This class is an immutable wrapper around {@link DateTimeFormatter}.
 * It always applies {@link JalaliChronology#INSTANCE} and supplies Jalali
 * month, weekday and era text for pattern symbols {@code M}/{@code L},
 * {@code E} and {@code G}. Numeric fields use the locale's
 * {@link DecimalStyle}; consequently Persian locales normally use Persian
 * digits while English locales use Latin digits.
 *
 * <p>The pattern syntax follows {@link DateTimeFormatter} and adds Jalali
 * field symbols. Standard pattern letters retain their JDK meaning except
 * for the explicitly documented Jalali aliases below:
 *
 * <ul>
 *   <li>{@code M}/{@code L}: Jalali month number or localized month
 *       name. Ambiguous narrow names can be displayed but are rejected
 *       during parsing.</li>
 *   <li>{@code E}: localized weekday name, using the ISO day-number
 *       field.</li>
 *   <li>{@code G}: the Jalali era (AHS).</li>
 *   <li>{@code Q}/{@code q}: quarter of year.</li>
 *   <li>{@code R}: day of quarter.</li>
 *   <li>{@code w}: Jalali week of week-based year.</li>
 *   <li>{@code W}: Jalali week of month.</li>
 *   <li>{@code Y}: Jalali week-based year. {@code YY} uses the 100-year
 *       window starting at the Jalali week-based year of ISO 2000-01-01.</li>
 *   <li>{@code e}/{@code c}: Saturday-based Jalali day-of-week number
 *        or name.</li>
 *   <li>{@code I}/{@code i}: aligned week of year/month.</li>
 *   <li>{@code J}: zero-based days since Nowruz.</li>
 *   <li>{@code P}: zero-based Jalali epoch-month.</li>
 * </ul>
 *
 * <p>Every custom field is also available through an unambiguous brace
 * token, such as {@code {WEEK_OF_YEAR}}, {@code {DAY_OF_QUARTER}}, or
 * {@code {EPOCH_MONTH}}. Brace tokens are recommended when a pattern is
 * shared with code that also uses standard JDK pattern letters.
 *
 * <p>For example:
 * <pre>
 *  JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);
 *
 *  String fa = JalaliDateTimeFormatter.PERSIAN_LONG_DATE.format(date);
 *  String en = JalaliDateTimeFormatter.ENGLISH_LONG_DATE.format(date);
 * </pre>
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliDateTimeFormatter {

    /**
     * Persian (Iran) locale.
     */
    public static final Locale PERSIAN_LOCALE = Locale.forLanguageTag("fa-IR");

    /**
     * English (United States) locale.
     */
    public static final Locale ENGLISH_LOCALE = Locale.US;

    /**
     * ISO-like numeric Jalali date using Latin digits.
     */
    public static final JalaliDateTimeFormatter ISO_DATE = ofPattern("uuuu-MM-dd", Locale.ROOT, ResolverStyle.STRICT);

    /**
     * Numeric Jalali date using Persian digits.
     */
    public static final JalaliDateTimeFormatter PERSIAN_DATE = ofPattern("yyyy/MM/dd", PERSIAN_LOCALE);

    /**
     * Numeric Jalali date using Latin digits.
     */
    public static final JalaliDateTimeFormatter ENGLISH_DATE = ofPattern("yyyy-MM-dd", ENGLISH_LOCALE);

    /**
     * Jalali date with a full Persian month name.
     */
    public static final JalaliDateTimeFormatter PERSIAN_LONG_DATE = ofPattern(Patterns.LONG_DATE, PERSIAN_LOCALE);

    /**
     * Jalali date with a full English month name.
     */
    public static final JalaliDateTimeFormatter ENGLISH_LONG_DATE = ofPattern(Patterns.LONG_DATE, ENGLISH_LOCALE);

    /**
     * Numeric Jalali date-time using Persian digits and a 24-hour clock.
     */
    public static final JalaliDateTimeFormatter PERSIAN_DATE_TIME = ofPattern("yyyy/MM/dd HH:mm:ss", PERSIAN_LOCALE);

    /**
     * Numeric Jalali date-time using Latin digits and a 24-hour clock.
     */
    public static final JalaliDateTimeFormatter ENGLISH_DATE_TIME = ofPattern("yyyy-MM-dd HH:mm:ss", ENGLISH_LOCALE);

    /**
     * Jalali date-time with Persian weekday and month names.
     */
    public static final JalaliDateTimeFormatter PERSIAN_LONG_DATE_TIME =
            ofPattern("EEEE، d MMMM yyyy 'ساعت' HH:mm:ss", PERSIAN_LOCALE);

    /**
     * Jalali date-time with English weekday and month names.
     */
    public static final JalaliDateTimeFormatter ENGLISH_LONG_DATE_TIME =
            ofPattern("EEEE, d MMMM yyyy 'at' HH:mm:ss", ENGLISH_LOCALE);

    /**
     * Time-only formatter using a 24-hour clock and Persian digits.
     */
    public static final JalaliDateTimeFormatter PERSIAN_TIME = ofPattern(Patterns.TIME, PERSIAN_LOCALE);

    /**
     * Time-only formatter using a 24-hour clock and Latin digits.
     */
    public static final JalaliDateTimeFormatter ENGLISH_TIME = ofPattern(Patterns.TIME, ENGLISH_LOCALE);

    private static final String LOCAL_MSG_EXCEPTION = "The locale cannot be null";
    private static final String TEXT_MSG_EXCEPTION = "The text cannot be null";
    private static final String STYLE_MSG_EXCEPTION = "The style cannot be null";

    private final Function<Locale, String> patternSource;
    private final String pattern;
    private final Locale locale;
    private final ResolverStyle resolverStyle;
    private final DecimalStyle decimalStyle;
    private final boolean decimalStyleOverridden;
    private final ZoneId zone;
    private final DateTimeFormatter formatter;

    private JalaliDateTimeFormatter(Function<Locale, String> patternSource,
                                    Locale locale,
                                    ResolverStyle resolverStyle,
                                    DecimalStyle decimalStyle) {
        this(patternSource, locale, resolverStyle, decimalStyle, false, null);
    }

    private JalaliDateTimeFormatter(Function<Locale, String> patternSource,
                                    Locale locale,
                                    ResolverStyle resolverStyle,
                                    DecimalStyle decimalStyle,
                                    boolean decimalStyleOverridden,
                                    ZoneId zone) {
        this.patternSource = patternSource;
        this.pattern = ObjectUtils.requireNonNull(patternSource.apply(locale), "The pattern cannot be null");
        this.locale = ObjectUtils.requireNonNull(locale, LOCAL_MSG_EXCEPTION);
        this.resolverStyle = ObjectUtils.requireNonNull(resolverStyle, "The resolverStyle cannot be null");
        this.decimalStyle = ObjectUtils.requireNonNull(decimalStyle, "The decimalStyle cannot be null");
        this.decimalStyleOverridden = decimalStyleOverridden;
        this.zone = zone;

        JalaliDateTimeFormatterBuilder builder = new JalaliDateTimeFormatterBuilder()
                .withResolverStyle(resolverStyle)
                .withDecimalStyle(decimalStyle);
        if (zone != null) builder.withZone(zone);

        try {
            builder.appendPattern(pattern);
        } catch (IllegalArgumentException ex) {
            throw new DateTimeException("Invalid pattern '" + pattern + "': " + ex.getMessage(), ex);
        }

        this.formatter = builder.toFormatter(locale);
    }

    /**
     * Creates a formatter from a pattern using the default FORMAT locale.
     *
     * @param pattern the pattern to use
     * @return the formatter
     * @throws DateTimeException if the pattern is invalid
     */
    public static JalaliDateTimeFormatter ofPattern(String pattern) {
        return ofPattern(pattern, Locale.getDefault(Locale.Category.FORMAT));
    }

    /**
     * Creates a formatter from a pattern and locale.
     *
     * @param pattern the pattern to use
     * @param locale  the locale controlling language and numeric symbols
     * @return the formatter
     * @throws DateTimeException if the pattern is invalid
     */
    public static JalaliDateTimeFormatter ofPattern(String pattern, Locale locale) {
        return ofPattern(pattern, locale, ResolverStyle.SMART);
    }

    /**
     * Creates a formatter from a pattern, locale and resolver style.
     *
     * @param pattern       the pattern to use
     * @param locale        the locale controlling language and numeric symbols
     * @param resolverStyle the parsing resolver style
     * @return the formatter
     */
    public static JalaliDateTimeFormatter ofPattern(String pattern, Locale locale, ResolverStyle resolverStyle) {
        ObjectUtils.requireNonNull(locale, LOCAL_MSG_EXCEPTION);
        return new JalaliDateTimeFormatter(_ -> pattern, locale, resolverStyle, DecimalStyle.of(locale));
    }

    /**
     * Creates a formatter using the localized date pattern for the locale.
     *
     * @param style  the desired date format style
     * @param locale the locale controlling language and numeric symbols
     * @return the formatter
     */
    public static JalaliDateTimeFormatter ofLocalizedDate(FormatStyle style, Locale locale) {
        ObjectUtils.requireNonNull(style, STYLE_MSG_EXCEPTION);
        ObjectUtils.requireNonNull(locale, LOCAL_MSG_EXCEPTION);

        return localized(style, null, locale);
    }

    /**
     * Creates a formatter using the localized time pattern for the locale.
     *
     * @param style  the desired time format style
     * @param locale the locale controlling language and numeric symbols
     * @return the formatter
     */
    public static JalaliDateTimeFormatter ofLocalizedTime(FormatStyle style, Locale locale) {
        ObjectUtils.requireNonNull(style, STYLE_MSG_EXCEPTION);
        ObjectUtils.requireNonNull(locale, LOCAL_MSG_EXCEPTION);

        return localized(null, style, locale);
    }

    /**
     * Creates a formatter using localized date and time patterns for the locale.
     *
     * @param dateStyle the desired date format style
     * @param timeStyle the desired time format style
     * @param locale    the locale controlling language and numeric symbols
     * @return the formatter
     */
    public static JalaliDateTimeFormatter ofLocalizedDateTime(FormatStyle dateStyle,
                                                              FormatStyle timeStyle,
                                                              Locale locale) {
        ObjectUtils.requireNonNull(dateStyle, "The dateStyle cannot be null");
        ObjectUtils.requireNonNull(timeStyle, "The timeStyle cannot be null");
        ObjectUtils.requireNonNull(locale, LOCAL_MSG_EXCEPTION);

        return localized(dateStyle, timeStyle, locale);
    }

    private static JalaliDateTimeFormatter localized(FormatStyle dateStyle, FormatStyle timeStyle, Locale locale) {
        Function<Locale, String> localeStringFunction =
                target -> JalaliDateTimeFormatterBuilder.getLocalizedDateTimePattern(dateStyle, timeStyle, target);

        return new JalaliDateTimeFormatter(localeStringFunction, locale, ResolverStyle.SMART, DecimalStyle.of(locale));
    }

    /**
     * Formats a temporal object using the configured Jalali chronology.
     *
     * <p>A date-bearing temporal with an epoch day can be formatted using the
     * Jalali calendar even if its source chronology is ISO. Date/time fields
     * are obtained from the supplied temporal according to the standard
     * {@link DateTimeFormatter} rules.
     *
     * @param temporal the temporal object to format
     * @return the formatted text
     * @throws DateTimeException if the temporal cannot supply the fields required by the pattern
     */
    public String format(TemporalAccessor temporal) {
        return formatter.format(ObjectUtils.requireNonNull(temporal, "The temporal accessor cannot be null"));
    }

    /**
     * Formats a Jalali date.
     *
     * @param date the date to format
     * @return the formatted text
     */
    public String format(JalaliLocalDate date) {
        return format((TemporalAccessor) date);
    }

    /**
     * Formats a Jalali date-time.
     *
     * @param dateTime the date-time to format
     * @return the formatted text
     */
    public String format(JalaliLocalDateTime dateTime) {
        return format((TemporalAccessor) dateTime);
    }

    /**
     * Formats a Jalali year.
     *
     * @param year the year to format
     * @return the formatted text
     */
    public String format(JalaliYear year) {
        return format((TemporalAccessor) year);
    }

    /**
     * Parses text to a resolved temporal accessor.
     *
     * @param text the text to parse
     * @return the parsed temporal accessor
     * @throws DateTimeException if parsing or resolution fails
     */
    public TemporalAccessor parse(CharSequence text) {
        return formatter.parse(ObjectUtils.requireNonNull(text, TEXT_MSG_EXCEPTION));
    }

    /**
     * Parses text using the supplied query.
     *
     * @param <T>   the query result type
     * @param text  the text to parse
     * @param query the query to apply to the parsed result
     * @return the query result
     * @throws DateTimeException if parsing, resolution or querying fails
     */
    public <T> T parse(CharSequence text, TemporalQuery<T> query) {
        ObjectUtils.requireNonNull(text, TEXT_MSG_EXCEPTION);
        ObjectUtils.requireNonNull(query, "The query cannot be null");

        TemporalAccessor parsed = formatter.parse(text);

        return query.queryFrom(parsed);
    }

    /**
     * Parses text to a {@link JalaliLocalDate}.
     *
     * @param text the text to parse
     * @return the parsed Jalali date
     * @throws DateTimeException if the text does not contain a resolvable date
     */
    public JalaliLocalDate parseDate(CharSequence text) {
        TemporalAccessor parsed = formatter.parse(ObjectUtils.requireNonNull(text, TEXT_MSG_EXCEPTION));
        return JalaliLocalDate.from(parsed);
    }

    /**
     * Parses text to a {@link JalaliLocalDateTime}.
     *
     * @param text the text to parse
     * @return the parsed Jalali date-time
     * @throws DateTimeException if the text does not contain a date and time
     */
    public JalaliLocalDateTime parseDateTime(CharSequence text) {
        TemporalAccessor parsed = formatter.parse(ObjectUtils.requireNonNull(text, TEXT_MSG_EXCEPTION));
        return JalaliLocalDateTime.from(parsed);
    }

    /**
     * Parses text to a {@link LocalTime}.
     *
     * <p>The formatter pattern must provide the time fields required by
     * {@code LocalTime}, such as hour and minute.
     *
     * @param text the text to parse
     * @return the parsed local time
     * @throws DateTimeException if the text does not contain a resolvable time
     */
    public LocalTime parseTime(CharSequence text) {
        return formatter.parse(ObjectUtils.requireNonNull(text, TEXT_MSG_EXCEPTION), LocalTime::from);
    }

    /**
     * Parses text to a {@link JalaliYear}.
     *
     * @param text the text to parse
     * @return the parsed Jalali year
     * @throws DateTimeException if the text does not contain a resolvable year
     */
    public JalaliYear parseYear(CharSequence text) {
        return formatter.parse(ObjectUtils.requireNonNull(text, TEXT_MSG_EXCEPTION), JalaliYear::from);
    }

    /**
     * Returns a copy with a different locale.
     *
     * <p>The localized month/day/era text and default numeric symbols are
     * rebuilt for the supplied locale. A decimal style that was set explicitly
     * with {@link #withDecimalStyle(DecimalStyle)} is retained.
     *
     * @param newLocale the new locale
     * @return the new formatter
     */
    public JalaliDateTimeFormatter withLocale(Locale newLocale) {
        ObjectUtils.requireNonNull(newLocale, LOCAL_MSG_EXCEPTION);
        if (locale.equals(newLocale)) return this;

        DecimalStyle newDecimalStyle = decimalStyleOverridden ? decimalStyle : DecimalStyle.of(newLocale);

        return new JalaliDateTimeFormatter(
                patternSource, newLocale, resolverStyle, newDecimalStyle, decimalStyleOverridden, zone);
    }

    /**
     * Returns a copy with a different resolver style.
     *
     * @param newResolverStyle the new resolver style
     * @return the new formatter
     */
    public JalaliDateTimeFormatter withResolverStyle(ResolverStyle newResolverStyle) {
        ObjectUtils.requireNonNull(newResolverStyle, "The resolver style cannot be null");
        if (resolverStyle == newResolverStyle) return this;

        return new JalaliDateTimeFormatter(
                patternSource, locale, newResolverStyle, decimalStyle, decimalStyleOverridden, zone);
    }

    /**
     * Returns a copy with a different decimal style.
     *
     * @param newDecimalStyle the new decimal style
     * @return the new formatter
     */
    public JalaliDateTimeFormatter withDecimalStyle(DecimalStyle newDecimalStyle) {
        ObjectUtils.requireNonNull(newDecimalStyle, "The decimal style cannot be null");
        if (decimalStyleOverridden && decimalStyle.equals(newDecimalStyle)) return this;

        return new JalaliDateTimeFormatter(patternSource, locale, resolverStyle, newDecimalStyle, true, zone);
    }

    /**
     * Returns a copy with a different time-zone used for formatting zonal fields.
     *
     * @param newZone the zone to use, or null to remove the override
     * @return the new formatter
     */
    public JalaliDateTimeFormatter withZone(ZoneId newZone) {
        if (Objects.equals(zone, newZone)) return this;
        return new JalaliDateTimeFormatter(
                patternSource, locale, resolverStyle, decimalStyle, decimalStyleOverridden, newZone);
    }

    /**
     * Gets the chronology used by this formatter.
     *
     * @return {@link JalaliChronology#INSTANCE}
     */
    public Chronology getChronology() {
        return JalaliChronology.INSTANCE;
    }

    /**
     * Gets the pattern used by this formatter.
     *
     * @return the pattern
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Gets the locale used by this formatter.
     *
     * @return the locale
     */
    public Locale getLocale() {
        return locale;
    }

    /**
     * Gets the resolver style used during parsing.
     *
     * @return the resolver style
     */
    public ResolverStyle getResolverStyle() {
        return resolverStyle;
    }

    /**
     * Gets the decimal style used for numeric fields.
     *
     * @return the decimal style
     */
    public DecimalStyle getDecimalStyle() {
        return decimalStyle;
    }

    /**
     * Gets the zone override, or null if no override is configured.
     *
     * @return the zone override
     */
    public ZoneId getZone() {
        return zone;
    }

    /**
     * Gets the underlying {@link DateTimeFormatter}.
     *
     * @return the immutable JDK formatter configured with Jalali chronology
     */
    public DateTimeFormatter toFormatter() {
        return formatter;
    }

    @Override
    public String toString() {
        return "JalaliDateTimeFormatter[pattern=" + pattern +
                ", locale=" + locale +
                ", resolverStyle=" + resolverStyle + ']';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliDateTimeFormatter other)) return false;
        return Objects.equals(pattern, other.pattern)
                && locale.equals(other.locale)
                && resolverStyle == other.resolverStyle
                && decimalStyle.equals(other.decimalStyle)
                && decimalStyleOverridden == other.decimalStyleOverridden
                && Objects.equals(zone, other.zone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pattern, locale, resolverStyle, decimalStyle, decimalStyleOverridden, zone);
    }

    private static final class Patterns {

        private static final String LONG_DATE = "d MMMM yyyy";
        private static final String TIME = "HH:mm:ss";

        private Patterns() {
            throw new UnsupportedOperationException("This class cannot be instantiated");
        }
    }
}
