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

package ir.artanpg.commons.utils;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.JalaliLocalDateTime;
import ir.artanpg.commons.utils.time.JalaliPeriod;
import ir.artanpg.commons.utils.time.JalaliZonedDateTime;
import ir.artanpg.commons.utils.time.format.JalaliDateTimeFormatter;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static ir.artanpg.commons.utils.ObjectUtils.defaultIfNull;
import static ir.artanpg.commons.utils.StringUtils.hasText;
import static java.time.format.DateTimeFormatter.ofPattern;

/**
 * Provides utility methods for formatting, parsing and converting dates and
 * times.
 *
 * @author Mohammad Yazdian
 */
public final class DateUtils {

    /**
     * The {@code yyyy-MM-dd} date pattern.
     */
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * The {@code yyyy-MM-dd HH:mm:ss} date-time pattern.
     */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * The {@code yyyy-MM-dd'T'HH:mm:ss} date-time pattern.
     */
    public static final String ISO_DATE_TIME_PATTERN = "yyyy-MM-dd'T'HH:mm:ss";

    /**
     * The {@code yyyy-MM-dd'T'HH:mm:ss.SSSSSS} date-time pattern with
     * microsecond precision.
     */
    public static final String ISO_DATE_TIME_WITH_MS_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS";

    /**
     * The {@code HH:mm:ss} time pattern.
     */
    public static final String TIME_PATTERN = "HH:mm:ss";

    /**
     * The {@code HH:mm:ss.SSSSSS} time pattern with microsecond precision.
     */
    public static final String TIME_WITH_MS_PATTERN = "HH:mm:ss.SSSSSS";

    /**
     * Number of milliseconds in a standard second.
     */
    public static final long MILLIS_PER_SECOND = 1_000;

    /**
     * Number of milliseconds in a standard minute.
     */
    public static final long MILLIS_PER_MINUTE = 60 * MILLIS_PER_SECOND;

    /**
     * Number of milliseconds in a standard hour.
     */
    public static final long MILLIS_PER_HOUR = 60 * MILLIS_PER_MINUTE;

    /**
     * Number of milliseconds in a standard day.
     */
    public static final long MILLIS_PER_DAY = 24 * MILLIS_PER_HOUR;

    /**
     * Private constructor to prevent instantiation of this utility class.
     *
     * @throws UnsupportedOperationException if an attempt is made to instantiate this class
     */
    private DateUtils() {
        throw new UnsupportedOperationException("This class cannot be instantiated");
    }

    /**
     * Collects all dates in the inclusive range between the given dates.
     *
     * <p>If either date is {@code null} or {@code startInclusive} is after
     * {@code endInclusive}, an empty list is returned.
     *
     * @param startInclusive the first date, inclusive
     * @param endInclusive   the last date, inclusive
     * @return an unmodifiable list of dates from {@code startInclusive} to
     *         {@code endInclusive}
     */
    public static List<LocalDate> datesBetween(LocalDate startInclusive, LocalDate endInclusive) {
        if (startInclusive == null || endInclusive == null || startInclusive.isAfter(endInclusive)) return List.of();

        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = startInclusive;

        while (!current.isAfter(endInclusive)) {
            dates.add(current);
            current = current.plusDays(1);
        }

        return List.copyOf(dates);
    }

    /**
     * Collects all Jalali dates in the inclusive range between the given dates.
     *
     * <p>If either date is {@code null} or {@code startInclusive} is after
     * {@code endInclusive}, an empty list is returned.
     *
     * @param startInclusive the first Jalali date, inclusive
     * @param endInclusive   the last Jalali date, inclusive
     * @return an unmodifiable list of Jalali dates from {@code startInclusive}
     *         to {@code endInclusive}
     */
    public static List<JalaliLocalDate> datesBetween(JalaliLocalDate startInclusive, JalaliLocalDate endInclusive) {
        if (startInclusive == null || endInclusive == null || startInclusive.isAfter(endInclusive)) return List.of();

        List<JalaliLocalDate> dates = new ArrayList<>();
        JalaliLocalDate current = startInclusive;

        while (!current.isAfter(endInclusive)) {
            dates.add(current);
            current = current.plusDays(1);
        }

        return List.copyOf(dates);
    }

    /**
     * Computes the number of whole days between the given dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start date, inclusive
     * @param endExclusive   the end date, exclusive
     * @return the number of days between the dates, or {@code 0} if either date is {@code null}
     */
    public static long daysBetween(LocalDate startInclusive, LocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return 0L;
        return ChronoUnit.DAYS.between(startInclusive, endExclusive);
    }

    /**
     * Computes the number of whole days between the given Jalali dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start Jalali date, inclusive
     * @param endExclusive   the end Jalali date, exclusive
     * @return the number of days between the dates, or {@code 0} if either date is {@code null}
     */
    public static long daysBetween(JalaliLocalDate startInclusive, JalaliLocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return 0L;
        return ChronoUnit.DAYS.between(startInclusive, endExclusive);
    }

    /**
     * Computes the duration between the given instants.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start instant, inclusive
     * @param endExclusive   the end instant, exclusive
     * @return the duration between the instants, or {@link Duration#ZERO} if
     *         either instant is {@code null}
     */
    public static Duration durationBetween(Instant startInclusive, Instant endExclusive) {
        if (startInclusive == null || endExclusive == null) return Duration.ZERO;
        return Duration.between(startInclusive, endExclusive);
    }

    /**
     * Computes the duration between the given dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start date, inclusive
     * @param endExclusive   the end date, exclusive
     * @return the duration between the dates, or {@link Duration#ZERO} if
     *         either date is {@code null}
     */
    public static Duration durationBetween(Date startInclusive, Date endExclusive) {
        if (startInclusive == null || endExclusive == null) return Duration.ZERO;
        return durationBetween(startInclusive.toInstant(), endExclusive.toInstant());
    }

    /**
     * Computes the duration between the given date-times.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start date-time, inclusive
     * @param endExclusive   the end date-time, exclusive
     * @return the duration between the date-times, or {@link Duration#ZERO} if
     *         either date-time is {@code null}
     */
    public static Duration durationBetween(LocalDateTime startInclusive, LocalDateTime endExclusive) {
        if (startInclusive == null || endExclusive == null) return Duration.ZERO;
        return Duration.between(startInclusive.toInstant(ZoneOffset.UTC), endExclusive.toInstant(ZoneOffset.UTC));
    }

    /**
     * Computes the duration between the given times.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start time, inclusive
     * @param endExclusive   the end time, exclusive
     * @return the duration between the times, or {@link Duration#ZERO} if
     *         either time is {@code null}
     */
    public static Duration durationBetween(LocalTime startInclusive, LocalTime endExclusive) {
        if (startInclusive == null || endExclusive == null) return Duration.ZERO;
        return Duration.between(
                startInclusive.atDate(LocalDate.EPOCH).toInstant(ZoneOffset.UTC),
                endExclusive.atDate(LocalDate.EPOCH).toInstant(ZoneOffset.UTC));
    }

    /**
     * Computes the duration between the given Jalali date-times.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start Jalali date-time, inclusive
     * @param endExclusive   the end Jalali date-time, exclusive
     * @return the duration between the date-times, or {@link Duration#ZERO} if
     *         either date-time is {@code null}
     */
    public static Duration durationBetween(JalaliLocalDateTime startInclusive, JalaliLocalDateTime endExclusive) {
        if (startInclusive == null || endExclusive == null) return Duration.ZERO;
        return Duration.between(startInclusive.toInstant(ZoneOffset.UTC), endExclusive.toInstant(ZoneOffset.UTC));
    }

    /**
     * Computes the end of the given day, i.e. {@code 23:59:59.999999999}.
     *
     * @param date the date whose end is requested
     * @return the end of the day, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDateTime endOfDay(LocalDate date) {
        return (date == null) ? null : date.atTime(LocalTime.MAX);
    }

    /**
     * Computes the end of the given Jalali day, i.e. {@code 23:59:59.999999999}.
     *
     * @param date the Jalali date whose end is requested
     * @return the end of the day, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDateTime endOfDay(JalaliLocalDate date) {
        return (date == null) ? null : date.atTime(LocalTime.MAX);
    }

    /**
     * Computes the end of the month containing the given date, i.e. the last
     * day at {@code 23:59:59.999999999}.
     *
     * @param date the date to inspect
     * @return the end of the month, or {@code null} if {@code date} is
     *         {@code null}
     */
    public static LocalDateTime endOfMonth(LocalDate date) {
        LocalDate lastDay = lastDayOfMonth(date);
        return (lastDay == null) ? null : lastDay.atTime(LocalTime.MAX);
    }

    /**
     * Computes the end of the Jalali month containing the given date, i.e. the
     * last day at {@code 23:59:59.999999999}.
     *
     * @param date the Jalali date to inspect
     * @return the end of the month, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDateTime endOfMonth(JalaliLocalDate date) {
        JalaliLocalDate lastDay = lastDayOfMonth(date);
        return (lastDay == null) ? null : lastDay.atTime(LocalTime.MAX);
    }

    /**
     * Finds the first day of the month containing the given date.
     *
     * @param date the date to inspect
     * @return the first day of the month, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDate firstDayOfMonth(LocalDate date) {
        return (date == null) ? null : date.withDayOfMonth(1);
    }

    /**
     * Finds the first day of the Jalali month containing the given date.
     *
     * @param date the Jalali date to inspect
     * @return the first day of the month, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDate firstDayOfMonth(JalaliLocalDate date) {
        return (date == null) ? null : date.withDayOfMonth(1);
    }

    /**
     * Finds the first day of the year containing the given date.
     *
     * @param date the date to inspect
     * @return the first day of the year, or {@code null} if {@code date} is
     *         {@code null}
     */
    public static LocalDate firstDayOfYear(LocalDate date) {
        return (date == null) ? null : date.withDayOfYear(1);
    }

    /**
     * Finds the first day of the Jalali year containing the given date.
     *
     * @param date the Jalali date to inspect
     * @return the first day of the year, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDate firstDayOfYear(JalaliLocalDate date) {
        return (date == null) ? null : date.withDayOfYear(1);
    }

    /**
     * Formats the given {@link Date} using the
     * {@link #ISO_DATE_TIME_PATTERN} pattern in UTC.
     *
     * @param date the date to format
     * @return the formatted date-time string, or {@code null} if {@code date}
     *         is {@code null}
     */
    public static String format(Date date) {
        return format(date, ISO_DATE_TIME_PATTERN);
    }

