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

import java.time.DateTimeException;
import java.time.chrono.Chronology;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Locale;

import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.LOCALE_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.MONTHS_IN_YEAR;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.OF_TYPE;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.TEMPORAL_ACCESSOR_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.TEMPORAL_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.TEXT_STYLE_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.UNSUPPORTED_FIELD;
import static java.lang.Math.floorMod;
import static java.time.temporal.ChronoField.MONTH_OF_YEAR;

/**
 * A month-of-year in the Jalali calendar, such as 'Farvardin'.
 *
 * <p>{@code JalaliMonth} is an enum representing the 12 months of the
 * year - Farvardin, Ordibehesht, Khordad, Tir, Mordad, Shahrivar, Mehr,
 * Aban, Azar, Dey, Bahman and Esfand.
 *
 * <p>In addition to the textual enum name, each month-of-year has an
 * {@code int} value. The {@code int} value follows normal usage and the
 * Jalali calendar, from 1 (Farvardin) to 12 (Esfand). It is recommended
 * that applications use the enum rather than the {@code int} value to
 * ensure code clarity.
 *
 * <p><b>Do not use {@code ordinal()} to obtain the numeric representation
 * of {@code JalaliMonth}. Use {@code getValue()} instead.</b>
 *
 * <p>This is an immutable and thread-safe enum.
 *
 * @author Mohammad Yazdian
 */
public enum JalaliMonth implements TemporalAccessor, TemporalAdjuster {

    /**
     * The first month of the Jalali year, Farvardin.
     */
    FARVARDIN,

    /**
     * The second month of the Jalali year, Ordibehesht.
     */
    ORDIBEHESHT,

    /**
     * The third month of the Jalali year, Khordad.
     */
    KHORDAD,

    /**
     * The fourth month of the Jalali year, Tir.
     */
    TIR,

    /**
     * The fifth month of the Jalali year, Mordad.
     */
    MORDAD,

    /**
     * The sixth month of the Jalali year, Shahrivar.
     */
    SHAHRIVAR,

    /**
     * The seventh month of the Jalali year, Mehr.
     */
    MEHR,

    /**
     * The eighth month of the Jalali year, Aban.
     */
    ABAN,

    /**
     * The ninth month of the Jalali year, Azar.
     */
    AZAR,

    /**
     * The tenth month of the Jalali year, Dey.
     */
    DEY,

    /**
     * The eleventh month of the Jalali year, Bahman.
     */
    BAHMAN,

    /**
     * The twelfth month of the Jalali year, Esfand.
     */
    ESFAND;

    private static final String TIR_NAME = "تیر";
    private static final String MEHR_NAME = "مهر";
    private static final String AZAR_NAME = "آذر";
    private static final String DEY_NAME = "دی";
    private static final String ALEF = "ا";
    private static final String MEEM = "م";
    private static final String ALEF_MADDA = "آ";
    private static final String TIR_EN_NAME = "Tir";
    private static final String DEY_EN_NAME = "Dey";
    private static final String LATIN_M = "M";
    private static final String LATIN_A = "A";

    private static final String[] PERSIAN_FULL_NAMES = {
            "فروردین", "اردیبهشت", "خرداد", TIR_NAME, "مرداد", "شهریور",
            MEHR_NAME, "آبان", AZAR_NAME, DEY_NAME, "بهمن", "اسفند",
    };

    private static final String[] PERSIAN_SHORT_NAMES = {
            "فرو", "ارد", "خرد", TIR_NAME, "مرد", "شهر", MEHR_NAME, "آبا", AZAR_NAME, DEY_NAME, "بهم", "اسف",
    };

    private static final String[] PERSIAN_NARROW_NAMES = {
            "ف", ALEF, "خ", "ت", MEEM, "ش", MEEM, ALEF_MADDA, ALEF_MADDA, "د", "ب", ALEF,
    };

    private static final String[] ENGLISH_FULL_NAMES = {
            "Farvardin", "Ordibehesht", "Khordad", TIR_EN_NAME, "Mordad", "Shahrivar",
            "Mehr", "Aban", "Azar", DEY_EN_NAME, "Bahman", "Esfand",
    };

