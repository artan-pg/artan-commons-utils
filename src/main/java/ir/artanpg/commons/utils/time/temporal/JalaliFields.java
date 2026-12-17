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

package ir.artanpg.commons.utils.time.temporal;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.JalaliYear;
import ir.artanpg.commons.utils.time.chrono.JalaliChronology;

import java.time.DateTimeException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Map;

import static java.lang.Math.addExact;
import static java.lang.Math.floorDiv;
import static java.lang.Math.floorMod;
import static java.lang.Math.min;
import static java.lang.Math.multiplyExact;
import static java.lang.Math.subtractExact;
import static java.lang.Math.toIntExact;
import static java.time.temporal.ChronoField.DAY_OF_MONTH;
import static java.time.temporal.ChronoField.DAY_OF_YEAR;
import static java.time.temporal.ChronoField.EPOCH_DAY;
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;
import static java.time.temporal.ChronoField.YEAR;
import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.MONTHS;
import static java.time.temporal.ChronoUnit.WEEKS;
import static java.time.temporal.ChronoUnit.YEARS;

/**
 * Fields specific to the Persian (Jalali / Solar Hijri) calendar system.
 *
 * <p>The week starts on Saturday (Saturday = 1, ..., Friday = 7).
 *
 * <p>The first week of a year is the week that contains at least four days
 * of the new year. Equivalently, day 4 of every Jalali year is always in
 * week 1 (this invariant is used to resolve week-based fields).
 *
 * <p>The triple ({@link #WEEK_BASED_YEAR}, {@link #WEEK_OF_YEAR},
 * {@link #DAY_OF_WEEK}) uniquely identifies a date, analogously to the
 * ISO week-date triple. {@link #WEEK_OF_YEAR} plays the role of
 * "week-of-week-based-year". At the supported date-range boundaries, the
 * week-based year can be 0 or 3178 even though constructible calendar years
 * are limited to 1 through 3177.
 *
 * <p>This class is immutable and thread-safe.
 */
public final class JalaliFields {

    /**
     * The field that represents the quarter-of-year.
     *
     * <p>This field allows the quarter-of-year value to be queried and set.
     * The quarter-of-year has values from 1 to 4.
     */
    public static final TemporalField QUARTER_OF_YEAR = Field.QUARTER_OF_YEAR;

    /**
     * The field that represents the day-of-quarter.
     *
     * <p>This field allows the day-of-quarter value to be queried and set.
     * Because Jalali quarters are not the same length, the valid range
     * depends on the quarter:
     * <ul>
     *   <li>Q1 and Q2: 1 to 93 days</li>
     *   <li>Q3: 1 to 90 days</li>
     *   <li>Q4: 1 to 89 days (non-leap) or 1 to 90 days (leap)</li>
     * </ul>
     *
     * <p>The declared {@code #range()} is {@code 1 - 89/93}.
     */
    public static final TemporalField DAY_OF_QUARTER = Field.DAY_OF_QUARTER;

    /**
     * The field that represents the week-of-year.
     *
     * <p>Weeks start on Saturday. The first week of the year is the week
     * that contains at least four days of the new year.
     *
     * <p>This field is equivalent to ISO's "week-of-week-based-year": given
     * a date, {@code WEEK_BASED_YEAR + WEEK_OF_YEAR + DAY_OF_WEEK}
     * identifies that date unambiguously.
     */
    public static final TemporalField WEEK_OF_YEAR = Field.WEEK_OF_YEAR;

    /**
     * The field that represents the week-of-month.
     *
     * <p>Weeks start on Saturday and are counted from the first Saturday
     * on or before day 1 of the month. Possible values are 1 through 5 or 6.
     * Adjustment preserves the weekday where possible and clamps to the
     * nearest day of the month for partial first or last weeks.
     */
    public static final TemporalField WEEK_OF_MONTH = Field.WEEK_OF_MONTH;

