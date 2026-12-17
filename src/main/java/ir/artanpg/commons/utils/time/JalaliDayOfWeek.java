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
import ir.artanpg.commons.utils.time.temporal.JalaliFields;

import java.time.DateTimeException;
import java.time.DayOfWeek;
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

import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.DAYS_IN_WEEK;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.LOCALE_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.OF_TYPE;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.TEMPORAL_ACCESSOR_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.TEMPORAL_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.TEMPORAL_FIELD_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.TEXT_STYLE_CANNOT_BE_NULL;
import static ir.artanpg.commons.utils.time.AbstractJalaliTemporal.UNSUPPORTED_FIELD;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.DAY_OF_WEEK;
import static java.lang.Math.floorMod;

/**
 * A day-of-week in the Jalali (Persian) calendar system.
 *
 * <p>The week starts on Saturday. The values returned by {@link #getValue()}
 * are numbered from 1 (Saturday) to 7 (Friday). The standard
 * {@link ChronoField#DAY_OF_WEEK} field retains ISO numbering (Monday = 1
 * through Sunday = 7); use {@link JalaliFields#DAY_OF_WEEK} for the
 * Saturday-based value.
 *
 * <p>This is an immutable and thread-safe enum.
 *
 * @author Mohammad Yazdian
 */
public enum JalaliDayOfWeek implements TemporalAccessor, TemporalAdjuster {

    /**
     * Saturday, the first day of the week.
     */
    SATURDAY("شنبه", 1),

    /**
     * Sunday.
     */
    SUNDAY("یکشنبه", 2),

    /**
     * Monday.
     */
    MONDAY("دوشنبه", 3),

    /**
     * Tuesday.
     */
    TUESDAY("سه شنبه", 4),

    /**
     * Wednesday.
     */
    WEDNESDAY("چهارشنبه", 5),

    /**
     * Thursday.
     */
    THURSDAY("پنجشنبه", 6),

    /**
     * Friday, the last day of the week.
     */
    FRIDAY("جمعه", 7);

    private static final JalaliDayOfWeek[] ENUMS = JalaliDayOfWeek.values();

    private static final String LATIN_S = "S";
    private static final String LATIN_T = "T";

    private static final String[] PERSIAN_SHORT_NAMES = {
            SATURDAY.getPersianName(), "یک", "دو", "سه", "چهار", "پنج", FRIDAY.getPersianName(),
    };

    private static final String[] PERSIAN_NARROW_NAMES = {"ش", "ی", "د", "س", "چ", "پ", "ج"};

    private static final String[] ENGLISH_FULL_NAMES = {
            "Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday",
    };

    private static final String[] ENGLISH_SHORT_NAMES = {"Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri"};

    private static final String[] ENGLISH_NARROW_NAMES = {LATIN_S, LATIN_S, "M", LATIN_T, "W", LATIN_T, "F"};

    private final String persianName;
    private final int value;

    JalaliDayOfWeek(String persianName, int value) {
        this.persianName = persianName;
        this.value = value;
    }