    private static final String[] ENGLISH_SHORT_NAMES = {
            "Far", "Ord", "Kho", TIR_EN_NAME, "Mor", "Sha", "Meh", "Aba", "Aza", DEY_EN_NAME, "Bah", "Esf",
    };

    private static final String[] ENGLISH_NARROW_NAMES = {
            "F", "O", "K", "T", LATIN_M, "S", LATIN_M, LATIN_A, LATIN_A, "D", "B", "E",
    };

    /**
     * Private cache of all the constants.
     */
    private static final JalaliMonth[] ENUMS = JalaliMonth.values();

    /**
     * Number of days in the first six months (each has 31 days).
     */
    private static final int DAYS_IN_FIRST_HALF = 186;

    /**
     * Last month that has 31 days (Farvardin to Shahrivar).
     */
    private static final int LAST_MONTH_WITH_31_DAYS = 6;

    /**
     * Length of a normal month (days).
     */
    private static final int NORMAL_MONTH_LENGTH = 30;

    /**
     * Length of a long month (days).
     */
    private static final int LONG_MONTH_LENGTH = 31;

    /**
     * Length of Esfand in a non-leap year.
     */
    private static final int ESFAND_NON_LEAP_LENGTH = 29;

    /**
     * Number of months in a quarter.
     */
    private static final int MONTHS_IN_QUARTER = 3;

    /**
     * Adjusts the specified temporal object to have this month.
     *
     * <p>This returns a temporal object of the same observable type as the
     * input with the month changed to be the same as this.
     *
     * <p>The adjustment is equivalent to using
     * {@link Temporal#with(TemporalField, long)} passing
     * {@link ChronoField#MONTH_OF_YEAR} as the field.
     * If the specified temporal object does not use the Jalali calendar system
     * then a {@code DateTimeException} is thrown.
     *
     * <p>In most cases, it is clearer to reverse the calling pattern by using
     * {@link Temporal#with(TemporalAdjuster)}:
     * <pre>
     *   // these two lines are equivalent, but the second approach is recommended
     *   temporal = thisMonth.adjustInto(temporal);
     *   temporal = temporal.with(thisMonth);
     * </pre>
     *
     * <p>For example, given a date in Farvardin, the following sets the month
     * to Esfand:
     * <pre>
     *   date = JalaliMonth.ESFAND.adjustInto(date);
     * </pre>
     *
     * <p>This instance is immutable and unaffected by this method call.
     *
     * @param temporal the target object to be adjusted
     * @return the adjusted object
     * @throws DateTimeException   if unable to make the adjustment
     * @throws ArithmeticException if numeric overflow occurs
     */
    @Override
    public Temporal adjustInto(Temporal temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);
        Chronology chronology = temporal.query(TemporalQueries.chronology());

        if (!JalaliChronology.INSTANCE.equals(chronology)) {
            throw new DateTimeException("Adjustment is only supported on the Jalali chronology");
        }