    /**
     * The field that represents the aligned week-of-year.
     *
     * <p>This is an alias of {@link ChronoField#ALIGNED_WEEK_OF_YEAR}, which
     * is supported by Jalali dates. It is kept here so that all the Jalali
     * week fields can be found in one place.
     */
    public static final TemporalField ALIGNED_WEEK_OF_YEAR = ChronoField.ALIGNED_WEEK_OF_YEAR;

    /**
     * The field that represents the aligned week-of-month.
     *
     * <p>This is an alias of {@link ChronoField#ALIGNED_WEEK_OF_MONTH}, which
     * is supported by Jalali dates. It is kept here so that all the Jalali
     * week fields can be found in one place.
     */
    public static final TemporalField ALIGNED_WEEK_OF_MONTH = ChronoField.ALIGNED_WEEK_OF_MONTH;

    /**
     * The field that represents the day-of-week in the Persian calendar.
     *
     * <p>Saturday is 1, Sunday is 2, ..., Friday is 7.
     */
    public static final TemporalField DAY_OF_WEEK = Field.DAY_OF_WEEK;

    /**
     * The field that represents the epoch-month.
     *
     * <p>This is the count of months from year 1, month 1, so Farvardin of
     * year 1 is month 0. It differs from
     * {@link ChronoField#PROLEPTIC_MONTH}, which counts from year 0 and
     * therefore gives 12 for Farvardin of year 1.
     */
    public static final TemporalField EPOCH_MONTH = Field.EPOCH_MONTH;

    /**
     * The field that represents the number of days since Nowruz
     * of the same year.
     *
     * <p>1 Farvardin is day 0.
     */
    public static final TemporalField DAYS_SINCE_NOWRUZ = Field.DAYS_SINCE_NOWRUZ;

    /**
     * The field that represents the week-based-year.
     *
     * <p>This field is analogous to ISO's {@code IsoFields.WEEK_BASED_YEAR}.
     * The week-based-year of a date is the Jalali year whose "week 1"
     * (the week containing at least 4 days of the year) contains that date.
     * Days at the beginning of a Jalali year may thus belong to the
     * previous week-based-year, and days at the end may belong to the
     * next one.
     *
     * <p>Because weeks start on Saturday, this is <em>not</em> the same
     * as the calendar year. Example:
     * <pre>
     * JalaliLocalDate.of(1403, 1, 1).get(WEEK_BASED_YEAR) -> 1402
     * JalaliLocalDate.of(1403, 1, 4).get(WEEK_BASED_YEAR) -> 1403
     * </pre>
     * (1403-01-01 is a Wednesday, so week 1 of 1403 starts on day 4;
     * the first three days belong to the last week of 1402.)
     *
     * <p>Its range is 0 through 3178 because the first or last days of the
     * supported date range can belong to an adjacent week-based year.
     * Used together with {@link #WEEK_OF_YEAR} and {@link #DAY_OF_WEEK},
     * this forms a complete week-date key.
     */
    public static final TemporalField WEEK_BASED_YEAR = Field.WEEK_BASED_YEAR;

    /**
     * Private constructor to prevent instantiation of this class.
     *
     * @throws UnsupportedOperationException if an attempt is made to instantiate this class
     */
    private JalaliFields() {
        throw new UnsupportedOperationException("This class cannot be instantiated");
    }

    /**
     * Implementation of the fields.
     */
    private enum Field implements TemporalField {

        /**
         * Quarter of year field.
         */
        QUARTER_OF_YEAR {
            @Override
            public String toString() {
                return "QuarterOfYear";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return JalaliUnits.QUARTER_YEARS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return YEARS;
            }

            @Override
            public ValueRange range() {
                return ValueRange.of(1, QUARTERS_PER_YEAR);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                return isJalaliDate(temporal) && temporal.isSupported(MONTH_OF_YEAR);
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                int month = temporal.get(MONTH_OF_YEAR);
                return (month - 1) / MONTHS_PER_QUARTER + 1L;
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                long cur = getFrom(temporal);
                range().checkValidValue(newValue, this);
                return (R) temporal.plus((newValue - cur) * MONTHS_PER_QUARTER, MONTHS);
            }
        },

