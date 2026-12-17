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

import java.time.DateTimeException;
import java.time.chrono.Era;
import java.time.format.TextStyle;
import java.time.temporal.TemporalField;
import java.time.temporal.ValueRange;
import java.util.Locale;

import static java.time.temporal.ChronoField.ERA;

/**
 * An era in the Jalali calendar system.
 *
 * <p>The Jalali calendar does not define multiple eras in this
 * implementation. A single era, 'Anno Hegirae Solar' (AHS), is used for
 * all proleptic years.
 *
 * <table class="striped" style="text-align:left">
 * <caption style="display:none">Jalali eras</caption>
 * <thead>
 * <tr>
 *   <th scope="col">Year-of-era</th>
 *   <th scope="col">Era</th>
 *   <th scope="col">Proleptic-year</th>
 * </tr>
 * </thead>
 * <tbody>
 * <tr>
 *   <td>2</td><td>AHS</td><td>2</td>
 * </tr>
 * <tr>
 *   <td>1</td><td>AHS</td><td>1</td>
 * </tr>
 * </tbody>
 * </table>
 *
 * <p><b>Do not use {@code ordinal()} to obtain the numeric representation
 * of {@code JalaliEra}. Use {@code getValue()} instead.</b>
 *
 * @author Mohammad Yazdian
 */
public enum JalaliEra implements Era {

    /**
     * The singleton instance for the era AHS, 'Anno Hegirae Solar'.
     * This has the numeric value of {@code 1}.
     */
    AHS;

    /**
     * Gets the textual representation of this era.
     *
     * <p>Persian text is returned for Persian locales. Other locales use
     * the English transliteration. The requested style selects the full,
     * abbreviated or narrow form.
     *
     * <p>The default implementation of {@link Era} is not used because it
     * resolves the text through the ISO chronology and would return the
     * Gregorian era text, such as {@code AD}.
     *
     * @param style  the length of the text required
     * @param locale the locale to use
     * @return the text value of the era
     */
    @Override
    public String getDisplayName(TextStyle style, Locale locale) {
        ObjectUtils.requireNonNull(style, "The text style cannot be null");
        ObjectUtils.requireNonNull(locale, "The locale cannot be null");

        boolean persian = "fa".equals(locale.getLanguage());

        return switch (style) {
            case FULL, FULL_STANDALONE -> persian ? "هجری شمسی" : "Anno Hegirae Solar";
            case SHORT, SHORT_STANDALONE -> persian ? "ه.ش." : "AHS";
            case NARROW, NARROW_STANDALONE -> persian ? "ش" : "A";
        };
    }

    /**
     * Gets the numeric era {@code int} value.
     *
     * <p>The era AHS has the value 1.
     *
     * @return the era value, which is 1 (AHS)
     */
    @Override
    public int getValue() {
        return 1;
    }

    /**
     * Obtains an instance of {@code JalaliEra} from an {@code int} value.
     *
     * <p>{@code JalaliEra} is an enum representing the Jalali eras. This
     * factory allows the enum to be obtained from the {@code int} value.
     *
     * @param era the era value to represent, which must be 1 (AHS)
     * @return the era singleton
     * @throws DateTimeException if the value is invalid
     */
    public static JalaliEra of(int era) {
        requireValid(era);
        return AHS;
    }

    /**
     * Validates that the specified era value is valid.
     *
     * @param era the era value to validate, which must be 1 (AHS)
     * @throws DateTimeException if the value is invalid
     */
    public static void requireValid(int era) {
        if (era != AHS.getValue()) throw new DateTimeException("Invalid Jalali era: " + era);
    }

    /**
     * Gets the range of valid values for the specified field.
     *
     * <p>The range for {@code ERA} is from 1 to 1. Otherwise, the range is
     * queried from the default implementation.
     *
     * @param field the field to query the range for
     * @return the range of valid values for the field
     */
    @Override
    public ValueRange range(TemporalField field) {
        if (field == ERA) return ValueRange.of(1, 1);
        return Era.super.range(field);
    }
}
