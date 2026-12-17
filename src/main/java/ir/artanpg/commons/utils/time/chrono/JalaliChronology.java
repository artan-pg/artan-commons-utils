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

package ir.artanpg.commons.utils.time.chrono;

import ir.artanpg.commons.utils.ObjectUtils;
import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.JalaliLocalDateTime;
import ir.artanpg.commons.utils.time.JalaliPeriod;
import ir.artanpg.commons.utils.time.JalaliYear;
import ir.artanpg.commons.utils.time.JalaliZonedDateTime;

import java.io.Serial;
import java.io.Serializable;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.chrono.AbstractChronology;
import java.time.chrono.Era;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.ValueRange;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static ir.artanpg.commons.utils.time.chrono.JalaliEra.AHS;
import static java.lang.Math.addExact;
import static java.lang.Math.floorDiv;
import static java.lang.Math.floorMod;
import static java.lang.Math.min;
import static java.lang.Math.multiplyExact;
import static java.lang.Math.subtractExact;
import static java.lang.Math.toIntExact;
import static java.time.temporal.ChronoField.ALIGNED_WEEK_OF_MONTH;
import static java.time.temporal.ChronoField.ALIGNED_WEEK_OF_YEAR;
import static java.time.temporal.ChronoField.DAY_OF_MONTH;
import static java.time.temporal.ChronoField.DAY_OF_WEEK;
import static java.time.temporal.ChronoField.EPOCH_DAY;
import static java.time.temporal.ChronoField.ERA;
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;
import static java.time.temporal.ChronoField.YEAR;
import static java.time.temporal.ChronoField.YEAR_OF_ERA;

