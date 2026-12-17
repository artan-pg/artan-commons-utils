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
import ir.artanpg.commons.utils.time.chrono.JalaliEra;

import java.io.Serial;
import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Locale;

import static java.lang.Math.addExact;
import static java.lang.Math.multiplyExact;
import static java.lang.Math.toIntExact;
import static java.time.temporal.ChronoField.ERA;
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;
import static java.time.temporal.ChronoField.PROLEPTIC_MONTH;
import static java.time.temporal.ChronoField.YEAR;

/**
 * A year-month in the Jalali (Persian) calendar system, such as {@code 1403-01}.
 *
 * <p>{@code JalaliYearMonth} is an immutable date-time object that represents
 * the combination of a year and month. Any field that can be derived from a
 * year-month, such as the quarter of the year or leap year flag, can be
 * obtained.
 *
 * <p>This class does not store or represent a day, time or time-zone.
 * For example, the value "Farvardin 1403" can be stored in a
 * {@code JalaliYearMonth}.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliYearMonth extends AbstractJalaliTemporalAccessor
        implements Temporal, TemporalAdjuster, Comparable<JalaliYearMonth> {

    @Serial
    private static final long serialVersionUID = -3848973192407519623L;

    private static final int YEAR_MONTH_TEXT_LENGTH = 7;

    private static final long MIN_PROLEPTIC_MONTH = (long) JalaliYear.MIN_VALUE * MONTHS_IN_YEAR;
    private static final long MAX_PROLEPTIC_MONTH = (long) JalaliYear.MAX_VALUE * MONTHS_IN_YEAR + (MONTHS_IN_YEAR - 1);

    /**
     * The year.
     */
    private final int year;

    /**
     * The month-of-year.
     */
    private final int month;

    private JalaliYearMonth(int year, int month) {
        JalaliChronology.INSTANCE.range(YEAR).checkValidValue(year, YEAR);
        MONTH_OF_YEAR.checkValidValue(month);
        this.year = year;
        this.month = month;
    }

    /**
     * Adjusts the specified temporal object to have this year-month.
     *
     * @param temporal the target object to be adjusted
     * @return the adjusted object
     * @throws DateTimeException if the temporal does not use the Jalali chronology
     */
    @Override
    public Temporal adjustInto(Temporal temporal) {
        requireJalaliChronology(temporal);
        return temporal.with(PROLEPTIC_MONTH, getProlepticMonth());
    }

    /**
     * Combines this year-month with a day-of-month to create a
     * {@code JalaliLocalDate}.
     *
     * @param dayOfMonth the day-of-month to use
     * @return the Jalali date formed from this year-month and the specified day
     * @throws DateTimeException if the day is invalid for the month
     */
    public JalaliLocalDate atDay(int dayOfMonth) {
        return JalaliLocalDate.of(year, month, dayOfMonth);
    }

    /**
     * Returns a {@code JalaliLocalDate} at the end of the month.
     *
     * @return the last valid date of this year-month
     */
    public JalaliLocalDate atEndOfMonth() {
        return JalaliLocalDate.of(year, month, lengthOfMonth());
    }

    /**
     * Compares this year-month to another year-month.
     *
     * @param other the other year-month to compare to
     * @return the comparator value
     */
    @Override
    public int compareTo(JalaliYearMonth other) {
        ObjectUtils.requireNonNull(other, OTHER_CANNOT_BE_NULL);
        int cmp = Integer.compare(year, other.year);
        return cmp == 0 ? Integer.compare(month, other.month) : cmp;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliYearMonth other)) return false;
        return year == other.year && month == other.month;
    }

    /**
     * Obtains an instance of {@code JalaliYearMonth} from a temporal object.
     *
     * <p>A temporal object that exposes an epoch-day is converted through its
     * equivalent Jalali date. Any other temporal object must use the Jalali
     * chronology. For example, a Gregorian {@link java.time.YearMonth} is
     * rejected instead of being reinterpreted as a Jalali year-month.
     *
     * @param temporal the temporal object to convert
     * @return the year-month
     * @throws DateTimeException if unable to convert
     */
    public static JalaliYearMonth from(TemporalAccessor temporal) {
        if (temporal instanceof JalaliYearMonth jalaliYearMonth) return jalaliYearMonth;
        return fromTemporal(temporal, "JalaliYearMonth", source -> of(source.get(YEAR), source.get(MONTH_OF_YEAR)));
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
        if (field instanceof ChronoField chronoField) {
            return switch (chronoField) {
                case MONTH_OF_YEAR -> month;
                case PROLEPTIC_MONTH -> getProlepticMonth();
                case YEAR_OF_ERA, YEAR -> year;
                case ERA -> JalaliEra.AHS.getValue();
                default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
            };
        }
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

    private long getProlepticMonth() {
        return prolepticMonth(year, month);
    }

    /**
     * Gets the year field.
     *
     * @return the year, from 1 to 3177
     */
    public int getYear() {
        return year;
    }

    @Override
    public int hashCode() {
        return year ^ (month << 27);
    }

    /**
     * Checks if this year-month is after the specified year-month.
     *
     * @param other the other year-month to compare to
     * @return true if this is after the specified year-month
     */
    public boolean isAfter(JalaliYearMonth other) {
        return isAfterComparable(this, other);
    }

    /**
     * Checks if this year-month is before the specified year-month.
     *
     * @param other the other year-month to compare to
     * @return true if this is before the specified year-month
     */
    public boolean isBefore(JalaliYearMonth other) {
        return isBeforeComparable(this, other);
    }

    /**
     * Checks if the year is a leap year.
     *
     * @return true if the year is a leap year
     */
    public boolean isLeapYear() {
        return JalaliLocalDate.isLeapYear(year);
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
            return switch (chronoField) {
                case YEAR, YEAR_OF_ERA, MONTH_OF_YEAR, PROLEPTIC_MONTH, ERA -> true;
                default -> false;
            };
        }
        return isSupportedByCustomField(field);
    }

    /**
     * Checks if the specified unit is supported.
     *
     * @param unit the unit to check
     * @return true if the unit is supported
     */
    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit chronoUnit) {
            return switch (chronoUnit) {
                case MONTHS, YEARS, DECADES, CENTURIES, MILLENNIA, ERAS -> true;
                default -> false;
            };
        }
        return unit != null && unit.isSupportedBy(this);
    }

    /**
     * Checks if the day-of-month is valid for this year-month.
     *
     * @param dayOfMonth the day-of-month to check
     * @return true if the day is valid
     */
    public boolean isValidDay(int dayOfMonth) {
        return dayOfMonth >= 1 && dayOfMonth <= lengthOfMonth();
    }

    /**
     * Gets the length of the month in days.
     *
     * @return the length of the month in days
     */
    public int lengthOfMonth() {
        return JalaliMonth.of(month).length(isLeapYear());
    }

    /**
     * Gets the length of the year in days.
     *
     * @return the length of the year in days, 365 or 366
     */
    public int lengthOfYear() {
        return daysInYear(isLeapYear());
    }

    /**
     * Returns a copy of this year-month with the specified amount subtracted.
     *
     * @param amountToSubtract the amount to subtract
     * @return the year-month based on this with the subtraction made
     * @throws DateTimeException if the subtraction cannot be made
     */
    @Override
    public JalaliYearMonth minus(TemporalAmount amountToSubtract) {
        return (JalaliYearMonth) amountToSubtract.subtractFrom(this);
    }

    /**
     * Returns a copy of this year-month with the specified amount subtracted.
     *
     * @param amountToSubtract the amount of the unit to subtract
     * @param unit             the unit of the amount to subtract
     * @return the year-month based on this with the specified amount subtracted
     * @throws DateTimeException                if the subtraction cannot be made
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public JalaliYearMonth minus(long amountToSubtract, TemporalUnit unit) {
        return (JalaliYearMonth) subtractAmount(this, amountToSubtract, unit);
    }

    /**
     * Returns a copy of this year-month with the specified number of months
     * subtracted.
     *
     * @param monthsToSubtract the months to subtract
     * @return the year-month based on this with the months subtracted
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliYearMonth minusMonths(long monthsToSubtract) {
        return plusMonths(negateAmount(monthsToSubtract));
    }

    /**
     * Returns a copy of this year-month with the specified number of years
     * subtracted.
     *
     * @param yearsToSubtract the years to subtract
     * @return the year-month based on this with the years subtracted
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliYearMonth minusYears(long yearsToSubtract) {
        return plusYears(negateAmount(yearsToSubtract));
    }

    /**
     * Obtains the current year-month from the system clock in the default
     * time-zone.
     *
     * @return the current year-month
     */
    public static JalaliYearMonth now() {
        return now(Clock.systemDefaultZone());
    }

    /**
     * Obtains the current year-month from the system clock in the specified
     * time-zone.
     *
     * @param zone the zone to use
     * @return the current year-month
     */
    public static JalaliYearMonth now(ZoneId zone) {
        return now(systemClock(zone));
    }

    /**
     * Obtains the current year-month from the specified clock.
     *
     * @param clock the clock to use
     * @return the current year-month
     */
    public static JalaliYearMonth now(Clock clock) {
        JalaliLocalDate now = JalaliLocalDate.now(clock);
        return of(now.getYear(), now.getMonthValue());
    }

    /**
     * Obtains an instance of {@code JalaliYearMonth} from a year and month.
     *
     * @param year  the year to represent, from 1 to 3177
     * @param month the month-of-year to represent, from 1 to 12
     * @return the year-month
     * @throws DateTimeException if either value is invalid
     */
    public static JalaliYearMonth of(int year, int month) {
        return new JalaliYearMonth(year, month);
    }

    /**
     * Obtains an instance of {@code JalaliYearMonth} from a year and month.
     *
     * @param year  the year to represent, from 1 to 3177
     * @param month the month-of-year to represent
     * @return the year-month
     * @throws DateTimeException if the year is invalid
     */
    public static JalaliYearMonth of(int year, JalaliMonth month) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);
        return of(year, month.getValue());
    }

    private static JalaliYearMonth ofProlepticMonth(long prolepticMonth) {
        return new JalaliYearMonth(yearOfProlepticMonth(prolepticMonth), monthOfProlepticMonth(prolepticMonth));
    }

    /**
     * Obtains an instance of {@code JalaliYearMonth} from a text string such
     * as {@code 1403-01}.
     *
     * @param text the text to parse
     * @return the parsed year-month
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliYearMonth parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ofPattern("uuuu-MM", Locale.ROOT));
    }

    /**
     * Obtains an instance of {@code JalaliYearMonth} from a text string using
     * a specific formatter.
     *
     * <p>A formatter without a chronology defaults to Jalali.
     *
     * @param text      the text to parse
     * @param formatter the formatter to use
     * @return the parsed year-month
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliYearMonth parse(CharSequence text, DateTimeFormatter formatter) {
        return parseWithFormatter(text, formatter, JalaliYearMonth::from);
    }

    /**
     * Returns a copy of this year-month with the specified amount added.
     *
     * @param amountToAdd the amount to add
     * @return the year-month based on this with the addition made
     * @throws DateTimeException if the addition cannot be made
     */
    @Override
    public JalaliYearMonth plus(TemporalAmount amountToAdd) {
        return (JalaliYearMonth) amountToAdd.addTo(this);
    }

    /**
     * Returns a copy of this year-month with the specified amount added.
     *
     * @param amountToAdd the amount of the unit to add
     * @param unit        the unit of the amount to add
     * @return the year-month based on this with the specified amount added
     * @throws DateTimeException                if the addition cannot be made
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public JalaliYearMonth plus(long amountToAdd, TemporalUnit unit) {
        if (!(unit instanceof ChronoUnit chronoUnit)) return unit.addTo(this, amountToAdd);

        return switch (chronoUnit) {
            case MONTHS -> plusMonths(amountToAdd);
            case YEARS -> plusYears(amountToAdd);
            case DECADES -> plusYears(multiplyExact(amountToAdd, YEARS_PER_DECADE));
            case CENTURIES -> plusYears(multiplyExact(amountToAdd, YEARS_PER_CENTURY));
            case MILLENNIA -> plusYears(multiplyExact(amountToAdd, YEARS_PER_MILLENNIUM));
            case ERAS -> with(ERA, addExact(getLong(ERA), amountToAdd));
            default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_UNIT + unit);
        };
    }

    /**
     * Returns a copy of this year-month with the specified number of months
     * added.
     *
     * @param monthsToAdd the months to add
     * @return the year-month based on this with the months added
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliYearMonth plusMonths(long monthsToAdd) {
        if (monthsToAdd == 0) return this;
        return ofProlepticMonth(addMonthsToProlepticMonth(year, month, monthsToAdd));
    }

    /**
     * Returns a copy of this year-month with the specified number of years
     * added.
     *
     * @param yearsToAdd the years to add
     * @return the year-month based on this with the years added
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliYearMonth plusYears(long yearsToAdd) {
        if (yearsToAdd == 0) return this;
        return new JalaliYearMonth(addYearsToYear(year, yearsToAdd), month);
    }

    /**
     * Queries this year-month using the specified query.
     *
     * @param <R>   the type of the result
     * @param query the query to invoke
     * @return the query result
     */
    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        R chronology = queryChronology(query);
        if (chronology != null) return chronology;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.MONTHS;
        return Temporal.super.query(query);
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
        if (field instanceof ChronoField chronoField) {
            return switch (chronoField) {
                case MONTH_OF_YEAR -> ValueRange.of(1, MONTHS_IN_YEAR);
                case PROLEPTIC_MONTH -> ValueRange.of(MIN_PROLEPTIC_MONTH, MAX_PROLEPTIC_MONTH);
                case YEAR_OF_ERA, YEAR -> ValueRange.of(JalaliYear.MIN_VALUE, JalaliYear.MAX_VALUE);
                case ERA -> ValueRange.of(JalaliEra.AHS.getValue(), JalaliEra.AHS.getValue());
                default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
            };
        }
        return field.rangeRefinedBy(this);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder(YEAR_MONTH_TEXT_LENGTH);
        return appendYearMonth(builder, year, month).toString();
    }

    /**
     * Calculates the amount of time until another year-month in terms of the
     * specified unit.
     *
     * @param endExclusive the end year-month, exclusive
     * @param unit         the unit to measure the amount in
     * @return the amount of time between this year-month and the end year-month
     * @throws DateTimeException                if the amount cannot be calculated
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        ObjectUtils.requireNonNull(endExclusive, END_EXCLUSIVE_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(unit, TEMPORAL_UNIT_CANNOT_BE_NULL);

        JalaliYearMonth end = JalaliYearMonth.from(endExclusive);

        if (unit instanceof ChronoUnit chronoUnit) {
            if (chronoUnit == ChronoUnit.ERAS) return eraDifference(end, this);
            return monthsToUnit(end.getProlepticMonth() - getProlepticMonth(), chronoUnit);
        }

        return unit.between(this, end);
    }

    /**
     * Returns an adjusted copy of this year-month.
     *
     * @param adjuster the adjuster to use
     * @return the adjusted year-month
     * @throws DateTimeException if unable to make the adjustment
     */
    @Override
    public JalaliYearMonth with(TemporalAdjuster adjuster) {
        return (JalaliYearMonth) adjuster.adjustInto(this);
    }

    /**
     * Returns a copy of this year-month with the specified field set to a new
     * value.
     *
     * @param field    the field to set
     * @param newValue the new value of the field
     * @return the year-month based on this with the field set
     * @throws DateTimeException                if the field cannot be set
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public JalaliYearMonth with(TemporalField field, long newValue) {
        if (!(field instanceof ChronoField chronoField)) return field.adjustInto(this, newValue);

        chronoField.checkValidValue(newValue);
        return switch (chronoField) {
            case MONTH_OF_YEAR -> withMonth(toIntExact(newValue));
            case PROLEPTIC_MONTH -> plusMonths(newValue - getProlepticMonth());
            case YEAR_OF_ERA, YEAR -> withYear(toIntExact(newValue));
            case ERA -> {
                range(ERA).checkValidValue(newValue, ERA);
                yield this;
            }
            default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        };
    }

    /**
     * Returns a copy of this year-month with the month-of-year altered.
     *
     * @param month the month-of-year to set, from 1 to 12
     * @return the year-month based on this with the requested month
     * @throws DateTimeException if the month is invalid
     */
    public JalaliYearMonth withMonth(int month) {
        return new JalaliYearMonth(year, month);
    }

    /**
     * Returns a copy of this year-month with the year altered.
     *
     * @param year the year to set, from 1 to 3177
     * @return the year-month based on this with the requested year
     * @throws DateTimeException if the year is invalid
     */
    public JalaliYearMonth withYear(int year) {
        return new JalaliYearMonth(year, month);
    }

    /**
     * Creates the serialization proxy for this year-month.
     *
     * @return the serialization proxy
     */
    @Serial
    private Object writeReplace() {
        return new SerialProxy(year, month);
    }

    private record SerialProxy(int year, int month) implements Serializable {

        @Serial
        private static final long serialVersionUID = -6190821673957491432L;

        @Serial
        private Object readResolve() {
            return JalaliYearMonth.of(year, month);
        }
    }
}