    /**
     * Formats the given {@link Date} using the given pattern in UTC.
     *
     * <p>If {@code pattern} is {@code null} or {@code blank},
     * {@link #ISO_DATE_TIME_PATTERN} is used instead.
     *
     * @param date    the date to format
     * @param pattern the date-time pattern to use
     * @return the formatted date-time string, or {@code null} if {@code date}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(Date date, String pattern) {
        return format(date, pattern, ZoneOffset.UTC);
    }

    /**
     * Formats the given {@link Date} using the given pattern in the given time
     * zone.
     *
     * <p>If {@code pattern} is {@code null} or {@code blank},
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code zoneId}
     * is {@code null}, UTC is used.
     *
     * @param date    the date to format
     * @param pattern the date-time pattern to use
     * @param zoneId  the time zone to format in
     * @return the formatted date-time string, or {@code null} if {@code date}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(Date date, String pattern, ZoneId zoneId) {
        if (date == null) return null;
        return format(date.toInstant(), pattern, resolveUtcZone(zoneId));
    }

    /**
     * Formats the given {@link Date} using the given pattern and locale in UTC.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code locale}
     * is {@code null}, the default locale is used.
     *
     * @param date    the date to format
     * @param pattern the date-time pattern to use
     * @param locale  the locale to use
     * @return the formatted date-time string, or {@code null} if {@code date}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(Date date, String pattern, Locale locale) {
        return format(date, pattern, ZoneOffset.UTC, locale);
    }

    /**
     * Formats the given {@link Date} using the given pattern, time zone and
     * locale.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code zoneId}
     * is {@code null}, UTC is used. If {@code locale} is {@code null}, the
     * default locale is used.
     *
     * @param date    the date to format
     * @param pattern the date-time pattern to use
     * @param zoneId  the time zone to format in
     * @param locale  the locale to use
     * @return the formatted date-time string, or {@code null} if {@code date}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(Date date, String pattern, ZoneId zoneId, Locale locale) {
        if (date == null) return null;
        return format(date.toInstant(), pattern, resolveUtcZone(zoneId), locale);
    }

    /**
     * Formats the given {@link TemporalAccessor} using the given pattern in the
     * system default time zone.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. The time zone only
     * affects temporal that carry an instant, such as {@link Instant}.
     *
     * @param temporalAccessor the temporal to format
     * @param pattern          the date-time pattern to use
     * @return the formatted string, or {@code null} if {@code temporalAccessor}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(TemporalAccessor temporalAccessor, String pattern) {
        return format(temporalAccessor, pattern, ZoneId.systemDefault());
    }

    /**
     * Formats the given {@link TemporalAccessor} using the given pattern in the
     * given time zone.
     *
     * <p>If {@code pattern} is {@code null} or {@code blank},
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code zoneId}
     * is {@code null}, the system default time zone is used.
     *
     * @param temporalAccessor the temporal to format
     * @param pattern          the date-time pattern to use
     * @param zoneId           the time zone to format in
     * @return the formatted string, or {@code null} if {@code temporalAccessor}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(TemporalAccessor temporalAccessor, String pattern, ZoneId zoneId) {
        if (temporalAccessor == null) return null;
        DateTimeFormatter formatter = createFormatter(pattern, zoneId);
        return formatter.format(temporalAccessor);
    }

    /**
     * Formats the given {@link TemporalAccessor} using the given pattern and
     * locale in the system default time zone.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code locale}
     * is {@code null}, the default locale is used.
     *
     * @param temporalAccessor the temporal to format
     * @param pattern          the date-time pattern to use
     * @param locale           the locale to use
     * @return the formatted string, or {@code null} if {@code temporalAccessor}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(TemporalAccessor temporalAccessor, String pattern, Locale locale) {
        return format(temporalAccessor, pattern, ZoneId.systemDefault(), locale);
    }

    /**
     * Formats the given {@link TemporalAccessor} using the given pattern, time
     * zone and locale.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code zoneId}
     * is {@code null}, the system default time zone is used. If {@code locale}
     * is {@code null}, the default locale is used.
     *
     * @param temporalAccessor the temporal to format
     * @param pattern          the date-time pattern to use
     * @param zoneId           the time zone to format in
     * @param locale           the locale to use
     * @return the formatted string, or {@code null} if {@code temporalAccessor}
     *         is {@code null}
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static String format(TemporalAccessor temporalAccessor, String pattern, ZoneId zoneId, Locale locale) {
        if (temporalAccessor == null) return null;
        DateTimeFormatter formatter = createFormatter(pattern, zoneId, locale);
        return formatter.format(temporalAccessor);
    }

    /**
     * Formats the given {@link LocalDate} using the
     * {@link #DATE_PATTERN} pattern.
     *
     * @param date the date to format
     * @return the formatted date string, or {@code null} if {@code date}
     *         is {@code null}
     */
    public static String format(LocalDate date) {
        return format(date, DATE_PATTERN);
    }

    /**
     * Formats the given {@link LocalDateTime} using the
     * {@link #ISO_DATE_TIME_PATTERN} pattern.
     *
     * @param dateTime the date-time to format
     * @return the formatted date-time string, or {@code null} if {@code dateTime}
     *         is {@code null}
     */
    public static String format(LocalDateTime dateTime) {
        return format(dateTime, ISO_DATE_TIME_PATTERN);
    }

    /**
     * Formats the given {@link LocalTime} using the
     * {@link #TIME_PATTERN} pattern.
     *
     * @param time the time to format
     * @return the formatted time string, or {@code null} if {@code time}
     *         is {@code null}
     */
    public static String format(LocalTime time) {
        return format(time, TIME_PATTERN);
    }

    /**
     * Formats the given {@link JalaliLocalDate} using the
     * {@link #DATE_PATTERN} pattern.
     *
     * @param date the Jalali date to format
     * @return the formatted date string, or {@code null} if {@code date} is {@code null}
     */
    public static String format(JalaliLocalDate date) {
        return format(date, DATE_PATTERN);
    }

    /**
     * Formats the given {@link JalaliLocalDate} using the given pattern.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_PATTERN} is used instead.
     *
     * @param date    the Jalali date to format
     * @param pattern the Jalali date pattern to use
     * @return the formatted date string, or {@code null} if {@code date} is {@code null}
     * @throws DateTimeException if {@code pattern} is not a valid pattern
     */
    public static String format(JalaliLocalDate date, String pattern) {
        return format(date, pattern, (Locale) null);
    }

    /**
     * Formats the given {@link JalaliLocalDate} using the given pattern and
     * locale.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_PATTERN} is used instead. If {@code locale} is
     * {@code null}, the default locale is used.
     *
     * @param date    the Jalali date to format
     * @param pattern the Jalali date pattern to use
     * @param locale  the locale to use
     * @return the formatted date string, or {@code null} if {@code date} is {@code null}
     * @throws DateTimeException if {@code pattern} is not a valid pattern
     */
    public static String format(JalaliLocalDate date, String pattern, Locale locale) {
        if (date == null) return null;
        return createJalaliFormatter(resolvePattern(pattern, DATE_PATTERN), locale).format(date);
    }

    /**
     * Formats the given {@link JalaliLocalDateTime} using the
     * {@link #DATE_TIME_PATTERN} pattern.
     *
     * @param dateTime the Jalali date-time to format
     * @return the formatted date-time string, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static String format(JalaliLocalDateTime dateTime) {
        return format(dateTime, DATE_TIME_PATTERN);
    }

    /**
     * Formats the given {@link JalaliLocalDateTime} using the given pattern.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead.
     *
     * @param dateTime the Jalali date-time to format
     * @param pattern  the Jalali date-time pattern to use
     * @return the formatted date-time string, or {@code null} if
     *         {@code dateTime} is {@code null}
     * @throws DateTimeException if {@code pattern} is not a valid pattern
     */
    public static String format(JalaliLocalDateTime dateTime, String pattern) {
        return format(dateTime, pattern, (Locale) null);
    }

    /**
     * Formats the given {@link JalaliLocalDateTime} using the given pattern and
     * locale.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead. If {@code locale} is
     * {@code null}, the default locale is used.
     *
     * @param dateTime the Jalali date-time to format
     * @param pattern  the Jalali date-time pattern to use
     * @param locale   the locale to use
     * @return the formatted date-time string, or {@code null} if
     *         {@code dateTime} is {@code null}
     * @throws DateTimeException if {@code pattern} is not a valid pattern
     */
    public static String format(JalaliLocalDateTime dateTime, String pattern, Locale locale) {
        if (dateTime == null) return null;
        return createJalaliFormatter(resolvePattern(pattern, DATE_TIME_PATTERN), locale).format(dateTime);
    }

    /**
     * Formats the given {@link JalaliZonedDateTime} using the
     * {@link #DATE_TIME_PATTERN} pattern.
     *
     * @param dateTime the Jalali zoned date-time to format
     * @return the formatted date-time string, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static String format(JalaliZonedDateTime dateTime) {
        return format(dateTime, DATE_TIME_PATTERN);
    }

    /**
     * Formats the given {@link JalaliZonedDateTime} using the given pattern.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead.
     *
     * @param dateTime the Jalali zoned date-time to format
     * @param pattern  the Jalali date-time pattern to use
     * @return the formatted date-time string, or {@code null} if
     *         {@code dateTime} is {@code null}
     * @throws DateTimeException if {@code pattern} is not a valid pattern
     */
    public static String format(JalaliZonedDateTime dateTime, String pattern) {
        return format(dateTime, pattern, (Locale) null);
    }

    /**
     * Formats the given {@link JalaliZonedDateTime} using the given pattern and
     * locale.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead. If {@code locale} is
     * {@code null}, the default locale is used.
     *
     * @param dateTime the Jalali zoned date-time to format
     * @param pattern  the Jalali date-time pattern to use
     * @param locale   the locale to use
     * @return the formatted date-time string, or {@code null} if
     *         {@code dateTime} is {@code null}
     * @throws DateTimeException if {@code pattern} is not a valid pattern
     */
    public static String format(JalaliZonedDateTime dateTime, String pattern, Locale locale) {
        if (dateTime == null) return null;
        return createJalaliFormatter(resolvePattern(pattern, DATE_TIME_PATTERN), locale).format(dateTime);
    }

