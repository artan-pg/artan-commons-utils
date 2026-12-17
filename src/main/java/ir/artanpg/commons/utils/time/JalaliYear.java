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
import java.time.chrono.Chronology;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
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
import static java.time.temporal.ChronoField.EPOCH_DAY;
import static java.time.temporal.ChronoField.YEAR;

/**
 * A year in the Jalali (Persian) calendar system, such as {@code 1403}.
 *
 * <p>{@code JalaliYear} is an immutable date-time object that represents a year.
 * Any field that can be derived from a year can be obtained.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliYear extends AbstractJalaliTemporalAccessor
        implements Temporal, TemporalAdjuster, Comparable<JalaliYear> {

    /**
     * The minimum supported year.
     */
    public static final int MIN_VALUE = 1;

    /**
     * The maximum supported year.
     */
    public static final int MAX_VALUE = 3177;

    @Serial
    private static final long serialVersionUID = 493162412876697430L;

    private static final String UNABLE_TO_OBTAIN_YEAR = "Unable to obtain JalaliYear from TemporalAccessor: ";

    /**
     * The year value.
     */
    private final int year;

    private JalaliYear(int year) {
        this.year = year;
    }

    /**
     * Obtains the current year from the system clock in the default time-zone.
     *
     * @return the current year
     */
    public static JalaliYear now() {
        return now(Clock.systemDefaultZone());
    }

    /**
     * Obtains the current year from the system clock in the specified
     * time-zone.
     *
     * @param zone the zone to use
     * @return the current year
     */
    public static JalaliYear now(ZoneId zone) {
        return now(Clock.system(zone));
    }

    /**
     * Obtains the current year from the specified clock.
     *
     * @param clock the clock to use
     * @return the current year
     */
    public static JalaliYear now(Clock clock) {
        JalaliLocalDate now = JalaliLocalDate.now(clock);
        return of(now.getYear());
    }

    /**
     * Obtains an instance of {@code JalaliYear}.
     *
     * @param jalaliYear the year to represent, from {@code MIN_VALUE} to {@code MAX_VALUE}
     * @return the year
     * @throws DateTimeException if the year is invalid
     */
    public static JalaliYear of(int jalaliYear) {
        if (jalaliYear < MIN_VALUE || jalaliYear > MAX_VALUE) {
            throw new DateTimeException("Invalid value for Year: " + jalaliYear);
        }
        return new JalaliYear(jalaliYear);
    }

    /**
     * Obtains an instance of {@code JalaliYear} from a temporal object.
     *
     * <p>A temporal object that exposes an epoch-day is converted through its
     * equivalent Jalali date. Any other temporal object must use the Jalali
     * chronology. For example, a Gregorian {@link java.time.Year} is rejected
     * instead of being reinterpreted as a Jalali year.
     *
     * @param temporal the temporal object to convert
     * @return the year
     * @throws DateTimeException if unable to convert, or if the temporal
     *                           object does not use the Jalali chronology
     */
    public static JalaliYear from(TemporalAccessor temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_ACCESSOR_CANNOT_BE_NULL);

        if (temporal instanceof JalaliYear jalaliYear) return jalaliYear;
        if (temporal instanceof JalaliLocalDate date) return of(date.getYear());

        Chronology chronology = temporal.query(TemporalQueries.chronology());
        if (temporal.isSupported(EPOCH_DAY)) {
            return of(JalaliChronology.INSTANCE.dateEpochDay(temporal.getLong(EPOCH_DAY)).getYear());
        }

        boolean hasYear = temporal.isSupported(YEAR) || temporal.isSupported(ChronoField.YEAR_OF_ERA);
        if (hasYear && !JalaliChronology.INSTANCE.equals(chronology)) {
            throw new DateTimeException(UNABLE_TO_OBTAIN_YEAR + temporal + OF_TYPE + temporal.getClass().getName() +
                    ", as it does not use the Jalali chronology");
        }

        if (temporal.isSupported(YEAR)) {
            requireJalaliEra(temporal);
            return of(temporal.get(YEAR));
        }
        if (temporal.isSupported(ChronoField.YEAR_OF_ERA)) {
            requireJalaliEra(temporal);
            long yearOfEra = temporal.getLong(ChronoField.YEAR_OF_ERA);
            return of(toIntExact(yearOfEra));
        }

        throw new DateTimeException(UNABLE_TO_OBTAIN_YEAR + temporal + OF_TYPE + temporal.getClass().getName());
    }

    /**
     * Obtains an instance of {@code JalaliYear} from a text string.
     *
     * @param text the text to parse
     * @return the parsed year
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliYear parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ofPattern("u", Locale.ROOT));
    }

    /**
     * Obtains an instance of {@code JalaliYear} from a text string using a specific formatter.
     *
     * <p>A formatter without a chronology defaults to Jalali. A different
     * chronology must supply a complete date to determine the Jalali year.
     *
     * @param text      the text to parse
     * @param formatter the formatter to use
     * @return the parsed year
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliYear parse(CharSequence text, DateTimeFormatter formatter) {
        ObjectUtils.requireNonNull(formatter, FORMATTER_CANNOT_BE_NULL);
        return AbstractJalaliTemporal.parsingFormatter(formatter).parse(text, JalaliYear::from);
    }

    /**
     * Gets the year value.
     *
     * @return the year, from {@code MIN_VALUE} to {@code MAX_VALUE}
     */
    public int getValue() {
        return year;
    }

    /**
     * Checks if the year is a leap year.
     *
     * @return true if the year is a leap year
     */
    public boolean isLeap() {
        return JalaliChronology.INSTANCE.isLeapYear(year);
    }

    /**
     * Gets the length of this year in days.
     *
     * @return the length of the year in days, 365 or 366
     */
    public int length() {
        return isLeap() ? DAYS_IN_LEAP_YEAR : DAYS_IN_NON_LEAP_YEAR;
    }

    /**
     * Checks whether the specified month and day-of-month form a valid date
     * in this year.
     *
     * <p>For example, Esfand 30 is valid only in a leap year.
     *
     * @param month      the month-of-year to check
     * @param dayOfMonth the day-of-month to check
     * @return true if the month and day-of-month are valid for this year
     */
    public boolean isValidMonthDay(JalaliMonth month, int dayOfMonth) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);
        return dayOfMonth >= 1 && dayOfMonth <= month.length(isLeap());
    }

    /**
     * Combines this year with a month and day to create a {@code JalaliLocalDate}.
     *
     * @param month      the month-of-year to use
     * @param dayOfMonth the day-of-month to use
     * @return the Jalali date formed from this year and the specified month and day
     * @throws DateTimeException if the day is invalid for the month and year
     */
    public JalaliLocalDate atMonthDay(JalaliMonth month, int dayOfMonth) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);
        return JalaliLocalDate.of(year, month, dayOfMonth);
    }

    /**
     * Combines this year with a day-of-year to create a {@code JalaliLocalDate}.
     *
     * @param dayOfYear the day-of-year to use
     * @return the Jalali date formed from this year and the specified day-of-year
     * @throws DateTimeException if the day-of-year is invalid
     */
    public JalaliLocalDate atDay(int dayOfYear) {
        return JalaliChronology.INSTANCE.dateYearDay(year, dayOfYear);
    }

    /**
     * Returns a copy of this year with the specified amount added.
     *
     * @param amountToAdd the amount to add
     * @param unit        the unit of the amount to add
     * @return a {@code JalaliYear} based on this year with the specified amount added
     * @throws DateTimeException                if the addition cannot be made
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public JalaliYear plus(long amountToAdd, TemporalUnit unit) {
        if (unit instanceof ChronoUnit chronoUnit) {
            return switch (chronoUnit) {
                case YEARS -> plusYears(amountToAdd);
                case DECADES -> plusYears(multiplyExact(amountToAdd, YEARS_PER_DECADE));
                case CENTURIES -> plusYears(multiplyExact(amountToAdd, YEARS_PER_CENTURY));
                case MILLENNIA -> plusYears(multiplyExact(amountToAdd, YEARS_PER_MILLENNIUM));
                case ERAS -> with(ChronoField.ERA, addExact(getLong(ChronoField.ERA), amountToAdd));
                default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_UNIT + unit);
            };
        }
        return unit.addTo(this, amountToAdd);
    }

    /**
     * Returns a copy of this year with the specified number of years added.
     *
     * @param yearsToAdd the years to add
     * @return a {@code JalaliYear} based on this year with the years added
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliYear plusYears(long yearsToAdd) {
        if (yearsToAdd == 0) return this;
        return of(ValueRange.of(MIN_VALUE, MAX_VALUE).checkValidIntValue(year + yearsToAdd, YEAR));
    }

    /**
     * Returns a copy of this year with the specified amount subtracted.
     *
     * @param amountToSubtract the amount to subtract
     * @param unit             the unit of the amount to subtract
     * @return a {@code JalaliYear} based on this year with the specified amount subtracted
     * @throws DateTimeException                if the subtraction cannot be made
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public JalaliYear minus(long amountToSubtract, TemporalUnit unit) {
        return (amountToSubtract == Long.MIN_VALUE) ?
                plus(Long.MAX_VALUE, unit).plus(1, unit) : plus(-amountToSubtract, unit);
    }

    /**
     * Returns a copy of this year with the specified number of years subtracted.
     *
     * @param yearsToSubtract the years to subtract
     * @return a {@code JalaliYear} based on this year with the years subtracted
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliYear minusYears(long yearsToSubtract) {
        return plusYears(yearsToSubtract == Long.MIN_VALUE ? Long.MAX_VALUE : -yearsToSubtract);
    }

    /**
     * Returns an adjusted copy of this year.
     *
     * @param adjuster the adjuster to use
     * @return a {@code JalaliYear} based on this with the adjustment made
     * @throws DateTimeException if unable to make the adjustment
     */
    @Override
    public JalaliYear with(TemporalAdjuster adjuster) {
        return (JalaliYear) adjuster.adjustInto(this);
    }

    /**
     * Returns a copy of this year with the specified field set to a new value.
     *
     * @param field    the field to set
     * @param newValue the new value of the field
     * @return a {@code JalaliYear} based on this with the specified field set
     * @throws DateTimeException                if the field cannot be set
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public JalaliYear with(TemporalField field, long newValue) {
        if (!(field instanceof ChronoField chronoField)) return field.adjustInto(this, newValue);

        chronoField.checkValidValue(newValue);

        return switch (chronoField) {
            case YEAR_OF_ERA, YEAR -> of(toIntExact(newValue));
            case ERA -> {
                range(ChronoField.ERA).checkValidValue(newValue, ChronoField.ERA);
                yield this;
            }
            default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        };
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
            return chronoField == YEAR || chronoField == ChronoField.YEAR_OF_ERA || chronoField == ChronoField.ERA;
        }
        return field != null && field.isSupportedBy(this);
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
                case YEARS, DECADES, CENTURIES, MILLENNIA, ERAS -> true;
                default -> false;
            };
        }
        return unit != null && unit.isSupportedBy(this);
    }

    /**
     * Gets the value of the specified field as a long.
     *
     * @param field the field to get
     * @return the value for the field
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField chronoField) {
            return switch (chronoField) {
                case YEAR_OF_ERA, YEAR -> year;
                case ERA -> JalaliEra.AHS.getValue();
                default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
            };
        }
        return field.getFrom(this);
    }

    /**
     * Gets the range of valid values for the specified field.
     *
     * @param field the field to query
     * @return the range of valid values
     */
    @Override
    public ValueRange range(TemporalField field) {
        if (field == YEAR || field == ChronoField.YEAR_OF_ERA) return ValueRange.of(MIN_VALUE, MAX_VALUE);
        if (field == ChronoField.ERA) return ValueRange.of(JalaliEra.AHS.getValue(), JalaliEra.AHS.getValue());
        return Temporal.super.range(field);
    }

    /**
     * Queries this year using the specified query.
     *
     * @param <R>   the type of the result
     * @param query the query to invoke
     * @return the query result
     */
    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.chronology()) return (R) JalaliChronology.INSTANCE;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.YEARS;
        return Temporal.super.query(query);
    }

    /**
     * Adjusts the specified temporal object to have this year.
     *
     * @param temporal the target object to be adjusted
     * @return the adjusted object
     */
    @Override
    public Temporal adjustInto(Temporal temporal) {
        requireJalaliChronology(temporal);
        return temporal.with(YEAR, year);
    }

    /**
     * Calculates the amount of time until another year in terms of the specified unit.
     *
     * @param endExclusive the end year
     * @param unit         the unit to measure the amount in
     * @return the amount of time between this year and the end year
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        JalaliYear end = JalaliYear.from(endExclusive);

        if (unit instanceof ChronoUnit chronoUnit) {
            int yearsUntil = end.year - year;
            return switch (chronoUnit) {
                case YEARS -> yearsUntil;
                case DECADES -> yearsUntil / YEARS_PER_DECADE;
                case CENTURIES -> yearsUntil / YEARS_PER_CENTURY;
                case MILLENNIA -> yearsUntil / YEARS_PER_MILLENNIUM;
                case ERAS -> end.getLong(ChronoField.ERA) - getLong(ChronoField.ERA);
                default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_UNIT + unit);
            };
        }

        return unit.between(this, end);
    }

    /**
     * Compares this year to another year.
     *
     * @param other the other year to compare to
     * @return the comparator value
     */
    @Override
    public int compareTo(JalaliYear other) {
        ObjectUtils.requireNonNull(other, OTHER_CANNOT_BE_NULL);
        return Integer.compare(year, other.year);
    }

    /**
     * Checks if this year is after the specified year.
     *
     * @param other the other year to compare to
     * @return true if this is after the specified year
     */
    public boolean isAfter(JalaliYear other) {
        ObjectUtils.requireNonNull(other, OTHER_CANNOT_BE_NULL);
        return year > other.year;
    }

    /**
     * Checks if this year is before the specified year.
     *
     * @param other the other year to compare to
     * @return true if this is before the specified year
     */
    public boolean isBefore(JalaliYear other) {
        ObjectUtils.requireNonNull(other, OTHER_CANNOT_BE_NULL);
        return year < other.year;
    }

    private static void requireJalaliEra(TemporalAccessor temporal) {
        if (temporal.isSupported(ChronoField.ERA)) {
            JalaliEra.requireValid(toIntExact(temporal.getLong(ChronoField.ERA)));
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliYear other)) return false;
        return year == other.year;
    }

    @Override
    public int hashCode() {
        return year;
    }

    @Override
    public String toString() {
        return Integer.toString(year);
    }

    /**
     * Creates the serialization proxy for this year.
     *
     * @return the serialization proxy
     */
    @Serial
    private Object writeReplace() {
        return new SerialProxy(year);
    }

    private record SerialProxy(int year) implements Serializable {

        @Serial
        private static final long serialVersionUID = -3317728450931688412L;

        @Serial
        private Object readResolve() {
            return JalaliYear.of(year);
        }
    }
}