/**
 * A chronology that implements the Jalali (Persian) calendar system.
 *
 * <p>The supported years are 1 through 3177. Dates are calculated
 * arithmetically, as described in {@link JalaliLocalDate}.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliChronology extends AbstractChronology implements Serializable {

    /**
     * The singleton instance of the Jalali chronology.
     */
    public static final JalaliChronology INSTANCE = new JalaliChronology();

    @Serial
    private static final long serialVersionUID = 8260223009548383859L;

    /**
     * Minimum number of days in a non-leap year.
     */
    private static final int MIN_DAYS_IN_YEAR = 365;

    /**
     * Maximum number of days in a leap year.
     */
    private static final int MAX_DAYS_IN_YEAR = 366;

    /**
     * Minimum number of days in a month.
     */
    private static final int MIN_DAYS_IN_MONTH = 29;

    /**
     * Maximum number of days in a month.
     */
    private static final int MAX_DAYS_IN_MONTH = 31;

    /**
     * Maximum aligned week of month.
     */
    private static final int MAX_ALIGNED_WEEK_OF_MONTH = 5;

    /**
     * Maximum supported proleptic year.
     */
    private static final int MAX_YEAR = 3177;

    /**
     * Number of months in a year.
     */
    private static final long MONTHS_IN_YEAR = 12;

    /**
     * Number of days in a week.
     */
    private static final int DAYS_IN_WEEK = 7;

    /**
     * Separator used in date error messages.
     */
    private static final String DATE_SEPARATOR = "-";

    /**
     * For use by ServiceLoader only.
     */
    public JalaliChronology() {
        super();
    }

    /**
     * Obtains a Jalali date from an era, year-of-era, month, and day.
     *
     * @param era        the era
     * @param yearOfEra  the year-of-era
     * @param month      the month-of-year
     * @param dayOfMonth the day-of-month
     * @return the Jalali date
     */
    @Override
    public JalaliLocalDate date(Era era, int yearOfEra, int month, int dayOfMonth) {
        return date(prolepticYear(era, yearOfEra), month, dayOfMonth);
    }

    /**
     * Obtains a Jalali date from a proleptic year, month, and day.
     *
     * @param prolepticYear the proleptic year
     * @param month         the month-of-year
     * @param dayOfMonth    the day-of-month
     * @return the Jalali date
     */
    @Override
    public JalaliLocalDate date(int prolepticYear, int month, int dayOfMonth) {
        return JalaliLocalDate.of(prolepticYear, month, dayOfMonth);
    }

    /**
     * Obtains a Jalali date from a temporal object.
     *
     * @param temporal the temporal to convert
     * @return the Jalali date
     */
    @Override
    public JalaliLocalDate date(TemporalAccessor temporal) {
        ObjectUtils.requireNonNull(temporal, "The temporal accessor cannot be null");

        if (temporal instanceof JalaliLocalDate jalaliDate) return jalaliDate;
        if (temporal.isSupported(EPOCH_DAY)) return dateEpochDay(temporal.getLong(EPOCH_DAY));
        if (!equals(temporal.query(TemporalQueries.chronology()))) {
            throw new DateTimeException("A non-Jalali or unspecified chronology requires an epoch day: " + temporal);
        }

        Long year = getFieldValue(temporal, YEAR);
        Long yearOfEra = getFieldValue(temporal, YEAR_OF_ERA);
        Long era = getFieldValue(temporal, ERA);
        Long month = getFieldValue(temporal, MONTH_OF_YEAR);
        Long day = getFieldValue(temporal, DAY_OF_MONTH);

        if (year != null && month != null && day != null) {
            if (era != null) range(ERA).checkValidValue(era, ERA);
            return date(toIntExact(year), toIntExact(month), toIntExact(day));
        }

        if (yearOfEra != null && month != null && day != null) {
            int yoe = toIntExact(yearOfEra);
            int eraValue = era == null ? AHS.getValue() : toIntExact(era);
            return date(eraOf(eraValue), yoe, toIntExact(month), toIntExact(day));
        }

        throw new DateTimeException("Unable to obtain Jalali date from TemporalAccessor: "
                + temporal + " of type " + temporal.getClass().getName());
    }

    private static Long getFieldValue(TemporalAccessor temporal, ChronoField field) {
        return temporal.isSupported(field) ? temporal.getLong(field) : null;
    }

    /**
     * Obtains a Jalali date from the epoch day.
     *
     * @param epochDay the epoch day
     * @return the Jalali date
     */
    @Override
    public JalaliLocalDate dateEpochDay(long epochDay) {
        return JalaliLocalDate.ofEpochDay(epochDay);
    }

    /**
     * Obtains the current Jalali date in the system default zone.
     *
     * @return the current Jalali date
     */
    @Override
    public JalaliLocalDate dateNow() {
        return dateNow(Clock.systemDefaultZone());
    }

    /**
     * Obtains the current Jalali date from the specified clock.
     *
     * @param clock the clock to use
     * @return the current Jalali date
     */
    @Override
    public JalaliLocalDate dateNow(Clock clock) {
        ObjectUtils.requireNonNull(clock, "The clock cannot be null");
        return JalaliLocalDate.now(clock);
    }

    /**
     * Obtains the current Jalali date in the specified zone.
     *
     * @param zone the zone to use
     * @return the current Jalali date
     */
    @Override
    public JalaliLocalDate dateNow(ZoneId zone) {
        return dateNow(Clock.system(zone));
    }

    /**
     * Obtains a Jalali date from an era, year-of-era, and day-of-year.
     *
     * @param era       the era
     * @param yearOfEra the year-of-era
     * @param dayOfYear the day-of-year
     * @return the Jalali date
     */
    @Override
    public JalaliLocalDate dateYearDay(Era era, int yearOfEra, int dayOfYear) {
        return dateYearDay(prolepticYear(era, yearOfEra), dayOfYear);
    }

    /**
     * Obtains a Jalali date from a proleptic year and day-of-year.
     *
     * @param prolepticYear the proleptic year
     * @param dayOfYear     the day-of-year
     * @return the Jalali date
     */
    @Override
    public JalaliLocalDate dateYearDay(int prolepticYear, int dayOfYear) {
        return date(prolepticYear, 1, 1).withDayOfYear(dayOfYear);
    }

    /**
     * Obtains the Jalali era for the specified value.
     *
     * @param eraValue the era value
     * @return the Jalali era
     */
    @Override
    public Era eraOf(int eraValue) {
        return JalaliEra.of(eraValue);
    }

    /**
     * Gets the list of eras supported by this chronology.
     *
     * @return the list of eras
     */
    @Override
    public List<Era> eras() {
        return List.of(AHS);
    }


    /**
     * Gets the calendar type of this chronology.
     *
     * @return the calendar type
     */
    @Override
    public String getCalendarType() {
        return "persian";
    }

    /**
     * Gets the identifier of this chronology.
     *
     * @return the chronology identifier
     */
    @Override
    public String getId() {
        return "Jalali";
    }

    /**
     * Gets the textual representation of this chronology.
     *
     * <p>Persian locales use the localized Jalali calendar name. Other locales
     * use the default chronology text.
     *
     * @param style  the style of the text required
     * @param locale the locale to use
     * @return the text value of the chronology
     */
    @Override
    public String getDisplayName(TextStyle style, Locale locale) {
        ObjectUtils.requireNonNull(style, "The text style cannot be null");
        ObjectUtils.requireNonNull(locale, "The locale cannot be null");

        if (!"fa".equals(locale.getLanguage())) return super.getDisplayName(style, locale);

        return switch (style) {
            case FULL, FULL_STANDALONE -> "تقویم هجری شمسی";
            case SHORT, SHORT_STANDALONE -> "ه.ش.";
            case NARROW, NARROW_STANDALONE -> "ش";
        };
    }

    /**
     * Checks whether the specified proleptic year is a leap year.
     *
     * @param prolepticYear the year to check
     * @return {@code true} if the year is a leap year, {@code false} otherwise
     */
    @Override
    public boolean isLeapYear(long prolepticYear) {
        if (prolepticYear < JalaliYear.MIN_VALUE || prolepticYear > JalaliYear.MAX_VALUE) return false;
        return JalaliLocalDate.isLeapYear((int) prolepticYear);
    }

    /**
     * Obtains a Jalali local date-time from a temporal object.
     *
     * @param temporal the temporal to convert
     * @return the Jalali local date-time
     * @throws DateTimeException if unable to convert
     */
    @Override
    public JalaliLocalDateTime localDateTime(TemporalAccessor temporal) {
        return JalaliLocalDateTime.from(temporal);
    }

    /**
     * Obtains a period consisting of the specified number of years, months
     * and days in this chronology.
     *
     * <p>The returned period is a {@link JalaliPeriod}, so it can be added to
     * or subtracted from Jalali dates and date-times.
     *
     * @param years  the number of years, which may be negative
     * @param months the number of months, which may be negative
     * @param days   the number of days, which may be negative
     * @return the Jalali period
     */
    @Override
    public JalaliPeriod period(int years, int months, int days) {
        return JalaliPeriod.of(years, months, days);
    }

    /**
     * Gets the proleptic year for the specified era and year-of-era.
     *
     * @param era       the era
     * @param yearOfEra the year-of-era
     * @return the proleptic year
     */
    @Override
    public int prolepticYear(Era era, int yearOfEra) {
        if (!(era instanceof JalaliEra)) throw new ClassCastException("Era must be JalaliEra");
        return range(YEAR_OF_ERA).checkValidIntValue(yearOfEra, YEAR_OF_ERA);
    }

    /**
     * Gets the range of valid values for the specified field.
     *
     * @param field the field to get the range for
     * @return the range of valid values for the field
     */
    @Override
    public ValueRange range(ChronoField field) {
        return switch (field) {
            case DAY_OF_MONTH -> ValueRange.of(1, 1, MIN_DAYS_IN_MONTH, MAX_DAYS_IN_MONTH);
            case DAY_OF_YEAR -> ValueRange.of(1, 1, MIN_DAYS_IN_YEAR, MAX_DAYS_IN_YEAR);
            case ALIGNED_WEEK_OF_MONTH -> ValueRange.of(1, MAX_ALIGNED_WEEK_OF_MONTH);
            case PROLEPTIC_MONTH -> ValueRange.of(MONTHS_IN_YEAR, MAX_YEAR * MONTHS_IN_YEAR + (MONTHS_IN_YEAR - 1));
            case EPOCH_DAY -> ValueRange.of(
                    JalaliLocalDate.epochDayOfNowruz(1),
                    JalaliLocalDate.epochDayOfNowruz(MAX_YEAR + 1) - 1);
            case YEAR, YEAR_OF_ERA -> ValueRange.of(1, MAX_YEAR);
            case ERA -> ValueRange.of(1, 1);
            default -> field.range();
        };
    }

    /**
     * Resolves parsed field values into a Jalali date.
     *
     * <p>Handles the three resolver styles according to Jalali calendar rules:
     * <ul>
     *  <li>{@code STRICT} - rejects any invalid day/month combination</li>
     *  <li>{@code SMART} - rejects a day outside the range 1 to 31 and
     *      clamps a day that exceeds the length of the selected month to
     *      the last valid day of that month</li>
     *  <li>{@code LENIENT} - normalizes an out-of-range day and month by
     *      rolling them across adjacent months</li>
     * </ul>
     *
     * @param fieldValues   the field values to resolve
     * @param resolverStyle the resolver style
     * @return the resolved Jalali date
     * @throws DateTimeException if the date cannot be resolved
     */
    @Override
    public JalaliLocalDate resolveDate(Map<TemporalField, Long> fieldValues, ResolverStyle resolverStyle) {
        ObjectUtils.requireNonNull(fieldValues, "The fieldValues cannot be null");
        ObjectUtils.requireNonNull(resolverStyle, "The resolverStyle cannot be null");

        Long year = resolveYear(fieldValues);
        Long month = fieldValues.get(MONTH_OF_YEAR);
        Long day = fieldValues.get(DAY_OF_MONTH);

        if (year != null && month != null && day != null) {
            JalaliLocalDate resolved = resolve(year, month, day, resolverStyle);
            fieldValues.remove(YEAR);
            fieldValues.remove(MONTH_OF_YEAR);
            fieldValues.remove(DAY_OF_MONTH);
            return resolved;
        }

        JalaliLocalDate aligned = resolveAlignedWeekFields(fieldValues, resolverStyle, year, month);
        if (aligned != null) return aligned;

        return (JalaliLocalDate) super.resolveDate(fieldValues, resolverStyle);
    }

    private Long resolveYear(Map<TemporalField, Long> fieldValues) {
        // This chronology has exactly one era, so YEAR_OF_ERA maps directly to YEAR.
        Long year = fieldValues.get(YEAR);
        Long yearOfEra = fieldValues.get(YEAR_OF_ERA);
        Long era = fieldValues.get(ERA);

        if (year == null && yearOfEra != null) {
            int yoe = range(YEAR_OF_ERA).checkValidIntValue(yearOfEra, YEAR_OF_ERA);
            if (era != null) range(ERA).checkValidValue(era, ERA);

            fieldValues.remove(YEAR_OF_ERA);
            fieldValues.remove(ERA);
            fieldValues.put(YEAR, (long) yoe);

            return (long) yoe;
        }

        if (year != null) {
            if (era != null) range(ERA).checkValidValue(era, ERA);
            fieldValues.remove(ERA);
            if (yearOfEra != null) validateYearOfEra(fieldValues, year, yearOfEra);
        }

        return year;
    }

    private JalaliLocalDate resolveAlignedWeekFields(Map<TemporalField, Long> fieldValues,
                                                     ResolverStyle resolverStyle,
                                                     Long year,
                                                     Long month) {
        if (resolverStyle != ResolverStyle.LENIENT || year == null || !fieldValues.containsKey(DAY_OF_WEEK)) {
            return null;
        }
        if (month != null && fieldValues.containsKey(ALIGNED_WEEK_OF_MONTH)) {
            return resolveAlignedWeek(fieldValues, ALIGNED_WEEK_OF_MONTH);
        }
        if (fieldValues.containsKey(ALIGNED_WEEK_OF_YEAR)) {
            return resolveAlignedWeek(fieldValues, ALIGNED_WEEK_OF_YEAR);
        }
        return null;
    }

    private void validateYearOfEra(Map<TemporalField, Long> fieldValues, Long year, Long yearOfEra) {
        int yoe = range(YEAR_OF_ERA).checkValidIntValue(yearOfEra, YEAR_OF_ERA);

        if (yoe != year.intValue()) {
            throw new DateTimeException("Conflict found: Year " + year + " differs from Year " + yoe);
        }

        fieldValues.remove(YEAR_OF_ERA);
    }

    private JalaliLocalDate resolveAlignedWeek(Map<TemporalField, Long> fields, ChronoField weekField) {
        int year = range(YEAR).checkValidIntValue(fields.remove(YEAR), YEAR);
        JalaliLocalDate first = date(year, 1, 1);

        if (weekField == ALIGNED_WEEK_OF_MONTH) {
            first = first.plusMonths(subtractExact(fields.remove(MONTH_OF_YEAR), 1L));
        }

        long weeks = subtractExact(fields.remove(weekField), 1L);
        long weekday = subtractExact(fields.remove(DAY_OF_WEEK), 1L);
        weeks = addExact(weeks, floorDiv(weekday, DAYS_IN_WEEK));
        int days = floorMod(floorMod(weekday, DAYS_IN_WEEK) + 1 - first.get(DAY_OF_WEEK), DAYS_IN_WEEK);

        return first.plusDays(addExact(multiplyExact(weeks, DAYS_IN_WEEK), days));
    }

    private JalaliLocalDate resolve(long year, long month, long day, ResolverStyle style) {
        return switch (style) {
            case STRICT -> {
                range(YEAR).checkValidValue(year, YEAR);
                range(MONTH_OF_YEAR).checkValidValue(month, MONTH_OF_YEAR);
                JalaliLocalDate firstOfMonth = JalaliLocalDate.of(toIntExact(year), toIntExact(month), 1);
                int maxDay = firstOfMonth.lengthOfMonth();

                if (day < 1 || day > maxDay) {
                    throw new DateTimeException("Invalid date: " + year + DATE_SEPARATOR + month + DATE_SEPARATOR +
                            day + ", valid day range: 1-" + maxDay);
                }

                yield JalaliLocalDate.of(toIntExact(year), toIntExact(month), toIntExact(day));
            }
            case SMART -> {
                range(YEAR).checkValidValue(year, YEAR);
                range(MONTH_OF_YEAR).checkValidValue(month, MONTH_OF_YEAR);
                range(DAY_OF_MONTH).checkValidValue(day, DAY_OF_MONTH);
                JalaliLocalDate firstOfMonth = JalaliLocalDate.of(toIntExact(year), toIntExact(month), 1);
                int resolvedDay = (int) min(day, firstOfMonth.lengthOfMonth());
                yield JalaliLocalDate.of(toIntExact(year), toIntExact(month), resolvedDay);
            }
            case LENIENT -> {
                range(YEAR).checkValidValue(year, YEAR);
                long monthOffset = subtractExact(month, 1L);
                long totalMonths = addExact(multiplyExact(year, MONTHS_IN_YEAR), monthOffset);
                long normalizedYear = floorDiv(totalMonths, MONTHS_IN_YEAR);
                int normalizedMonth = toIntExact(floorMod(totalMonths, MONTHS_IN_YEAR) + 1L);
                int checkedYear = range(YEAR).checkValidIntValue(normalizedYear, YEAR);
                JalaliLocalDate firstOfMonth = JalaliLocalDate.of(checkedYear, normalizedMonth, 1);
                yield firstOfMonth.plusDays(subtractExact(day, 1L));
            }
        };
    }

    /**
     * Obtains a Jalali zoned date-time from a temporal object.
     *
     * @param temporal the temporal to convert
     * @return the Jalali zoned date-time
     * @throws DateTimeException if unable to convert
     */
    @Override
    public JalaliZonedDateTime zonedDateTime(TemporalAccessor temporal) {
        return JalaliZonedDateTime.from(temporal);
    }

    /**
     * Obtains a Jalali zoned date-time from an instant and a time-zone.
     *
     * @param instant the instant to convert
     * @param zone    the time-zone to use
     * @return the Jalali zoned date-time
     * @throws DateTimeException if the result exceeds the supported range
     */
    @Override
    public JalaliZonedDateTime zonedDateTime(Instant instant, ZoneId zone) {
        return JalaliZonedDateTime.ofInstant(instant, zone);
    }

    /**
     * Resolves the singleton instance during deserialization.
     *
     * @return the singleton chronology instance
     */
    @Serial
    private Object readResolve() {
        return INSTANCE;
    }
}