    /**
     * Checks whether the given dates represent the same calendar day.
     *
     * @param date1 the first date
     * @param date2 the second date
     * @return {@code true} if both dates are non-null and equal, otherwise {@code false}
     */
    public static boolean isSameDay(LocalDate date1, LocalDate date2) {
        if (date1 == null || date2 == null) return false;
        return date1.isEqual(date2);
    }

    /**
     * Checks whether the given date-times fall on the same calendar day.
     *
     * @param dateTime1 the first date-time
     * @param dateTime2 the second date-time
     * @return {@code true} if both date-times are non-null and fall on the
     *         same day, otherwise {@code false}
     */
    public static boolean isSameDay(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        if (dateTime1 == null || dateTime2 == null) return false;
        return dateTime1.toLocalDate().isEqual(dateTime2.toLocalDate());
    }

    /**
     * Checks whether the given zoned date-times fall on the same calendar day.
     *
     * <p>Each date-time is evaluated in its own time zone.
     *
     * @param dateTime1 the first zoned date-time
     * @param dateTime2 the second zoned date-time
     * @return {@code true} if both zoned date-times are non-null and fall on
     *         the same day, otherwise {@code false}
     */
    public static boolean isSameDay(ZonedDateTime dateTime1, ZonedDateTime dateTime2) {
        if (dateTime1 == null || dateTime2 == null) return false;
        return dateTime1.toLocalDate().isEqual(dateTime2.toLocalDate());
    }

    /**
     * Checks whether the given instants fall on the same calendar day in UTC.
     *
     * @param instant1 the first instant
     * @param instant2 the second instant
     * @return {@code true} if both instants are non-null and fall on the same
     *         day, otherwise {@code false}
     */
    public static boolean isSameDay(Instant instant1, Instant instant2) {
        if (instant1 == null || instant2 == null) return false;
        return isSameDay(toLocalDate(instant1), toLocalDate(instant2));
    }

