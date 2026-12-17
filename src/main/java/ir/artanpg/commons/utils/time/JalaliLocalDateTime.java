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

package ir.artanpg.commons.utils.time;

import ir.artanpg.commons.utils.ObjectUtils;
import ir.artanpg.commons.utils.time.chrono.JalaliChronology;

import java.io.Serial;
import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.chrono.ChronoLocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQuery;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;

import static java.lang.Math.addExact;
import static java.lang.Math.floorDiv;
import static java.lang.Math.floorMod;
import static java.lang.Math.multiplyExact;
import static java.lang.Math.subtractExact;
import static java.time.temporal.ChronoField.EPOCH_DAY;
import static java.time.temporal.ChronoField.NANO_OF_DAY;

/**
 * A date-time without a time-zone in the Jalali calendar system.
 *
 * <p>This class stores a {@link JalaliLocalDate} and a {@link LocalTime}.
 * The date component follows the Jalali calendar while the time component
 * follows the ISO-8601 wall-clock model. The class is immutable and
 * thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliLocalDateTime extends AbstractJalaliTemporalAccessor
        implements ChronoLocalDateTime<JalaliLocalDate> {

    @Serial
    private static final long serialVersionUID = -7201307280369563513L;

    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final long NANOS_PER_MINUTE = 60L * NANOS_PER_SECOND;
    private static final long NANOS_PER_HOUR = 60L * NANOS_PER_MINUTE;
    private static final long NANOS_PER_DAY = 24L * NANOS_PER_HOUR;
    private static final long MICROS_PER_DAY = NANOS_PER_DAY / 1_000L;
    private static final long MILLIS_PER_DAY = NANOS_PER_DAY / 1_000_000L;
    private static final long SECONDS_PER_DAY = 86_400L;
    private static final long MINUTES_PER_DAY = 1_440L;
    private static final long HOURS_PER_DAY = 24L;
    private static final long NANOS_PER_MICRO = 1_000L;
    private static final long NANOS_PER_MILLI = 1_000_000L;
    private static final long HALF_DAYS_PER_DAY = 2L;
    private static final long NANOS_PER_HALF_DAY = 12L * NANOS_PER_HOUR;

    private static final String UNIT_CANNOT_BE_NULL = "The unit cannot be null";

    /**
     * The Jalali calendar date component.
     */
    private final JalaliLocalDate date;

    /**
     * The ISO local time component.
     */
    private final LocalTime time;

    private JalaliLocalDateTime(JalaliLocalDate date, LocalTime time) {
        this.date = ObjectUtils.requireNonNull(date, "The date cannot be null");
        this.time = ObjectUtils.requireNonNull(time, "The time cannot be null");
    }

    /**
     * Obtains an instance from a Jalali date and a time.
     *
     * @param date the Jalali date
     * @param time the local time
     * @return the date-time
     */
    public static JalaliLocalDateTime of(JalaliLocalDate date, LocalTime time) {
        return new JalaliLocalDateTime(date, time);
    }

    /**
     * Obtains an instance from year, month, day, hour and minute.
     *
     * @param year   the Jalali year
     * @param month  the Jalali month, from 1 to 12
     * @param day    the day of month
     * @param hour   the hour, from 0 to 23
     * @param minute the minute, from 0 to 59
     * @return the date-time
     */
    public static JalaliLocalDateTime of(int year, int month, int day, int hour, int minute) {
        return of(year, month, day, hour, minute, 0, 0);
    }

    /**
     * Obtains an instance from year, month, day, hour, minute and second.
     *
     * @param year   the Jalali year
     * @param month  the Jalali month, from 1 to 12
     * @param day    the day of month
     * @param hour   the hour, from 0 to 23
     * @param minute the minute, from 0 to 59
     * @param second the second, from 0 to 59
     * @return the date-time
     */
    public static JalaliLocalDateTime of(int year, int month, int day, int hour, int minute, int second) {
        return of(year, month, day, hour, minute, second, 0);
    }

    /**
     * Obtains an instance from year, month, day, hour, minute, second and
     * nanosecond.
     *
     * @param year         the Jalali year
     * @param month        the Jalali month, from 1 to 12
     * @param day          the day of month
     * @param hour         the hour, from 0 to 23
     * @param minute       the minute, from 0 to 59
     * @param second       the second, from 0 to 59
     * @param nanoOfSecond the nanosecond, from 0 to 999,999,999
     * @return the date-time
     */
    public static JalaliLocalDateTime of(int year, int month, int day,
                                         int hour, int minute, int second, int nanoOfSecond) {
        return of(JalaliLocalDate.of(year, month, day), LocalTime.of(hour, minute, second, nanoOfSecond));
    }

    /**
     * Obtains an instance using a {@link JalaliMonth} and hour/minute fields.
     *
     * @param year   the Jalali year
     * @param month  the Jalali month
     * @param day    the day of month
     * @param hour   the hour, from 0 to 23
     * @param minute the minute, from 0 to 59
     * @return the date-time
     */
    public static JalaliLocalDateTime of(int year, JalaliMonth month, int day,
                                         int hour, int minute) {
        return of(JalaliLocalDate.of(year, month, day), LocalTime.of(hour, minute));
    }

    /**
     * Obtains an instance using a {@link JalaliMonth} and hour/minute/second
     * fields.
     *
     * @param year   the Jalali year
     * @param month  the Jalali month
     * @param day    the day of month
     * @param hour   the hour, from 0 to 23
     * @param minute the minute, from 0 to 59
     * @param second the second, from 0 to 59
     * @return the date-time
     */
    public static JalaliLocalDateTime of(int year, JalaliMonth month, int day,
                                         int hour, int minute, int second) {
        return of(JalaliLocalDate.of(year, month, day), LocalTime.of(hour, minute, second));
    }

    /**
     * Obtains an instance using a {@link JalaliMonth} and complete time
     * fields.
     *
     * @param year         the Jalali year
     * @param month        the Jalali month
     * @param day          the day of month
     * @param hour         the hour, from 0 to 23
     * @param minute       the minute, from 0 to 59
     * @param second       the second, from 0 to 59
     * @param nanoOfSecond the nanosecond, from 0 to 999,999,999
     * @return the date-time
     */
    public static JalaliLocalDateTime of(int year, JalaliMonth month, int day,
                                         int hour, int minute, int second, int nanoOfSecond) {
        return of(JalaliLocalDate.of(year, month, day), LocalTime.of(hour, minute, second, nanoOfSecond));
    }

    /**
     * Obtains an instance using a {@link JalaliMonth} and a local time.
     *
     * @param year  the Jalali year
     * @param month the Jalali month
     * @param day   the day of month
     * @param time  the local time
     * @return the date-time
     */
    public static JalaliLocalDateTime of(int year, JalaliMonth month, int day, LocalTime time) {
        return of(JalaliLocalDate.of(year, month, day), time);
    }

    /**
     * Obtains the current date-time from the system clock in the default
     * time-zone.
     *
     * @return the current date-time
     */
    public static JalaliLocalDateTime now() {
        return now(Clock.systemDefaultZone());
    }

    /**
     * Obtains the current date-time from the system clock in the specified
     * zone.
     *
     * @param zone the zone to use
     * @return the current date-time
     */
    public static JalaliLocalDateTime now(ZoneId zone) {
        return now(Clock.system(ObjectUtils.requireNonNull(zone, ZONE_CANNOT_BE_NULL)));
    }

    /**
     * Obtains the current date-time from the specified clock.
     *
     * @param clock the clock to use
     * @return the current date-time
     */
    public static JalaliLocalDateTime now(Clock clock) {
        ObjectUtils.requireNonNull(clock, CLOCK_CANNOT_BE_NULL);
        LocalDateTime isoNow = LocalDateTime.now(clock);
        return of(JalaliLocalDate.fromGregorian(isoNow.toLocalDate()), isoNow.toLocalTime());
    }

    /**
     * Obtains an instance from a temporal object.
     *
     * <p>The date is interpreted by its epoch day when available, allowing an
     * ISO date-time or an instant-derived local date-time to be converted to
     * the corresponding Jalali date-time. A local time must be present.
     *
     * @param temporal the temporal object to convert
     * @return the Jalali date-time
     * @throws DateTimeException if conversion is not possible
     */
    public static JalaliLocalDateTime from(TemporalAccessor temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);
        if (temporal instanceof JalaliLocalDateTime jalaliDateTime) return jalaliDateTime;

        try {
            JalaliLocalDate jalaliDate = JalaliChronology.INSTANCE.date(temporal);
            LocalTime localTime = LocalTime.from(temporal);
            return of(jalaliDate, localTime);
        } catch (DateTimeException ex) {
            throw new DateTimeException("Unable to obtain JalaliLocalDateTime from TemporalAccessor: " + temporal +
                    OF_TYPE + temporal.getClass().getName(), ex);
        }
    }

    /**
     * Obtains an instance from a text string such as {@code 1403-01-01T12:30}.
     *
     * @param text the text to parse
     * @return the parsed date-time
     */
    public static JalaliLocalDateTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME.withChronology(JalaliChronology.INSTANCE));
    }

    /**
     * Obtains an instance from text using the specified formatter.
     *
     * <p>The formatter's chronology is respected, defaulting to Jalali when absent.
     *
     * @param text      the text to parse
     * @param formatter the formatter to use
     * @return the parsed date-time
     */
    public static JalaliLocalDateTime parse(CharSequence text, DateTimeFormatter formatter) {
        ObjectUtils.requireNonNull(formatter, FORMATTER_CANNOT_BE_NULL);
        return AbstractJalaliTemporal.parsingFormatter(formatter).parse(text, JalaliLocalDateTime::from);
    }

    /**
     * Converts a Gregorian {@link LocalDateTime} to the equivalent Jalali date-time.
     *
     * @param dateTime the Gregorian date-time
     * @return the equivalent Jalali date-time
     */
    public static JalaliLocalDateTime fromGregorian(LocalDateTime dateTime) {
        ObjectUtils.requireNonNull(dateTime, DATE_TIME_CANNOT_BE_NULL);
        return of(JalaliLocalDate.fromGregorian(dateTime.toLocalDate()), dateTime.toLocalTime());
    }

    /**
     * Gets the Jalali date component.
     *
     * @return the Jalali date
     */
    @Override
    public JalaliLocalDate toLocalDate() {
        return date;
    }

    /**
     * Gets the local time component.
     *
     * @return the local time
     */
    @Override
    public LocalTime toLocalTime() {
        return time;
    }

    /**
     * Gets the year field.
     *
     * @return the Jalali year
     */
    public int getYear() {
        return date.getYear();
    }

    /**
     * Gets the month field.
     *
     * @return the Jalali month
     */
    public JalaliMonth getMonth() {
        return date.getMonth();
    }

    /**
     * Gets the month-of-year field, from 1 to 12.
     *
     * @return the month value
     */
    public int getMonthValue() {
        return date.getMonthValue();
    }

    /**
     * Gets the day-of-month field.
     *
     * @return the day of month
     */
    public int getDayOfMonth() {
        return date.getDayOfMonth();
    }

    /**
     * Gets the day-of-year field.
     *
     * @return the day of year
     */
    public int getDayOfYear() {
        return date.getDayOfYear();
    }

    /**
     * Gets the Jalali day of week.
     *
     * @return the day of week, with Saturday as value 1
     */
    public JalaliDayOfWeek getDayOfWeek() {
        return date.getDayOfWeek();
    }

    /**
     * Gets the hour field.
     *
     * @return the hour, from 0 to 23
     */
    public int getHour() {
        return time.getHour();
    }

    /**
     * Gets the minute field.
     *
     * @return the minute, from 0 to 59
     */
    public int getMinute() {
        return time.getMinute();
    }

    /**
     * Gets the second field.
     *
     * @return the second, from 0 to 59
     */
    public int getSecond() {
        return time.getSecond();
    }

    /**
     * Gets the nanosecond field.
     *
     * @return the nanosecond, from 0 to 999,999,999
     */
    public int getNano() {
        return time.getNano();
    }

    /**
     * Checks whether the specified field is supported.
     *
     * @param field the field to check, null returns false
     * @return true if the field is supported
     */
    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField chronoField) return chronoField.isDateBased() || chronoField.isTimeBased();
        return field != null && field.isSupportedBy(this);
    }

    /**
     * Checks whether the specified unit is supported.
     *
     * @param unit the unit to check, null returns false
     * @return true if the unit is supported
     */
    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit chronoUnit) return chronoUnit != ChronoUnit.FOREVER;
        return unit != null && unit.isSupportedBy(this);
    }

    /**
     * Gets the refined range of valid values for the specified field.
     *
     * @param field the field to query
     * @return the valid range
     * @throws DateTimeException if the range cannot be obtained
     */
    @Override
    public ValueRange range(TemporalField field) {
        ObjectUtils.requireNonNull(field, TEMPORAL_FIELD_CANNOT_BE_NULL);

        if (field instanceof ChronoField chronoField) {
            if (chronoField.isTimeBased()) return time.range(field);
            if (chronoField.isDateBased()) return date.range(field);
            throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        }

        return field.rangeRefinedBy(this);
    }

    /**
     * Gets the value of the specified field as a {@code long}.
     *
     * @param field the field to get
     * @return the field value
     * @throws DateTimeException if the field value cannot be obtained
     */
    @Override
    public long getLong(TemporalField field) {
        ObjectUtils.requireNonNull(field, FIELD_CANNOT_BE_NULL);

        if (field instanceof ChronoField chronoField) {
            if (chronoField.isTimeBased()) return time.getLong(field);
            if (chronoField.isDateBased()) return date.getLong(field);
            throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        }

        return field.getFrom(this);
    }

    /**
     * Returns an adjusted copy of this date-time.
     *
     * @param adjuster the adjuster to apply
     * @return the adjusted date-time
     * @throws DateTimeException if the adjustment cannot be made
     */
    @Override
    public JalaliLocalDateTime with(TemporalAdjuster adjuster) {
        ObjectUtils.requireNonNull(adjuster, "The adjuster cannot be null");

        return switch (adjuster) {
            case JalaliLocalDate jalaliDate -> of(jalaliDate, time);
            case LocalTime localTime -> of(date, localTime);
            case JalaliLocalDateTime jalaliDateTime -> jalaliDateTime;
            default -> (JalaliLocalDateTime) adjuster.adjustInto(this);
        };
    }

    /**
     * Returns a copy with the specified field set to a new value.
     *
     * @param field    the field to set
     * @param newValue the new field value
     * @return the adjusted date-time
     * @throws DateTimeException if the value cannot be set
     */
    @Override
    public JalaliLocalDateTime with(TemporalField field, long newValue) {
        ObjectUtils.requireNonNull(field, FIELD_CANNOT_BE_NULL);

        if (field instanceof ChronoField chronoField) {
            if (chronoField.isTimeBased()) return of(date, time.with(field, newValue));
            if (chronoField.isDateBased()) return of(date.with(field, newValue), time);
            throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        }

        return field.adjustInto(this, newValue);
    }

    /**
     * Returns a copy with the specified amount added.
     *
     * @param amountToAdd the amount to add
     * @return the adjusted date-time
     * @throws DateTimeException if the amount cannot be added
     */
    @Override
    public JalaliLocalDateTime plus(TemporalAmount amountToAdd) {
        ObjectUtils.requireNonNull(amountToAdd, AMOUNT_TO_ADD_CANNOT_BE_NULL);
        return (JalaliLocalDateTime) amountToAdd.addTo(this);
    }

    /**
     * Returns a copy with the specified amount of the unit added.
     *
     * @param amountToAdd the amount to add
     * @param unit        the unit to add
     * @return the adjusted date-time
     * @throws DateTimeException                if the amount cannot be added
     * @throws UnsupportedTemporalTypeException if the unit is unsupported
     */
    @Override
    public JalaliLocalDateTime plus(long amountToAdd, TemporalUnit unit) {
        ObjectUtils.requireNonNull(unit, UNIT_CANNOT_BE_NULL);

        if (unit instanceof ChronoUnit chronoUnit) {
            return switch (chronoUnit) {
                case NANOS -> plusNanos(amountToAdd);
                case MICROS -> plusMicros(amountToAdd);
                case MILLIS -> plusMillis(amountToAdd);
                case SECONDS -> plusSeconds(amountToAdd);
                case MINUTES -> plusMinutes(amountToAdd);
                case HOURS -> plusHours(amountToAdd);
                case HALF_DAYS -> plusHalfDays(amountToAdd);
                case DAYS, WEEKS, MONTHS, YEARS, DECADES, CENTURIES, MILLENNIA, ERAS ->
                        of(date.plus(amountToAdd, unit), time);
                default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_UNIT + unit);
            };
        }

        return unit.addTo(this, amountToAdd);
    }

    /**
     * Returns a copy with the specified amount subtracted.
     *
     * @param amountToSubtract the amount to subtract
     * @return the adjusted date-time
     * @throws DateTimeException if the amount cannot be subtracted
     */
    @Override
    public JalaliLocalDateTime minus(TemporalAmount amountToSubtract) {
        ObjectUtils.requireNonNull(amountToSubtract, AMOUNT_TO_SUBTRACT_CANNOT_BE_NULL);
        return (JalaliLocalDateTime) amountToSubtract.subtractFrom(this);
    }

    /**
     * Returns a copy with the specified amount of the unit subtracted.
     *
     * @param amountToSubtract the amount to subtract
     * @param unit             the unit to subtract
     * @return the adjusted date-time
     * @throws DateTimeException if the amount cannot be subtracted
     */
    @Override
    public JalaliLocalDateTime minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ?
                plus(Long.MAX_VALUE, unit).plus(1, unit) : plus(-amountToSubtract, unit);
    }

    /**
     * Returns a copy with the year changed.
     *
     * @param year year value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withYear(int year) {
        return with(ChronoField.YEAR, year);
    }

    /**
     * Returns a copy with the month changed.
     *
     * @param month month value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withMonth(int month) {
        return with(ChronoField.MONTH_OF_YEAR, month);
    }

    /**
     * Returns a copy with the specified Jalali month.
     *
     * @param month the month to set
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withMonth(JalaliMonth month) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);
        return with(ChronoField.MONTH_OF_YEAR, month.getValue());
    }

    /**
     * Returns a copy with the day of month changed.
     *
     * @param dayOfMonth dayOfMonth value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withDayOfMonth(int dayOfMonth) {
        return with(ChronoField.DAY_OF_MONTH, dayOfMonth);
    }

    /**
     * Returns a copy with the day of year changed.
     *
     * @param dayOfYear dayOfYear value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withDayOfYear(int dayOfYear) {
        return with(ChronoField.DAY_OF_YEAR, dayOfYear);
    }

    /**
     * Returns a copy with the hour changed.
     *
     * @param hour hour value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withHour(int hour) {
        return with(ChronoField.HOUR_OF_DAY, hour);
    }

    /**
     * Returns a copy with the minute changed.
     *
     * @param minute minute value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withMinute(int minute) {
        return with(ChronoField.MINUTE_OF_HOUR, minute);
    }

    /**
     * Returns a copy with the second changed.
     *
     * @param second second value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withSecond(int second) {
        return with(ChronoField.SECOND_OF_MINUTE, second);
    }

    /**
     * Returns a copy with the nanosecond changed.
     *
     * @param nanoOfSecond nanoOfSecond value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime withNano(int nanoOfSecond) {
        return with(ChronoField.NANO_OF_SECOND, nanoOfSecond);
    }

    /**
     * Returns a copy with the specified number of years added.
     *
     * @param years years value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusYears(long years) {
        return of(date.plusYears(years), time);
    }

    /**
     * Returns a copy with the specified number of months added.
     *
     * @param months months value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusMonths(long months) {
        return of(date.plusMonths(months), time);
    }

    /**
     * Returns a copy with the specified number of weeks added.
     *
     * @param weeks weeks value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusWeeks(long weeks) {
        return of(date.plusWeeks(weeks), time);
    }

    /**
     * Returns a copy with the specified number of days added.
     *
     * @param days days value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusDays(long days) {
        return of(date.plusDays(days), time);
    }

    /**
     * Returns a copy with the specified number of hours added, carrying into the date when necessary.
     *
     * @param hours hours value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusHours(long hours) {
        return plusTime(hours, HOURS_PER_DAY);
    }

    /**
     * Returns a copy with the specified number of minutes added, carrying into the date when necessary.
     *
     * @param minutes minutes value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusMinutes(long minutes) {
        return plusTime(minutes, MINUTES_PER_DAY);
    }

    /**
     * Returns a copy with the specified number of seconds added, carrying into the date when necessary.
     *
     * @param seconds seconds value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusSeconds(long seconds) {
        return plusTime(seconds, SECONDS_PER_DAY);
    }

    /**
     * Returns a copy with the specified number of milliseconds added.
     *
     * @param millis millis value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusMillis(long millis) {
        return plusTime(millis, MILLIS_PER_DAY);
    }

    /**
     * Returns a copy with the specified number of microseconds added.
     *
     * @param micros micros value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusMicros(long micros) {
        return plusTime(micros, MICROS_PER_DAY);
    }

    /**
     * Returns a copy with the specified number of nanoseconds added.
     *
     * @param nanos nanos value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusNanos(long nanos) {
        return plusTime(nanos, NANOS_PER_DAY);
    }

    private JalaliLocalDateTime plusTime(long amount, long unitsPerDay) {
        long wholeDays = floorDiv(amount, unitsPerDay);
        long remainingNanos = floorMod(amount, unitsPerDay) * (NANOS_PER_DAY / unitsPerDay);
        long newNanoOfDay = time.toNanoOfDay() + remainingNanos;

        if (newNanoOfDay >= NANOS_PER_DAY) {
            wholeDays = addExact(wholeDays, 1L);
            newNanoOfDay -= NANOS_PER_DAY;
        }

        return of(date.plusDays(wholeDays), LocalTime.ofNanoOfDay(newNanoOfDay));
    }

    /**
     * Returns a copy with the specified number of twelve-hour periods added.
     *
     * @param halfDays halfDays value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime plusHalfDays(long halfDays) {
        return plusTime(halfDays, HALF_DAYS_PER_DAY);
    }

    /**
     * Returns a copy with the specified number of years subtracted.
     *
     * @param years years value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusYears(long years) {
        return plusYears(years == Long.MIN_VALUE ? Long.MAX_VALUE : -years);
    }

    /**
     * Returns a copy with the specified number of months subtracted.
     *
     * @param months months value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusMonths(long months) {
        return plusMonths(months == Long.MIN_VALUE ? Long.MAX_VALUE : -months);
    }

    /**
     * Returns a copy with the specified number of weeks subtracted.
     *
     * @param weeks weeks value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusWeeks(long weeks) {
        return plusWeeks(weeks == Long.MIN_VALUE ? Long.MAX_VALUE : -weeks);
    }

    /**
     * Returns a copy with the specified number of days subtracted.
     *
     * @param days days value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusDays(long days) {
        return plusDays(days == Long.MIN_VALUE ? Long.MAX_VALUE : -days);
    }

    /**
     * Returns a copy with the specified number of hours subtracted.
     *
     * @param hours hours value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusHours(long hours) {
        return plusHours(hours == Long.MIN_VALUE ? Long.MAX_VALUE : -hours);
    }

    /**
     * Returns a copy with the specified number of minutes subtracted.
     *
     * @param minutes minutes value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusMinutes(long minutes) {
        return plusMinutes(minutes == Long.MIN_VALUE ? Long.MAX_VALUE : -minutes);
    }

    /**
     * Returns a copy with the specified number of seconds subtracted.
     *
     * @param seconds seconds value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusSeconds(long seconds) {
        return plusSeconds(seconds == Long.MIN_VALUE ? Long.MAX_VALUE : -seconds);
    }

    /**
     * Returns a copy with the specified number of milliseconds subtracted.
     *
     * @param millis millis value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusMillis(long millis) {
        return plusMillis(millis == Long.MIN_VALUE ? Long.MAX_VALUE : -millis);
    }

    /**
     * Returns a copy with the specified number of microseconds subtracted.
     *
     * @param micros micros value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusMicros(long micros) {
        return plusMicros(micros == Long.MIN_VALUE ? Long.MAX_VALUE : -micros);
    }

    /**
     * Returns a copy with the specified number of nanoseconds subtracted.
     *
     * @param nanos nanos value
     * @return the adjusted date-time
     */
    public JalaliLocalDateTime minusNanos(long nanos) {
        return nanos == Long.MIN_VALUE ? plusNanos(Long.MAX_VALUE).plusNanos(1) : plusNanos(-nanos);
    }

    /**
     * Calculates the amount of time until another date-time in the specified unit.
     *
     * @param endExclusive the end date-time, exclusive
     * @param unit         the unit to measure
     * @return the amount between the date-times
     * @throws DateTimeException if the amount cannot be calculated
     */
    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        ObjectUtils.requireNonNull(endExclusive, END_EXCLUSIVE_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(unit, UNIT_CANNOT_BE_NULL);

        JalaliLocalDateTime end = JalaliLocalDateTime.from(endExclusive);

        if (unit instanceof ChronoUnit chronoUnit) {
            if (chronoUnit.isTimeBased()) return untilTimeBased(end, chronoUnit);

            JalaliLocalDate endDate = end.date;
            if (endDate.isAfter(date) && end.time.isBefore(time)) {
                endDate = endDate.minusDays(1);
            } else if (endDate.isBefore(date) && end.time.isAfter(time)) {
                endDate = endDate.plusDays(1);
            }
            return date.until(endDate, unit);
        }

        return unit.between(this, end);
    }

    private long untilTimeBased(JalaliLocalDateTime end, ChronoUnit unit) {
        long daysUntil = date.until(end.date, ChronoUnit.DAYS);
        long nanosUntil = time.until(end.time, ChronoUnit.NANOS);

        if (daysUntil > 0 && nanosUntil < 0) {
            daysUntil--;
            nanosUntil += NANOS_PER_DAY;
        } else if (daysUntil < 0 && nanosUntil > 0) {
            daysUntil++;
            nanosUntil -= NANOS_PER_DAY;
        }

        if (unit == ChronoUnit.NANOS) return addExact(multiplyExact(daysUntil, NANOS_PER_DAY), nanosUntil);
        if (unit == ChronoUnit.MICROS) {
            return addExact(multiplyExact(daysUntil, MICROS_PER_DAY), nanosUntil / NANOS_PER_MICRO);
        }
        if (unit == ChronoUnit.MILLIS) {
            return addExact(multiplyExact(daysUntil, MILLIS_PER_DAY), nanosUntil / NANOS_PER_MILLI);
        }
        if (unit == ChronoUnit.SECONDS) {
            return addExact(multiplyExact(daysUntil, SECONDS_PER_DAY), nanosUntil / NANOS_PER_SECOND);
        }
        if (unit == ChronoUnit.MINUTES) {
            return addExact(multiplyExact(daysUntil, MINUTES_PER_DAY), nanosUntil / NANOS_PER_MINUTE);
        }
        if (unit == ChronoUnit.HOURS) {
            return addExact(multiplyExact(daysUntil, HOURS_PER_DAY), nanosUntil / NANOS_PER_HOUR);
        }

        return addExact(multiplyExact(daysUntil, HALF_DAYS_PER_DAY), nanosUntil / NANOS_PER_HALF_DAY);
    }

    /**
     * Combines this date-time with a time-zone to create a zoned date-time.
     *
     * <p>Gap and overlap resolution follows the same local-time rules as
     * {@link LocalDateTime#atZone(ZoneId)}.
     *
     * @param zone the zone to use
     * @return the zoned date-time
     */
    @Override
    public JalaliZonedDateTime atZone(ZoneId zone) {
        return JalaliZonedDateTime.of(this, ObjectUtils.requireNonNull(zone, ZONE_CANNOT_BE_NULL));
    }

    /**
     * Converts this date-time to an instant using the specified offset.
     *
     * @param offset the offset to use
     * @return the instant
     */
    @Override
    public Instant toInstant(ZoneOffset offset) {
        ObjectUtils.requireNonNull(offset, OFFSET_CANNOT_BE_NULL);
        return Instant.ofEpochSecond(toEpochSecond(offset), time.getNano());
    }

    /**
     * Converts this date-time to epoch seconds using the specified offset.
     *
     * @param offset the offset to use
     * @return the number of seconds from the Java epoch
     */
    @Override
    public long toEpochSecond(ZoneOffset offset) {
        ObjectUtils.requireNonNull(offset, OFFSET_CANNOT_BE_NULL);

        long epochDay = date.toEpochDay();
        long seconds = addExact(multiplyExact(epochDay, SECONDS_PER_DAY), time.toSecondOfDay());

        return subtractExact(seconds, offset.getTotalSeconds());
    }

    /**
     * Converts this date-time to the corresponding Gregorian {@link LocalDateTime}.
     *
     * @return the Gregorian date-time
     */
    public LocalDateTime toGregorian() {
        return date.toGregorian().atTime(time);
    }

    /**
     * Checks whether this date-time is after the specified date-time on the timeline.
     *
     * @param other the other date-time
     * @return true if this date-time is later
     */
    @Override
    public boolean isAfter(ChronoLocalDateTime<?> other) {
        return ChronoLocalDateTime.timeLineOrder().compare(this, other) > 0;
    }

    /**
     * Checks whether this date-time is before the specified date-time on the timeline.
     *
     * @param other the other date-time
     * @return true if this date-time is earlier
     */
    @Override
    public boolean isBefore(ChronoLocalDateTime<?> other) {
        return ChronoLocalDateTime.timeLineOrder().compare(this, other) < 0;
    }

    /**
     * Checks whether this date-time represents the same timeline position as another.
     *
     * @param other the other date-time
     * @return true if both date-times represent the same timeline position
     */
    @Override
    public boolean isEqual(ChronoLocalDateTime<?> other) {
        return ChronoLocalDateTime.timeLineOrder().compare(this, other) == 0;
    }

    /**
     * Queries this date-time using the specified query.
     *
     * @param <R>   the query result type
     * @param query the query to invoke
     * @return the query result
     */
    @Override
    public <R> R query(TemporalQuery<R> query) {
        return ChronoLocalDateTime.super.query(query);
    }

    /**
     * Adjusts the specified temporal to have this date and time.
     *
     * @param temporal the temporal to adjust
     * @return the adjusted temporal
     */
    @Override
    public Temporal adjustInto(Temporal temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);
        return temporal.with(EPOCH_DAY, date.toEpochDay()).with(NANO_OF_DAY, time.toNanoOfDay());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliLocalDateTime other)) return false;
        return date.equals(other.date) && time.equals(other.time);
    }

    @Override
    public int hashCode() {
        return date.hashCode() ^ time.hashCode();
    }

    @Override
    public String toString() {
        return date + "T" + time;
    }

    /**
     * Creates the serialization proxy for this date-time.
     *
     * @return the serialization proxy
     */
    @Serial
    private Object writeReplace() {
        return new SerialProxy(date, time);
    }

    private record SerialProxy(JalaliLocalDate date, LocalTime time) implements Serializable {

        @Serial
        private static final long serialVersionUID = 6291034475812209938L;

        @Serial
        private Object readResolve() {
            return JalaliLocalDateTime.of(date, time);
        }
    }
}