    /**
     * Adjusts the specified temporal object to have this day-of-week.
     *
     * @param temporal the target object to be adjusted
     * @return the adjusted object
     * @throws DateTimeException if unable to make the adjustment
     */
    @Override
    public Temporal adjustInto(Temporal temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);
        return temporal.with(DAY_OF_WEEK, value);
    }

    /**
     * Obtains an instance of {@code JalaliDayOfWeek} from a temporal object.
     *
     * <p>Reads the Saturday-based Jalali field or converts an ISO weekday.
     *
     * <p>This method matches the signature of the functional interface
     * {@link TemporalQuery} allowing it to be used as a query via method
     * reference, {@code JalaliDayOfWeek::from}.
     *
     * @param temporal the temporal object to convert
     * @return the day-of-week
     * @throws DateTimeException if unable to convert to a day-of-week
     */
    public static JalaliDayOfWeek from(TemporalAccessor temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_ACCESSOR_CANNOT_BE_NULL);
        if (temporal instanceof JalaliDayOfWeek jalaliDayOfWeek) return jalaliDayOfWeek;

        try {
            if (temporal.isSupported(DAY_OF_WEEK)) {
                return of(DAY_OF_WEEK.range().checkValidIntValue(temporal.getLong(DAY_OF_WEEK), DAY_OF_WEEK));
            }
            return fromIso(DayOfWeek.of(temporal.get(ChronoField.DAY_OF_WEEK)));
        } catch (DateTimeException ex) {
            throw new DateTimeException("Unable to obtain JalaliDayOfWeek from TemporalAccessor: " + temporal +
                    OF_TYPE + temporal.getClass().getName(), ex);
        }
    }

    /**
     * Obtains a Jalali day-of-week from an ISO {@link DayOfWeek}.
     *
     * @param dayOfWeek the ISO day-of-week
     * @return the equivalent Jalali day-of-week
     */
    public static JalaliDayOfWeek fromIso(DayOfWeek dayOfWeek) {
        ObjectUtils.requireNonNull(dayOfWeek, "The dayOfWeek cannot be null");

        return switch (dayOfWeek) {
            case MONDAY -> MONDAY;
            case TUESDAY -> TUESDAY;
            case WEDNESDAY -> WEDNESDAY;
            case THURSDAY -> THURSDAY;
            case FRIDAY -> FRIDAY;
            case SATURDAY -> SATURDAY;
            case SUNDAY -> SUNDAY;
        };
    }

    /**
     * Gets the value of the specified field as a long.
     *
     * <p>{@link ChronoField#DAY_OF_WEEK} returns the ISO value (Monday = 1
     * through Sunday = 7), while {@link JalaliFields#DAY_OF_WEEK} returns the
     * Saturday-based value (Saturday = 1 through Friday = 7), which is the
     * same as {@link #getValue()}.
     *
     * @param field the field to get
     * @return the value for the field
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public long getLong(TemporalField field) {
        ObjectUtils.requireNonNull(field, TEMPORAL_FIELD_CANNOT_BE_NULL);

        if (field == ChronoField.DAY_OF_WEEK) return toIsoDayOfWeek().getValue();
        if (field == DAY_OF_WEEK) return value;
        if (field instanceof ChronoField) throw new UnsupportedTemporalTypeException(UNSUPPORTED_FIELD + field);

        return field.getFrom(this);
    }

    /**
     * Gets the textual representation of this day-of-week.
     *
     * <p>Persian text is returned for Persian locales. Other locales use
     * English text. The requested style selects the full, abbreviated or
     * narrow form.
     *
     * @param style  the length of the text required
     * @param locale the locale to use
     * @return the text value of the day-of-week
     */
    public String getDisplayName(TextStyle style, Locale locale) {
        ObjectUtils.requireNonNull(style, TEXT_STYLE_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(locale, LOCALE_CANNOT_BE_NULL);

        boolean persian = "fa".equals(locale.getLanguage());

        return switch (style) {
            case FULL, FULL_STANDALONE -> persian ? persianName : ENGLISH_FULL_NAMES[ordinal()];
            case SHORT, SHORT_STANDALONE -> (persian ? PERSIAN_SHORT_NAMES : ENGLISH_SHORT_NAMES)[ordinal()];
            case NARROW, NARROW_STANDALONE -> (persian ? PERSIAN_NARROW_NAMES : ENGLISH_NARROW_NAMES)[ordinal()];
        };
    }

    /**
     * Gets the Persian name of this day-of-week.
     *
     * @return the Persian name
     */
    public String getPersianName() {
        return persianName;
    }

    /**
     * Gets the day-of-week {@code int} value.
     *
     * <p>The values are numbered from 1 (Saturday) to 7 (Friday).
     *
     * @return the day-of-week, from 1 (Saturday) to 7 (Friday)
     */
    public int getValue() {
        return value;
    }

    /**
     * Checks if the specified field is supported.
     *
     * <p>Both {@link ChronoField#DAY_OF_WEEK} and
     * {@link JalaliFields#DAY_OF_WEEK} are supported.
     *
     * @param field the field to check
     * @return true if the field is supported
     */
    @Override
    public boolean isSupported(TemporalField field) {
        if (field == DAY_OF_WEEK) return true;
        if (field instanceof ChronoField) return field == ChronoField.DAY_OF_WEEK;

        return field != null && field.isSupportedBy(this);
    }

    /**
     * Gets the day-of-week that is the specified number of days before this one.
     *
     * @param days the days to subtract, positive or negative
     * @return the resulting day-of-week
     */
    public JalaliDayOfWeek minus(long days) {
        return plus(-floorMod(days, DAYS_IN_WEEK));
    }

    /**
     * Obtains an instance of {@code JalaliDayOfWeek} from an {@code int} value.
     *
     * @param dayOfWeek the day-of-week to represent, from 1 (Saturday) to 7 (Friday)
     * @return the day-of-week
     * @throws DateTimeException if the day-of-week is invalid
     */
    public static JalaliDayOfWeek of(int dayOfWeek) {
        if (dayOfWeek < 1 || dayOfWeek > DAYS_IN_WEEK) {
            throw new DateTimeException("Invalid value for DayOfWeek: " + dayOfWeek);
        }

        return ENUMS[dayOfWeek - 1];
    }

    /**
     * Gets the day-of-week that is the specified number of days after this one.
     *
     * @param days the days to add, positive or negative
     * @return the resulting day-of-week
     */
    public JalaliDayOfWeek plus(long days) {
        int amount = floorMod(days, DAYS_IN_WEEK);
        return ENUMS[(ordinal() + amount) % DAYS_IN_WEEK];
    }

    /**
     * Queries this day-of-week using the specified query.
     *
     * @param <R>   the type of the result
     * @param query the query to invoke
     * @return the query result
     */
    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.DAYS;
        return TemporalAccessor.super.query(query);
    }

    /**
     * Gets the range of valid values for the specified field.
     *
     * @param field the field to query
     * @return the range of valid values
     */
    @Override
    public ValueRange range(TemporalField field) {
        if (field == ChronoField.DAY_OF_WEEK || field == DAY_OF_WEEK) return ValueRange.of(1, DAYS_IN_WEEK);
        return TemporalAccessor.super.range(field);
    }

    /**
     * Converts this day-of-week to the equivalent ISO {@link DayOfWeek}.
     *
     * @return the equivalent ISO day-of-week
     */
    public DayOfWeek toIsoDayOfWeek() {
        return switch (this) {
            case SATURDAY -> DayOfWeek.SATURDAY;
            case SUNDAY -> DayOfWeek.SUNDAY;
            case MONDAY -> DayOfWeek.MONDAY;
            case TUESDAY -> DayOfWeek.TUESDAY;
            case WEDNESDAY -> DayOfWeek.WEDNESDAY;
            case THURSDAY -> DayOfWeek.THURSDAY;
            case FRIDAY -> DayOfWeek.FRIDAY;
        };
    }
}
