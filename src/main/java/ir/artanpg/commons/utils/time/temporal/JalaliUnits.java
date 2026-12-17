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

import java.time.Duration;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;

import static ir.artanpg.commons.utils.time.temporal.JalaliFields.QUARTER_OF_YEAR;
import static ir.artanpg.commons.utils.time.temporal.JalaliFields.WEEK_BASED_YEAR;
import static java.lang.Math.addExact;
import static java.lang.Math.subtractExact;
import static java.time.temporal.ChronoUnit.MONTHS;
import static java.time.temporal.ChronoUnit.YEARS;

/**
 * Calendar units for the Jalali quarter and Saturday-based week fields.
 *
 * @author Mohammad Yazdian
 */
public enum JalaliUnits implements TemporalUnit {

    /**
     * Three Jalali months, added in one step. Differences count complete
     * quarters.
     */
    QUARTER_YEARS,

    /**
     * A Jalali week-based year. Addition preserves the weekday and week
     * number, using week 52 if the target year lacks week 53. Differences
     * compare week-based year numbers rather than calendar years.
     */
    WEEK_BASED_YEARS;

    private static final int QUARTERS_PER_YEAR = 4;
    private static final int MONTHS_PER_QUARTER = 3;

    @Override
    public Duration getDuration() {
        return this == QUARTER_YEARS ? YEARS.getDuration().dividedBy(QUARTERS_PER_YEAR) : YEARS.getDuration();
    }

    @Override
    public boolean isDurationEstimated() {
        return true;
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
    public boolean isSupportedBy(Temporal temporal) {
        return switch (this) {
            case QUARTER_YEARS -> QUARTER_OF_YEAR.isSupportedBy(temporal) && temporal.isSupported(MONTHS);
            case WEEK_BASED_YEARS -> WEEK_BASED_YEAR.isSupportedBy(temporal);
        };
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R extends Temporal> R addTo(R temporal, long amount) {
        requireSupported(temporal);

        return (R) switch (this) {
            case QUARTER_YEARS -> temporal.plus(Math.multiplyExact(amount, MONTHS_PER_QUARTER), MONTHS);
            case WEEK_BASED_YEARS ->
                    temporal.with(WEEK_BASED_YEAR, addExact(temporal.getLong(WEEK_BASED_YEAR), amount));
        };
    }

    @Override
    public long between(Temporal startInclusive, Temporal endExclusive) {
        requireSupported(startInclusive);

        if (startInclusive.getClass() != endExclusive.getClass()) return startInclusive.until(endExclusive, this);

        requireSupported(endExclusive);

        return switch (this) {
            case QUARTER_YEARS -> startInclusive.until(endExclusive, MONTHS) / MONTHS_PER_QUARTER;
            case WEEK_BASED_YEARS ->
                    subtractExact(endExclusive.getLong(WEEK_BASED_YEAR), startInclusive.getLong(WEEK_BASED_YEAR));
        };
    }

    private void requireSupported(Temporal temporal) {
        if (!isSupportedBy(temporal)) throw new UnsupportedTemporalTypeException("Unsupported unit: " + this);
    }
}
