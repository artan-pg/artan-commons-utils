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
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.chrono.ChronoZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;
import java.util.Objects;

import static java.lang.Math.multiplyExact;

/**
 * A date-time with a time-zone in the Jalali calendar system.
 *
 * <p>This class stores a {@link JalaliLocalDateTime}, a {@link ZoneOffset}
 * and a {@link ZoneId}. The date component follows the Jalali calendar while
 * the time component and the time-zone rules follow the ISO-8601 model, in
 * the same way as {@link ZonedDateTime}. The offset is always valid for the
 * local date-time according to the rules of the zone.
 *
 * <p>Amounts of date-based units, such as days, months and years, are added
 * to the local date-time and then resolved against the zone. Amounts of
 * time-based units, such as hours and minutes, are added to the instant on the
 * timeline.
 *
 * <p>This class is immutable and thread-safe.
 *
 * @author Mohammad Yazdian
 */
public final class JalaliZonedDateTime extends AbstractJalaliTemporalAccessor
        implements ChronoZonedDateTime<JalaliLocalDate> {

    @Serial
    private static final long serialVersionUID = 5383109412690553077L;

    private static final String ZONE_ID_MSG_EXCEPTION = "The zoneId cannot be null";
    private static final long HOURS_PER_HALF_DAY = 12L;

    /**
     * The Jalali local date-time component.
     */
    private final JalaliLocalDateTime dateTime;

    /**
     * The offset from UTC, which is valid for the date-time in the zone.
     */
    private final ZoneOffset offset;

    /**
     * The time-zone.
     */
    private final ZoneId zone;

    private JalaliZonedDateTime(JalaliLocalDateTime dateTime, ZoneOffset offset, ZoneId zone) {
        this.dateTime = ObjectUtils.requireNonNull(dateTime, DATE_TIME_CANNOT_BE_NULL);
        this.offset = ObjectUtils.requireNonNull(offset, OFFSET_CANNOT_BE_NULL);
        this.zone = ObjectUtils.requireNonNull(zone, ZONE_ID_MSG_EXCEPTION);
    }

    /**
     * Obtains the current date-time from the system clock in the default
     * time-zone.
     *
     * @return the current date-time
     */
    public static JalaliZonedDateTime now() {
        return now(Clock.systemDefaultZone());
    }

    /**
     * Obtains the current date-time from the system clock in the specified
     * zone.
     *
     * @param zone the zone to use
     * @return the current date-time
     */
    public static JalaliZonedDateTime now(ZoneId zone) {
        return now(Clock.system(ObjectUtils.requireNonNull(zone, ZONE_ID_MSG_EXCEPTION)));
    }

    /**
     * Obtains the current date-time from the specified clock.
     *
     * @param clock the clock to use
     * @return the current date-time
     */
    public static JalaliZonedDateTime now(Clock clock) {
        ObjectUtils.requireNonNull(clock, CLOCK_CANNOT_BE_NULL);
        return ofInstant(clock.instant(), clock.getZone());
    }

    /**
     * Obtains an instance from a local date-time and a time-zone.
     *
     * <p>The local date-time is resolved against the zone as described in
     * {@link ZonedDateTime#of(java.time.LocalDateTime, ZoneId)}. If the local
     * date-time falls in a gap, it is moved forward by the length of the gap.
     * If it falls in an overlap, the earlier offset is used.
     *
     * @param dateTime the local date-time
     * @param zone     the time-zone
     * @return the zoned date-time
     */
    public static JalaliZonedDateTime of(JalaliLocalDateTime dateTime, ZoneId zone) {
        ObjectUtils.requireNonNull(dateTime, DATE_TIME_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(zone, ZONE_ID_MSG_EXCEPTION);
        return fromGregorian(dateTime.toGregorian().atZone(zone));
    }

    /**
     * Obtains an instance from a Jalali date, a time and a time-zone.
     *
     * @param date the Jalali date
     * @param time the local time
     * @param zone the time-zone
     * @return the zoned date-time
     */
    public static JalaliZonedDateTime of(JalaliLocalDate date, LocalTime time, ZoneId zone) {
        return of(JalaliLocalDateTime.of(date, time), zone);
    }

    /**
     * Obtains an instance from a local date-time using a preferred offset
     * when the local date-time falls in an overlap.
     *
     * @param dateTime        the local date-time
     * @param zone            the time-zone
     * @param preferredOffset the preferred offset, may be {@code null}
     * @return the zoned date-time
     */
    public static JalaliZonedDateTime ofLocal(JalaliLocalDateTime dateTime, ZoneId zone, ZoneOffset preferredOffset) {
        ObjectUtils.requireNonNull(dateTime, DATE_TIME_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(zone, ZONE_ID_MSG_EXCEPTION);
        return fromGregorian(ZonedDateTime.ofLocal(dateTime.toGregorian(), zone, preferredOffset));
    }

    /**
     * Obtains an instance from an instant and a time-zone.
     *
     * @param instant the instant
     * @param zone    the time-zone
     * @return the zoned date-time
     * @throws DateTimeException if the result exceeds the supported range
     */
    public static JalaliZonedDateTime ofInstant(Instant instant, ZoneId zone) {
        ObjectUtils.requireNonNull(instant, "The instant cannot be null");
        ObjectUtils.requireNonNull(zone, ZONE_ID_MSG_EXCEPTION);
        return fromGregorian(ZonedDateTime.ofInstant(instant, zone));
    }

    /**
     * Converts a Gregorian {@link ZonedDateTime} to the equivalent Jalali
     * zoned date-time.
     *
     * @param dateTime the Gregorian zoned date-time
     * @return the equivalent Jalali zoned date-time
     */
    public static JalaliZonedDateTime fromGregorian(ZonedDateTime dateTime) {
        ObjectUtils.requireNonNull(dateTime, DATE_TIME_CANNOT_BE_NULL);
        JalaliLocalDateTime localDateTime = JalaliLocalDateTime.fromGregorian(dateTime.toLocalDateTime());
        return new JalaliZonedDateTime(localDateTime, dateTime.getOffset(), dateTime.getZone());
    }

    /**
     * Obtains an instance from a temporal object.
     *
     * <p>If the temporal object supports the instant-seconds field, the
     * instant is converted to the Jalali calendar in the zone of the temporal
     * object. Otherwise, the local date-time of the temporal object is
     * combined with its zone.
     *
     * @param temporal the temporal object to convert
     * @return the zoned date-time
     * @throws DateTimeException if unable to convert
     */
    public static JalaliZonedDateTime from(TemporalAccessor temporal) {
        ObjectUtils.requireNonNull(temporal, TEMPORAL_CANNOT_BE_NULL);

        if (temporal instanceof JalaliZonedDateTime zonedDateTime) return zonedDateTime;

        try {
            ZoneId zone = ZoneId.from(temporal);
            if (temporal.isSupported(ChronoField.INSTANT_SECONDS)) {
                long epochSecond = temporal.getLong(ChronoField.INSTANT_SECONDS);
                int nanoOfSecond = temporal.get(ChronoField.NANO_OF_SECOND);
                return ofInstant(Instant.ofEpochSecond(epochSecond, nanoOfSecond), zone);
            }
            return of(JalaliLocalDateTime.from(temporal), zone);
        } catch (DateTimeException ex) {
            throw new DateTimeException("Unable to obtain JalaliZonedDateTime from TemporalAccessor: " + temporal +
                    OF_TYPE + temporal.getClass().getName(), ex);
        }
    }

    /**
     * Obtains an instance from a text string such as
     * {@code 1403-01-01T12:30+03:30[Asia/Tehran]}.
     *
     * @param text the text to parse
     * @return the parsed zoned date-time
     */
    public static JalaliZonedDateTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_ZONED_DATE_TIME.withChronology(JalaliChronology.INSTANCE));
    }

    /**
     * Obtains an instance from text using the specified formatter.
     *
     * <p>The formatter's chronology is respected, defaulting to Jalali when absent.
     *
     * @param text      the text to parse
     * @param formatter the formatter to use
     * @return the parsed zoned date-time
     */
    public static JalaliZonedDateTime parse(CharSequence text, DateTimeFormatter formatter) {
        ObjectUtils.requireNonNull(formatter, FORMATTER_CANNOT_BE_NULL);
        return parsingFormatter(formatter).parse(text, JalaliZonedDateTime::from);
    }

    /**
     * Gets the year field.
     *
     * @return the Jalali year
     */
    public int getYear() {
        return dateTime.getYear();
    }

    /**
     * Gets the month field.
     *
     * @return the Jalali month
     */
    public JalaliMonth getMonth() {
        return dateTime.getMonth();
    }

    /**
     * Gets the month-of-year field, from 1 to 12.
     *
     * @return the month value
     */
    public int getMonthValue() {
        return dateTime.getMonthValue();
    }

    /**
     * Gets the day-of-month field.
     *
     * @return the day of month
     */
    public int getDayOfMonth() {
        return dateTime.getDayOfMonth();
    }

    /**
     * Gets the day-of-year field.
     *
     * @return the day of year
     */
    public int getDayOfYear() {
        return dateTime.getDayOfYear();
    }

    /**
     * Gets the Jalali day of week.
     *
     * @return the day of week, with Saturday as value 1
     */
    public JalaliDayOfWeek getDayOfWeek() {
        return dateTime.getDayOfWeek();
    }

    /**
     * Gets the hour field.
     *
     * @return the hour, from 0 to 23
     */
    public int getHour() {
        return dateTime.getHour();
    }

    /**
     * Gets the minute field.
     *
     * @return the minute, from 0 to 59
     */
    public int getMinute() {
        return dateTime.getMinute();
    }

    /**
     * Gets the second field.
     *
     * @return the second, from 0 to 59
     */
    public int getSecond() {
        return dateTime.getSecond();
    }

    /**
     * Gets the nanosecond field.
     *
     * @return the nanosecond, from 0 to 999,999,999
     */
    public int getNano() {
        return dateTime.getNano();
    }

    /**
     * Gets the zone offset, such as {@code +03:30}.
     *
     * @return the zone offset
     */
    @Override
    public ZoneOffset getOffset() {
        return offset;
    }

    /**
     * Gets the time-zone, such as {@code Asia/Tehran}.
     *
     * @return the time-zone
     */
    @Override
    public ZoneId getZone() {
        return zone;
    }

    /**
     * Gets the local date-time part of this zoned date-time.
     *
     * @return the local date-time
     */
    @Override
    public JalaliLocalDateTime toLocalDateTime() {
        return dateTime;
    }

    /**
     * Converts this zoned date-time to the corresponding Gregorian
     * {@link ZonedDateTime}.
     *
     * @return the Gregorian zoned date-time
     */
    public ZonedDateTime toGregorian() {
        return ZonedDateTime.ofLocal(dateTime.toGregorian(), zone, offset);
    }

    /**
     * Returns a copy of this date-time changing the zone offset to the earlier
     * of the two valid offsets at a local time-line overlap.
     *
     * @return a zoned date-time based on this date-time with the earlier offset
     */
    @Override
    public JalaliZonedDateTime withEarlierOffsetAtOverlap() {
        return fromGregorian(toGregorian().withEarlierOffsetAtOverlap());
    }

    /**
     * Returns a copy of this date-time changing the zone offset to the latter
     * of the two valid offsets at a local time-line overlap.
     *
     * @return a zoned date-time based on this date-time with the later offset
     */
    @Override
    public JalaliZonedDateTime withLaterOffsetAtOverlap() {
        return fromGregorian(toGregorian().withLaterOffsetAtOverlap());
    }

    /**
     * Returns a copy of this date-time with a different time-zone, retaining
     * the local date-time if possible.
     *
     * @param zone the time-zone to change to
     * @return a zoned date-time based on this date-time with the requested zone
     */
    @Override
    public JalaliZonedDateTime withZoneSameLocal(ZoneId zone) {
        ObjectUtils.requireNonNull(zone, ZONE_ID_MSG_EXCEPTION);
        return this.zone.equals(zone) ? this : ofLocal(dateTime, zone, offset);
    }

    /**
     * Returns a copy of this date-time with a different time-zone, retaining
     * the instant.
     *
     * @param zone the time-zone to change to
     * @return a zoned date-time based on this date-time with the requested zone
     */
    @Override
    public JalaliZonedDateTime withZoneSameInstant(ZoneId zone) {
        ObjectUtils.requireNonNull(zone, ZONE_ID_MSG_EXCEPTION);
        return this.zone.equals(zone) ? this : ofInstant(toInstant(), zone);
    }

    /**
     * Checks whether the specified field is supported.
     *
     * @param field the field to check, null returns false
     * @return true if the field is supported
     */
    @Override
    public boolean isSupported(TemporalField field) {
        return field instanceof ChronoField || (field != null && field.isSupportedBy(this));
    }

    /**
     * Gets the value of the specified field as a long.
     *
     * @param field the field to get
     * @return the value for the field
     */
    @Override
    public long getLong(TemporalField field) {
        return ChronoZonedDateTime.super.getLong(field);
    }

    /**
     * Gets the value of the specified field as an int.
     *
     * @param field the field to get
     * @return the value for the field
     */
    @Override
    public int get(TemporalField field) {
        return ChronoZonedDateTime.super.get(field);
    }

    /**
     * Returns an adjusted copy of this date-time.
     *
     * @param adjuster the adjuster to apply
     * @return the adjusted date-time
     * @throws DateTimeException if the adjustment cannot be made
     */
    @Override
    public JalaliZonedDateTime with(TemporalAdjuster adjuster) {
        ObjectUtils.requireNonNull(adjuster, "The temporal adjuster cannot be null");
        return switch (adjuster) {
            case JalaliLocalDate date -> ofLocal(JalaliLocalDateTime.of(date, dateTime.toLocalTime()), zone, offset);
            case LocalTime time -> ofLocal(JalaliLocalDateTime.of(dateTime.toLocalDate(), time), zone, offset);
            case JalaliLocalDateTime localDateTime -> ofLocal(localDateTime, zone, offset);
            case Instant instant -> ofInstant(instant, zone);
            case ZoneOffset zoneOffset -> resolveOffset(zoneOffset);
            default -> (JalaliZonedDateTime) adjuster.adjustInto(this);
        };
    }

    /**
     * Returns a copy with the specified field set to a new value.
     *
     * @param field    the field to set
     * @param newValue the new field value
     * @return the adjusted date-time
     * @throws DateTimeException if the value cannot be set
     */
    @Override
    public JalaliZonedDateTime with(TemporalField field, long newValue) {
        ObjectUtils.requireNonNull(field, FIELD_CANNOT_BE_NULL);

        if (field instanceof ChronoField chronoField) {
            return switch (chronoField) {
                case INSTANT_SECONDS -> ofInstant(Instant.ofEpochSecond(newValue, getNano()), zone);
                case OFFSET_SECONDS ->
                        resolveOffset(ZoneOffset.ofTotalSeconds(chronoField.checkValidIntValue(newValue)));
                default -> ofLocal(dateTime.with(field, newValue), zone, offset);
            };
        }

        return field.adjustInto(this, newValue);
    }

    private JalaliZonedDateTime resolveOffset(ZoneOffset newOffset) {
        if (offset.equals(newOffset) || !zone.getRules().isValidOffset(dateTime.toGregorian(), newOffset)) return this;
        return new JalaliZonedDateTime(dateTime, newOffset, zone);
    }

    /**
     * Returns a copy with the specified amount added.
     *
     * @param amountToAdd the amount to add
     * @return the adjusted date-time
     * @throws DateTimeException if the amount cannot be added
     */
    @Override
    public JalaliZonedDateTime plus(TemporalAmount amountToAdd) {
        ObjectUtils.requireNonNull(amountToAdd, AMOUNT_TO_ADD_CANNOT_BE_NULL);
        return (JalaliZonedDateTime) amountToAdd.addTo(this);
    }

    /**
     * Returns a copy with the specified amount of the unit added.
     *
     * <p>Date-based units are added to the local date-time. Time-based units
     * are added to the instant on the timeline.
     *
     * @param amountToAdd the amount to add
     * @param unit        the unit to add
     * @return the adjusted date-time
     * @throws DateTimeException if the amount cannot be added
     */
    @Override
    public JalaliZonedDateTime plus(long amountToAdd, TemporalUnit unit) {
        ObjectUtils.requireNonNull(unit, TEMPORAL_UNIT_CANNOT_BE_NULL);

        if (unit instanceof ChronoUnit chronoUnit) {
            if (chronoUnit.isDateBased()) return ofLocal(dateTime.plus(amountToAdd, unit), zone, offset);

            if (chronoUnit == ChronoUnit.HALF_DAYS) {
                return fromGregorian(toGregorian().plusHours(multiplyExact(amountToAdd, HOURS_PER_HALF_DAY)));
            }

            return fromGregorian(toGregorian().plus(amountToAdd, unit));
        }

        return unit.addTo(this, amountToAdd);
    }

    /**
     * Returns a copy with the specified amount subtracted.
     *
     * @param amountToSubtract the amount to subtract
     * @return the adjusted date-time
     * @throws DateTimeException if the amount cannot be subtracted
     */
    @Override
    public JalaliZonedDateTime minus(TemporalAmount amountToSubtract) {
        ObjectUtils.requireNonNull(amountToSubtract, AMOUNT_TO_SUBTRACT_CANNOT_BE_NULL);
        return (JalaliZonedDateTime) amountToSubtract.subtractFrom(this);
    }

    /**
     * Returns a copy with the specified amount of the unit subtracted.
     *
     * @param amountToSubtract the amount to subtract
     * @param unit             the unit to subtract
     * @return the adjusted date-time
     * @throws DateTimeException if the amount cannot be subtracted
     */
    @Override
    public JalaliZonedDateTime minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ?
                plus(Long.MAX_VALUE, unit).plus(1, unit) : plus(-amountToSubtract, unit);
    }

    /**
     * Calculates the amount of time until another date-time in the specified
     * unit.
     *
     * <p>Date-based units use local date-times in the starting zone.
     * Time-based units measure elapsed time between the instants.
     *
     * @param endExclusive the end date-time, exclusive
     * @param unit         the unit to measure
     * @return the amount between the date-times
     * @throws DateTimeException if the amount cannot be calculated
     */
    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        ObjectUtils.requireNonNull(endExclusive, TEMPORAL_CANNOT_BE_NULL);
        ObjectUtils.requireNonNull(unit, TEMPORAL_UNIT_CANNOT_BE_NULL);

        JalaliZonedDateTime end = from(endExclusive);

        if (unit instanceof ChronoUnit chronoUnit) {
            if (chronoUnit.isDateBased()) return dateTime.until(end.withZoneSameInstant(zone).dateTime, unit);
            return toGregorian().until(end.toGregorian(), unit);
        }

        return unit.between(this, end);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof JalaliZonedDateTime other)) return false;
        return dateTime.equals(other.dateTime) && offset.equals(other.offset) && zone.equals(other.zone);
    }

    @Override
    public int hashCode() {
        return dateTime.hashCode() ^ offset.hashCode() ^ Integer.rotateLeft(zone.hashCode(), 3);
    }

    @Override
    public String toString() {
        String text = dateTime.toString() + offset;
        return Objects.equals(offset, zone) ? text : text + '[' + zone + ']';
    }

    /**
     * Creates the serialization proxy for this zoned date-time.
     *
     * @return the serialization proxy
     */
    @Serial
    private Object writeReplace() {
        return new SerialProxy(dateTime, offset, zone);
    }

    private record SerialProxy(JalaliLocalDateTime dateTime, ZoneOffset offset, ZoneId zone) implements Serializable {

        @Serial
        private static final long serialVersionUID = -2209870532811905443L;

        @Serial
        private Object readResolve() {
            return JalaliZonedDateTime.ofLocal(dateTime, zone, offset);
        }
    }
}