        /**
         * Day of quarter field.
         */
        DAY_OF_QUARTER {
            @Override
            public String toString() {
                return "DayOfQuarter";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return DAYS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return JalaliUnits.QUARTER_YEARS;
            }

            @Override
            public ValueRange range() {
                return ValueRange.of(1, DAYS_IN_FOURTH_QUARTER_NON_LEAP, DAYS_IN_FIRST_HALF_QUARTER);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                return isJalaliDate(temporal) &&
                        temporal.isSupported(DAY_OF_YEAR) &&
                        temporal.isSupported(MONTH_OF_YEAR);
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);

                int doy = temporal.get(DAY_OF_YEAR);
                int month = temporal.get(MONTH_OF_YEAR);
                int quarter = (month - 1) / MONTHS_PER_QUARTER;

                int quarterStartDoy = switch (quarter) {
                    case 0 -> 1;                                             // Farvardin 1
                    case SECOND_QUARTER -> SECOND_QUARTER_START_DAY_OF_YEAR; // Tir 1
                    case THIRD_QUARTER -> THIRD_QUARTER_START_DAY_OF_YEAR;   // Mehr 1
                    default -> FOURTH_QUARTER_START_DAY_OF_YEAR;             // Dey 1
                };

                return doy - quarterStartDoy + 1L;
            }

            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
                requireSupported(this, temporal);

                int month = temporal.get(MONTH_OF_YEAR);
                int quarter = (month - 1) / MONTHS_PER_QUARTER;

                return switch (quarter) {
                    case 0, SECOND_QUARTER -> ValueRange.of(1, DAYS_IN_FIRST_HALF_QUARTER);
                    case THIRD_QUARTER -> ValueRange.of(1, DAYS_IN_THIRD_QUARTER);
                    default -> {
                        boolean leap = JalaliLocalDate.from(temporal).isLeapYear();
                        yield ValueRange.of(1, leap ? DAYS_IN_FOURTH_QUARTER_LEAP : DAYS_IN_FOURTH_QUARTER_NON_LEAP);
                    }
                };
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                long cur = getFrom(temporal);
                rangeRefinedBy(temporal).checkValidValue(newValue, this);
                return (R) temporal.plus(newValue - cur, DAYS);
            }

