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
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.ZoneId;
import java.time.chrono.ChronoLocalDate;
import java.time.chrono.ChronoPeriod;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;

import static java.lang.Math.addExact;
import static java.lang.Math.floorMod;
import static java.lang.Math.multiplyExact;
import static java.lang.Math.subtractExact;
import static java.lang.Math.toIntExact;
import static java.time.temporal.ChronoField.ALIGNED_WEEK_OF_MONTH;
import static java.time.temporal.ChronoField.DAY_OF_MONTH;
import static java.time.temporal.ChronoField.DAY_OF_YEAR;
import static java.time.temporal.ChronoField.EPOCH_DAY;
import static java.time.temporal.ChronoField.ERA;
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;
import static java.time.temporal.ChronoField.PROLEPTIC_MONTH;
import static java.time.temporal.ChronoField.YEAR;
import static java.time.temporal.ChronoField.YEAR_OF_ERA;

/**
 * A date in the Jalali (Persian) calendar system.
 *
 * <p>The supported years are 1 through 3177. Dates are calculated
 * arithmetically using 33-year leap cycles, not from astronomical
 * observation, so the result for years far from the present is an
 * approximation of the official Iranian calendar.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliLocalDate extends AbstractJalaliTemporalAccessor implements ChronoLocalDate {

    @Serial
    private static final long serialVersionUID = -2262153660313754190L;

    private static final int[] LEAP_CYCLE_BREAKS = {
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
    };

    private static final long JULIAN_DAY_TO_1970 = 2440588L;

    /**
     * Offset used for day-of-week calculation.
     */
    private static final int DAY_OF_WEEK_OFFSET = 3;

    /**
     * Gregorian year offset for Jalali year 1.
     */
    private static final int GREGORIAN_YEAR_OFFSET = 621;

    /**
     * Factor used in proleptic month packing.
     */
    private static final long PROLEPTIC_MONTH_FACTOR = 32L;

    /**
     * Maximum aligned week of month.
     */
    private static final int MAX_ALIGNED_WEEK_OF_MONTH = 5;

    /**
     * Maximum supported year.
     */
    private static final int MAX_YEAR = 3177;

    /**
     * Epoch days of Nowruz for the years from 0 to {@code MAX_YEAR + 2}.
     */
    private static final long[] NOWRUZ_EPOCH_DAYS = buildNowruzEpochDays();

    /**
     * Leap cycle length in years.
     */
    private static final int LEAP_CYCLE_YEARS = 33;

    /**
     * Minimum supported proleptic month (year 1, month 1).
     */
    private static final long MIN_YEAR_PROLEPTIC_MONTH = 12L;

    /**
     * Maximum supported proleptic month (year 3177, month 12).
     */
    private static final long MAX_YEAR_PROLEPTIC_MONTH = (long) MAX_YEAR * MONTHS_IN_YEAR + 11;

    /**
     * Minimum epoch days represented by this chronology.
     */
    private static final long MIN_EPOCH_DAY = toJulianDay(1, 1, 1) - JULIAN_DAY_TO_1970;

    /**
     * Maximum epoch days represented by this chronology.
     */
    private static final long MAX_EPOCH_DAY =
            toJulianDay(MAX_YEAR, MONTHS_IN_YEAR, JalaliMonth.ESFAND.length(isLeapYear(MAX_YEAR))) - JULIAN_DAY_TO_1970;


    /**
     * Number of leap years in a full cycle.
     */
    private static final int LEAPS_PER_CYCLE = 8;

    /**
     * Rounding offset used when counting leap years in a partial cycle.
     */
    private static final int LEAP_COUNT_ROUNDING_OFFSET = 3;

    /**
     * Day-of-month of Esfand that exists only in leap years.
     */
    private static final int ESFAND_LEAP_DAY = 30;

    /**
     * Maximum year accepted by the Nowruz calculation.
     */
    private static final int MAX_CALCULATION_YEAR = MAX_YEAR + 2;

    /**
     * Size of the precomputed Nowruz epoch-day table.
     */
    private static final int NOWRUZ_EPOCH_DAYS_SIZE = MAX_YEAR + 3;

    /**
     * Initial value of the accumulated Jalali leap days.
     */
    private static final int INITIAL_LEAP_J = -14;

    /**
     * Step in years between Jalali leap years within a cycle.
     */
    private static final int LEAP_CYCLE_STEP_YEARS = 4;

    /**
     * Number of years in a Gregorian leap cycle.
     */
    private static final int GREGORIAN_LEAP_YEARS = 4;

    /**
     * Number of years in a Gregorian century.
     */
    private static final int GREGORIAN_CENTURY_YEARS = 100;

    /**
     * Correction factor for Gregorian centuries.
     */
    private static final int GREGORIAN_CENTURY_CORRECTION = 3;

    /**
     * Offset used in the Gregorian leap-year calculation.
     */
    private static final int GREGORIAN_LEAP_OFFSET = 150;

    /**
     * Base day of March for the Nowruz calculation.
     */
    private static final int NOWRUZ_BASE_DAY = 20;

    /**
     * Length of the canonical date text rendered by {@link #toString()}.
     */
    private static final int DATE_TEXT_LENGTH = 10;

    private static final String INVALID_DATE_PREFIX = "Invalid date ";
    private static final String FIELD_SEPARATOR = " ";

    /**
     * The year.
     */
    private final int year;

    /**
     * The month-of-year.
     */
    private final int month;

    /**
     * The day-of-month.
     */
    private final int day;

    /**
     * Creates a JalaliLocalDate from year, month and day-of-month.
     *
     * @param year       the year to represent
     * @param month      the month-of-year to represent, from 1 to 12
     * @param dayOfMonth the day-of-month to represent
     * @throws DateTimeException if the date is invalid
     */
    private JalaliLocalDate(int year, int month, int dayOfMonth) {
        JalaliChronology.INSTANCE.range(YEAR).checkValidValue(year, YEAR);
        MONTH_OF_YEAR.checkValidValue(month);

        if (dayOfMonth < 1) {
            throw new DateTimeException(INVALID_DATE_PREFIX + JalaliMonth.of(month).name()
                    + FIELD_SEPARATOR + dayOfMonth);
        }

        boolean leapYear = isLeapYear(year);
        int maxDaysOfMonth = JalaliMonth.of(month).length(leapYear);

        if (dayOfMonth > maxDaysOfMonth) {
            if (month == MONTHS_IN_YEAR && dayOfMonth == ESFAND_LEAP_DAY) {
                throw new DateTimeException("Invalid date ESFAND 30, as " + year + " is not a leap year");
            }
            throw new DateTimeException(INVALID_DATE_PREFIX + JalaliMonth.of(month).name()
                    + FIELD_SEPARATOR + dayOfMonth);
        }

        this.year = year;
        this.month = month;
        this.day = dayOfMonth;
    }

    /**
     * Gets the year field.
     *
     * @return the year
     */
    public int getYear() {
        return year;
    }

    /**
     * Gets the month-of-year field as a {@link JalaliMonth}.
     *
     * @return the month
     */
    public JalaliMonth getMonth() {
        return JalaliMonth.of(month);
    }

    /**
     * Gets the month-of-year field from 1 to 12.
     *
     * @return the month-of-year
     */
    public int getMonthValue() {
        return month;
    }

    /**
     * Gets the day-of-month field.
     *
     * @return the day-of-month
     */
    public int getDayOfMonth() {
        return day;
    }

    /**
     * Gets the day-of-year field.
     *
     * @return the day-of-year
     */
    public int getDayOfYear() {
        return JalaliMonth.of(month).daysToFirstOfMonth() + day;
    }

    /**
     * Gets the day-of-week field.
     *
     * @return the day-of-week
     */
    public JalaliDayOfWeek getDayOfWeek() {
        int isoDayOfWeek = floorMod(toEpochDay() + DAY_OF_WEEK_OFFSET, DAYS_IN_WEEK) + 1;
        return JalaliDayOfWeek.fromIso(DayOfWeek.of(isoDayOfWeek));
    }

    /**
     * Obtains the current date from the system clock in the default time-zone.
     *
     * @return the current date
     */
    public static JalaliLocalDate now() {
        return ofEpochDay(LocalDate.now(Clock.systemDefaultZone()).toEpochDay());
    }

    /**
     * Obtains the current date from the system clock in the specified time-zone.
     *
     * @param zone the time-zone to use
     * @return the current date
     */
    public static JalaliLocalDate now(ZoneId zone) {
        return now(systemClock(zone));
    }

    /**
     * Obtains the current date from the specified clock.
     *
     * @param clock the clock to use
     * @return the current date
     */
    public static JalaliLocalDate now(Clock clock) {
        ObjectUtils.requireNonNull(clock, CLOCK_CANNOT_BE_NULL);
        return ofEpochDay(LocalDate.now(clock).toEpochDay());
    }

    /**
     * Obtains an instance of JalaliLocalDate from a year, month and day.
     *
     * @param year       the year to represent
     * @param month      the month-of-year to represent, from 1 to 12
     * @param dayOfMonth the day-of-month to represent, from 1 to 31
     * @return the Jalali date
     * @throws DateTimeException if the value of any field is out of range
     */
    public static JalaliLocalDate of(int year, int month, int dayOfMonth) {
        return new JalaliLocalDate(year, month, dayOfMonth);
    }

    /**
     * Obtains an instance of JalaliLocalDate from a year, month and day.
     *
     * @param year       the year to represent
     * @param month      the month-of-year to represent
     * @param dayOfMonth the day-of-month to represent, from 1 to 31
     * @return the Jalali date
     * @throws DateTimeException if the value of any field is out of range
     */
    public static JalaliLocalDate of(int year, JalaliMonth month, int dayOfMonth) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);
        return new JalaliLocalDate(year, month.getValue(), dayOfMonth);
    }

    /**
     * Obtains a JalaliLocalDate from a Gregorian LocalDate.
     *
     * @param localDate the Gregorian date to convert
     * @return the equivalent Jalali date
     */
    public static JalaliLocalDate fromGregorian(LocalDate localDate) {
        ObjectUtils.requireNonNull(localDate, "The localDate cannot be null");
        return ofEpochDay(localDate.toEpochDay());
    }

    /**
     * Obtains an instance of JalaliLocalDate from a text string.
     *
     * @param text the text to parse
     * @return the parsed Jalali date
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliLocalDate parse(final CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_DATE.withChronology(JalaliChronology.INSTANCE));
    }

    /**
     * Obtains an instance of JalaliLocalDate from a text string using a specific formatter.
     * The formatter's chronology is respected, defaulting to Jalali when absent.
     *
     * @param text      the text to parse
     * @param formatter the formatter to use
     * @return the parsed Jalali date
     * @throws DateTimeException if the text cannot be parsed
     */
    public static JalaliLocalDate parse(final CharSequence text, final DateTimeFormatter formatter) {
        return parseWithFormatter(text, formatter, JalaliLocalDate::from);
    }

    /**
     * Obtains an instance of JalaliLocalDate from a temporal object.
     *
     * @param temporal the temporal object to convert
     * @return the Jalali date
     * @throws DateTimeException if unable to convert
     */
    public static JalaliLocalDate from(final TemporalAccessor temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);
        return JalaliChronology.INSTANCE.date(temporal);
    }

    /**
     * Obtains an instance of JalaliLocalDate from the epoch day count.
     *
     * @param epochDays the number of days from 1970-01-01
     * @return the Jalali date
     */
    public static JalaliLocalDate ofEpochDay(long epochDays) {
        ValueRange.of(MIN_EPOCH_DAY, MAX_EPOCH_DAY).checkValidValue(epochDays, EPOCH_DAY);
        int year = resolveYear(epochDays);
        long nowruz = nowruzEpochDay(year);

        boolean leapYear = isLeapYear(year);
        int day = (int) (epochDays - nowruz) + 1;
        int month;

        for (month = 1; month < MONTHS_IN_YEAR; ++month) {
            if (day > JalaliMonth.of(month).length(leapYear)) {
                day -= JalaliMonth.of(month).length(leapYear);
            } else {
                break;
            }
        }

        return of(year, month, day);
    }

    private static int resolveYear(long epochDays) {
        int low = 0;
        int high = NOWRUZ_EPOCH_DAYS.length - 1;

        while (low < high) {
            int mid = (low + high + 1) >>> 1;
            if (NOWRUZ_EPOCH_DAYS[mid] <= epochDays) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }

        return low;
    }

    /**
     * Obtains an instance of JalaliLocalDate from the Julian day count.
     *
     * @param julianDays the Julian day count
     * @return the Jalali date
     */
    public static JalaliLocalDate ofJulianDays(long julianDays) {
        return ofEpochDay(subtractExact(julianDays, JULIAN_DAY_TO_1970));
    }

    /**
     * Computes the epoch day of Nowruz (1 Farvardin) for a Jalali year.
     *
     * <p>This low-level calendar calculation also accepts years immediately
     * outside the supported date range. Those adjacent years are required
     * to calculate week-based years for dates at the chronology boundaries.
     * The accepted range is 0 through {@code MAX_YEAR + 2}; this method does
     * not imply that dates in those years can be constructed.
     *
     * @param year the Jalali year used for calendar calculation
     * @return the epoch day of 1 Farvardin
     * @throws DateTimeException if the calculation year is outside 0..3179
     */
    public static long epochDayOfNowruz(int year) {
        if (year < 0 || year > MAX_CALCULATION_YEAR) {
            throw new DateTimeException("Invalid Jalali calculation year: " + year);
        }
        return nowruzEpochDay(year);
    }

    /**
     * Gets the epoch day of Nowruz (1 Farvardin) for the given Jalali year.
     *
     * <p>The value is read from the precomputed table, which covers the years
     * from 0 to {@code MAX_YEAR + 2}. Callers must pass a year within that
     * range.
     *
     * @param year the Jalali year
     * @return the epoch day of Nowruz for that year
     */
    private static long nowruzEpochDay(int year) {
        return NOWRUZ_EPOCH_DAYS[year];
    }

    /**
     * Builds the table of Nowruz epoch days for the years from 0 to
     * {@code MAX_YEAR + 2}.
     *
     * @return the table, indexed by Jalali year
     */
    private static long[] buildNowruzEpochDays() {
        long[] epochDays = new long[NOWRUZ_EPOCH_DAYS_SIZE];

        for (int year = 0; year < epochDays.length; year++) {
            epochDays[year] = calculateNowruzEpochDay(year);
        }

        return epochDays;
    }

    /**
     * Calculates the epoch day of Nowruz (1 Farvardin) for the given
     * Jalali year.
     *
     * @param year the Jalali year
     * @return the epoch day of Nowruz for that year
     */
    private static long calculateNowruzEpochDay(int year) {
        int leapJ = INITIAL_LEAP_J;
        int jp = LEAP_CYCLE_BREAKS[0];
        int jump = 0;

        for (int i = 1; i < LEAP_CYCLE_BREAKS.length; i++) {
            jump = LEAP_CYCLE_BREAKS[i] - jp;
            if (year < LEAP_CYCLE_BREAKS[i]) break;

            leapJ += (jump / LEAP_CYCLE_YEARS) * LEAPS_PER_CYCLE + (jump % LEAP_CYCLE_YEARS) / LEAP_CYCLE_STEP_YEARS;
            jp = LEAP_CYCLE_BREAKS[i];
        }

        int n = year - jp;
        leapJ +=
                (n / LEAP_CYCLE_YEARS) * LEAPS_PER_CYCLE + ((n % LEAP_CYCLE_YEARS) + LEAP_COUNT_ROUNDING_OFFSET)
                        / LEAP_CYCLE_STEP_YEARS;
        if (jump % LEAP_CYCLE_YEARS == LEAP_CYCLE_STEP_YEARS && jump - n == LEAP_CYCLE_STEP_YEARS) leapJ++;

        int gregorianYear = year + GREGORIAN_YEAR_OFFSET;
        int leapG = gregorianYear / GREGORIAN_LEAP_YEARS -
                ((gregorianYear / GREGORIAN_CENTURY_YEARS + 1) * GREGORIAN_CENTURY_CORRECTION) /
                        GREGORIAN_LEAP_YEARS - GREGORIAN_LEAP_OFFSET;

        return LocalDate.of(gregorianYear, Month.MARCH, NOWRUZ_BASE_DAY + leapJ - leapG).toEpochDay();
    }

    /**
     * Gets the length of the month represented by this date.
     *
     * @return the length of the month in days
     */
    @Override
    public int lengthOfMonth() {
        JalaliMonth pm = JalaliMonth.of(month);
        return isLeapYear() ? pm.maxLength() : pm.minLength();
    }

    /**
     * Calculates the amount of time until another date in terms of the specified unit.
     *
     * @param endExclusive the end date, exclusive
     * @param unit         the unit to measure the amount in
     * @return the amount of time between this date and the end date
     * @throws DateTimeException                if the amount cannot be calculated
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        ObjectUtils.requireNonNull(endExclusive, TEMPORAL_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(unit, TEMPORAL_UNIT_CANNOT_BE_NULL);

        JalaliLocalDate end = (JalaliLocalDate) getChronology().date(endExclusive);

        if (unit instanceof ChronoUnit chronoUnit) {
            if (chronoUnit == ChronoUnit.DAYS) return daysUntil(end);
            if (chronoUnit == ChronoUnit.WEEKS) return daysUntil(end) / DAYS_IN_WEEK;
            if (chronoUnit == ChronoUnit.ERAS) return eraDifference(end, this);
            return monthsToUnit(monthsUntil(end), chronoUnit);
        }

        return unit.between(this, end);
    }

    /**
     * Calculates the period between this date and another date.
     *
     * @param endDateExclusive the end date, exclusive
     * @return the period between this date and the end date
     * @throws DateTimeException if the period cannot be calculated
     */
    @Override
    public ChronoPeriod until(ChronoLocalDate endDateExclusive) {
        ObjectUtils.requireNonNull(endDateExclusive, END_DATE_EXCLUSIVE_CANNOT_BE_NULL);

        JalaliLocalDate end = JalaliChronology.INSTANCE.date(endDateExclusive);
        long totalMonths = end.getLong(PROLEPTIC_MONTH) - this.getLong(PROLEPTIC_MONTH);
        long days = (end.day - this.day);

        if (totalMonths > 0 && days < 0) {
            totalMonths--;
        } else if (totalMonths < 0 && days > 0) {
            totalMonths++;
        }

        JalaliLocalDate calcDate = this.plusMonths(totalMonths);
        days = end.toEpochDay() - calcDate.toEpochDay();

        long years = totalMonths / MONTHS_IN_YEAR;
        int months = (int) (totalMonths % MONTHS_IN_YEAR);

        return JalaliPeriod.of(toIntExact(years), months, toIntExact(days));
    }

    /**
     * Calculates the number of days between this date and the specified date.
     *
     * @param end the end date
     * @return the number of days until the end date
     */
    private long daysUntil(JalaliLocalDate end) {
        return end.toEpochDay() - toEpochDay();
    }

    /**
     * Calculates the number of months between this date and the specified date.
     *
     * @param end the end date
     * @return the number of months until the end date
     */
    private long monthsUntil(JalaliLocalDate end) {
        long packed1 = getLong(PROLEPTIC_MONTH) * PROLEPTIC_MONTH_FACTOR + getDayOfMonth();
        long packed2 = end.getLong(PROLEPTIC_MONTH) * PROLEPTIC_MONTH_FACTOR + end.getDayOfMonth();
        return (packed2 - packed1) / PROLEPTIC_MONTH_FACTOR;
    }

    /**
     * Checks if the specified field is supported.
     *
     * @param field the field to check
     * @return true if the field is supported
     */
    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField chronoField) return chronoField.isDateBased();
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
        if (unit instanceof ChronoUnit chronoUnit) return chronoUnit.isDateBased();
        return unit != null && unit.isSupportedBy(this);
    }

    /**
     * Gets the length of the year represented by this date.
     *
     * @return the length of the year in days, 365 or 366
     */
    @Override
    public int lengthOfYear() {
        return daysInYear(isLeapYear());
    }

    /**
     * Returns a copy of this date with the specified field set to a new value.
     *
     * @param field    the field to set
     * @param newValue the new value of the field
     * @return a JalaliLocalDate based on this with the specified field set
     * @throws DateTimeException                if the field cannot be set
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public JalaliLocalDate with(TemporalField field, long newValue) {
        if (!(field instanceof ChronoField chronoField)) return field.adjustInto(this, newValue);
        if (!chronoField.isDateBased()) throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);

        range(chronoField).checkValidValue(newValue, chronoField);

        int value = toIntExact(newValue);
        return switch (chronoField) {
            case DAY_OF_WEEK -> plusDays(newValue - getLong(ChronoField.DAY_OF_WEEK));
            case ALIGNED_DAY_OF_WEEK_IN_MONTH -> plusDays(value - getLong(ChronoField.ALIGNED_DAY_OF_WEEK_IN_MONTH));
            case ALIGNED_DAY_OF_WEEK_IN_YEAR -> plusDays(value - getLong(ChronoField.ALIGNED_DAY_OF_WEEK_IN_YEAR));
            case DAY_OF_MONTH -> JalaliLocalDate.of(year, month, value);
            case DAY_OF_YEAR -> plusDays((value - getDayOfYear()));
            case EPOCH_DAY -> ofEpochDay(newValue);
            case ALIGNED_WEEK_OF_MONTH -> plusWeeks(value - getLong(ChronoField.ALIGNED_WEEK_OF_MONTH));
            case ALIGNED_WEEK_OF_YEAR -> plusWeeks(value - getLong(ChronoField.ALIGNED_WEEK_OF_YEAR));
            case MONTH_OF_YEAR -> resolvePreviousValid(year, value, day);
            case PROLEPTIC_MONTH -> plusMonths(newValue - getLong(ChronoField.PROLEPTIC_MONTH));
            case ERA -> this;
            default -> resolvePreviousValid(value, month, day);
        };
    }

    /**
     * Returns an adjusted copy of this date.
     *
     * @param adjuster the adjuster to use
     * @return a JalaliLocalDate based on this with the adjustment made
     * @throws DateTimeException if unable to make the adjustment
     */
    @Override
    public JalaliLocalDate with(TemporalAdjuster adjuster) {
        return (JalaliLocalDate) adjuster.adjustInto(this);
    }

    /**
     * Returns a copy of this date with the specified amount added.
     *
     * @param amountToAdd the amount to add
     * @return a JalaliLocalDate based on this date with the addition made
     * @throws DateTimeException if the addition cannot be made
     */
    @Override
    public JalaliLocalDate plus(TemporalAmount amountToAdd) {
        return (JalaliLocalDate) amountToAdd.addTo(this);
    }

    /**
     * Returns a copy of this date with the specified amount added.
     *
     * @param amountToAdd the amount of the unit to add
     * @param unit        the unit of the amount to add
     * @return a JalaliLocalDate based on this date with the specified amount added
     * @throws DateTimeException                if the addition cannot be made
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public JalaliLocalDate plus(long amountToAdd, TemporalUnit unit) {
        if (!(unit instanceof ChronoUnit chronoUnit)) return unit.addTo(this, amountToAdd);

        return switch (chronoUnit) {
            case DAYS -> plusDays(amountToAdd);
            case WEEKS -> plusWeeks(amountToAdd);
            case MONTHS -> plusMonths(amountToAdd);
            case ERAS -> with(ChronoField.ERA, addExact(getLong(ChronoField.ERA), amountToAdd));
            case YEARS, DECADES, CENTURIES, MILLENNIA -> {
                int newYear = JalaliYear.of(year).plus(amountToAdd, chronoUnit).getValue();
                yield newYear == year ? this : resolvePreviousValid(newYear, month, day);
            }
            default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_UNIT + unit);
        };
    }

    /**
     * Returns a copy of this date with the specified amount subtracted.
     *
     * @param amountToSubtract the amount to subtract
     * @return a JalaliLocalDate based on this date with the subtraction made
     * @throws DateTimeException if the subtraction cannot be made
     */
    @Override
    public JalaliLocalDate minus(TemporalAmount amountToSubtract) {
        return (JalaliLocalDate) amountToSubtract.subtractFrom(this);
    }

    /**
     * Returns a copy of this date with the specified amount subtracted.
     *
     * @param amountToSubtract the amount of the unit to subtract
     * @param unit             the unit of the amount to subtract
     * @return a JalaliLocalDate based on this date with the specified amount subtracted
     * @throws DateTimeException                if the subtraction cannot be made
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public JalaliLocalDate minus(long amountToSubtract, TemporalUnit unit) {
        return (JalaliLocalDate) subtractAmount(this, amountToSubtract, unit);
    }

    /**
     * Returns a copy of this date with the specified number of weeks added.
     *
     * @param weeksToAdd the weeks to add
     * @return a JalaliLocalDate based on this date with the weeks added
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate plusWeeks(long weeksToAdd) {
        return plusDays(multiplyExact(weeksToAdd, DAYS_IN_WEEK));
    }

    /**
     * Returns a copy of this date with the specified number of weeks
     * subtracted.
     *
     * @param weeksToSubtract the weeks to subtract
     * @return a JalaliLocalDate based on this date with the weeks subtracted
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate minusWeeks(long weeksToSubtract) {
        return plusWeeks(negateAmount(weeksToSubtract));
    }

    /**
     * Returns a copy of this date with the specified number of years subtracted.
     *
     * @param yearsToSubtract the years to subtract
     * @return a JalaliLocalDate based on this date with the years subtracted
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate minusYears(long yearsToSubtract) {
        return plusYears(negateAmount(yearsToSubtract));
    }

    /**
     * Returns a copy of this date with the specified number of months subtracted.
     *
     * @param monthsToSubtract the months to subtract
     * @return a JalaliLocalDate based on this date with the months subtracted
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate minusMonths(long monthsToSubtract) {
        return plusMonths(negateAmount(monthsToSubtract));
    }

    /**
     * Returns a copy of this date with the specified number of days subtracted.
     *
     * @param daysToSubtract the days to subtract
     * @return a JalaliLocalDate based on this date with the days subtracted
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate minusDays(long daysToSubtract) {
        return plusDays(negateAmount(daysToSubtract));
    }

    /**
     * Returns a copy of this date with the year altered.
     *
     * <p>If the day-of-month is invalid for the year, it is changed to the
     * last valid day of the month.
     *
     * @param year the year to set in the result, from 1 to 3177
     * @return a JalaliLocalDate based on this date with the requested year
     * @throws DateTimeException if the year value is invalid
     */
    public JalaliLocalDate withYear(int year) {
        return with(YEAR, year);
    }

    /**
     * Returns a copy of this date with the month-of-year altered.
     *
     * <p>If the day-of-month is invalid for the month, it is changed to the
     * last valid day of the month.
     *
     * @param month the month-of-year to set in the result, from 1 to 12
     * @return a JalaliLocalDate based on this date with the requested month
     * @throws DateTimeException if the month-of-year value is invalid
     */
    public JalaliLocalDate withMonth(int month) {
        return with(MONTH_OF_YEAR, month);
    }

    /**
     * Returns a copy of this date with the month-of-year altered.
     *
     * <p>If the day-of-month is invalid for the month, it is changed to the
     * last valid day of the month.
     *
     * @param month the month-of-year to set in the result
     * @return a JalaliLocalDate based on this date with the requested month
     */
    public JalaliLocalDate withMonth(JalaliMonth month) {
        ObjectUtils.requireNonNull(month, MONTH_CANNOT_BE_NULL);
        return with(MONTH_OF_YEAR, month.getValue());
    }

    /**
     * Returns a copy of this date with the day-of-month altered.
     *
     * @param dayOfMonth the day-of-month to set in the result, from 1 to 31
     * @return a JalaliLocalDate based on this date with the requested day
     * @throws DateTimeException if the day-of-month is invalid for the month
     */
    public JalaliLocalDate withDayOfMonth(int dayOfMonth) {
        return with(DAY_OF_MONTH, dayOfMonth);
    }

    /**
     * Returns a copy of this date with the day-of-year altered.
     *
     * @param dayOfYear the day-of-year to set in the result, from 1 to 366
     * @return a JalaliLocalDate based on this date with the requested day
     * @throws DateTimeException if the day-of-year is invalid for the year
     */
    public JalaliLocalDate withDayOfYear(int dayOfYear) {
        return with(DAY_OF_YEAR, dayOfYear);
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
        ObjectUtils.requireNonNull(field, TEMPORAL_FIELD_CANNOT_BE_NULL);
        if (!(field instanceof ChronoField chronoField)) return field.getFrom(this);

        return switch (chronoField) {
            case DAY_OF_WEEK -> getDayOfWeek().toIsoDayOfWeek().getValue();
            case ALIGNED_DAY_OF_WEEK_IN_MONTH -> ((day - 1) % DAYS_IN_WEEK) + 1;
            case ALIGNED_DAY_OF_WEEK_IN_YEAR -> ((getDayOfYear() - 1) % DAYS_IN_WEEK) + 1;
            case DAY_OF_MONTH -> day;
            case DAY_OF_YEAR -> getDayOfYear();
            case EPOCH_DAY -> toEpochDay();
            case ALIGNED_WEEK_OF_MONTH -> ((day - 1) / DAYS_IN_WEEK) + 1;
            case ALIGNED_WEEK_OF_YEAR -> ((getDayOfYear() - 1) / DAYS_IN_WEEK) + 1;
            case MONTH_OF_YEAR -> month;
            case PROLEPTIC_MONTH -> prolepticMonth(year, month);
            case YEAR_OF_ERA, YEAR -> year;
            case ERA -> 1;
            default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        };
    }

    /**
     * Returns a copy of this date with the specified number of years added.
     *
     * @param yearsToAdd the years to add
     * @return a JalaliLocalDate based on this date with the years added
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate plusYears(long yearsToAdd) {
        if (yearsToAdd == 0) return this;
        return resolvePreviousValid(addYearsToYear(year, yearsToAdd), month, day);
    }

    /**
     * Returns a copy of this date with the specified number of months added.
     *
     * @param monthsToAdd the months to add
     * @return a JalaliLocalDate based on this date with the months added
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate plusMonths(long monthsToAdd) {
        if (monthsToAdd == 0) return this;
        return withProlepticMonth(addMonthsToProlepticMonth(year, month, monthsToAdd));
    }

    private JalaliLocalDate withProlepticMonth(long prolepticMonth) {
        return resolvePreviousValid(yearOfProlepticMonth(prolepticMonth), monthOfProlepticMonth(prolepticMonth), day);
    }

    /**
     * Returns a copy of this date with the specified number of days added.
     *
     * @param daysToAdd the days to add
     * @return a JalaliLocalDate based on this date with the days added
     * @throws DateTimeException if the result exceeds the supported range
     */
    public JalaliLocalDate plusDays(long daysToAdd) {
        if (daysToAdd == 0) return this;
        return ofEpochDay(addExact(toEpochDay(), daysToAdd));
    }

    /**
     * Checks if the year is a leap year.
     *
     * @return true if the year is a leap year
     */
    @Override
    public boolean isLeapYear() {
        return isLeapYear(year);
    }

    /**
     * Checks if the specified year is a leap year.
     *
     * @param year the year to check
     * @return true if the year is a leap year
     * @throws DateTimeException if the year is not valid
     */
    public static boolean isLeapYear(int year) {
        if (year < 1 || year > MAX_YEAR) throw new DateTimeException("Invalid Jalali year: " + year);
        return nowruzEpochDay(year + 1) - nowruzEpochDay(year) == DAYS_IN_LEAP_YEAR;
    }

    /**
     * Resolves a date to the previous valid day if the day exceeds the month length.
     *
     * @param year  the year
     * @param month the month
     * @param day   the day
     * @return a valid JalaliLocalDate
     */
    private JalaliLocalDate resolvePreviousValid(int year, int month, int day) {
        boolean leapYear = JalaliChronology.INSTANCE.isLeapYear(year);
        int maxDaysOfMonth = JalaliMonth.of(month).length(leapYear);
        int resolvedDay = Math.min(day, maxDaysOfMonth);
        return JalaliLocalDate.of(year, month, resolvedDay);
    }

    /**
     * Converts this date to a Gregorian LocalDate.
     *
     * @return the equivalent Gregorian date
     */
    public LocalDate toGregorian() {
        return LocalDate.from(this);
    }

    /**
     * Combines this date with a time to create a {@link JalaliLocalDateTime}.
     *
     * @param localTime the local time to combine with
     * @return the Jalali date-time formed from this date and the specified time
     */
    @Override
    public JalaliLocalDateTime atTime(LocalTime localTime) {
        return JalaliLocalDateTime.of(this, localTime);
    }

    /**
     * Converts this date to the Epoch Day.
     *
     * @return the Epoch Day equivalent to this date
     */
    @Override
    public long toEpochDay() {
        return toJulianDay() - JULIAN_DAY_TO_1970;
    }

    /**
     * Converts this date to the Julian Day.
     *
     * @return the Julian Day equivalent to this date
     */
    public long toJulianDay() {
        return toJulianDay(year, month, day);
    }

    /**
     * Converts a Jalali year-month-day to the Julian day count.
     *
     * @param year       the year
     * @param month      the month
     * @param dayOfMonth the day of month
     * @return the Julian day
     */
    static long toJulianDay(int year, int month, int dayOfMonth) {
        long epochDay = addExact(nowruzEpochDay(year), JalaliMonth.of(month).daysToFirstOfMonth());
        epochDay = addExact(epochDay, dayOfMonth - 1L);
        return addExact(epochDay, JULIAN_DAY_TO_1970);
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
            if (chronoField.isDateBased()) {
                return switch (field) {
                    case DAY_OF_MONTH -> ValueRange.of(1, lengthOfMonth());
                    case DAY_OF_YEAR -> ValueRange.of(1, lengthOfYear());
                    case ALIGNED_WEEK_OF_MONTH -> ValueRange.of(1, MAX_ALIGNED_WEEK_OF_MONTH);
                    case PROLEPTIC_MONTH -> ValueRange.of(MIN_YEAR_PROLEPTIC_MONTH, MAX_YEAR_PROLEPTIC_MONTH);
                    case EPOCH_DAY -> ValueRange.of(MIN_EPOCH_DAY, MAX_EPOCH_DAY);
                    case YEAR, YEAR_OF_ERA -> ValueRange.of(1, MAX_YEAR);
                    case ERA -> ValueRange.of(1, 1);
                    default -> field.range();
                };
            }
            throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);
        }
        return field.rangeRefinedBy(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliLocalDate other)) return false;
        return year == other.year && month == other.month && day == other.day;
    }

    @Override
    public int hashCode() {
        return (year & 0xFFFFF800) ^ ((year << 11) + (month << 6) + day);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder(DATE_TEXT_LENGTH);
        return appendZeroPadded(appendYearMonth(builder, year, month).append('-'), day).toString();
    }

    /**
     * Creates the serialization proxy for this date.
     *
     * @return the serialization proxy
     */
    @Serial
    private Object writeReplace() {
        return new SerialProxy(year, month, day);
    }

    private record SerialProxy(int year, int month, int day) implements Serializable {

        @Serial
        private static final long serialVersionUID = -4813920741188257301L;

        @Serial
        private Object readResolve() {
            return JalaliLocalDate.of(year, month, day);
        }
    }
}