    /**
     * Checks whether the given {@link Date} values fall on the same calendar
     * day in UTC.
     *
     * @param date1 the first date
     * @param date2 the second date
     * @return {@code true} if both dates are non-null and fall on the same
     *         day, otherwise {@code false}
     */
    public static boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) return false;
        return isSameDay(toLocalDate(date1), toLocalDate(date2));
    }

    /**
     * Checks whether the given Jalali dates represent the same calendar day.
     *
     * @param date1 the first Jalali date
     * @param date2 the second Jalali date
     * @return {@code true} if both dates are non-null and equal, otherwise {@code false}
     */
    public static boolean isSameDay(JalaliLocalDate date1, JalaliLocalDate date2) {
        if (date1 == null || date2 == null) return false;
        return date1.isEqual(date2);
    }

    /**
     * Checks whether the given Jalali date-times fall on the same calendar day.
     *
     * @param dateTime1 the first Jalali date-time
     * @param dateTime2 the second Jalali date-time
     * @return {@code true} if both Jalali date-times are non-null and fall on
     *         the same day, otherwise {@code false}
     */
    public static boolean isSameDay(JalaliLocalDateTime dateTime1, JalaliLocalDateTime dateTime2) {
        if (dateTime1 == null || dateTime2 == null) return false;
        return dateTime1.toLocalDate().isEqual(dateTime2.toLocalDate());
    }

    /**
     * Checks whether the given Jalali zoned date-times fall on the same
     * calendar day.
     *
     * <p>Each date-time is evaluated in its own time zone.
     *
     * @param dateTime1 the first Jalali zoned date-time
     * @param dateTime2 the second Jalali zoned date-time
     * @return {@code true} if both Jalali zoned date-times are non-null and
     *         fall on the same day, otherwise {@code false}
     */
    public static boolean isSameDay(JalaliZonedDateTime dateTime1, JalaliZonedDateTime dateTime2) {
        if (dateTime1 == null || dateTime2 == null) return false;
        return dateTime1.toLocalDateTime().toLocalDate().isEqual(dateTime2.toLocalDateTime().toLocalDate());
    }

    /**
     * Finds the last day of the month containing the given date.
     *
     * @param date the date to inspect
     * @return the last day of the month, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDate lastDayOfMonth(LocalDate date) {
        return (date == null) ? null : date.withDayOfMonth(date.lengthOfMonth());
    }

    /**
     * Finds the last day of the Jalali month containing the given date.
     *
     * @param date the Jalali date to inspect
     * @return the last day of the month, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDate lastDayOfMonth(JalaliLocalDate date) {
        return (date == null) ? null : date.withDayOfMonth(date.lengthOfMonth());
    }

    /**
     * Finds the last day of the year containing the given date.
     *
     * @param date the date to inspect
     * @return the last day of the year, or {@code null} if {@code date} is
     *         {@code null}
     */
    public static LocalDate lastDayOfYear(LocalDate date) {
        return (date == null) ? null : date.withDayOfYear(date.lengthOfYear());
    }

    /**
     * Finds the last day of the Jalali year containing the given date.
     *
     * @param date the Jalali date to inspect
     * @return the last day of the year, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDate lastDayOfYear(JalaliLocalDate date) {
        return (date == null) ? null : date.withDayOfYear(date.lengthOfYear());
    }

    /**
     * Computes the number of whole months between the given dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start date, inclusive
     * @param endExclusive   the end date, exclusive
     * @return the number of months between the dates, or {@code 0} if either
     *         date is {@code null}
     */
    public static long monthsBetween(LocalDate startInclusive, LocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return 0L;
        return ChronoUnit.MONTHS.between(startInclusive, endExclusive);
    }

    /**
     * Computes the number of whole Jalali months between the given dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start Jalali date, inclusive
     * @param endExclusive   the end Jalali date, exclusive
     * @return the number of months between the dates, or {@code 0} if either date is {@code null}
     */
    public static long monthsBetween(JalaliLocalDate startInclusive, JalaliLocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return 0L;
        return ChronoUnit.MONTHS.between(startInclusive, endExclusive);
    }

    /**
     * Parses the given date string using the given pattern in the system
     * default time zone.
     *
     * <p>If {@code pattern} is {@code null} or {@code blank},
     * {@link #ISO_DATE_TIME_PATTERN} is used instead.
     *
     * @param dateAsString the string to parse or blank
     * @param pattern      the date-time pattern to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static TemporalAccessor parse(String dateAsString, String pattern) {
        return parse(dateAsString, ZoneId.systemDefault(), pattern);
    }

    /**
     * Parses the given date string using the given pattern in the given time
     * zone.
     *
     * <p>If {@code pattern} is {@code null} or {@code blank},
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code zoneId} is
     * {@code null}, the system default time zone is used.
     *
     * @param dateAsString the string to parse
     * @param zoneId       the time zone to parse in
     * @param pattern      the date-time pattern to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static TemporalAccessor parse(String dateAsString, ZoneId zoneId, String pattern) {
        if (!hasText(dateAsString)) return null;
        DateTimeFormatter formatter = createFormatter(pattern, zoneId);
        return formatter.parse(dateAsString);
    }

    /**
     * Parses the given date string using the given pattern and locale in the
     * system default time zone.
     *
     * <p>If {@code pattern} is {@code null} or {@code blank},
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code locale} is
     * {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static TemporalAccessor parse(String dateAsString, String pattern, Locale locale) {
        return parse(dateAsString, ZoneId.systemDefault(), pattern, locale);
    }

    /**
     * Parses the given date string using the given pattern, time zone and
     * locale.
     *
     * <p>If {@code pattern} is {@code null} or {@code blank},
     * {@link #ISO_DATE_TIME_PATTERN} is used instead. If {@code zoneId} is
     * {@code null}, the system default time zone is used. If {@code locale} is
     * {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param zoneId       the time zone to parse in
     * @param pattern      the date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static TemporalAccessor parse(String dateAsString, ZoneId zoneId, String pattern, Locale locale) {
        if (!hasText(dateAsString)) return null;
        DateTimeFormatter formatter = createFormatter(pattern, zoneId, locale);
        return formatter.parse(dateAsString);
    }

    /**
     * Parses the given Jalali date string using the given pattern in the system
     * default time zone.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static TemporalAccessor parseJalali(String dateAsString, String pattern) {
        return parseJalali(dateAsString, ZoneId.systemDefault(), pattern);
    }

    /**
     * Parses the given Jalali date string using the given pattern in the given
     * time zone.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead. If {@code zoneId} is
     * {@code null}, the system default time zone is used.
     *
     * @param dateAsString the string to parse
     * @param zoneId       the time zone to parse in
     * @param pattern      the Jalali date-time pattern to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static TemporalAccessor parseJalali(String dateAsString, ZoneId zoneId, String pattern) {
        return parseJalali(dateAsString, zoneId, pattern, null);
    }

    /**
     * Parses the given Jalali date string using the given pattern and locale in
     * the system default time zone.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead. If {@code locale} is
     * {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static TemporalAccessor parseJalali(String dateAsString, String pattern, Locale locale) {
        return parseJalali(dateAsString, ZoneId.systemDefault(), pattern, locale);
    }

    /**
     * Parses the given Jalali date string using the given pattern, time zone
     * and locale.
     *
     * <p>If {@code pattern} is {@code null} or blank,
     * {@link #DATE_TIME_PATTERN} is used instead. If {@code zoneId} is
     * {@code null}, the system default time zone is used. If {@code locale} is
     * {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param zoneId       the time zone to parse in
     * @param pattern      the Jalali date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed temporal, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static TemporalAccessor parseJalali(String dateAsString, ZoneId zoneId, String pattern, Locale locale) {
        if (!hasText(dateAsString)) return null;
        return createJalaliFormatter(resolvePattern(pattern, DATE_TIME_PATTERN), zoneId, locale)
                .parse(dateAsString);
    }

    /**
     * Parses the given Jalali date-time string into a {@link Date} using the
     * {@link #DATE_TIME_PATTERN} pattern in the system default time zone.
     *
     * @param dateAsString the string to parse
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed
     */
    public static Date parseJalaliToDate(String dateAsString) {
        return parseJalaliToDate(dateAsString, DATE_TIME_PATTERN);
    }

    /**
     * Parses the given Jalali date-time string into a {@link Date} using the
     * given pattern in the system default time zone.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Date parseJalaliToDate(String dateAsString, String pattern) {
        return parseJalaliToDate(dateAsString, pattern, ZoneId.systemDefault());
    }

    /**
     * Parses the given Jalali date-time string into a {@link Date} using the
     * given pattern in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Date parseJalaliToDate(String dateAsString, String pattern, ZoneId zoneId) {
        return parseJalaliToDate(dateAsString, pattern, zoneId, null);
    }

    /**
     * Parses the given Jalali date-time string into a {@link Date} using the
     * given pattern and locale in the system default time zone.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Date parseJalaliToDate(String dateAsString, String pattern, Locale locale) {
        return parseJalaliToDate(dateAsString, pattern, ZoneId.systemDefault(), locale);
    }

    /**
     * Parses the given Jalali date-time string into a {@link Date} using the
     * given pattern, time zone and locale.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used. If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @param locale       the locale to use
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Date parseJalaliToDate(String dateAsString, String pattern, ZoneId zoneId, Locale locale) {
        Instant instant = parseJalaliToInstant(dateAsString, pattern, zoneId, locale);
        return (instant == null) ? null : Date.from(instant);
    }

    /**
     * Parses the given Jalali date-time string into an {@link Instant} using
     * the {@link #DATE_TIME_PATTERN} pattern in the system default time
     * zone.
     *
     * @param dateAsString the string to parse
     * @return the parsed instant, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed
     */
    public static Instant parseJalaliToInstant(String dateAsString) {
        return parseJalaliToInstant(dateAsString, DATE_TIME_PATTERN);
    }

    /**
     * Parses the given Jalali date-time string into an {@link Instant} using
     * the given pattern in the system default time zone.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @return the parsed instant, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Instant parseJalaliToInstant(String dateAsString, String pattern) {
        return parseJalaliToInstant(dateAsString, pattern, ZoneId.systemDefault());
    }

    /**
     * Parses the given Jalali date-time string into an {@link Instant} using
     * the given pattern in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @return the parsed instant, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Instant parseJalaliToInstant(String dateAsString, String pattern, ZoneId zoneId) {
        return parseJalaliToInstant(dateAsString, pattern, zoneId, null);
    }

    /**
     * Parses the given Jalali date-time string into an {@link Instant} using
     * the given pattern and locale in the system default time zone.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed instant, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Instant parseJalaliToInstant(String dateAsString, String pattern, Locale locale) {
        return parseJalaliToInstant(dateAsString, pattern, ZoneId.systemDefault(), locale);
    }

    /**
     * Parses the given Jalali date-time string into an {@link Instant} using
     * the given pattern, time zone and locale.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used. If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @param locale       the locale to use
     * @return the parsed instant, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static Instant parseJalaliToInstant(String dateAsString, String pattern, ZoneId zoneId, Locale locale) {
        JalaliLocalDateTime dateTime = parseToJalaliLocalDateTime(dateAsString, pattern, locale);
        return (dateTime == null) ? null : dateTime.atZone(resolveZone(zoneId)).toInstant();
    }

    /**
     * Parses the given date-time string using the
     * {@link #ISO_DATE_TIME_PATTERN} pattern in the system default time
     * zone.
     *
     * @param dateAsString the string to parse
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or {@code blank}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static Date parseToDate(String dateAsString) {
        return parseToDate(dateAsString, ISO_DATE_TIME_PATTERN);
    }

    /**
     * Parses the given date-time string using the given pattern in the system
     * default time zone.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Date parseToDate(String dateAsString, String pattern) {
        return parseToDate(dateAsString, pattern, ZoneId.systemDefault());
    }

    /**
     * Parses the given date-time string using the given pattern in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Date parseToDate(String dateAsString, String pattern, ZoneId zoneId) {
        Instant instant = parseToInstant(dateAsString, pattern, zoneId);
        return (instant == null) ? null : Date.from(instant);
    }

    /**
     * Parses the given date-time string using the given pattern and locale in
     * the system default time zone.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Date parseToDate(String dateAsString, String pattern, Locale locale) {
        return parseToDate(dateAsString, pattern, ZoneId.systemDefault(), locale);
    }

    /**
     * Parses the given date-time string using the given pattern, time zone and
     * locale.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used. If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @param locale       the locale to use
     * @return the parsed date, or {@code null} if {@code dateAsString} is
     *         {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Date parseToDate(String dateAsString, String pattern, ZoneId zoneId, Locale locale) {
        Instant instant = parseToInstant(dateAsString, pattern, zoneId, locale);
        return (instant == null) ? null : Date.from(instant);
    }

    /**
     * Parses the given date-time string using the
     * {@link #ISO_DATE_TIME_PATTERN} pattern in the system default time
     * zone.
     *
     * @param dateAsString the string to parse
     * @return the parsed instant, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static Instant parseToInstant(String dateAsString) {
        return parseToInstant(dateAsString, ISO_DATE_TIME_PATTERN);
    }

    /**
     * Parses the given date-time string using the given pattern in the system
     * default time zone.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @return the parsed instant, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Instant parseToInstant(String dateAsString, String pattern) {
        return parseToInstant(dateAsString, pattern, ZoneId.systemDefault());
    }

    /**
     * Parses the given date-time string using the given pattern in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @return the parsed instant, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Instant parseToInstant(String dateAsString, String pattern, ZoneId zoneId) {
        TemporalAccessor temporalAccessor = parse(dateAsString, zoneId, pattern);
        return (temporalAccessor == null) ? null : Instant.from(temporalAccessor);
    }

    /**
     * Parses the given date-time string using the given pattern and locale in
     * the system default time zone.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed instant, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Instant parseToInstant(String dateAsString, String pattern, Locale locale) {
        return parseToInstant(dateAsString, pattern, ZoneId.systemDefault(), locale);
    }

    /**
     * Parses the given date-time string using the given pattern, time zone and
     * locale.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used. If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @param locale       the locale to use
     * @return the parsed instant, or {@code null} if {@code dateAsString} is
     *         {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static Instant parseToInstant(String dateAsString, String pattern, ZoneId zoneId, Locale locale) {
        TemporalAccessor temporalAccessor = parse(dateAsString, zoneId, pattern, locale);
        return (temporalAccessor == null) ? null : Instant.from(temporalAccessor);
    }

    /**
     * Parses the given Jalali date string using the
     * {@link #DATE_PATTERN} pattern.
     *
     * @param dateAsString the string to parse
     * @return the parsed Jalali date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed
     */
    public static JalaliLocalDate parseToJalaliLocalDate(String dateAsString) {
        return parseToJalaliLocalDate(dateAsString, DATE_PATTERN);
    }

    /**
     * Parses the given Jalali date string using the given pattern.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date pattern to use
     * @return the parsed Jalali date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliLocalDate parseToJalaliLocalDate(String dateAsString, String pattern) {
        return parseToJalaliLocalDate(dateAsString, pattern, null);
    }

    /**
     * Parses the given Jalali date string using the given pattern and locale.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date pattern to use
     * @param locale       the locale to use
     * @return the parsed Jalali date, or {@code null} if {@code dateAsString} is
     *         {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliLocalDate parseToJalaliLocalDate(String dateAsString, String pattern, Locale locale) {
        TemporalAccessor temporalAccessor = parseJalali(dateAsString, pattern, locale);
        return (temporalAccessor == null) ? null : JalaliLocalDate.from(temporalAccessor);
    }

    /**
     * Parses the given Jalali date-time string using the
     * {@link #DATE_TIME_PATTERN} pattern.
     *
     * @param dateAsString the string to parse
     * @return the parsed Jalali date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed
     */
    public static JalaliLocalDateTime parseToJalaliLocalDateTime(String dateAsString) {
        return parseToJalaliLocalDateTime(dateAsString, DATE_TIME_PATTERN);
    }

    /**
     * Parses the given Jalali date-time string using the given pattern.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @return the parsed Jalali date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliLocalDateTime parseToJalaliLocalDateTime(String dateAsString, String pattern) {
        return parseToJalaliLocalDateTime(dateAsString, pattern, null);
    }

    /**
     * Parses the given Jalali date-time string using the given pattern and
     * locale.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed Jalali date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliLocalDateTime parseToJalaliLocalDateTime(String dateAsString, String pattern, Locale locale) {
        TemporalAccessor temporalAccessor = parseJalali(dateAsString, pattern, locale);
        return (temporalAccessor == null) ? null : JalaliLocalDateTime.from(temporalAccessor);
    }

    /**
     * Parses the given Jalali date-time string into a
     * {@link JalaliZonedDateTime} using the {@link #DATE_TIME_PATTERN}
     * pattern in the system default time zone.
     *
     * @param dateAsString the string to parse
     * @return the parsed Jalali zoned date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed
     */
    public static JalaliZonedDateTime parseToJalaliZonedDateTime(String dateAsString) {
        return parseToJalaliZonedDateTime(dateAsString, DATE_TIME_PATTERN);
    }

    /**
     * Parses the given Jalali date-time string into a
     * {@link JalaliZonedDateTime} using the given pattern in the system default
     * time zone.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @return the parsed Jalali zoned date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliZonedDateTime parseToJalaliZonedDateTime(String dateAsString, String pattern) {
        return parseToJalaliZonedDateTime(dateAsString, pattern, ZoneId.systemDefault());
    }

    /**
     * Parses the given Jalali date-time string into a
     * {@link JalaliZonedDateTime} using the given pattern in the given time
     * zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @return the parsed Jalali zoned date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliZonedDateTime parseToJalaliZonedDateTime(String dateAsString, String pattern, ZoneId zoneId) {
        return parseToJalaliZonedDateTime(dateAsString, pattern, zoneId, null);
    }

    /**
     * Parses the given Jalali date-time string into a
     * {@link JalaliZonedDateTime} using the given pattern and locale in the
     * system default time zone.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed Jalali zoned date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliZonedDateTime parseToJalaliZonedDateTime(String dateAsString, String pattern, Locale locale) {
        return parseToJalaliZonedDateTime(dateAsString, pattern, ZoneId.systemDefault(), locale);
    }

    /**
     * Parses the given Jalali date-time string into a
     * {@link JalaliZonedDateTime} using the given pattern, time zone and
     * locale.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used. If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the Jalali date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @param locale       the locale to use
     * @return the parsed Jalali zoned date-time, or {@code null} if
     *         {@code dateAsString} is {@code null} or blank
     * @throws DateTimeException if the string cannot be parsed or the pattern is invalid
     */
    public static JalaliZonedDateTime parseToJalaliZonedDateTime(String dateAsString,
                                                                 String pattern,
                                                                 ZoneId zoneId,
                                                                 Locale locale) {
        JalaliLocalDateTime dateTime = parseToJalaliLocalDateTime(dateAsString, pattern, locale);
        return (dateTime == null) ? null : dateTime.atZone(resolveZone(zoneId));
    }

    /**
     * Parses the given date string using the
     * {@link #DATE_PATTERN} pattern.
     *
     * @param dateAsString the string to parse
     * @return the parsed date, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDate parseToLocalDate(String dateAsString) {
        return parseToLocalDate(dateAsString, DATE_PATTERN);
    }

    /**
     * Parses the given date string using the given pattern.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @return the parsed date, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static LocalDate parseToLocalDate(String dateAsString, String pattern) {
        TemporalAccessor temporalAccessor = parse(dateAsString, pattern);
        return (temporalAccessor == null) ? null : LocalDate.from(temporalAccessor);
    }

    /**
     * Parses the given date string using the given pattern and locale.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed date, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static LocalDate parseToLocalDate(String dateAsString, String pattern, Locale locale) {
        TemporalAccessor temporalAccessor = parse(dateAsString, pattern, locale);
        return (temporalAccessor == null) ? null : LocalDate.from(temporalAccessor);
    }

    /**
     * Parses the given date-time string using the
     * {@link #ISO_DATE_TIME_PATTERN} pattern.
     *
     * @param dateAsString the string to parse
     * @return the parsed date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalDateTime parseToLocalDateTime(String dateAsString) {
        return parseToLocalDateTime(dateAsString, ISO_DATE_TIME_PATTERN);
    }

    /**
     * Parses the given date-time string using the given pattern.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @return the parsed date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static LocalDateTime parseToLocalDateTime(String dateAsString, String pattern) {
        TemporalAccessor temporalAccessor = parse(dateAsString, pattern);
        return (temporalAccessor == null) ? null : LocalDateTime.from(temporalAccessor);
    }

    /**
     * Parses the given date-time string using the given pattern and locale.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static LocalDateTime parseToLocalDateTime(String dateAsString, String pattern, Locale locale) {
        TemporalAccessor temporalAccessor = parse(dateAsString, pattern, locale);
        return (temporalAccessor == null) ? null : LocalDateTime.from(temporalAccessor);
    }

    /**
     * Parses the given time string using the
     * {@link #TIME_PATTERN} pattern.
     *
     * @param timeAsString the string to parse
     * @return the parsed time, or {@code null} if {@code timeAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static LocalTime parseToLocalTime(String timeAsString) {
        return parseToLocalTime(timeAsString, TIME_PATTERN);
    }

    /**
     * Parses the given time string using the given pattern.
     *
     * @param timeAsString the string to parse
     * @param pattern      the time pattern to use
     * @return the parsed time, or {@code null} if {@code timeAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static LocalTime parseToLocalTime(String timeAsString, String pattern) {
        TemporalAccessor temporalAccessor = parse(timeAsString, pattern);
        return (temporalAccessor == null) ? null : LocalTime.from(temporalAccessor);
    }

    /**
     * Parses the given time string using the given pattern and locale.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param timeAsString the string to parse
     * @param pattern      the time pattern to use
     * @param locale       the locale to use
     * @return the parsed time, or {@code null} if {@code timeAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static LocalTime parseToLocalTime(String timeAsString, String pattern, Locale locale) {
        TemporalAccessor temporalAccessor = parse(timeAsString, pattern, locale);
        return (temporalAccessor == null) ? null : LocalTime.from(temporalAccessor);
    }

    /**
     * Parses the given date-time string into a {@link ZonedDateTime} using the
     * {@link #ISO_DATE_TIME_PATTERN} pattern in the system default time
     * zone.
     *
     * @param dateAsString the string to parse
     * @return the parsed zoned date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException if the string cannot be parsed
     */
    public static ZonedDateTime parseToZonedDateTime(String dateAsString) {
        return parseToZonedDateTime(dateAsString, ISO_DATE_TIME_PATTERN);
    }

    /**
     * Parses the given date-time string into a {@link ZonedDateTime} using the
     * given pattern in the system default time zone.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @return the parsed zoned date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static ZonedDateTime parseToZonedDateTime(String dateAsString, String pattern) {
        return parseToZonedDateTime(dateAsString, pattern, ZoneId.systemDefault());
    }

    /**
     * Parses the given date-time string into a {@link ZonedDateTime} using the
     * given pattern in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @return the parsed zoned date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static ZonedDateTime parseToZonedDateTime(String dateAsString, String pattern, ZoneId zoneId) {
        TemporalAccessor temporalAccessor = parse(dateAsString, zoneId, pattern);
        if (temporalAccessor == null) return null;
        return LocalDateTime.from(temporalAccessor).atZone(resolveZone(zoneId));
    }

    /**
     * Parses the given date-time string into a {@link ZonedDateTime} using the
     * given pattern and locale in the system default time zone.
     *
     * <p>If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param locale       the locale to use
     * @return the parsed zoned date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static ZonedDateTime parseToZonedDateTime(String dateAsString, String pattern, Locale locale) {
        return parseToZonedDateTime(dateAsString, pattern, ZoneId.systemDefault(), locale);
    }

    /**
     * Parses the given date-time string into a {@link ZonedDateTime} using the
     * given pattern, time zone and locale.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used. If {@code locale} is {@code null}, the default locale is used.
     *
     * @param dateAsString the string to parse
     * @param pattern      the date-time pattern to use
     * @param zoneId       the time zone to parse in
     * @param locale       the locale to use
     * @return the parsed zoned date-time, or {@code null} if {@code dateAsString}
     *         is {@code null} or {@code blank}
     * @throws DateTimeParseException   if the string cannot be parsed
     * @throws IllegalArgumentException if {@code pattern} is not a valid pattern
     */
    public static ZonedDateTime parseToZonedDateTime(String dateAsString,
                                                     String pattern,
                                                     ZoneId zoneId,
                                                     Locale locale) {
        TemporalAccessor temporalAccessor = parse(dateAsString, zoneId, pattern, locale);
        if (temporalAccessor == null) return null;
        return LocalDateTime.from(temporalAccessor).atZone(resolveZone(zoneId));
    }

    /**
     * Computes the period between the given dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start date, inclusive
     * @param endExclusive   the end date, exclusive
     * @return the period between the dates, or {@link Period#ZERO} if either
     *         date is {@code null}
     */
    public static Period periodBetween(LocalDate startInclusive, LocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return Period.ZERO;
        return Period.between(startInclusive, endExclusive);
    }

    /**
     * Computes the period between the given Jalali dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start Jalali date, inclusive
     * @param endExclusive   the end Jalali date, exclusive
     * @return the period between the dates, or {@link JalaliPeriod#ZERO} if
     *         either date is {@code null}
     */
    public static JalaliPeriod periodBetween(JalaliLocalDate startInclusive, JalaliLocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return JalaliPeriod.ZERO;
        return JalaliPeriod.between(startInclusive, endExclusive);
    }

    /**
     * Computes the start of the given day, i.e. {@code 00:00:00}.
     *
     * @param date the date whose start is requested
     * @return the start of the day, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDateTime startOfDay(LocalDate date) {
        return (date == null) ? null : date.atStartOfDay();
    }

    /**
     * Computes the start of the given Jalali day, i.e. {@code 00:00:00}.
     *
     * @param date the Jalali date whose start is requested
     * @return the start of the day, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDateTime startOfDay(JalaliLocalDate date) {
        return (date == null) ? null : date.atTime(LocalTime.MIN);
    }

    /**
     * Computes the start of the month containing the given date, i.e. the first
     * day at {@code 00:00:00}.
     *
     * @param date the date to inspect
     * @return the start of the month, or {@code null} if {@code date} is
     *         {@code null}
     */
    public static LocalDateTime startOfMonth(LocalDate date) {
        LocalDate firstDay = firstDayOfMonth(date);
        return (firstDay == null) ? null : firstDay.atStartOfDay();
    }

    /**
     * Computes the start of the Jalali month containing the given date, i.e.
     * the first day at {@code 00:00:00}.
     *
     * @param date the Jalali date to inspect
     * @return the start of the month, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDateTime startOfMonth(JalaliLocalDate date) {
        JalaliLocalDate firstDay = firstDayOfMonth(date);
        return (firstDay == null) ? null : firstDay.atTime(LocalTime.MIN);
    }

    /**
     * Converts the given {@link Instant} to a {@link Date}.
     *
     * @param instant the instant to convert
     * @return the corresponding date, or {@code null} if {@code instant} is {@code null}
     */
    public static Date toDate(Instant instant) {
        return (instant == null) ? null : Date.from(instant);
    }

    /**
     * Converts the given {@link LocalDate} to a {@link Date} at the start of
     * that day in UTC.
     *
     * @param date the date to convert
     * @return the corresponding date, or {@code null} if {@code date} is {@code null}
     */
    public static Date toDate(LocalDate date) {
        return toDate(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link LocalDate} to a {@link Date} at the start of
     * that day in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to interpret the date in
     * @return the corresponding date, or {@code null} if {@code date} is {@code null}
     */
    public static Date toDate(LocalDate date, ZoneId zoneId) {
        Instant instant = toInstant(date, zoneId);
        return toDate(instant);
    }

    /**
     * Converts the given {@link LocalDateTime} to a {@link Date} in UTC.
     *
     * @param dateTime the date-time to convert
     * @return the corresponding date, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Date toDate(LocalDateTime dateTime) {
        return toDate(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link LocalDateTime} to a {@link Date} in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the corresponding date, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Date toDate(LocalDateTime dateTime, ZoneId zoneId) {
        Instant instant = toInstant(dateTime, zoneId);
        return toDate(instant);
    }

    /**
     * Converts the given epoch milliseconds to a {@link Date}.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding date
     */
    public static Date toDate(long epochMilli) {
        return new Date(epochMilli);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to a {@link Date} at the start
     * of that day in UTC.
     *
     * @param date the Jalali date to convert
     * @return the corresponding date, or {@code null} if {@code date} is {@code null}
     */
    public static Date toDate(JalaliLocalDate date) {
        return toDate(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to a {@link Date} at the start
     * of that day in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the Jalali date to convert
     * @param zoneId the time zone to interpret the date in
     * @return the corresponding date, or {@code null} if {@code date} is {@code null}
     */
    public static Date toDate(JalaliLocalDate date, ZoneId zoneId) {
        Instant instant = toInstant(date, zoneId);
        return toDate(instant);
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to a {@link Date} in UTC.
     *
     * @param dateTime the Jalali date-time to convert
     * @return the corresponding date, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Date toDate(JalaliLocalDateTime dateTime) {
        return toDate(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to a {@link Date} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the Jalali date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the corresponding date, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Date toDate(JalaliLocalDateTime dateTime, ZoneId zoneId) {
        Instant instant = toInstant(dateTime, zoneId);
        return toDate(instant);
    }

    /**
     * Converts the given {@link JalaliZonedDateTime} to a {@link Date}.
     *
     * @param dateTime the Jalali zoned date-time to convert
     * @return the corresponding date, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Date toDate(JalaliZonedDateTime dateTime) {
        return (dateTime == null) ? null : Date.from(dateTime.toInstant());
    }

    /**
     * Obtains the current date in the system default time zone.
     *
     * @return the current date
     */
    public static LocalDate today() {
        return LocalDate.now(Clock.systemDefaultZone());
    }

    /**
     * Obtains the current date in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param zoneId the time zone to use
     * @return the current date in the given time zone
     */
    public static LocalDate today(ZoneId zoneId) {
        return LocalDate.now(resolveZone(zoneId));
    }

    /**
     * Obtains the current Jalali date in the system default time zone.
     *
     * @return the current Jalali date
     */
    public static JalaliLocalDate todayJalali() {
        return JalaliLocalDate.now();
    }

    /**
     * Obtains the current Jalali date in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, the system default time zone is
     * used.
     *
     * @param zoneId the time zone to use
     * @return the current Jalali date in the given time zone
     */
    public static JalaliLocalDate todayJalali(ZoneId zoneId) {
        return JalaliLocalDate.now(resolveZone(zoneId));
    }

    /**
     * Converts the given {@link Instant} to epoch milliseconds.
     *
     * @param instant the instant to convert
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code instant} is {@code null}
     */
    public static long toEpochMilli(Instant instant) {
        return (instant == null) ? 0L : instant.toEpochMilli();
    }

    /**
     * Converts the given {@link Date} to epoch milliseconds.
     *
     * @param date the date to convert
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code date} is {@code null}
     */
    public static long toEpochMilli(Date date) {
        return (date == null) ? 0L : date.getTime();
    }

    /**
     * Converts the given {@link LocalDate} to epoch milliseconds at the start
     * of that day in UTC.
     *
     * @param date the date to convert
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code date} is {@code null}
     */
    public static long toEpochMilli(LocalDate date) {
        return toEpochMilli(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link LocalDate} to epoch milliseconds at the start
     * of that day in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to interpret the date in
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code date} is {@code null}
     */
    public static long toEpochMilli(LocalDate date, ZoneId zoneId) {
        return toEpochMilli(toInstant(date, zoneId));
    }

    /**
     * Converts the given {@link LocalDateTime} to epoch milliseconds in UTC.
     *
     * @param dateTime the date-time to convert
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code dateTime} is {@code null}
     */
    public static long toEpochMilli(LocalDateTime dateTime) {
        return toEpochMilli(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link LocalDateTime} to epoch milliseconds in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code dateTime} is {@code null}
     */
    public static long toEpochMilli(LocalDateTime dateTime, ZoneId zoneId) {
        return toEpochMilli(toInstant(dateTime, zoneId));
    }

    /**
     * Converts the given {@link JalaliLocalDate} to epoch milliseconds at the
     * start of that day in UTC.
     *
     * @param date the Jalali date to convert
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code date} is {@code null}
     */
    public static long toEpochMilli(JalaliLocalDate date) {
        return toEpochMilli(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to epoch milliseconds at the
     * start of that day in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the Jalali date to convert
     * @param zoneId the time zone to interpret the date in
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code date} is {@code null}
     */
    public static long toEpochMilli(JalaliLocalDate date, ZoneId zoneId) {
        return toEpochMilli(toInstant(date, zoneId));
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to epoch milliseconds in
     * UTC.
     *
     * @param dateTime the Jalali date-time to convert
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code dateTime} is {@code null}
     */
    public static long toEpochMilli(JalaliLocalDateTime dateTime) {
        return toEpochMilli(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to epoch milliseconds in
     * the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the Jalali date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code dateTime} is {@code null}
     */
    public static long toEpochMilli(JalaliLocalDateTime dateTime, ZoneId zoneId) {
        return toEpochMilli(toInstant(dateTime, zoneId));
    }

    /**
     * Converts the given {@link JalaliZonedDateTime} to epoch milliseconds.
     *
     * @param dateTime the Jalali zoned date-time to convert
     * @return the number of milliseconds since the epoch, or {@code 0} if
     *         {@code dateTime} is {@code null}
     */
    public static long toEpochMilli(JalaliZonedDateTime dateTime) {
        return (dateTime == null) ? 0L : dateTime.toInstant().toEpochMilli();
    }

    /**
     * Converts the given {@link Date} to an {@link Instant}.
     *
     * @param date the date to convert
     * @return the corresponding instant, or {@code null} if {@code date} is {@code null}
     */
    public static Instant toInstant(Date date) {
        return (date == null) ? null : date.toInstant();
    }

    /**
     * Converts the given {@link LocalDate} to an {@link Instant} at the start
     * of that day in UTC.
     *
     * @param date the date to convert
     * @return the corresponding instant, or {@code null} if {@code date} is {@code null}
     */
    public static Instant toInstant(LocalDate date) {
        return toInstant(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link LocalDate} to an {@link Instant} at the start
     * of that day in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to interpret the date in
     * @return the corresponding instant, or {@code null} if {@code date} is {@code null}
     */
    public static Instant toInstant(LocalDate date, ZoneId zoneId) {
        if (date == null) return null;
        return date.atStartOfDay(resolveUtcZone(zoneId)).toInstant();
    }

    /**
     * Converts the given {@link LocalDateTime} to an {@link Instant} in UTC.
     *
     * @param dateTime the date-time to convert
     * @return the corresponding instant, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Instant toInstant(LocalDateTime dateTime) {
        return toInstant(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link LocalDateTime} to an {@link Instant} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the corresponding instant, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Instant toInstant(LocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) return null;
        return dateTime.atZone(resolveUtcZone(zoneId)).toInstant();
    }

    /**
     * Converts the given epoch milliseconds to an {@link Instant}.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding instant
     */
    public static Instant toInstant(long epochMilli) {
        return Instant.ofEpochMilli(epochMilli);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to an {@link Instant} at the
     * start of that day in UTC.
     *
     * @param date the Jalali date to convert
     * @return the corresponding instant, or {@code null} if {@code date} is {@code null}
     */
    public static Instant toInstant(JalaliLocalDate date) {
        return toInstant(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to an {@link Instant} at the
     * start of that day in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the Jalali date to convert
     * @param zoneId the time zone to interpret the date in
     * @return the corresponding instant, or {@code null} if {@code date} is {@code null}
     */
    public static Instant toInstant(JalaliLocalDate date, ZoneId zoneId) {
        if (date == null) return null;
        return date.toGregorian().atStartOfDay(resolveUtcZone(zoneId)).toInstant();
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to an {@link Instant} in
     * UTC.
     *
     * @param dateTime the Jalali date-time to convert
     * @return the corresponding instant, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Instant toInstant(JalaliLocalDateTime dateTime) {
        return toInstant(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to an {@link Instant} in
     * the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the Jalali date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the corresponding instant, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Instant toInstant(JalaliLocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) return null;
        return dateTime.toGregorian().atZone(resolveUtcZone(zoneId)).toInstant();
    }

    /**
     * Converts the given {@link JalaliZonedDateTime} to an {@link Instant}.
     *
     * @param dateTime the Jalali zoned date-time to convert
     * @return the corresponding instant, or {@code null} if {@code dateTime} is {@code null}
     */
    public static Instant toInstant(JalaliZonedDateTime dateTime) {
        return (dateTime == null) ? null : dateTime.toInstant();
    }

    /**
     * Converts the given Gregorian {@link LocalDate} to a
     * {@link JalaliLocalDate}.
     *
     * @param date the Gregorian date to convert
     * @return the corresponding Jalali date, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDate toJalaliLocalDate(LocalDate date) {
        return (date == null) ? null : JalaliLocalDate.fromGregorian(date);
    }

    /**
     * Converts the given Gregorian {@link LocalDateTime} to a
     * {@link JalaliLocalDate}.
     *
     * @param dateTime the Gregorian date-time to convert
     * @return the corresponding Jalali date, or {@code null} if {@code dateTime} is {@code null}
     */
    public static JalaliLocalDate toJalaliLocalDate(LocalDateTime dateTime) {
        return (dateTime == null) ? null : JalaliLocalDate.fromGregorian(dateTime.toLocalDate());
    }

    /**
     * Converts the given {@link Date} to a {@link JalaliLocalDate} in UTC.
     *
     * @param date the date to convert
     * @return the corresponding Jalali date, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDate toJalaliLocalDate(Date date) {
        return toJalaliLocalDate(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Date} to a {@link JalaliLocalDate} in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to convert in
     * @return the corresponding Jalali date, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDate toJalaliLocalDate(Date date, ZoneId zoneId) {
        return (date == null) ? null : toJalaliLocalDate(date.toInstant(), zoneId);
    }

    /**
     * Converts the given {@link Instant} to a {@link JalaliLocalDate} in UTC.
     *
     * @param instant the instant to convert
     * @return the corresponding Jalali date, or {@code null} if {@code instant} is {@code null}
     */
    public static JalaliLocalDate toJalaliLocalDate(Instant instant) {
        return toJalaliLocalDate(instant, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Instant} to a {@link JalaliLocalDate} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param instant the instant to convert
     * @param zoneId  the time zone to convert in
     * @return the corresponding Jalali date, or {@code null} if {@code instant} is {@code null}
     */
    public static JalaliLocalDate toJalaliLocalDate(Instant instant, ZoneId zoneId) {
        if (instant == null) return null;
        return toJalaliLocalDate(toLocalDate(instant, resolveUtcZone(zoneId)));
    }

    /**
     * Converts the given epoch milliseconds to a {@link JalaliLocalDate} in
     * UTC.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding Jalali date
     */
    public static JalaliLocalDate toJalaliLocalDate(long epochMilli) {
        return toJalaliLocalDate(epochMilli, ZoneOffset.UTC);
    }

    /**
     * Converts the given epoch milliseconds to a {@link JalaliLocalDate} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @param zoneId     the time zone to convert in
     * @return the corresponding Jalali date
     */
    public static JalaliLocalDate toJalaliLocalDate(long epochMilli, ZoneId zoneId) {
        return toJalaliLocalDate(Instant.ofEpochMilli(epochMilli), zoneId);
    }

    /**
     * Converts the given Gregorian {@link LocalDateTime} to a
     * {@link JalaliLocalDateTime}.
     *
     * @param dateTime the Gregorian date-time to convert
     * @return the corresponding Jalali date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static JalaliLocalDateTime toJalaliLocalDateTime(LocalDateTime dateTime) {
        return (dateTime == null) ? null : JalaliLocalDateTime.fromGregorian(dateTime);
    }

    /**
     * Converts the given {@link Date} to a {@link JalaliLocalDateTime} in UTC.
     *
     * @param date the date to convert
     * @return the corresponding Jalali date-time, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDateTime toJalaliLocalDateTime(Date date) {
        return toJalaliLocalDateTime(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Date} to a {@link JalaliLocalDateTime} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to convert in
     * @return the corresponding Jalali date-time, or {@code null} if {@code date} is {@code null}
     */
    public static JalaliLocalDateTime toJalaliLocalDateTime(Date date, ZoneId zoneId) {
        return (date == null) ? null : toJalaliLocalDateTime(date.toInstant(), zoneId);
    }

    /**
     * Converts the given {@link Instant} to a {@link JalaliLocalDateTime} in
     * UTC.
     *
     * @param instant the instant to convert
     * @return the corresponding Jalali date-time, or {@code null} if
     *         {@code instant} is {@code null}
     */
    public static JalaliLocalDateTime toJalaliLocalDateTime(Instant instant) {
        return toJalaliLocalDateTime(instant, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Instant} to a {@link JalaliLocalDateTime} in
     * the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param instant the instant to convert
     * @param zoneId  the time zone to convert in
     * @return the corresponding Jalali date-time, or {@code null} if
     *         {@code instant} is {@code null}
     */
    public static JalaliLocalDateTime toJalaliLocalDateTime(Instant instant, ZoneId zoneId) {
        if (instant == null) return null;
        return toJalaliLocalDateTime(toLocalDateTime(instant, resolveUtcZone(zoneId)));
    }

    /**
     * Converts the given epoch milliseconds to a {@link JalaliLocalDateTime} in
     * UTC.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding Jalali date-time
     */
    public static JalaliLocalDateTime toJalaliLocalDateTime(long epochMilli) {
        return toJalaliLocalDateTime(epochMilli, ZoneOffset.UTC);
    }

    /**
     * Converts the given epoch milliseconds to a {@link JalaliLocalDateTime} in
     * the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @param zoneId     the time zone to convert in
     * @return the corresponding Jalali date-time
     */
    public static JalaliLocalDateTime toJalaliLocalDateTime(long epochMilli, ZoneId zoneId) {
        return toJalaliLocalDateTime(Instant.ofEpochMilli(epochMilli), zoneId);
    }

    /**
     * Converts the given Gregorian {@link ZonedDateTime} to a
     * {@link JalaliZonedDateTime}.
     *
     * @param dateTime the Gregorian zoned date-time to convert
     * @return the corresponding Jalali zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(ZonedDateTime dateTime) {
        return (dateTime == null) ? null : JalaliZonedDateTime.fromGregorian(dateTime);
    }

    /**
     * Converts the given {@link Date} to a {@link JalaliZonedDateTime} in UTC.
     *
     * @param date the date to convert
     * @return the corresponding Jalali zoned date-time, or {@code null} if
     *         {@code date} is {@code null}
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(Date date) {
        return toJalaliZonedDateTime(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Date} to a {@link JalaliZonedDateTime} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to convert in
     * @return the corresponding Jalali zoned date-time, or {@code null} if
     *         {@code date} is {@code null}
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(Date date, ZoneId zoneId) {
        return (date == null) ? null : toJalaliZonedDateTime(date.toInstant(), zoneId);
    }

    /**
     * Converts the given {@link Instant} to a {@link JalaliZonedDateTime} in
     * UTC.
     *
     * @param instant the instant to convert
     * @return the corresponding Jalali zoned date-time, or {@code null} if
     *         {@code instant} is {@code null}
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(Instant instant) {
        return toJalaliZonedDateTime(instant, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Instant} to a {@link JalaliZonedDateTime} in
     * the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param instant the instant to convert
     * @param zoneId  the time zone to convert in
     * @return the corresponding Jalali zoned date-time, or {@code null} if
     *         {@code instant} is {@code null}
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(Instant instant, ZoneId zoneId) {
        if (instant == null) return null;
        return JalaliZonedDateTime.ofInstant(instant, resolveUtcZone(zoneId));
    }

    /**
     * Converts the given Gregorian {@link LocalDateTime} to a
     * {@link JalaliZonedDateTime} in UTC.
     *
     * @param dateTime the Gregorian date-time to convert
     * @return the corresponding Jalali zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(LocalDateTime dateTime) {
        return toJalaliZonedDateTime(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given Gregorian {@link LocalDateTime} to a
     * {@link JalaliZonedDateTime} in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the Gregorian date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the corresponding Jalali zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(LocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) return null;
        return JalaliZonedDateTime.of(JalaliLocalDateTime.fromGregorian(dateTime), resolveUtcZone(zoneId));
    }

    /**
     * Converts the given epoch milliseconds to a {@link JalaliZonedDateTime} in
     * UTC.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding Jalali zoned date-time
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(long epochMilli) {
        return toJalaliZonedDateTime(epochMilli, ZoneOffset.UTC);
    }

    /**
     * Converts the given epoch milliseconds to a {@link JalaliZonedDateTime} in
     * the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @param zoneId     the time zone to convert in
     * @return the corresponding Jalali zoned date-time
     */
    public static JalaliZonedDateTime toJalaliZonedDateTime(long epochMilli, ZoneId zoneId) {
        return toJalaliZonedDateTime(Instant.ofEpochMilli(epochMilli), zoneId);
    }

    /**
     * Converts the given {@link Date} to a {@link LocalDate} in UTC.
     *
     * @param date the date to convert
     * @return the corresponding local date, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDate toLocalDate(Date date) {
        return toLocalDate(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Date} to a {@link LocalDate} in the given time
     * zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to convert in
     * @return the corresponding local date, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDate toLocalDate(Date date, ZoneId zoneId) {
        return (date == null) ? null : toLocalDate(date.toInstant(), zoneId);
    }

    /**
     * Converts the given {@link Instant} to a {@link LocalDate} in UTC.
     *
     * @param instant the instant to convert
     * @return the corresponding local date, or {@code null} if {@code instant} is {@code null}
     */
    public static LocalDate toLocalDate(Instant instant) {
        return toLocalDate(instant, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Instant} to a {@link LocalDate} in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param instant the instant to convert
     * @param zoneId  the time zone to convert in
     * @return the corresponding local date, or {@code null} if {@code instant} is {@code null}
     */
    public static LocalDate toLocalDate(Instant instant, ZoneId zoneId) {
        if (instant == null) return null;
        return instant.atZone(resolveUtcZone(zoneId)).toLocalDate();
    }

    /**
     * Converts the given epoch milliseconds to a {@link LocalDate} in UTC.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding local date
     */
    public static LocalDate toLocalDate(long epochMilli) {
        return toLocalDate(epochMilli, ZoneOffset.UTC);
    }

    /**
     * Converts the given epoch milliseconds to a {@link LocalDate} in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @param zoneId     the time zone to convert in
     * @return the corresponding local date
     */
    public static LocalDate toLocalDate(long epochMilli, ZoneId zoneId) {
        return toLocalDate(Instant.ofEpochMilli(epochMilli), zoneId);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to a Gregorian
     * {@link LocalDate}.
     *
     * @param date the Jalali date to convert
     * @return the corresponding Gregorian date, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDate toLocalDate(JalaliLocalDate date) {
        return (date == null) ? null : date.toGregorian();
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to a Gregorian
     * {@link LocalDate}.
     *
     * @param dateTime the Jalali date-time to convert
     * @return the corresponding Gregorian date, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static LocalDate toLocalDate(JalaliLocalDateTime dateTime) {
        return (dateTime == null) ? null : dateTime.toGregorian().toLocalDate();
    }

    /**
     * Converts the given {@link JalaliZonedDateTime} to a Gregorian
     * {@link LocalDate}.
     *
     * @param dateTime the Jalali zoned date-time to convert
     * @return the corresponding Gregorian date, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static LocalDate toLocalDate(JalaliZonedDateTime dateTime) {
        return (dateTime == null) ? null : dateTime.toGregorian().toLocalDate();
    }

    /**
     * Converts the given {@link Date} to a {@link LocalDateTime} in UTC.
     *
     * @param date the date to convert
     * @return the corresponding local date-time, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        return toLocalDateTime(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Date} to a {@link LocalDateTime} in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to convert in
     * @return the corresponding local date-time, or {@code null} if {@code date} is {@code null}
     */
    public static LocalDateTime toLocalDateTime(Date date, ZoneId zoneId) {
        return (date == null) ? null : toLocalDateTime(date.toInstant(), zoneId);
    }

    /**
     * Converts the given {@link Instant} to a {@link LocalDateTime} in UTC.
     *
     * @param instant the instant to convert
     * @return the corresponding local date-time, or {@code null} if {@code instant} is {@code null}
     */
    public static LocalDateTime toLocalDateTime(Instant instant) {
        return toLocalDateTime(instant, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Instant} to a {@link LocalDateTime} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param instant the instant to convert
     * @param zoneId  the time zone to convert in
     * @return the corresponding local date-time, or {@code null} if {@code instant} is {@code null}
     */
    public static LocalDateTime toLocalDateTime(Instant instant, ZoneId zoneId) {
        if (instant == null) return null;
        return instant.atZone(resolveUtcZone(zoneId)).toLocalDateTime();
    }

    /**
     * Converts the given epoch milliseconds to a {@link LocalDateTime} in UTC.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding local date-time
     */
    public static LocalDateTime toLocalDateTime(long epochMilli) {
        return toLocalDateTime(epochMilli, ZoneOffset.UTC);
    }

    /**
     * Converts the given epoch milliseconds to a {@link LocalDateTime} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @param zoneId     the time zone to convert in
     * @return the corresponding local date-time
     */
    public static LocalDateTime toLocalDateTime(long epochMilli, ZoneId zoneId) {
        return toLocalDateTime(Instant.ofEpochMilli(epochMilli), zoneId);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to a Gregorian
     * {@link LocalDateTime} at the start of that day.
     *
     * @param date the Jalali date to convert
     * @return the corresponding Gregorian date-time, or {@code null} if
     *         {@code date} is {@code null}
     */
    public static LocalDateTime toLocalDateTime(JalaliLocalDate date) {
        return (date == null) ? null : date.toGregorian().atStartOfDay();
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to a Gregorian
     * {@link LocalDateTime}.
     *
     * @param dateTime the Jalali date-time to convert
     * @return the corresponding Gregorian date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static LocalDateTime toLocalDateTime(JalaliLocalDateTime dateTime) {
        return (dateTime == null) ? null : dateTime.toGregorian();
    }

    /**
     * Converts the given {@link JalaliZonedDateTime} to a Gregorian
     * {@link LocalDateTime}.
     *
     * @param dateTime the Jalali zoned date-time to convert
     * @return the corresponding Gregorian date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static LocalDateTime toLocalDateTime(JalaliZonedDateTime dateTime) {
        return (dateTime == null) ? null : dateTime.toGregorian().toLocalDateTime();
    }

    /**
     * Converts the given {@link Date} to a {@link LocalTime} in UTC.
     *
     * @param date the date to convert
     * @return the corresponding local time, or {@code null} if {@code date} is
     *         {@code null}
     */
    public static LocalTime toLocalTime(Date date) {
        return toLocalTime(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Date} to a {@link LocalTime} in the given time
     * zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to convert in
     * @return the corresponding local time, or {@code null} if {@code date} is
     *         {@code null}
     */
    public static LocalTime toLocalTime(Date date, ZoneId zoneId) {
        return (date == null) ? null : toLocalTime(date.toInstant(), zoneId);
    }

    /**
     * Converts the given {@link Instant} to a {@link LocalTime} in UTC.
     *
     * @param instant the instant to convert
     * @return the corresponding local time, or {@code null} if {@code instant}
     *         is {@code null}
     */
    public static LocalTime toLocalTime(Instant instant) {
        return toLocalTime(instant, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Instant} to a {@link LocalTime} in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param instant the instant to convert
     * @param zoneId  the time zone to convert in
     * @return the corresponding local time, or {@code null} if {@code instant}
     *         is {@code null}
     */
    public static LocalTime toLocalTime(Instant instant, ZoneId zoneId) {
        if (instant == null) return null;
        return instant.atZone(resolveUtcZone(zoneId)).toLocalTime();
    }

    /**
     * Converts the given {@link Date} to a {@link ZonedDateTime} in UTC.
     *
     * @param date the date to convert
     * @return the corresponding zoned date-time, or {@code null} if {@code date}
     *         is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(Date date) {
        return toZonedDateTime(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Date} to a {@link ZonedDateTime} in the given
     * time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the date to convert
     * @param zoneId the time zone to convert in
     * @return the corresponding zoned date-time, or {@code null} if {@code date}
     *         is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(Date date, ZoneId zoneId) {
        return (date == null) ? null : toZonedDateTime(date.toInstant(), zoneId);
    }

    /**
     * Converts the given {@link Instant} to a {@link ZonedDateTime} in UTC.
     *
     * @param instant the instant to convert
     * @return the corresponding zoned date-time, or {@code null} if
     *         {@code instant} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(Instant instant) {
        return toZonedDateTime(instant, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link Instant} to a {@link ZonedDateTime} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param instant the instant to convert
     * @param zoneId  the time zone to convert in
     * @return the corresponding zoned date-time, or {@code null} if
     *         {@code instant} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(Instant instant, ZoneId zoneId) {
        if (instant == null) return null;
        return instant.atZone(resolveUtcZone(zoneId));
    }

    /**
     * Converts the given {@link LocalDateTime} to a {@link ZonedDateTime} in
     * UTC.
     *
     * @param dateTime the date-time to convert
     * @return the corresponding zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(LocalDateTime dateTime) {
        return toZonedDateTime(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link LocalDateTime} to a {@link ZonedDateTime} in
     * the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the corresponding zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(LocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) return null;
        return dateTime.atZone(resolveUtcZone(zoneId));
    }

    /**
     * Converts the given epoch milliseconds to a {@link ZonedDateTime} in UTC.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @return the corresponding zoned date-time
     */
    public static ZonedDateTime toZonedDateTime(long epochMilli) {
        return toZonedDateTime(epochMilli, ZoneOffset.UTC);
    }

    /**
     * Converts the given epoch milliseconds to a {@link ZonedDateTime} in the
     * given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param epochMilli the number of milliseconds since the epoch
     * @param zoneId     the time zone to convert in
     * @return the corresponding zoned date-time
     */
    public static ZonedDateTime toZonedDateTime(long epochMilli, ZoneId zoneId) {
        return toZonedDateTime(Instant.ofEpochMilli(epochMilli), zoneId);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to a Gregorian
     * {@link ZonedDateTime} at the start of that day in UTC.
     *
     * @param date the Jalali date to convert
     * @return the corresponding Gregorian zoned date-time, or {@code null} if
     *         {@code date} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(JalaliLocalDate date) {
        return toZonedDateTime(date, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDate} to a Gregorian
     * {@link ZonedDateTime} at the start of that day in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param date   the Jalali date to convert
     * @param zoneId the time zone to interpret the date in
     * @return the corresponding Gregorian zoned date-time, or {@code null} if
     *         {@code date} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(JalaliLocalDate date, ZoneId zoneId) {
        if (date == null) return null;
        return date.toGregorian().atStartOfDay(resolveUtcZone(zoneId));
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to a Gregorian
     * {@link ZonedDateTime} in UTC.
     *
     * @param dateTime the Jalali date-time to convert
     * @return the corresponding Gregorian zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(JalaliLocalDateTime dateTime) {
        return toZonedDateTime(dateTime, ZoneOffset.UTC);
    }

    /**
     * Converts the given {@link JalaliLocalDateTime} to a Gregorian
     * {@link ZonedDateTime} in the given time zone.
     *
     * <p>If {@code zoneId} is {@code null}, UTC is used.
     *
     * @param dateTime the Jalali date-time to convert
     * @param zoneId   the time zone to interpret the date-time in
     * @return the corresponding Gregorian zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(JalaliLocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) return null;
        return dateTime.toGregorian().atZone(resolveUtcZone(zoneId));
    }

    /**
     * Converts the given {@link JalaliZonedDateTime} to a Gregorian
     * {@link ZonedDateTime}.
     *
     * @param dateTime the Jalali zoned date-time to convert
     * @return the corresponding Gregorian zoned date-time, or {@code null} if
     *         {@code dateTime} is {@code null}
     */
    public static ZonedDateTime toZonedDateTime(JalaliZonedDateTime dateTime) {
        return (dateTime == null) ? null : dateTime.toGregorian();
    }

    /**
     * Computes the number of whole years between the given dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start date, inclusive
     * @param endExclusive   the end date, exclusive
     * @return the number of years between the dates, or {@code 0} if either
     *         date is {@code null}
     */
    public static long yearsBetween(LocalDate startInclusive, LocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return 0L;
        return ChronoUnit.YEARS.between(startInclusive, endExclusive);
    }

    /**
     * Computes the number of whole Jalali years between the given dates.
     *
     * <p>The result is negative if {@code startInclusive} is after
     * {@code endExclusive}.
     *
     * @param startInclusive the start Jalali date, inclusive
     * @param endExclusive   the end Jalali date, exclusive
     * @return the number of years between the dates, or {@code 0} if either date is {@code null}
     */
    public static long yearsBetween(JalaliLocalDate startInclusive, JalaliLocalDate endExclusive) {
        if (startInclusive == null || endExclusive == null) return 0L;
        return ChronoUnit.YEARS.between(startInclusive, endExclusive);
    }

    private static DateTimeFormatter createFormatter(String pattern, ZoneId zoneId) {
        return createFormatter(pattern, zoneId, Locale.getDefault());
    }

    private static DateTimeFormatter createFormatter(String pattern, ZoneId zoneId, Locale locale) {
        String effectivePattern = hasText(pattern) ? pattern : ISO_DATE_TIME_PATTERN;
        return ofPattern(effectivePattern, resolveLocale(locale)).withZone(resolveZone(zoneId));
    }

    private static JalaliDateTimeFormatter createJalaliFormatter(String pattern, Locale locale) {
        return JalaliDateTimeFormatter.ofPattern(pattern, resolveLocale(locale));
    }

    private static JalaliDateTimeFormatter createJalaliFormatter(String pattern, ZoneId zoneId, Locale locale) {
        JalaliDateTimeFormatter formatter = createJalaliFormatter(pattern, locale);
        return (zoneId == null) ? formatter : formatter.withZone(zoneId);
    }

    private static Locale resolveLocale(Locale locale) {
        return defaultIfNull(locale, Locale.getDefault());
    }

    private static String resolvePattern(String pattern, String defaultPattern) {
        return hasText(pattern) ? pattern : defaultPattern;
    }

    private static ZoneId resolveUtcZone(ZoneId zoneId) {
        return defaultIfNull(zoneId, ZoneOffset.UTC);
    }

    private static ZoneId resolveZone(ZoneId zoneId) {
        return defaultIfNull(zoneId, ZoneId.systemDefault());
    }
}
