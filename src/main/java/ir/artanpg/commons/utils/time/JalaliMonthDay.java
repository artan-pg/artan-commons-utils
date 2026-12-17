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
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQuery;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Locale;

import static java.lang.Math.min;
import static java.time.temporal.ChronoField.DAY_OF_MONTH;
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;

/**
 * A month-day in the Jalali (Persian) calendar system, such as {@code --01-01}.
 *
 * <p>{@code JalaliMonthDay} is an immutable date-time object that represents
 * the combination of a month and day-of-month. Any field that can be derived
 * from a month-day, such as the quarter of the year, can be obtained.
 *
 * <p>This class does not store or represent a year, time or time-zone.
 * For example, the value "Farvardin 1" can be stored in a
 * {@code JalaliMonthDay}.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliMonthDay extends AbstractJalaliTemporalAccessor
        implements TemporalAdjuster, Comparable<JalaliMonthDay> {

    @Serial
    private static final long serialVersionUID = -2183471920364518291L;

    private static final int ESFAND_LEAP_DAY = 30;
    private static final int MONTH_DAY_TEXT_LENGTH = 7;

    private static final String ILLEGAL_DAY_PREFIX = "Illegal value for DayOfMonth field, value ";
    private static final String ILLEGAL_DAY_MIDDLE = " is not valid for month ";

    /**
     * The month-of-year.
     */
    private final int month;

    /**
     * The day-of-month.
     */
    private final int day;

    private JalaliMonthDay(int month, int day) {
        this.month = month;
        this.day = day;
    }

    /**
     * Adjusts the specified temporal object to have this month-day.
     *
     * @param temporal the target object to be adjusted
     * @return the adjusted object
     * @throws DateTimeException if the temporal does not use the Jalali chronology
     */
    @Override
    public Temporal adjustInto(Temporal temporal) {
        requireJalaliChronology(temporal);

        Temporal adjusted = temporal.with(MONTH_OF_YEAR, month);

        return adjusted.with(DAY_OF_MONTH, min(adjusted.range(DAY_OF_MONTH).getMaximum(), day));
    }

    /**
     * Combines this month-day with a year to create a
     * {@code JalaliLocalDate}.
     *
     * <p>If this month-day is Esfand 30 and the year is not a leap year, the
     * day is clamped to Esfand 29.
     *
     * @param year the year to use
     * @return the Jalali date formed from this month-day and the specified year
     * @throws DateTimeException if the year is invalid
     */
    public JalaliLocalDate atYear(int year) {
        return JalaliLocalDate.of(year, month, isValidYear(year) ? day : JalaliMonth.of(month).minLength());
    }

    /**
     * Compares this month-day to another month-day.
     *
     * @param other the other month-day to compare to
     * @return the comparator value
     */
    @Override
    public int compareTo(JalaliMonthDay other) {
        ObjectUtils.requireNonNull(other, OTHER_CANNOT_BE_NULL);
        int cmp = Integer.compare(month, other.month);
        return cmp == 0 ? Integer.compare(day, other.day) : cmp;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliMonthDay other)) return false;
        return month == other.month && day == other.day;
    }

    /**
     * Obtains an instance of {@code JalaliMonthDay} from a temporal object.
     *
     * <p>A temporal object that exposes an epoch-day is converted through its
     * equivalent Jalali date. Any other temporal object must use the Jalali
     * chronology. For example, a Gregorian {@link java.time.MonthDay} is
     * rejected instead of being reinterpreted as a Jalali month-day.
     *
     * @param temporal the temporal object to convert
     * @return the month-day
     * @throws DateTimeException if unable to convert
     */
    public static JalaliMonthDay from(TemporalAccessor temporal) {
        if (temporal instanceof JalaliMonthDay jalaliMonthDay) return jalaliMonthDay;

        return fromTemporal(
                temporal, "JalaliMonthDay", source -> of(source.get(MONTH_OF_YEAR), source.get(DAY_OF_MONTH)));
    }

    /**
     * Gets the day-of-month field, from 1 to 31.
     *
     * @return the day-of-month
     */
    public int getDayOfMonth() {
        return day;
    }

    /**
     * Gets the value of the specified field as a long.
     *
     * @param field the field to get
     * @return the value for the field
     * @throws DateTimeException                if a value for the field cannot be obtained
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public long getLong(TemporalField field) {
        if (field == MONTH_OF_YEAR) return month;
        if (field == DAY_OF_MONTH) return day;
        if (field instanceof ChronoField) throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        return field.getFrom(this);
    }

    /**
     * Gets the month-of-year using the {@link JalaliMonth} enum.
     *
     * @return the month-of-year
     */
    public JalaliMonth getMonth() {
        return JalaliMonth.of(month);
    }

    /**
     * Gets the month-of-year field, from 1 to 12.
     *
     * @return the month value
     */
    public int getMonthValue() {
        return month;
    }

    @Override
    public int hashCode() {
        return (month << 6) + day;
    }

    /**
     * Checks if this month-day is after the specified month-day.
     *
     * @param other the other month-day to compare to
     * @return true if this is after the specified month-day
     */
    public boolean isAfter(JalaliMonthDay other) {
        return isAfterComparable(this, other);
    }

    /**
     * Checks if this month-day is before the specified month-day.
     *
     * @param other the other month-day to compare to
     * @return true if this is before the specified month-day
     */
    public boolean isBefore(JalaliMonthDay other) {
        return isBeforeComparable(this, other);
    }

    /**
     * Checks if the specified field is supported.
     *
     * @param field the field to check
     * @return true if the field is supported
     */
    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField chronoField) {
            return chronoField == MONTH_OF_YEAR || chronoField == DAY_OF_MONTH;
        }
        return isSupportedByCustomField(field);
    }

    /**
     * Checks if this month-day is valid for the specified year.
     *
     * <p>Esfand 30 is valid only in a leap year.
     *
     * @param year the year to validate against
     * @return true if this month-day is valid for the year
     */
    public boolean isValidYear(int year) {
        return day != ESFAND_LEAP_DAY || month != MONTHS_IN_YEAR || JalaliChronology.INSTANCE.isLeapYear(year);
    }

    /**
     * Obtains the current month-day from the system clock in the default
     * time-zone.
     *
     * @return the current month-day
     */
    public static JalaliMonthDay now() {
        return now(Clock.systemDefaultZone());
    }

    /**
     * Obtains the current month-day from the system clock in the specified
     * time-zone.
     *
     * @param zone the zone to use
     * @return the current month-day
     */
    public static JalaliMonthDay now(ZoneId zone) {
        return now(systemClock(zone));
    }

    /**
     * Obtains the current month-day from the specified clock.
     *
     * @param clock the clock to use
     * @return the current month-day
     */
    public static JalaliMonthDay now(Clock clock) {
        JalaliLocalDate now = JalaliLocalDate.now(clock);
        return of(now.getMonthValue(), now.getDayOfMonth());
    }

    /**
     * Obtains an instance of {@code JalaliMonthDay} from a month and day.
     *
     * @param month      the month-of-year to represent, from 1 to 12
     * @param dayOfMonth the day-of-month to represent, from 1 to 31
     * @return the month-day
     * @throws DateTimeException if either value is invalid
     */
    public static JalaliMonthDay of(int month, int dayOfMonth) {
        return of(JalaliMonth.of(month), dayOfMonth);
    }

    /**
     * Obtains an instance of {@code JalaliMonthDay} from a month and day.
     *
     * @param month      the month-of-year to represent
     * @param dayOfMonth the day-of-month to represent, from 1 to 31
     * @return the month-day
     * @throws DateTimeException if the day is invalid for the month
     */
    public static JalaliMonthDay of(JalaliMonth month, int dayOfMonth) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);

        DAY_OF_MONTH.checkValidValue(dayOfMonth);
        if (dayOfMonth > month.maxLength()) {
            throw new DateTimeException(ILLEGAL_DAY_PREFIX + dayOfMonth + ILLEGAL_DAY_MIDDLE + month.name());
        }

        return new JalaliMonthDay(month.getValue(), dayOfMonth);
    }

    /**
     * Obtains an instance of {@code JalaliMonthDay} from a text string such as
     * {@code --01-01}.
     *
     * @param text the text to parse
     * @return the parsed month-day
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliMonthDay parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ofPattern("--MM-dd", Locale.ROOT));
    }

    /**
     * Obtains an instance of {@code JalaliMonthDay} from a text string using a
     * specific formatter.
     *
     * <p>A formatter without a chronology defaults to Jalali.
     *
     * @param text      the text to parse
     * @param formatter the formatter to use
     * @return the parsed month-day
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliMonthDay parse(CharSequence text, DateTimeFormatter formatter) {
        return parseWithFormatter(text, formatter, JalaliMonthDay::from);
    }

    /**
     * Queries this month-day using the specified query.
     *
     * @param <R>   the type of the result
     * @param query the query to invoke
     * @return the query result, {@code null} may be returned
     */
    @Override
    public <R> R query(TemporalQuery<R> query) {
        R chronology = queryChronology(query);
        return chronology != null ? chronology : super.query(query);
    }

    /**
     * Gets the range of valid values for the specified field.
     *
     * @param field the field to query the range for
     * @return the range of valid values for the field
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public ValueRange range(TemporalField field) {
        if (field == MONTH_OF_YEAR) return ValueRange.of(1, MONTHS_IN_YEAR);
        if (field == DAY_OF_MONTH) {
            JalaliMonth jalaliMonth = JalaliMonth.of(month);
            return ValueRange.of(1, jalaliMonth.minLength(), jalaliMonth.maxLength());
        }
        return super.range(field);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder(MONTH_DAY_TEXT_LENGTH);
        return appendMonthDay(builder, month, day).toString();
    }

    /**
     * Returns a copy of this month-day with the month-of-year altered.
     *
     * <p>If the day-of-month is invalid for the new month, it is clamped to
     * the last valid day of that month.
     *
     * @param month the month-of-year to set
     * @return the month-day based on this with the requested month
     */
    public JalaliMonthDay with(JalaliMonth month) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);

        if (month.getValue() == this.month) return this;

        int newDay = min(day, month.maxLength());

        return new JalaliMonthDay(month.getValue(), newDay);
    }

    /**
     * Returns a copy of this month-day with the day-of-month altered.
     *
     * @param dayOfMonth the day-of-month to set, from 1 to 31
     * @return the month-day based on this with the requested day
     * @throws DateTimeException if the day is invalid for the month
     */
    public JalaliMonthDay withDayOfMonth(int dayOfMonth) {
        if (this.day == dayOfMonth) return this;
        return of(month, dayOfMonth);
    }

    /**
     * Returns a copy of this month-day with the month-of-year altered.
     *
     * <p>If the day-of-month is invalid for the new month, it is clamped to
     * the last valid day of that month.
     *
     * @param month the month-of-year to set, from 1 to 12
     * @return the month-day based on this with the requested month
     * @throws DateTimeException if the month is invalid
     */
    public JalaliMonthDay withMonth(int month) {
        return with(JalaliMonth.of(month));
    }

    /**
     * Creates the serialization proxy for this month-day.
     *
     * @return the serialization proxy
     */
    @Serial
    private Object writeReplace() {
        return new SerialProxy(month, day);
    }

    private record SerialProxy(int month, int day) implements Serializable {

        @Serial
        private static final long serialVersionUID = 5912048718234561027L;

        @Serial
        private Object readResolve() {
            return JalaliMonthDay.of(month, day);
        }
    }
}