        return temporal.with(ChronoField.MONTH_OF_YEAR, getValue());
    }

    /**
     * Gets the number of days from the start of the year to the first day
     * of this month.
     *
     * <p>The returned value is the offset of the first day of this month
     * from the first day of Farvardin. It ranges from 0 (Farvardin) to
     * 336 (Esfand).
     *
     * @return the number of days to the first day of this month
     */
    public int daysToFirstOfMonth() {
        int val = getValue();
        return (val <= LAST_MONTH_WITH_31_DAYS) ?
                (LONG_MONTH_LENGTH * (val - 1)) :
                ((NORMAL_MONTH_LENGTH * (val - 1 - LAST_MONTH_WITH_31_DAYS)) + DAYS_IN_FIRST_HALF);
    }

    /**
     * Gets the day-of-year corresponding to the first day of this month.
     *
     * <p>This returns the day-of-year that this month begins on. In the
     * Jalali calendar the leap day is added at the end of Esfand, so the
     * first day of each month is the same in leap and non-leap years.
     *
     * @param leapYear {@code true} if the year is a leap year
     * @return the day-of-year corresponding to the first day of this month, from 1 to 337
     */
    public int firstDayOfYear(boolean leapYear) {
        return daysToFirstOfMonth() + 1;
    }

    /**
     * Gets the month corresponding to the first month of this quarter.
     *
     * <p>The Jalali year is divided into four quarters. This method returns
     * the first month of the quarter for the specified month. Farvardin, Tir,
     * Mehr and Dey are the first months of their respective quarters.
     *
     * @return the first month of the quarter corresponding to this month
     */
    public JalaliMonth firstMonthOfQuarter() {
        return ENUMS[(ordinal() / MONTHS_IN_QUARTER) * MONTHS_IN_QUARTER];
    }

    /**
     * Obtains an instance of {@code JalaliMonth} from a temporal object.
     *
     * <p>This obtains a month based on the specified temporal.
     * A {@code TemporalAccessor} represents an arbitrary set of date
     * and time information, which this factory converts to an instance
     * of {@code JalaliMonth}.
     *
     * <p>The conversion extracts the
     * {@link ChronoField#MONTH_OF_YEAR MONTH_OF_YEAR} field. The
     * extraction is only permitted if the temporal object has a chronology
     * of {@link JalaliChronology} or can be converted to a date in that
     * chronology.
     *
     * <p>This method matches the signature of the functional interface
     * {@link TemporalQuery} allowing it to be used as a query via method
     * reference, {@code JalaliMonth::from}.
     *
     * @param temporal the temporal object to convert
     * @return the month
     * @throws DateTimeException if unable to convert to a {@code JalaliMonth}
     */
    public static JalaliMonth from(TemporalAccessor temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_ACCESSOR_CANNOT_BE_NULL);
        if (temporal instanceof JalaliMonth jalaliMonth) return jalaliMonth;

        try {
            boolean equals = JalaliChronology.INSTANCE.equals(Chronology.from(temporal));
            boolean isSupported = temporal.isSupported(MONTH_OF_YEAR) && equals;

            return (isSupported) ?
                    of(temporal.get(MONTH_OF_YEAR)) : of(JalaliLocalDate.from(temporal).get(MONTH_OF_YEAR));
        } catch (DateTimeException ex) {
            throw new DateTimeException("Unable to obtain JalaliMonth from TemporalAccessor: " + temporal +
                    OF_TYPE + temporal.getClass().getName(), ex);
        }
    }

    @Override
    public int get(TemporalField field) {
        if (field == MONTH_OF_YEAR) return getValue();
        return TemporalAccessor.super.get(field);
    }

    /**
     * Gets the textual representation of this month.
     *
     * <p>This returns the textual name used to identify the month,
     * suitable for presentation to the user. The parameters control
     * the style of the returned text and the locale.
     *
     * <p>Persian month names are returned for Persian locales. Other
     * locales use the English transliteration of the month name. The
     * requested style selects the full, abbreviated or narrow form.
     *
     * @param style  the length of the text required
     * @param locale the locale to use
     * @return the text value of the month
     */
    public String getDisplayName(TextStyle style, Locale locale) {
        ObjectUtils.requireNonNull(style, TEXT_STYLE_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(locale, LOCALE_CANNOT_BE_NULL);

        boolean persian = "fa".equals(locale.getLanguage());

        String[] full = persian ? PERSIAN_FULL_NAMES : ENGLISH_FULL_NAMES;
        String[] shortNames = persian ? PERSIAN_SHORT_NAMES : ENGLISH_SHORT_NAMES;
        String[] narrow = persian ? PERSIAN_NARROW_NAMES : ENGLISH_NARROW_NAMES;

        return switch (style) {
            case FULL, FULL_STANDALONE -> full[ordinal()];
            case SHORT, SHORT_STANDALONE -> shortNames[ordinal()];
            case NARROW, NARROW_STANDALONE -> narrow[ordinal()];
        };
    }

    /**
     * Gets the value of the specified field from this month as a {@code long}.
     *
     * <p>This queries this month for the value of the specified field.
     * If it is not possible to return the value, because the field is not
     * supported or for some other reason, an exception is thrown.
     *
     * <p>If the field is {@link ChronoField#MONTH_OF_YEAR MONTH_OF_YEAR}
     * then the value of the month, from 1 to 12, will be returned.
     * All other {@code ChronoField} instances will throw an
     * {@code UnsupportedTemporalTypeException}.
     *
     * <p>If the field is not a {@code ChronoField}, then the result of this
     * method is obtained by invoking
     * {@code TemporalField.getFrom(TemporalAccessor)} passing {@code this}
     * as the argument. Whether the value can be obtained, and what the value
     * represents, is determined by the field.
     *
     * @param field the field to get
     * @return the value for the field
     * @throws DateTimeException                if a value for the field cannot be obtained
     * @throws UnsupportedTemporalTypeException if the field is not supported
     * @throws ArithmeticException              if numeric overflow occurs
     */
    @Override
    public long getLong(TemporalField field) {
        if (field == ChronoField.MONTH_OF_YEAR) return getValue();
        if (field instanceof ChronoField) throw throwUnsupportedTemporalTypeException(field);
        return field.getFrom(this);
    }

    /**
     * Gets the month-of-year {@code int} value.
     *
     * <p>The values are numbered following the ISO-8601 standard,
     * from 1 (Farvardin) to 12 (Esfand).
     *
     * @return the month-of-year, from 1 (Farvardin) to 12 (Esfand)
     */
    public int getValue() {
        return ordinal() + 1;
    }

    /**
     * Checks if the specified field is supported.
     *
     * <p>This checks if this month can be queried for the specified field.
     * If {@code false}, then calling the {@link #range(TemporalField) range}
     * and {@link #get(TemporalField) get} methods will throw an exception.
     *
     * <p>If the field is {@link ChronoField#MONTH_OF_YEAR MONTH_OF_YEAR}
     * then this method returns {@code true}. All other {@code ChronoField}
     * instances will return {@code false}.
     *
     * <p>If the field is not a {@code ChronoField}, then the result of this
     * method is obtained by invoking
     * {@code TemporalField.isSupportedBy(TemporalAccessor)} passing
     * {@code this} as the argument.
     * Whether the field is supported is determined by the field.
     *
     * @param field the field to check
     * @return {@code true} if the field is supported on this month, {@code false} otherwise
     */
    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField) return field == ChronoField.MONTH_OF_YEAR;
        return field != null && field.isSupportedBy(this);
    }

    /**
     * Gets the length of this month in days.
     *
     * <p>This takes a flag to determine whether to return the length for a
     * leap year or not.
     *
     * <p>Esfand has 29 days in a standard year and 30 days in a leap year.
     * Farvardin, Ordibehesht, Khordad, Tir, Mordad and Shahrivar have 31 days.
     * All other months have 30 days.
     *
     * @param leapYear {@code true} if the length is required for a leap year
     * @return the length of this month in days, from 29 to 31
     */
    public int length(boolean leapYear) {
        return switch (this) {
            case FARVARDIN, ORDIBEHESHT, KHORDAD, TIR, MORDAD, SHAHRIVAR -> LONG_MONTH_LENGTH;
            case ESFAND -> (leapYear ? NORMAL_MONTH_LENGTH : ESFAND_NON_LEAP_LENGTH);
            default -> NORMAL_MONTH_LENGTH;
        };
    }

    /**
     * Gets the maximum length of this month in days.
     *
     * <p>Esfand has a maximum length of 30 days. Farvardin, Ordibehesht,
     * Khordad, Tir, Mordad and Shahrivar have 31 days. All other months
     * have 30 days.
     *
     * @return the maximum length of this month in days, from 30 to 31
     */
    public int maxLength() {
        return length(true);
    }

    /**
     * Gets the minimum length of this month in days.
     *
     * <p>Esfand has a minimum length of 29 days. Farvardin, Ordibehesht,
     * Khordad, Tir, Mordad and Shahrivar have 31 days. All other months
     * have 30 days.
     *
     * @return the minimum length of this month in days, from 29 to 31
     */
    public int minLength() {
        return length(false);
    }

    /**
     * Gets the month-of-year that is the specified number of months before
     * this one.
     *
     * <p>The calculation rolls around the start of the year from Farvardin to
     * Esfand. The specified period may be negative.
     *
     * <p>This instance is immutable and unaffected by this method call.
     *
     * @param months the months to subtract, positive or negative
     * @return the resulting month
     */
    public JalaliMonth minus(long months) {
        return plus(-floorMod(months, (long) MONTHS_IN_YEAR));
    }

    /**
     * Obtains an instance of {@code JalaliMonth} from an {@code int} value.
     *
     * <p>{@code JalaliMonth} is an enum representing the 12 months of the
     * year. This factory allows the enum to be obtained from the {@code int}
     * value. The {@code int} value follows the Jalali standard, from 1
     * (Farvardin) to 12 (Esfand).
     *
     * @param month the month-of-year to represent
     * @return the month-of-year
     * @throws DateTimeException if the month-of-year is invalid
     */
    public static JalaliMonth of(int month) {
        if (month < 1 || month > MONTHS_IN_YEAR) throw new DateTimeException("Invalid value for MonthOfYear: " + month);
        return ENUMS[month - 1];
    }

    /**
     * Gets the month-of-year that is the specified number of months after
     * this one.
     *
     * <p>The calculation rolls around the end of the year from Esfand to
     * Farvardin. The specified period may be negative.
     *
     * <p>This instance is immutable and unaffected by this method call.
     *
     * @param months the months to add, positive or negative
     * @return the resulting month
     */
    public JalaliMonth plus(long months) {
        int amount = (((int) (months % MONTHS_IN_YEAR)) + MONTHS_IN_YEAR) % MONTHS_IN_YEAR;
        return ENUMS[(ordinal() + amount) % MONTHS_IN_YEAR];
    }

    /**
     * Queries this month using the specified query.
     *
     * <p>This queries this month using the specified query strategy object.
     * The {@code TemporalQuery} object defines the logic to be used to
     * obtain the result. Read the documentation of the query to understand
     * what the result of this method will be.
     *
     * <p>The chronology and precision queries are answered directly. Any
     * other query is delegated to
     * {@link TemporalAccessor#query(TemporalQuery)}, which returns
     * {@code null} for the zone-id query and otherwise invokes
     * {@link TemporalQuery#queryFrom(TemporalAccessor)} passing {@code this}
     * as the argument.
     *
     * @param <R>   the type of the result
     * @param query the query to invoke
     * @return the query result, {@code null} may be returned
     * @throws DateTimeException   if unable to query
     * @throws ArithmeticException if numeric overflow occurs
     */
    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.chronology()) return (R) JalaliChronology.INSTANCE;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.MONTHS;
        return TemporalAccessor.super.query(query);
    }

    /**
     * Gets the range of valid values for the specified field.
     *
     * <p>The range object expresses the minimum and maximum valid values
     * for a field. This month is used to enhance the accuracy of the
     * returned range. If it is not possible to return the range, because
     * the field is not supported or for some other reason, an exception
     * is thrown.
     *
     * <p>If the field is {@link ChronoField#MONTH_OF_YEAR MONTH_OF_YEAR}
     * then the range of the month, from 1 to 12, will be returned.
     * All other {@code ChronoField} instances will throw an
     * {@code UnsupportedTemporalTypeException}.
     *
     * <p>If the field is not a {@code ChronoField}, then the result of this
     * method is obtained by invoking
     * {@code TemporalField.rangeRefinedBy(TemporalAccessor)} passing
     * {@code this} as the argument.
     * Whether the range can be obtained is determined by the field.
     *
     * @param field the field to query the range for
     * @return the range of valid values for the field
     * @throws DateTimeException                if the range for the field cannot be obtained
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public ValueRange range(TemporalField field) {
        if (field == ChronoField.MONTH_OF_YEAR) return ValueRange.of(1, MONTHS_IN_YEAR);
        if (field instanceof ChronoField) throw throwUnsupportedTemporalTypeException(field);
        return field.rangeRefinedBy(this);
    }

    private UnsupportedTemporalTypeException throwUnsupportedTemporalTypeException(TemporalField temporalField) {
        return new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + temporalField);
    }
}
