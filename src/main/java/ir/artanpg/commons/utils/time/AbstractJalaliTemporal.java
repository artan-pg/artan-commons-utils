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

import java.io.InvalidObjectException;
import java.io.Serial;
import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.chrono.Chronology;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.function.Function;

import static java.lang.Math.floorDiv;
import static java.lang.Math.floorMod;
import static java.time.temporal.ChronoField.ERA;
import static java.time.temporal.ChronoField.YEAR;

/**
 * Base class for the immutable Jalali calendar value types.
 *
 * <p>This class centralizes the constants, validation messages, chronology
 * helpers, and serialization guard shared by the Jalali temporal classes.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public abstract class AbstractJalaliTemporal implements Serializable {

    static final int MONTHS_IN_YEAR = 12;
    static final int DAYS_IN_WEEK = 7;
    static final int DAYS_IN_NON_LEAP_YEAR = 365;
    static final int DAYS_IN_LEAP_YEAR = 366;
    static final int DECIMAL_BASE = 10;
    static final int YEAR_TEXT_WIDTH = 4;
    static final int YEARS_PER_DECADE = 10;
    static final int YEARS_PER_CENTURY = 100;
    static final int YEARS_PER_MILLENNIUM = 1000;
    static final int MONTHS_IN_DECADE = 120;
    static final int MONTHS_IN_CENTURY = 1200;
    static final int MONTHS_IN_MILLENNIUM = 12000;

    static final String AMOUNT_TO_ADD_CANNOT_BE_NULL = "The amountToAdd cannot be null";
    static final String AMOUNT_TO_SUBTRACT_CANNOT_BE_NULL = "The amountToSubtract cannot be null";
    static final String CLOCK_CANNOT_BE_NULL = "The clock cannot be null";
    static final String DATE_TIME_CANNOT_BE_NULL = "The dateTime cannot be null";
    static final String END_DATE_EXCLUSIVE_CANNOT_BE_NULL = "The endDateExclusive cannot be null";
    static final String END_EXCLUSIVE_CANNOT_BE_NULL = "The endExclusive cannot be null";
    static final String FIELD_CANNOT_BE_NULL = "The field cannot be null";
    static final String FORMATTER_CANNOT_BE_NULL = "The formatter cannot be null";
    static final String LOCALE_CANNOT_BE_NULL = "The locale cannot be null";
    static final String MONTH_CANNOT_BE_NULL = "The month cannot be null";
    static final String OFFSET_CANNOT_BE_NULL = "The offset cannot be null";
    static final String OTHER_CANNOT_BE_NULL = "The other cannot be null";
    static final String TEMPORAL_ACCESSOR_CANNOT_BE_NULL = "The temporal accessor cannot be null";
    static final String TEMPORAL_CANNOT_BE_NULL = "The temporal cannot be null";
    static final String TEMPORAL_FIELD_CANNOT_BE_NULL = "The temporal field cannot be null";
    static final String TEMPORAL_UNIT_CANNOT_BE_NULL = "The temporal unit cannot be null";
    static final String TEXT_STYLE_CANNOT_BE_NULL = "The text style cannot be null";
    static final String ZONE_CANNOT_BE_NULL = "The zone cannot be null";
    static final String UNSUPPORTED_FIELD = "Unsupported field: ";
    static final String UNSUPPORTED_UNIT = "Unsupported unit: ";
    static final String ADJUSTMENT_ONLY_JALALI = "Adjustment only supported on Jalali chronology";
    static final String OF_TYPE = " of type ";
    static final String UNABLE_TO_OBTAIN_PREFIX = "Unable to obtain ";
    static final String FROM_TEMPORAL_ACCESSOR = " from TemporalAccessor: ";

    @Serial
    private static final long serialVersionUID = 6589402967901351235L;

    /**
     * Creates a new instance.
     */
    protected AbstractJalaliTemporal() {
    }

    /**
     * Adds a number of months to a year-month expressed as a proleptic month.
     *
     * @param year        the Jalali year
     * @param month       the month-of-year, from 1 to 12
     * @param monthsToAdd the months to add
     * @return the resulting proleptic month
     */
    static long addMonthsToProlepticMonth(int year, int month, long monthsToAdd) {
        return prolepticMonth(year, month) + monthsToAdd;
    }

    /**
     * Adds a number of years to a year and validates the result.
     *
     * @param year       the base Jalali year
     * @param yearsToAdd the years to add
     * @return the resulting Jalali year
     */
    static int addYearsToYear(int year, long yearsToAdd) {
        return ValueRange.of(JalaliYear.MIN_VALUE, JalaliYear.MAX_VALUE).checkValidIntValue(year + yearsToAdd, YEAR);
    }

    /**
     * Appends a month-day in {@code --MM-dd} form.
     *
     * @param builder the builder to append to
     * @param month   the month-of-year
     * @param day     the day-of-month
     * @return the builder
     */
    static StringBuilder appendMonthDay(StringBuilder builder, int month, int day) {
        return appendZeroPadded(appendZeroPadded(builder.append("--"), month).append('-'), day);
    }

    /**
     * Appends a year padded to the configured minimum width.
     *
     * @param builder the builder to append to
     * @param year    the year to append
     * @return the builder
     */
    static StringBuilder appendYear(StringBuilder builder, int year) {
        int yearDigits = 1;

        for (int threshold = DECIMAL_BASE; threshold <= year; threshold *= DECIMAL_BASE) {
            yearDigits++;
        }

        builder.repeat("0", Math.max(0, YEAR_TEXT_WIDTH - yearDigits));

        return builder.append(year);
    }

    /**
     * Appends a year and month in {@code yyyy-MM} form.
     *
     * @param builder the builder to append to
     * @param year    the Jalali year
     * @param month   the month-of-year
     * @return the builder
     */
    static StringBuilder appendYearMonth(StringBuilder builder, int year, int month) {
        return appendZeroPadded(appendYear(builder, year).append('-'), month);
    }

    /**
     * Appends a decimal value using at least two digits.
     *
     * @param builder the builder to append to
     * @param value   the value to append
     * @return the builder
     */
    static StringBuilder appendZeroPadded(StringBuilder builder, int value) {
        if (value < DECIMAL_BASE) builder.append('0');
        return builder.append(value);
    }

    /**
     * Gets the length of a Jalali year in days.
     *
     * @param leapYear whether the year is a leap year
     * @return 366 for a leap year, otherwise 365
     */
    static int daysInYear(boolean leapYear) {
        return leapYear ? DAYS_IN_LEAP_YEAR : DAYS_IN_NON_LEAP_YEAR;
    }

    /**
     * Computes the difference between the eras of two temporal objects.
     *
     * @param end   the end temporal
     * @param start the start temporal
     * @return the era difference
     */
    static long eraDifference(Temporal end, Temporal start) {
        return end.getLong(ERA) - start.getLong(ERA);
    }

    /**
     * Obtains a Jalali temporal value from a temporal accessor.
     *
     * @param <T>       the resulting type
     * @param temporal  the temporal accessor to convert
     * @param typeName  the name of the resulting type used in error messages
     * @param converter the function that builds the result from a Jalali source
     * @return the converted value
     * @throws DateTimeException if the temporal accessor cannot be converted
     */
    static <T> T fromTemporal(TemporalAccessor temporal, String typeName, Function<TemporalAccessor, T> converter) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_ACCESSOR_CANNOT_BE_NULL);

        TemporalAccessor source = temporal;

        try {
            if (!JalaliChronology.INSTANCE.equals(Chronology.from(source))) source = JalaliLocalDate.from(source);
            return converter.apply(source);
        } catch (DateTimeException ex) {
            throw new DateTimeException(UNABLE_TO_OBTAIN_PREFIX + typeName + FROM_TEMPORAL_ACCESSOR + source +
                    OF_TYPE + source.getClass().getName(), ex);
        }
    }

    /**
     * Gets the chronology of this temporal object.
     *
     * @return the Jalali chronology
     */
    public final Chronology getChronology() {
        return JalaliChronology.INSTANCE;
    }

    /**
     * Checks whether the first comparable value is after the second.
     *
     * @param <T>   the comparable type
     * @param self  the value to compare
     * @param other the value to compare against
     * @return true if {@code self} is after {@code other}
     */
    static <T extends Comparable<T>> boolean isAfterComparable(T self, T other) {
        ObjectUtils.requireNonNull(other, OTHER_CANNOT_BE_NULL);
        return self.compareTo(other) > 0;
    }

    /**
     * Checks whether the first comparable value is before the second.
     *
     * @param <T>   the comparable type
     * @param self  the value to compare
     * @param other the value to compare against
     * @return true if {@code self} is before {@code other}
     */
    static <T extends Comparable<T>> boolean isBeforeComparable(T self, T other) {
        ObjectUtils.requireNonNull(other, OTHER_CANNOT_BE_NULL);
        return self.compareTo(other) < 0;
    }

    /**
     * Resolves the month-of-year from a proleptic month.
     *
     * @param prolepticMonth the proleptic month
     * @return the month-of-year, from 1 to 12
     */
    static int monthOfProlepticMonth(long prolepticMonth) {
        return floorMod(prolepticMonth, MONTHS_IN_YEAR) + 1;
    }

    /**
     * Converts a month count to the requested unit.
     *
     * @param months the number of months
     * @param unit   the target unit
     * @return the amount in the requested unit
     */
    static long monthsToUnit(long months, ChronoUnit unit) {
        return switch (unit) {
            case MONTHS -> months;
            case YEARS -> months / MONTHS_IN_YEAR;
            case DECADES -> months / MONTHS_IN_DECADE;
            case CENTURIES -> months / MONTHS_IN_CENTURY;
            case MILLENNIA -> months / MONTHS_IN_MILLENNIUM;
            default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_UNIT + unit);
        };
    }

    /**
     * Negates an amount, mapping {@code Long.MIN_VALUE} to {@code Long.MAX_VALUE}.
     *
     * @param amount the amount to negate
     * @return the negated amount
     */
    static long negateAmount(long amount) {
        return amount == Long.MIN_VALUE ? Long.MAX_VALUE : -amount;
    }

    /**
     * Parses text with a formatter that defaults to the Jalali chronology.
     *
     * @param <T>       the parsed type
     * @param text      the text to parse
     * @param formatter the formatter to use
     * @param query     the query used to build the result
     * @return the parsed value
     */
    static <T> T parseWithFormatter(CharSequence text, DateTimeFormatter formatter, TemporalQuery<T> query) {
        ObjectUtils.requireNonNull(formatter, FORMATTER_CANNOT_BE_NULL);
        return parsingFormatter(formatter).parse(text, query);
    }

    /**
     * Applies the Jalali chronology to a formatter when none is configured.
     *
     * @param formatter the formatter to inspect
     * @return the formatter with the Jalali chronology
     */
    static DateTimeFormatter parsingFormatter(DateTimeFormatter formatter) {
        return formatter.getChronology() == null ? formatter.withChronology(JalaliChronology.INSTANCE) : formatter;
    }

    /**
     * Calculates the packed proleptic month for a year and month.
     *
     * @param year  the Jalali year
     * @param month the month-of-year, from 1 to 12
     * @return the proleptic month value
     */
    static long prolepticMonth(int year, int month) {
        return (long) year * MONTHS_IN_YEAR + month - 1;
    }

    /**
     * Rejects direct deserialization; instances are restored through their
     * serialization proxies.
     *
     * @return never returns
     * @throws InvalidObjectException always
     */
    @Serial
    protected Object readResolve() throws InvalidObjectException {
        throw new InvalidObjectException("Deserialization via serialization delegate");
    }

    /**
     * Rejects temporal objects that do not use the Jalali chronology.
     *
     * @param temporal the temporal to validate
     * @throws DateTimeException if the temporal does not use the Jalali
     *                           chronology
     */
    static void requireJalaliChronology(Temporal temporal) {
        Chronology chronology = temporal.query(TemporalQueries.chronology());
        if (!JalaliChronology.INSTANCE.equals(chronology)) {
            throw new DateTimeException(ADJUSTMENT_ONLY_JALALI);
        }
    }

    /**
     * Subtracts an amount from a temporal, handling {@code Long.MIN_VALUE}.
     *
     * @param temporal         the temporal to adjust
     * @param amountToSubtract the amount to subtract
     * @param unit             the unit of the amount
     * @return the adjusted temporal
     */
    static Temporal subtractAmount(Temporal temporal, long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ?
                temporal.plus(Long.MAX_VALUE, unit).plus(1, unit) : temporal.plus(-amountToSubtract, unit);
    }

    /**
     * Obtains the system clock for a zone after validating the zone.
     *
     * @param zone the zone to use
     * @return the system clock
     */
    static Clock systemClock(ZoneId zone) {
        return Clock.system(ObjectUtils.requireNonNull(zone, ZONE_CANNOT_BE_NULL));
    }

    /**
     * Resolves the Jalali year from a proleptic month.
     *
     * @param prolepticMonth the proleptic month
     * @return the Jalali year
     */
    static int yearOfProlepticMonth(long prolepticMonth) {
        return ValueRange
                .of(JalaliYear.MIN_VALUE, JalaliYear.MAX_VALUE)
                .checkValidIntValue(floorDiv(prolepticMonth, MONTHS_IN_YEAR), YEAR);
    }
}