            @Override
            public TemporalAccessor resolve(Map<TemporalField, Long> fieldValues,
                                            TemporalAccessor chronology,
                                            ResolverStyle resolverStyle) {

                Long yearLong = fieldValues.get(YEAR);
                Long qoyLong = fieldValues.get(QUARTER_OF_YEAR);

                if (yearLong == null || qoyLong == null) return null;

                int y = ValueRange.of(JalaliYear.MIN_VALUE, JalaliYear.MAX_VALUE).checkValidIntValue(yearLong, YEAR);
                long qoy = qoyLong;
                Long doqLong = fieldValues.get(DAY_OF_QUARTER);

                if (doqLong == null) return null;

                long doq = doqLong;
                JalaliLocalDate date;
                if (resolverStyle == ResolverStyle.LENIENT) {
                    long monthsToAdd = multiplyExact(subtractExact(qoy, 1L), MONTHS_PER_QUARTER);
                    date = JalaliLocalDate.of(y, 1, 1).plusMonths(monthsToAdd);
                } else {
                    int q = QUARTER_OF_YEAR.range().checkValidIntValue(qoy, QUARTER_OF_YEAR);
                    date = JalaliLocalDate.of(y, (q - 1) * MONTHS_PER_QUARTER + 1, 1);
                    rangeRefinedBy(date).checkValidValue(doq, this);
                }

                doq = subtractExact(doq, 1L);

                fieldValues.remove(this);
                fieldValues.remove(QUARTER_OF_YEAR);
                fieldValues.remove(YEAR);

                return date.plusDays(doq);
            }
        },

        /**
         * Week of year field (also serves as week-of-week-based-year).
         */
        WEEK_OF_YEAR {
            @Override
            public String toString() {
                return "WeekOfYear";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return WEEKS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return JalaliUnits.WEEK_BASED_YEARS;
            }

            @Override
            public ValueRange range() {
                return ValueRange.of(1, MIN_WEEKS_IN_YEAR, MAX_WEEKS_IN_YEAR);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                return isJalaliDate(temporal) && temporal.isSupported(EPOCH_DAY);
            }

            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                int weekBasedYear = getWeekBasedYear(temporal);
                return ValueRange.of(1, weeksInYear(weekBasedYear));
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                return getWeekOfYear(temporal);
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                long cur = getFrom(temporal);
                rangeRefinedBy(temporal).checkValidValue(newValue, this);
                return (R) temporal.plus(newValue - cur, WEEKS);
            }
        },

        /**
         * Week of month field.
         */
        WEEK_OF_MONTH {
            @Override
            public TemporalAccessor resolve(Map<TemporalField, Long> fields,
                                            TemporalAccessor partial,
                                            ResolverStyle style) {
                Long year = fields.get(YEAR);
                Long month = fields.get(MONTH_OF_YEAR);
                Long weekday = parsedWeekday(fields, style);

                if (year == null || month == null || weekday == null) return null;

                int checkedYear = JalaliChronology.INSTANCE.range(YEAR).checkValidIntValue(year, YEAR);
                long week = fields.get(this);

                JalaliLocalDate first;
                if (style == ResolverStyle.LENIENT) {
                    first = JalaliLocalDate.of(checkedYear, 1, 1).plusMonths(subtractExact(month, 1L));
                } else {
                    first = JalaliLocalDate.of(checkedYear, MONTH_OF_YEAR.checkValidIntValue(month), 1);
                    rangeRefinedBy(first).checkValidValue(week, this);
                }

                long multiplyExact = multiplyExact(subtractExact(week, 1L), DAYS_IN_WEEK);
                long subtractExact = subtractExact(weekday, getPersianDayOfWeek(first));
                long offset = addExact(multiplyExact, subtractExact);
                JalaliLocalDate result = first.plusDays(offset);

                if (style == ResolverStyle.STRICT && result.getMonthValue() != month) {
                    throw new DateTimeException("Week and weekday fall outside the requested Jalali month");
                }

                fields.remove(YEAR);
                fields.remove(MONTH_OF_YEAR);
                fields.remove(this);
                fields.remove(DAY_OF_WEEK);
                fields.remove(ChronoField.DAY_OF_WEEK);

                return result;
            }

            @Override
            public String toString() {
                return "WeekOfMonth";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return WEEKS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return MONTHS;
            }

            @Override
            public ValueRange range() {
                return ValueRange.of(1, MAX_WEEKS_IN_MONTH, MAX_WEEKS_IN_MONTH_EXTENDED);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                boolean hasWeekday = temporal.isSupported(ChronoField.DAY_OF_WEEK) || temporal.isSupported(EPOCH_DAY);
                return isJalaliDate(temporal) && temporal.isSupported(DAY_OF_MONTH) && hasWeekday;
            }

            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                JalaliLocalDate date = JalaliLocalDate.from(temporal);
                int firstDayOfWeek = floorMod(getPersianDayOfWeek(date) - date.getDayOfMonth(), DAYS_IN_WEEK) + 1;
                int maxWeek = floorDiv(date.lengthOfMonth() + firstDayOfWeek - WEEK_COUNT_ADJUSTMENT, DAYS_IN_WEEK) + 1;
                return ValueRange.of(1, maxWeek);
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                int dom = temporal.get(DAY_OF_MONTH);
                int dow = getPersianDayOfWeek(temporal);
                // Day-of-week of the 1st of the month
                int dow1 = floorMod(dow - dom, DAYS_IN_WEEK) + 1;
                return floorDiv(dom + dow1 - WEEK_COUNT_ADJUSTMENT, DAYS_IN_WEEK) + 1L;
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                long cur = getFrom(temporal);
                rangeRefinedBy(temporal).checkValidValue(newValue, this);
                long targetDay = temporal.get(DAY_OF_MONTH) + (newValue - cur) * DAYS_IN_WEEK;
                long lastDay = temporal.range(DAY_OF_MONTH).getMaximum();
                return (R) temporal.with(DAY_OF_MONTH, Math.clamp(targetDay, 1L, lastDay));
            }
        },

        /**
         * Persian day-of-week field.
         */
        DAY_OF_WEEK {
            @Override
            public TemporalAccessor resolve(Map<TemporalField, Long> fields, TemporalAccessor partial,
                                            ResolverStyle style) {
                if (fields.containsKey(WEEK_BASED_YEAR) || fields.containsKey(WEEK_OF_MONTH)) return null;

                long weekday = fields.get(this);
                if (style != ResolverStyle.LENIENT) range().checkValidValue(weekday, this);
                replaceField(fields, ChronoField.DAY_OF_WEEK, shiftWeekday(weekday, PERSIAN_TO_ISO_DAY_OF_WEEK_SHIFT));

                return null;
            }

            @Override
            public String toString() {
                return "PersianDayOfWeek";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return DAYS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return WEEKS;
            }

            @Override
            public ValueRange range() {
                return ValueRange.of(1, DAYS_IN_WEEK);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                return temporal.isSupported(ChronoField.DAY_OF_WEEK) || temporal.isSupported(EPOCH_DAY);
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                return getPersianDayOfWeek(temporal);
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                long cur = getFrom(temporal);
                range().checkValidValue(newValue, this);
                return (R) temporal.plus(newValue - cur, DAYS);
            }
        },

        /**
         * Epoch month field.
         */
        EPOCH_MONTH {
            @Override
            public TemporalAccessor resolve(Map<TemporalField, Long> fields,
                                            TemporalAccessor partial,
                                            ResolverStyle style) {
                if (!fields.containsKey(DAY_OF_MONTH)) return null;

                long month = fields.get(this);
                if (style != ResolverStyle.LENIENT) range().checkValidValue(month, this);

                replaceField(fields, ChronoField.PROLEPTIC_MONTH, addExact(month, MONTHS_IN_YEAR));

                return null;
            }

            @Override
            public String toString() {
                return "EpochMonth";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return MONTHS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return ChronoUnit.FOREVER;
            }

            @Override
            public ValueRange range() {
                long min = 0L;
                long max = (long) (JalaliYear.MAX_VALUE - JalaliYear.MIN_VALUE) * MONTHS_IN_YEAR + (MONTHS_IN_YEAR - 1);
                return ValueRange.of(min, max);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                return isJalaliDate(temporal) && temporal.isSupported(YEAR) && temporal.isSupported(MONTH_OF_YEAR);
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                long year = temporal.getLong(YEAR);
                long month = temporal.getLong(MONTH_OF_YEAR);
                return (year - 1) * MONTHS_IN_YEAR + (month - 1);
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                long cur = getFrom(temporal);
                range().checkValidValue(newValue, this);
                return (R) temporal.plus(subtractExact(newValue, cur), MONTHS);
            }
        },

        /**
         * Days since Nowruz field.
         */
        DAYS_SINCE_NOWRUZ {
            @Override
            public TemporalAccessor resolve(Map<TemporalField, Long> fields,
                                            TemporalAccessor partial,
                                            ResolverStyle style) {
                if (fields.containsKey(YEAR)) replaceField(fields, DAY_OF_YEAR, addExact(fields.get(this), 1L));
                return null;
            }

            @Override
            public String toString() {
                return "DaysSinceNowruz";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return DAYS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return YEARS;
            }

            @Override
            public ValueRange range() {
                return ValueRange.of(0, DAYS_IN_NON_LEAP_YEAR - 1L, DAYS_IN_LEAP_YEAR - 1L);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                return isJalaliDate(temporal) && temporal.isSupported(DAY_OF_YEAR);
            }

            @Override
            public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                int yearLength = JalaliLocalDate.from(temporal).lengthOfYear();
                return ValueRange.of(0, yearLength - 1L);
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                return temporal.getLong(DAY_OF_YEAR) - 1;
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                long cur = getFrom(temporal);
                rangeRefinedBy(temporal).checkValidValue(newValue, this);
                return (R) temporal.plus(newValue - cur, DAYS);
            }
        },

        /**
         * Week-based-year field.
         */
        WEEK_BASED_YEAR {
            @Override
            public String toString() {
                return "WeekBasedYear";
            }

            @Override
            public TemporalUnit getBaseUnit() {
                return JalaliUnits.WEEK_BASED_YEARS;
            }

            @Override
            public TemporalUnit getRangeUnit() {
                return ChronoUnit.FOREVER;
            }

            @Override
            public ValueRange range() {
                // The week containing the first/last supported date can belong
                // to the immediately adjacent week-based year.
                return ValueRange.of(JalaliYear.MIN_VALUE - 1L, JalaliYear.MAX_VALUE + 1L);
            }

            @Override
            public boolean isSupportedBy(TemporalAccessor temporal) {
                return isJalaliDate(temporal) && temporal.isSupported(EPOCH_DAY);
            }

            @Override
            public long getFrom(TemporalAccessor temporal) {
                requireSupported(this, temporal);
                return getWeekBasedYear(temporal);
            }

            @SuppressWarnings("unchecked")
            @Override
            public <R extends Temporal> R adjustInto(R temporal, long newValue) {
                requireSupported(this, temporal);
                int newWby = range().checkValidIntValue(newValue, WEEK_BASED_YEAR);
                JalaliLocalDate date = JalaliLocalDate.from(temporal);

                int dow = getPersianDayOfWeek(date);
                int week = min(getWeekOfYear(date), weeksInYear(newWby));
                long targetEpochDay =
                        addExact(week1StartEpochDay(newWby),
                                addExact(multiplyExact(week - 1L, DAYS_IN_WEEK), dow - 1L));

                JalaliLocalDate newDate = JalaliLocalDate.ofEpochDay(targetEpochDay);

                return (R) temporal.with(newDate);
            }

            @Override
            public TemporalAccessor resolve(Map<TemporalField, Long> fieldValues,
                                            TemporalAccessor chronology,
                                            ResolverStyle resolverStyle) {

                Long wbyLong = fieldValues.get(WEEK_BASED_YEAR);
                Long dowLong = parsedWeekday(fieldValues, resolverStyle);

                if (wbyLong == null || dowLong == null) return null;

                Long woyLong = fieldValues.get(WEEK_OF_YEAR);
                if (woyLong == null) return null;

                int wby = WEEK_BASED_YEAR.range().checkValidIntValue(wbyLong, WEEK_BASED_YEAR);
                long dow = dowLong;
                long woy = woyLong;

                if (resolverStyle != ResolverStyle.LENIENT) {
                    DAY_OF_WEEK.range().checkValidValue(dow, DAY_OF_WEEK);
                    ValueRange weekRange = ValueRange.of(1, weeksInYear(wby));
                    weekRange.checkValidValue(woy, WEEK_OF_YEAR);
                }

                long dayOffset = addExact(multiplyExact(subtractExact(woy, 1L), DAYS_IN_WEEK), subtractExact(dow, 1L));
                long resolvedEpochDay = addExact(week1StartEpochDay(wby), dayOffset);
                JalaliLocalDate result = JalaliLocalDate.ofEpochDay(resolvedEpochDay);

                fieldValues.remove(this);
                fieldValues.remove(DAY_OF_WEEK);
                fieldValues.remove(ChronoField.DAY_OF_WEEK);
                fieldValues.remove(WEEK_OF_YEAR);

                return result;
            }
        };

        private static final int QUARTERS_PER_YEAR = 4;
        private static final int SECOND_QUARTER = 1;
        private static final int THIRD_QUARTER = 2;
        private static final int MONTHS_PER_QUARTER = 3;
        private static final int MONTHS_IN_YEAR = 12;
        private static final int DAYS_IN_WEEK = 7;
        private static final int DAYS_IN_FIRST_HALF_QUARTER = 93;
        private static final int DAYS_IN_THIRD_QUARTER = 90;
        private static final int DAYS_IN_FOURTH_QUARTER_NON_LEAP = 89;
        private static final int DAYS_IN_FOURTH_QUARTER_LEAP = 90;
        private static final int DAYS_IN_NON_LEAP_YEAR = 365;
        private static final int DAYS_IN_LEAP_YEAR = 366;
        private static final int MIN_WEEKS_IN_YEAR = 52;
        private static final int MAX_WEEKS_IN_YEAR = 53;
        private static final int MAX_WEEKS_IN_MONTH = 5;
        private static final int MAX_WEEKS_IN_MONTH_EXTENDED = 6;
        private static final int SECOND_QUARTER_START_DAY_OF_YEAR = 94;
        private static final int THIRD_QUARTER_START_DAY_OF_YEAR = 187;
        private static final int FOURTH_QUARTER_START_DAY_OF_YEAR = 277;
        private static final int WEEK_ONE_ANCHOR_DAY = 4;
        private static final int EPOCH_DAY_ISO_OFFSET = 3;
        private static final int PERSIAN_TO_ISO_DAY_OF_WEEK_SHIFT = 5;
        private static final int ISO_TO_PERSIAN_DAY_OF_WEEK_SHIFT = 2;
        private static final int WEEK_COUNT_ADJUSTMENT = 2;

        final void replaceField(Map<TemporalField, Long> fields, TemporalField target, long value) {
            Long previous = fields.putIfAbsent(target, value);

            if (previous != null && previous != value) throw new DateTimeException("Conflict for " + target);

            fields.remove(this);
        }

        private static long shiftWeekday(long weekday, int shift) {
            int index = floorMod(subtractExact(weekday, 1L), DAYS_IN_WEEK);
            return addExact(weekday, ((index + shift) % DAYS_IN_WEEK - index));
        }

        private static Long parsedWeekday(Map<TemporalField, Long> fields, ResolverStyle style) {
            Long jalali = fields.get(DAY_OF_WEEK);
            Long iso = fields.get(ChronoField.DAY_OF_WEEK);

            if (style != ResolverStyle.LENIENT && jalali != null) {
                DAY_OF_WEEK.range().checkValidValue(jalali, DAY_OF_WEEK);
            }

            if (iso == null) return jalali;
            if (style != ResolverStyle.LENIENT) ChronoField.DAY_OF_WEEK.checkValidValue(iso);

            long converted = shiftWeekday(iso, ISO_TO_PERSIAN_DAY_OF_WEEK_SHIFT);
            if (jalali != null && jalali != converted) throw new DateTimeException("Conflicting weekdays");

            return converted;
        }

        /**
         * Checks whether a temporal accessor uses the Jalali chronology.
         *
         * @param temporal the temporal accessor to check
         * @return {@code true} when the temporal uses the Jalali chronology
         */
        private static boolean isJalaliDate(TemporalAccessor temporal) {
            return temporal != null && JalaliChronology.INSTANCE.equals(temporal.query(TemporalQueries.chronology()));
        }

        /**
         * Ensures that a field is being queried on a temporal that supports it.
         *
         * @param field    the field
         * @param temporal the temporal accessor
         */
        private static void requireSupported(Field field, TemporalAccessor temporal) {
            if (!field.isSupportedBy(temporal)) {
                throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
            }
        }

        /**
         * Computes the week-of-year for the given temporal, following the
         * "at least four days of the new year" rule with weeks starting
         * on Saturday.
         *
         * <p>Week 1 is the Saturday-based week containing day 4 of the
         * week-based year. The epoch day of that week's Saturday is
         * calculated directly, which also handles dates at the minimum and
         * maximum supported chronology boundaries without constructing an
         * unsupported year-zero or year-3178 date.
         *
         * @param temporal the temporal object, not {@code null}
         * @return the week-of-year, from 1 to 53
         */
        private static int getWeekOfYear(TemporalAccessor temporal) {
            JalaliLocalDate date = JalaliLocalDate.from(temporal);
            int weekBasedYear = getWeekBasedYear(date);
            long week1Start = week1StartEpochDay(weekBasedYear);
            return toIntExact(floorDiv(date.toEpochDay() - week1Start, DAYS_IN_WEEK) + 1L);
        }

        private static int weeksInYear(int weekBasedYear) {
            long start = week1StartEpochDay(weekBasedYear);
            long nextStart = week1StartEpochDay(addExact(weekBasedYear, 1));
            return toIntExact((nextStart - start) / DAYS_IN_WEEK);
        }

        private static long week1StartEpochDay(int weekBasedYear) {
            long day4EpochDay = JalaliLocalDate.epochDayOfNowruz(weekBasedYear) + (WEEK_ONE_ANCHOR_DAY - 1);
            int day4Dow = getPersianDayOfWeekFromEpochDay(day4EpochDay);
            return day4EpochDay - (day4Dow - 1L);
        }

        private static int getWeekBasedYear(TemporalAccessor temporal) {
            JalaliLocalDate date = JalaliLocalDate.from(temporal);
            long epochDay = date.toEpochDay();
            int calendarYear = date.getYear();

            if (epochDay < week1StartEpochDay(calendarYear)) return calendarYear - 1;
            if (epochDay >= week1StartEpochDay(calendarYear + 1)) return calendarYear + 1;

            return calendarYear;
        }

        private static int getPersianDayOfWeekFromEpochDay(long epochDay) {
            int isoDow = floorMod(epochDay + EPOCH_DAY_ISO_OFFSET, DAYS_IN_WEEK) + 1;
            return floorMod(isoDow + 1, DAYS_IN_WEEK) + 1;
        }

        /**
         * Gets the Persian day-of-week.
         *
         * <p>Saturday is 1, Sunday is 2, ..., Friday is 7.
         *
         * <p>This method uses {@link ChronoField#DAY_OF_WEEK} when available
         * (ISO 1=Monday…7=Sunday). Otherwise, it computes the ISO day-of-week
         * from the epoch day. {@code JalaliLocalDate} must preserve the ISO
         * numbering of {@code ChronoField.DAY_OF_WEEK}; the Saturday-based
         * numbering is exposed separately through {@link #DAY_OF_WEEK}.
         *
         * @param temporal the temporal object, not {@code null}
         * @return the day-of-week, from 1 to 7
         */
        private static int getPersianDayOfWeek(TemporalAccessor temporal) {
            int isoDow;

            if (temporal.isSupported(ChronoField.DAY_OF_WEEK)) {
                isoDow = temporal.get(ChronoField.DAY_OF_WEEK);
            } else {
                // 1970-01-01 (EPOCH_DAY = 0) was a Thursday (ISO day 4).
                long epochDay = temporal.getLong(EPOCH_DAY);
                isoDow = floorMod(epochDay + EPOCH_DAY_ISO_OFFSET, DAYS_IN_WEEK) + 1;
            }

            // ISO: Mon=1 ... Sun=7  ->  Persian: Sat=1 ... Fri=7
            return floorMod(isoDow + 1, DAYS_IN_WEEK) + 1;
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
        public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
            requireSupported(this, temporal);
            return range();
        }
    }
}
