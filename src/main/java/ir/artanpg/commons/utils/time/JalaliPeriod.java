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
import java.time.DateTimeException;
import java.time.chrono.ChronoLocalDate;
import java.time.chrono.ChronoPeriod;
import java.time.chrono.Chronology;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.List;

import static java.lang.Math.addExact;
import static java.lang.Math.multiplyExact;
import static java.lang.Math.subtractExact;
import static java.lang.Math.toIntExact;

/**
 * A period in the Jalali calendar system, expressed in years, months and days.
 *
 * <p>The three components are independent, just like the components of
 * {@link java.time.Period}. When a period is applied, the years and months
 * are combined into a single total number of months, which is applied first,
 * and then the days are applied. The period is associated with
 * {@link JalaliChronology} and can only be added to or subtracted from
 * temporal using that chronology.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliPeriod extends AbstractJalaliTemporal implements ChronoPeriod {

    /**
     * A zero-length Jalali period.
     */
    public static final JalaliPeriod ZERO = new JalaliPeriod(0, 0, 0);

    @Serial
    private static final long serialVersionUID = -4143326624036962497L;

    private static final String TEMPORAL_AMOUNT_CANNOT_BE_NULL = "The temporal amount cannot be null";
    private static final String ONLY_JALALI_PERIOD_SUPPORTED = "; only JalaliPeriod is supported";

    /**
     * The number of years in this period.
     */
    private final int years;

    /**
     * The number of months in this period.
     */
    private final int months;

    /**
     * The number of days in this period.
     */
    private final int days;

    private JalaliPeriod(int years, int months, int days) {
        this.years = years;
        this.months = months;
        this.days = days;
    }

    /**
     * Obtains a period consisting of the specified number of years, months and days.
     *
     * @param years  the number of years, which may be negative
     * @param months the number of months, which may be negative
     * @param days   the number of days, which may be negative
     * @return the period
     */
    public static JalaliPeriod of(int years, int months, int days) {
        if ((years | months | days) == 0) return ZERO;
        return new JalaliPeriod(years, months, days);
    }

    /**
     * Obtains a period consisting of the specified number of years.
     *
     * @param years the number of years
     * @return the period
     */
    public static JalaliPeriod ofYears(int years) {
        return of(years, 0, 0);
    }

    /**
     * Obtains a period consisting of the specified number of months.
     *
     * @param months the number of months
     * @return the period
     */
    public static JalaliPeriod ofMonths(int months) {
        return of(0, months, 0);
    }

    /**
     * Obtains a period consisting of the specified number of weeks.
     *
     * <p>Each week is converted to seven days using checked multiplication.
     *
     * @param weeks the number of weeks
     * @return the period
     * @throws ArithmeticException if the number of days overflows an {@code int}
     */
    public static JalaliPeriod ofWeeks(int weeks) {
        return ofDays(multiplyExact(weeks, DAYS_IN_WEEK));
    }

    /**
     * Obtains a period consisting of the specified number of days.
     *
     * @param days the number of days
     * @return the period
     */
    public static JalaliPeriod ofDays(int days) {
        return of(0, 0, days);
    }

    /**
     * Obtains a period between two Jalali dates.
     *
     * @param startDateInclusive the inclusive start date
     * @param endDateExclusive   the exclusive end date
     * @return the period between the dates
     * @throws DateTimeException if either date is not in the Jalali chronology
     */
    public static JalaliPeriod between(ChronoLocalDate startDateInclusive, ChronoLocalDate endDateExclusive) {
        ObjectUtils.requireNonNull(startDateInclusive, "The startDateInclusive cannot be null");
        ObjectUtils.requireNonNull(endDateExclusive, END_DATE_EXCLUSIVE_CANNOT_BE_NULL);

        requireJalali(startDateInclusive.getChronology());
        requireJalali(endDateExclusive.getChronology());

        JalaliLocalDate start = JalaliChronology.INSTANCE.date(startDateInclusive);
        JalaliLocalDate end = JalaliChronology.INSTANCE.date(endDateExclusive);

        return (JalaliPeriod) start.until(end);
    }

    /**
     * Gets the years component.
     *
     * @return the years component
     */
    public int getYears() {
        return years;
    }

    /**
     * Gets the months component.
     *
     * @return the months component
     */
    public int getMonths() {
        return months;
    }

    /**
     * Gets the days component.
     *
     * @return the days component
     */
    public int getDays() {
        return days;
    }

    /**
     * Gets the value of the specified unit.
     *
     * @param unit the unit to get
     * @return the value of the unit
     * @throws UnsupportedTemporalTypeException if the unit is not supported
     */
    @Override
    public long get(TemporalUnit unit) {
        ObjectUtils.requireNonNull(unit, TEMPORAL_UNIT_CANNOT_BE_NULL);

        return switch (unit) {
            case ChronoUnit.YEARS -> years;
            case ChronoUnit.MONTHS -> months;
            case ChronoUnit.DAYS -> days;
            default -> throw new UnsupportedTemporalTypeException(UNSUPPORTED_UNIT + unit);
        };
    }

    /**
     * Gets the units supported by this period.
     *
     * @return the immutable list of years, months and days
     */
    @Override
    public List<TemporalUnit> getUnits() {
        return List.of(ChronoUnit.YEARS, ChronoUnit.MONTHS, ChronoUnit.DAYS);
    }

    /**
     * Checks whether all components of this period are zero.
     *
     * @return true if this is a zero period
     */
    @Override
    public boolean isZero() {
        return (years | months | days) == 0;
    }

    /**
     * Checks whether at least one component of this period is negative.
     *
     * @return true if any component is negative
     */
    @Override
    public boolean isNegative() {
        return years < 0 || months < 0 || days < 0;
    }

    /**
     * Returns a copy with another Jalali period added component-wise.
     *
     * @param amountToAdd the period to add
     * @return the summed period
     * @throws DateTimeException   if the amount is not a Jalali period
     * @throws ArithmeticException if a component overflows
     */
    @Override
    public JalaliPeriod plus(TemporalAmount amountToAdd) {
        ObjectUtils.requireNonNull(amountToAdd, TEMPORAL_AMOUNT_CANNOT_BE_NULL);

        if (amountToAdd instanceof JalaliPeriod period) {
            return of(addExact(years, period.years), addExact(months, period.months), addExact(days, period.days));
        }

        throw new DateTimeException("Unable to add amount: " + amountToAdd + ONLY_JALALI_PERIOD_SUPPORTED);
    }

    /**
     * Returns a copy with another Jalali period subtracted component-wise.
     *
     * @param amountToSubtract the period to subtract
     * @return the resulting period
     * @throws DateTimeException   if the amount is not a Jalali period
     * @throws ArithmeticException if a component overflows
     */
    @Override
    public JalaliPeriod minus(TemporalAmount amountToSubtract) {
        ObjectUtils.requireNonNull(amountToSubtract, TEMPORAL_AMOUNT_CANNOT_BE_NULL);

        if (amountToSubtract instanceof JalaliPeriod period) {
            return of(
                    subtractExact(years, period.years),
                    subtractExact(months, period.months),
                    subtractExact(days, period.days));
        }

        throw new DateTimeException("Unable to subtract amount: " + amountToSubtract + ONLY_JALALI_PERIOD_SUPPORTED);
    }

    /**
     * Returns a copy with each component multiplied by the specified scalar.
     *
     * @param scalar the scalar to multiply by
     * @return the multiplied period
     * @throws ArithmeticException if a component overflows
     */
    @Override
    public JalaliPeriod multipliedBy(int scalar) {
        if (scalar == 1) return this;
        if (scalar == 0 || isZero()) return ZERO;
        return of(multiplyExact(years, scalar), multiplyExact(months, scalar), multiplyExact(days, scalar));
    }

    /**
     * Normalizes the months component into years, retaining days unchanged.
     *
     * @return the normalized period
     * @throws ArithmeticException if normalization overflows
     */
    @Override
    public JalaliPeriod normalized() {
        long totalMonths = addExact(multiplyExact((long) years, MONTHS_IN_YEAR), months);
        int normalizedYears = toIntExact(totalMonths / MONTHS_IN_YEAR);
        int normalizedMonths = (int) (totalMonths % MONTHS_IN_YEAR);
        return of(normalizedYears, normalizedMonths, days);
    }

    /**
     * Adds this period to the specified Jalali temporal.
     *
     * <p>The years and months are combined into a total number of months and
     * added in a single step, so the result is the same as adding the
     * equivalent number of months. If the months component is zero, the years
     * are added as years, which allows the period to be added to a temporal
     * that supports years but not months. The days are added last.
     * For zoned date-times, the zone is resolved only after all components are applied.
     *
     * @param temporal the temporal to adjust
     * @return the adjusted temporal
     * @throws DateTimeException if the temporal does not use Jalali chronology
     */
    @Override
    public Temporal addTo(Temporal temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);

        if (temporal instanceof JalaliZonedDateTime zoned) return zoned.with(zoned.toLocalDateTime().plus(this));

        requireJalali(temporal.query(TemporalQueries.chronology()));

        Temporal result = temporal;

        if (months == 0) {
            if (years != 0) result = result.plus(years, ChronoUnit.YEARS);
        } else {
            long totalMonths = (long) years * MONTHS_IN_YEAR + months;
            if (totalMonths != 0) result = result.plus(totalMonths, ChronoUnit.MONTHS);
        }
        if (days != 0) result = result.plus(days, ChronoUnit.DAYS);

        return result;
    }

    /**
     * Subtracts this period from the specified Jalali temporal.
     *
     * <p>The years and months are combined into a total number of months and
     * subtracted in a single step, so the result is the same as subtracting
     * the equivalent number of months. If the months component is zero, the
     * years are subtracted as years, which allows the period to be subtracted
     * from a temporal that supports years but not months. The days are
     * subtracted last.
     * For zoned date-times, the zone is resolved only after all components are applied.
     *
     * @param temporal the temporal to adjust
     * @return the adjusted temporal
     * @throws DateTimeException if the temporal does not use Jalali chronology
     */
    @Override
    public Temporal subtractFrom(Temporal temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);

        if (temporal instanceof JalaliZonedDateTime zoned) return zoned.with(zoned.toLocalDateTime().minus(this));

        requireJalali(temporal.query(TemporalQueries.chronology()));

        Temporal result = temporal;

        if (months == 0) {
            if (years != 0) result = result.minus(years, ChronoUnit.YEARS);
        } else {
            long totalMonths = (long) years * MONTHS_IN_YEAR + months;
            if (totalMonths != 0) result = result.minus(totalMonths, ChronoUnit.MONTHS);
        }
        if (days != 0) result = result.minus(days, ChronoUnit.DAYS);

        return result;
    }

    private static void requireJalali(Chronology chronology) {
        if (!JalaliChronology.INSTANCE.equals(chronology)) {
            throw new DateTimeException("JalaliPeriod requires Jalali chronology; found: " + chronology);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliPeriod other)) return false;

        return years == other.years && months == other.months && days == other.days;
    }

    @Override
    public int hashCode() {
        return years +
                Integer.rotateLeft(months, 8) +
                Integer.rotateLeft(days, 16) +
                JalaliChronology.INSTANCE.hashCode();
    }

    @Override
    public String toString() {
        if (isZero()) return "P0D";

        StringBuilder builder = new StringBuilder("P");

        if (years != 0) builder.append(years).append('Y');
        if (months != 0) builder.append(months).append('M');
        if (days != 0) builder.append(days).append('D');

        return builder.toString();
    }

    /**
     * Creates the serialization proxy for this period.
     *
     * @return the serialization proxy
     */
    @Serial
    private Object writeReplace() {
        return new SerialProxy(years, months, days);
    }

    private record SerialProxy(int years, int months, int days) implements Serializable {

        @Serial
        private static final long serialVersionUID = 8127750194502366741L;

        @Serial
        private Object readResolve() {
            return JalaliPeriod.of(years, months, days);
        }
    }
}
