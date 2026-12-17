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
import java.time.DateTimeException;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.UnsupportedTemporalTypeException;

/**
 * Base class for Jalali temporal values that provide read-only field access.
 *
 * <p>This class keeps field-access and formatting behavior out of the
 * {@link AbstractJalaliTemporal} hierarchy used by value types such as
 * {@link JalaliPeriod} that are not {@link TemporalAccessor} instances.
 *
 * @author Mohammad Yazdian
 */
abstract class AbstractJalaliTemporalAccessor extends AbstractJalaliTemporal implements TemporalAccessor {

    @Serial
    private static final long serialVersionUID = -8005847768238433337L;

    /**
     * Formats this temporal object using the specified formatter.
     *
     * @param formatter the formatter to use
     * @return the formatted string
     * @throws IllegalArgumentException if the formatter is {@code null}
     */
    public final String format(DateTimeFormatter formatter) {
        ObjectUtils.requireNonNull(formatter, FORMATTER_CANNOT_BE_NULL);
        return formatter.format(this);
    }

    /**
     * Gets the value of the specified field as an int.
     *
     * @param field the field to get
     * @return the value for the field
     * @throws DateTimeException                if a value for the field cannot
     *                                          be obtained
     * @throws UnsupportedTemporalTypeException if the field is not supported
     */
    @Override
    public int get(TemporalField field) {
        return range(field).checkValidIntValue(getLong(field), field);
    }

    /**
     * Checks whether a custom field is supported by this accessor.
     *
     * @param field the field to check
     * @return true if the field is supported
     */
    boolean isSupportedByCustomField(TemporalField field) {
        return field != null && field.isSupportedBy(this);
    }

    /**
     * Queries the Jalali chronology when the requested query is the chronology
     * query.
     *
     * @param <R>   the type of the result
     * @param query the query to inspect
     * @return the Jalali chronology, or {@code null} for any other query
     */
    @SuppressWarnings("unchecked")
    <R> R queryChronology(TemporalQuery<R> query) {
        return query == TemporalQueries.chronology() ? (R) JalaliChronology.INSTANCE : null;
    }
}
