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

package ir.artanpg.commons.utils;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.JalaliLocalDateTime;
import ir.artanpg.commons.utils.time.JalaliPeriod;
import ir.artanpg.commons.utils.time.JalaliZonedDateTime;
import ir.artanpg.commons.utils.time.format.JalaliDateTimeFormatter;
import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import java.util.Locale;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link DateUtils}.
 *
 * @author Mohammad Yazdian
 */
class DateUtilsTests {

    private static final ZoneId TEHRAN = ZoneId.of("Asia/Tehran");
    private static final ZoneId UTC = ZoneOffset.UTC;

    @Nested
    class ConstructorTests {

        @SneakyThrows
        @Test
        @DisplayName("Should throw UnsupportedOperationException when reflectively instantiated")
        void constructor_ShouldThrowUnsupportedOperationException_WhenReflectivelyInstantiated() {
            // given
            Constructor<DateUtils> constructor = DateUtils.class.getDeclaredConstructor();
            constructor.setAccessible(true);

            // when & then
            thenThrownBy(constructor::newInstance)
                    .as("Private constructor should reject instantiation")
                    .hasRootCauseInstanceOf(UnsupportedOperationException.class)
                    .hasRootCauseMessage("This class cannot be instantiated");
        }
    }

    @Nested
    class DatesBetween {

        @Test
        @DisplayName("Should collect all dates in an inclusive range")
        void datesBetween_ShouldCollectInclusiveRange_WhenStartIsBeforeEnd() {
            // given
            LocalDate start = LocalDate.of(2024, 2, 28);
            LocalDate end = LocalDate.of(2024, 3, 1);

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Inclusive range should include leap day")
                    .hasSize(3)
                    .containsExactly(LocalDate.of(2024, 2, 28), LocalDate.of(2024, 2, 29), LocalDate.of(2024, 3, 1));
        }

        @Test
        @DisplayName("Should return a single date when start equals end")
        void datesBetween_ShouldReturnSingleDate_WhenStartEqualsEnd() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 1);

            // when
            var result = DateUtils.datesBetween(date, date);

            // then
            then(result)
                    .as("Equal bounds should yield one date")
                    .containsExactly(date);
        }

        @Test
        @DisplayName("Should return empty list when start is after end")
        void datesBetween_ShouldReturnEmpty_WhenStartIsAfterEnd() {
            // given
            LocalDate start = LocalDate.of(2024, 3, 2);
            LocalDate end = LocalDate.of(2024, 3, 1);

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Reversed bounds should yield empty list")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when start date is null")
        void datesBetween_ShouldReturnEmpty_WhenStartDateIsNull() {
            // given
            LocalDate start = null;
            LocalDate end = LocalDate.of(2024, 3, 1);

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Null start should yield empty list")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when end date is null")
        void datesBetween_ShouldReturnEmpty_WhenEndDateIsNull() {
            // given
            LocalDate start = LocalDate.of(2024, 3, 1);
            LocalDate end = null;

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Null end should yield empty list")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should collect all Jalali dates in an inclusive range")
        void datesBetween_ShouldCollectJalaliRange_WhenStartIsBeforeEnd() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 3);

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Jalali inclusive range should contain three dates")
                    .containsExactly(
                            JalaliLocalDate.of(1403, 1, 1),
                            JalaliLocalDate.of(1403, 1, 2),
                            JalaliLocalDate.of(1403, 1, 3));
        }

        @Test
        @DisplayName("Should return a single Jalali date when start equals end")
        void datesBetween_ShouldReturnSingleJalaliDate_WhenStartEqualsEnd() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = DateUtils.datesBetween(date, date);

            // then
            then(result)
                    .as("Equal Jalali bounds should yield one date")
                    .containsExactly(date);
        }

        @Test
        @DisplayName("Should return empty list when Jalali start is after end")
        void datesBetween_ShouldReturnEmpty_WhenJalaliStartIsAfterEnd() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 3);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Reversed Jalali bounds should yield empty list")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when Jalali start date is null")
        void datesBetween_ShouldReturnEmpty_WhenJalaliStartDateIsNull() {
            // given
            JalaliLocalDate start = null;
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 3);

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Null Jalali start should yield empty list")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when Jalali end date is null")
        void datesBetween_ShouldReturnEmpty_WhenJalaliEndDateIsNull() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDate end = null;

            // when
            var result = DateUtils.datesBetween(start, end);

            // then
            then(result)
                    .as("Null Jalali end should yield empty list")
                    .isEmpty();
        }
    }

    @Nested
    class DaysBetween {

        @Test
        @DisplayName("Should compute positive days when end is after start")
        void daysBetween_ShouldReturnPositiveDays_WhenEndIsAfterStart() {
            // given
            LocalDate start = LocalDate.of(2024, 3, 1);
            LocalDate end = LocalDate.of(2024, 3, 15);

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Difference should be 14 days")
                    .isEqualTo(14L);
        }

        @Test
        @DisplayName("Should compute negative days when end is before start")
        void daysBetween_ShouldReturnNegativeDays_WhenEndIsBeforeStart() {
            // given
            LocalDate start = LocalDate.of(2024, 3, 15);
            LocalDate end = LocalDate.of(2024, 3, 1);

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Difference should be -14 days")
                    .isEqualTo(-14L);
        }

        @Test
        @DisplayName("Should return zero when start date is null")
        void daysBetween_ShouldReturnZero_WhenStartDateIsNull() {
            // given
            LocalDate start = null;
            LocalDate end = LocalDate.of(2024, 3, 15);

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Null start should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should return zero when end date is null")
        void daysBetween_ShouldReturnZero_WhenEndDateIsNull() {
            // given
            LocalDate start = LocalDate.of(2024, 3, 1);
            LocalDate end = null;

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Null end should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should compute Jalali days when end is after start")
        void daysBetween_ShouldReturnPositiveJalaliDays_WhenEndIsAfterStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 15);

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Jalali difference should be 14 days")
                    .isEqualTo(14L);
        }

        @Test
        @DisplayName("Should compute negative Jalali days when end is before start")
        void daysBetween_ShouldReturnNegativeJalaliDays_WhenEndIsBeforeStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 15);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 1);

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Jalali difference should be -14 days")
                    .isEqualTo(-14L);
        }

        @Test
        @DisplayName("Should return zero when Jalali start date is null")
        void daysBetween_ShouldReturnZero_WhenJalaliStartDateIsNull() {
            // given
            JalaliLocalDate start = null;
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 15);

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Null Jalali start should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should return zero when Jalali end date is null")
        void daysBetween_ShouldReturnZero_WhenJalaliEndDateIsNull() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDate end = null;

            // when
            long result = DateUtils.daysBetween(start, end);

            // then
            then(result)
                    .as("Null Jalali end should yield zero")
                    .isZero();
        }
    }

    @Nested
    class DurationBetween {

        @Test
        @DisplayName("Should compute duration between two instants")
        void durationBetween_ShouldComputeDuration_WhenInstantsAreGiven() {
            // given
            Instant start = Instant.parse("2024-03-15T10:00:00Z");
            Instant end = Instant.parse("2024-03-15T12:30:15Z");
            Duration expected = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);

            // when
            Duration result = DateUtils.durationBetween(start, end);

            // then
            then(result)
                    .as("Duration should be two hours and thirty minutes")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return zero duration when an instant is null")
        void durationBetween_ShouldReturnZero_WhenInstantIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:00:00Z");

            // when & then
            then(DateUtils.durationBetween(null, instant))
                    .as("Null start instant should yield zero")
                    .isEqualTo(Duration.ZERO);

            then(DateUtils.durationBetween(instant, null))
                    .as("Null end instant should yield zero")
                    .isEqualTo(Duration.ZERO);
        }

        @Test
        @DisplayName("Should compute duration between two dates")
        void durationBetween_ShouldComputeDuration_WhenDatesAreGiven() {
            // given
            Date start = Date.from(Instant.parse("2024-03-15T10:00:00Z"));
            Date end = Date.from(Instant.parse("2024-03-15T12:30:15Z"));
            Duration expected = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);

            // when
            Duration result = DateUtils.durationBetween(start, end);

            // then
            then(result)
                    .as("Duration between dates should be two hours and thirty minutes")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return zero duration when a date is null")
        void durationBetween_ShouldReturnZero_WhenDateIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:00:00Z"));

            // when & then
            then(DateUtils.durationBetween(null, date))
                    .as("Null start date should yield zero")
                    .isEqualTo(Duration.ZERO);

            then(DateUtils.durationBetween(date, null))
                    .as("Null end date should yield zero")
                    .isEqualTo(Duration.ZERO);
        }

        @Test
        @DisplayName("Should compute duration between two date-times")
        void durationBetween_ShouldComputeDuration_WhenLocalDateTimesAreGiven() {
            // given
            LocalDateTime start = LocalDateTime.of(2024, 3, 15, 10, 0);
            LocalDateTime end = LocalDateTime.of(2024, 3, 15, 12, 30, 15);
            Duration expected = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);

            // when
            Duration result = DateUtils.durationBetween(start, end);

            // then
            then(result)
                    .as("Duration between date-times should be two hours and thirty minutes")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return zero duration when a date-time is null")
        void durationBetween_ShouldReturnZero_WhenLocalDateTimeIsNull() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 0);

            // when & then
            then(DateUtils.durationBetween(null, dateTime))
                    .as("Null start date-time should yield zero")
                    .isEqualTo(Duration.ZERO);

            then(DateUtils.durationBetween(dateTime, null))
                    .as("Null end date-time should yield zero")
                    .isEqualTo(Duration.ZERO);
        }

        @Test
        @DisplayName("Should compute duration between two times")
        void durationBetween_ShouldComputeDuration_WhenLocalTimesAreGiven() {
            // given
            LocalTime start = LocalTime.of(10, 0);
            LocalTime end = LocalTime.of(12, 30, 15);
            Duration expected = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);

            // when
            Duration result = DateUtils.durationBetween(start, end);

            // then
            then(result)
                    .as("Duration between times should be two hours and thirty minutes")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return zero duration when a time is null")
        void durationBetween_ShouldReturnZero_WhenLocalTimeIsNull() {
            // given
            LocalTime time = LocalTime.of(10, 0);

            // when & then
            then(DateUtils.durationBetween(null, time))
                    .as("Null start time should yield zero")
                    .isEqualTo(Duration.ZERO);

            then(DateUtils.durationBetween(time, null))
                    .as("Null end time should yield zero")
                    .isEqualTo(Duration.ZERO);
        }

        @Test
        @DisplayName("Should compute duration between two Jalali date-times")
        void durationBetween_ShouldComputeDuration_WhenJalaliDateTimesAreGiven() {
            // given
            JalaliLocalDateTime start = JalaliLocalDateTime.of(1403, 1, 1, 10, 0);
            JalaliLocalDateTime end = JalaliLocalDateTime.of(1403, 1, 1, 12, 30, 15);
            Duration expected = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);

            // when
            Duration result = DateUtils.durationBetween(start, end);

            // then
            then(result)
                    .as("Duration between Jalali date-times should be two hours and thirty minutes")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return zero duration when a Jalali date-time is null")
        void durationBetween_ShouldReturnZero_WhenJalaliDateTimeIsNull() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 0);

            // when & then
            then(DateUtils.durationBetween(null, dateTime))
                    .as("Null start Jalali date-time should yield zero")
                    .isEqualTo(Duration.ZERO);

            then(DateUtils.durationBetween(dateTime, null))
                    .as("Null end Jalali date-time should yield zero")
                    .isEqualTo(Duration.ZERO);
        }
    }

    @Nested
    class EndOfDay {

        @Test
        @DisplayName("Should compute end of day for a date")
        void endOfDay_ShouldReturnEndOfDay_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);
            LocalDateTime expected = LocalDateTime.of(2024, 3, 15, 23, 59, 59, 999_999_999);

            // when
            LocalDateTime result = DateUtils.endOfDay(date);

            // then
            then(result)
                    .as("End of day should be the last nanosecond")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when date is null")
        void endOfDay_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDateTime result = DateUtils.endOfDay(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should compute end of Jalali day")
        void endOfDay_ShouldReturnEndOfJalaliDay_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDateTime expected = JalaliLocalDateTime.of(date, LocalTime.MAX);

            // when
            JalaliLocalDateTime result = DateUtils.endOfDay(date);

            // then
            then(result)
                    .as("End of Jalali day should be the last nanosecond")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void endOfDay_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDateTime result = DateUtils.endOfDay(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class EndOfMonth {

        @Test
        @DisplayName("Should compute end of February for a leap year")
        void endOfMonth_ShouldReturnEndOfLeapYearFebruary_WhenGregorianLeapYearDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 2, 15);
            LocalDateTime expected = LocalDateTime.of(2024, 2, 29, 23, 59, 59, 999_999_999);

            // when
            LocalDateTime result = DateUtils.endOfMonth(date);

            // then
            then(result)
                    .as("End of leap-year February should be the twenty-ninth day's last nanosecond")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should compute end of February for a non-leap year")
        void endOfMonth_ShouldReturnEndOfNonLeapYearFebruary_WhenGregorianNonLeapYearDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2023, 2, 15);
            LocalDateTime expected = LocalDateTime.of(2023, 2, 28, 23, 59, 59, 999_999_999);

            // when
            LocalDateTime result = DateUtils.endOfMonth(date);

            // then
            then(result)
                    .as("End of non-leap-year February should be the twenty-eighth day's last nanosecond")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when date is null")
        void endOfMonth_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDateTime result = DateUtils.endOfMonth(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should compute end of Jalali month")
        void endOfMonth_ShouldReturnEndOfJalaliMonth_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 15);
            JalaliLocalDateTime expected = JalaliLocalDateTime.of(JalaliLocalDate.of(1403, 1, 31), LocalTime.MAX);

            // when
            JalaliLocalDateTime result = DateUtils.endOfMonth(date);

            // then
            then(result)
                    .as("End of Farvardin should be the last day's last nanosecond")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should compute end of Esfand for a leap year")
        void endOfMonth_ShouldReturnEndOfLeapYearEsfand_WhenJalaliLeapYearDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 12, 15);
            JalaliLocalDateTime expected = JalaliLocalDateTime.of(JalaliLocalDate.of(1403, 12, 30), LocalTime.MAX);

            // when
            JalaliLocalDateTime result = DateUtils.endOfMonth(date);

            // then
            then(result)
                    .as("End of leap-year Esfand should be the thirtieth day's last nanosecond")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should compute end of Esfand for a non-leap year")
        void endOfMonth_ShouldReturnEndOfNonLeapYearEsfand_WhenJalaliNonLeapYearDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1402, 12, 15);
            JalaliLocalDateTime expected = JalaliLocalDateTime.of(JalaliLocalDate.of(1402, 12, 29), LocalTime.MAX);

            // when
            JalaliLocalDateTime result = DateUtils.endOfMonth(date);

            // then
            then(result)
                    .as("End of non-leap-year Esfand should be the twenty-ninth day's last nanosecond")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void endOfMonth_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDateTime result = DateUtils.endOfMonth(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class FirstDayOfMonth {

        @Test
        @DisplayName("Should find first day of month for a date")
        void firstDayOfMonth_ShouldReturnFirstDay_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 2, 10);
            LocalDate expected = LocalDate.of(2024, 2, 1);

            // when
            LocalDate result = DateUtils.firstDayOfMonth(date);

            // then
            then(result)
                    .as("First day of February should be the 1st")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when date is null")
        void firstDayOfMonth_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDate result = DateUtils.firstDayOfMonth(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should find first day of Jalali month")
        void firstDayOfMonth_ShouldReturnFirstJalaliDay_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 15);
            JalaliLocalDate expected = JalaliLocalDate.of(1403, 1, 1);

            // when
            JalaliLocalDate result = DateUtils.firstDayOfMonth(date);

            // then
            then(result)
                    .as("First day of Farvardin should be the 1st")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void firstDayOfMonth_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDate result = DateUtils.firstDayOfMonth(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class FirstDayOfYear {

        @Test
        @DisplayName("Should find first day of year for a date")
        void firstDayOfYear_ShouldReturnFirstDay_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);
            LocalDate expected = LocalDate.of(2024, 1, 1);

            // when
            LocalDate result = DateUtils.firstDayOfYear(date);

            // then
            then(result)
                    .as("First day of the year should be January 1st")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when date is null")
        void firstDayOfYear_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDate result = DateUtils.firstDayOfYear(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should find first day of Jalali year")
        void firstDayOfYear_ShouldReturnFirstJalaliDay_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 5, 10);
            JalaliLocalDate expected = JalaliLocalDate.of(1403, 1, 1);

            // when
            JalaliLocalDate result = DateUtils.firstDayOfYear(date);

            // then
            then(result)
                    .as("First day of the Jalali year should be Farvardin 1st")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void firstDayOfYear_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDate result = DateUtils.firstDayOfYear(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class Format {

        @Test
        @DisplayName("Should format Date in UTC using the default pattern")
        void format_ShouldFormatDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = "2024-03-15T10:30:45";

            // when
            String result = DateUtils.format(date);

            // then
            then(result)
                    .as("Date should be formatted in UTC with the default pattern")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should format Date with the given pattern in UTC")
        void format_ShouldFormatDateWithPattern_WhenPatternIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = "2024-03-15";

            // when
            String result = DateUtils.format(date, DateUtils.DATE_PATTERN);

            // then
            then(result)
                    .as("Date should be formatted using the given pattern")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void format_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = "2024-03-15T10:30:45";

            // when
            String patternIsNull = DateUtils.format(date, null);
            String patternIsEmpty = DateUtils.format(date, "");
            String patternIsBlank = DateUtils.format(date, "   ");

            // then
            then(patternIsNull)
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(expected);

            then(patternIsEmpty)
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(expected);

            then(patternIsBlank)
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should format Date in the given zone")
        void format_ShouldFormatDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = "2024-03-15T14:00:45";

            // when
            String result = DateUtils.format(date, DateUtils.ISO_DATE_TIME_PATTERN, TEHRAN);

            // then
            then(result)
                    .as("Date should be shifted to Tehran time")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should use UTC when zone is null")
        void format_ShouldUseUtc_WhenZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = "2024-03-15T10:30:45";

            // when
            String result = DateUtils.format(date, DateUtils.ISO_DATE_TIME_PATTERN, (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should format Date using the given locale")
        void format_ShouldFormatDateWithLocale_WhenLocaleIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = "15 March 2024 10:30";

            // when
            String result = DateUtils.format(date, "d MMMM yyyy HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Month name should use the given locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should use the default locale when locale is null")
        void format_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = DateUtils.format(date, "d MMMM yyyy", Locale.getDefault());

            // when
            String result = DateUtils.format(date, "d MMMM yyyy", (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should format Date using the given zone and locale")
        void format_ShouldFormatDateWithZoneAndLocale_WhenBothAreGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));
            String expected = "15 mars 2024 14:00";

            // when
            String result = DateUtils.format(date, "d MMMM yyyy HH:mm", TEHRAN, Locale.FRENCH);

            // then
            then(result)
                    .as("Date should use the given zone and locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when Date is null")
        void format_ShouldReturnNull_WhenDateIsNull() {
            // given
            Date date = null;

            // when & then
            then(DateUtils.format(date))
                    .as("Null date should yield null")
                    .isNull();

            then(DateUtils.format(date, DateUtils.DATE_PATTERN))
                    .as("Null date should yield null")
                    .isNull();

            then(DateUtils.format(date, DateUtils.DATE_PATTERN, TEHRAN))
                    .as("Null date should yield null")
                    .isNull();

            then(DateUtils.format(date, DateUtils.DATE_PATTERN, Locale.ENGLISH))
                    .as("Null date should yield null")
                    .isNull();

            then(DateUtils.format(date, DateUtils.DATE_PATTERN, TEHRAN, Locale.ENGLISH))
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should format a TemporalAccessor with the given pattern")
        void format_ShouldFormatTemporalAccessor_WhenPatternIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
            String expected = "2024/03/15 10:30";

            // when
            String result = DateUtils.format(dateTime, "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Temporal should be formatted with the given pattern")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should format a TemporalAccessor in the given zone")
        void format_ShouldFormatTemporalAccessorInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");
            String expected = "2024-03-15 14:00";

            // when
            String result = DateUtils.format(instant, "yyyy-MM-dd HH:mm", TEHRAN);

            // then
            then(result)
                    .as("Instant should be shifted to Tehran time")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should use the system default zone when zone is null")
        void format_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");
            String expected = DateUtils.format(instant, "yyyy-MM-dd HH:mm", ZoneId.systemDefault());

            // when
            String result = DateUtils.format(instant, "yyyy-MM-dd HH:mm", (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should format a TemporalAccessor using the given locale")
        void format_ShouldFormatTemporalAccessorWithLocale_WhenLocaleIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);
            String expected = "15 mars 2024";

            // when
            String result = DateUtils.format(date, "d MMMM yyyy", Locale.FRENCH);

            // then
            then(result)
                    .as("Month name should use the given locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should use the default locale when locale is null")
        void format_ShouldUseDefaultLocale_WhenTemporalLocaleIsNull() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);
            String expected = DateUtils.format(date, "d MMMM yyyy", Locale.getDefault());

            // when
            String result = DateUtils.format(date, "d MMMM yyyy", (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should format a TemporalAccessor using the given zone and locale")
        void format_ShouldFormatTemporalAccessorWithZoneAndLocale_WhenBothAreGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");
            String expected = "15 mars 2024 14:00";

            // when
            String result = DateUtils.format(instant, "d MMMM yyyy HH:mm", TEHRAN, Locale.FRENCH);

            // then
            then(result)
                    .as("Instant should use the given zone and locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when TemporalAccessor is null")
        void format_ShouldReturnNull_WhenTemporalAccessorIsNull() {
            // given
            TemporalAccessor temporalAccessor = null;

            // when & then
            then(DateUtils.format(temporalAccessor, "yyyy/MM/dd"))
                    .as("Null temporal should yield null")
                    .isNull();

            then(DateUtils.format(temporalAccessor, "yyyy/MM/dd", TEHRAN))
                    .as("Null temporal should yield null")
                    .isNull();

            then(DateUtils.format(temporalAccessor, "yyyy/MM/dd", Locale.ENGLISH))
                    .as("Null temporal should yield null")
                    .isNull();

            then(DateUtils.format(temporalAccessor, "yyyy/MM/dd", TEHRAN, Locale.ENGLISH))
                    .as("Null temporal should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should format LocalDate with the ISO pattern")
        void format_ShouldFormatLocalDate_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);
            String expected = "2024-03-15";

            // when
            String result = DateUtils.format(date);

            // then
            then(result)
                    .as("LocalDate should be formatted as ISO")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when LocalDate is null")
        void format_ShouldReturnNull_WhenLocalDateIsNull() {
            // given
            LocalDate date = null;

            // when
            String result = DateUtils.format(date);

            // then
            then(result)
                    .as("Null LocalDate should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should format LocalDateTime with the ISO pattern")
        void format_ShouldFormatLocalDateTime_WhenDateTimeIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
            String expected = "2024-03-15T10:30:45";

            // when
            String result = DateUtils.format(dateTime);

            // then
            then(result)
                    .as("LocalDateTime should be formatted as ISO")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when LocalDateTime is null")
        void format_ShouldReturnNull_WhenLocalDateTimeIsNull() {
            // given
            LocalDateTime dateTime = null;

            // when
            String result = DateUtils.format(dateTime);

            // then
            then(result)
                    .as("Null LocalDateTime should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should format LocalTime with the ISO pattern")
        void format_ShouldFormatLocalTime_WhenTimeIsGiven() {
            // given
            LocalTime time = LocalTime.of(10, 30, 45);
            String expected = "10:30:45";

            // when
            String result = DateUtils.format(time);

            // then
            then(result)
                    .as("LocalTime should be formatted as ISO")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when LocalTime is null")
        void format_ShouldReturnNull_WhenLocalTimeIsNull() {
            // given
            LocalTime time = null;

            // when
            String result = DateUtils.format(time);

            // then
            then(result)
                    .as("Null LocalTime should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should format JalaliLocalDate through all overloads")
        void format_ShouldFormatJalaliLocalDate_WhenDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(DateUtils.format(date))
                    .as("Default Jalali date pattern should be applied")
                    .isEqualTo("1403-01-01");

            then(DateUtils.format(date, "yyyy/MM/dd"))
                    .as("Custom Jalali date pattern should be applied")
                    .isEqualTo("1403/01/01");

            then(DateUtils.format(date, "d MMMM yyyy", Locale.ENGLISH))
                    .as("Jalali month name should use the given locale")
                    .isEqualTo("1 Farvardin 1403");

            then(DateUtils.format(date, "yyyy/MM/dd", JalaliDateTimeFormatter.PERSIAN_LOCALE))
                    .as("Persian locale should produce Persian digits")
                    .isEqualTo("۱۴۰۳/۰۱/۰۱");

            then(DateUtils.format(date, "d MMMM yyyy", JalaliDateTimeFormatter.PERSIAN_LOCALE))
                    .as("Persian locale should produce Persian digits")
                    .isEqualTo("۱ فروردین ۱۴۰۳");
        }

        @Test
        @DisplayName("Should fall back to the default Jalali date pattern when pattern is null or blank")
        void format_ShouldUseDefaultJalaliDatePattern_WhenPatternIsNullOrBlank() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(DateUtils.format(date, null))
                    .as("Null pattern should use the default")
                    .isEqualTo("1403-01-01");

            then(DateUtils.format(date, ""))
                    .as("Empty pattern should use the default")
                    .isEqualTo("1403-01-01");

            then(DateUtils.format(date, "   "))
                    .as("Blank pattern should use the default")
                    .isEqualTo("1403-01-01");

            then(DateUtils.format(date, "yyyy/MM/dd", (Locale) null))
                    .as("Null locale should use the default locale")
                    .isEqualTo(DateUtils.format(date, "yyyy/MM/dd", Locale.getDefault()));
        }

        @Test
        @DisplayName("Should return null when JalaliLocalDate is null")
        void format_ShouldReturnNull_WhenJalaliLocalDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when & then
            then(DateUtils.format(date))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.format(date, "yyyy/MM/dd"))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.format(date, "yyyy/MM/dd", Locale.ENGLISH))
                    .as("Null Jalali date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should format JalaliLocalDateTime through all overloads")
        void format_ShouldFormatJalaliLocalDateTime_WhenDateTimeIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when & then
            then(DateUtils.format(dateTime))
                    .as("Default Jalali date-time pattern should be applied")
                    .isEqualTo("1403-01-01 10:30:45");

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm"))
                    .as("Custom Jalali date-time pattern should be applied")
                    .isEqualTo("1403/01/01 10:30");

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm", Locale.ENGLISH))
                    .as("Jalali date-time should use the given locale")
                    .isEqualTo("1403/01/01 10:30");
        }

        @Test
        @DisplayName("Should return null when JalaliLocalDateTime is null")
        void format_ShouldReturnNull_WhenJalaliLocalDateTimeIsNull() {
            // given
            JalaliLocalDateTime dateTime = null;

            // when & then
            then(DateUtils.format(dateTime))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm"))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm", Locale.ENGLISH))
                    .as("Null Jalali date-time should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should format JalaliZonedDateTime through all overloads")
        void format_ShouldFormatJalaliZonedDateTime_WhenDateTimeIsGiven() {
            // given
            JalaliLocalDateTime localDateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(localDateTime, TEHRAN);

            // when & then
            then(DateUtils.format(dateTime))
                    .as("Default Jalali zoned pattern should be applied")
                    .isEqualTo("1403-01-01 10:30:45");

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm"))
                    .as("Custom Jalali zoned pattern should be applied")
                    .isEqualTo("1403/01/01 10:30");

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm", Locale.ENGLISH))
                    .as("Jalali zoned date-time should use the given locale")
                    .isEqualTo("1403/01/01 10:30");
        }

        @Test
        @DisplayName("Should return null when JalaliZonedDateTime is null")
        void format_ShouldReturnNull_WhenJalaliZonedDateTimeIsNull() {
            // given
            JalaliZonedDateTime dateTime = null;

            // when & then
            then(DateUtils.format(dateTime))
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm"))
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();

            then(DateUtils.format(dateTime, "yyyy/MM/dd HH:mm", Locale.ENGLISH))
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();
        }
    }

    @Nested
    class IsSameDay {

        @Test
        @DisplayName("Should return true when dates are equal")
        void isSameDay_ShouldReturnTrue_WhenDatesAreEqual() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            boolean result = DateUtils.isSameDay(date, LocalDate.of(2024, 3, 15));

            // then
            then(result)
                    .as("Equal dates should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when dates differ")
        void isSameDay_ShouldReturnFalse_WhenDatesDiffer() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            boolean result = DateUtils.isSameDay(date, LocalDate.of(2024, 3, 16));

            // then
            then(result)
                    .as("Different dates should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either date is null")
        void isSameDay_ShouldReturnFalse_WhenEitherDateIsNull() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when & then
            then(DateUtils.isSameDay(date, null))
                    .as("Null second date should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, date))
                    .as("Null first date should yield false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when local date-times fall on the same day")
        void isSameDay_ShouldReturnTrue_WhenLocalDateTimesFallOnSameDay() {
            // given
            LocalDateTime dateTime1 = LocalDateTime.of(2024, 3, 15, 10, 0);
            LocalDateTime dateTime2 = LocalDateTime.of(2024, 3, 15, 22, 30);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Date-times on the same day should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when local date-times fall on different days")
        void isSameDay_ShouldReturnFalse_WhenLocalDateTimesFallOnDifferentDays() {
            // given
            LocalDateTime dateTime1 = LocalDateTime.of(2024, 3, 15, 10, 0);
            LocalDateTime dateTime2 = LocalDateTime.of(2024, 3, 16, 10, 0);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Date-times on different days should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either local date-time is null")
        void isSameDay_ShouldReturnFalse_WhenEitherLocalDateTimeIsNull() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 0);

            // when & then
            then(DateUtils.isSameDay(dateTime, null))
                    .as("Null second date-time should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, dateTime))
                    .as("Null first date-time should yield false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when zoned date-times fall on the same day")
        void isSameDay_ShouldReturnTrue_WhenZonedDateTimesFallOnSameDay() {
            // given
            ZonedDateTime dateTime1 = ZonedDateTime.of(2024, 3, 15, 10, 0, 0, 0, TEHRAN);
            ZonedDateTime dateTime2 = ZonedDateTime.of(2024, 3, 15, 22, 30, 0, 0, TEHRAN);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Zoned date-times on the same day should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when zoned date-times fall on different days")
        void isSameDay_ShouldReturnFalse_WhenZonedDateTimesFallOnDifferentDays() {
            // given
            ZonedDateTime dateTime1 = ZonedDateTime.of(2024, 3, 15, 10, 0, 0, 0, TEHRAN);
            ZonedDateTime dateTime2 = ZonedDateTime.of(2024, 3, 16, 10, 0, 0, 0, TEHRAN);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Zoned date-times on different days should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either zoned date-time is null")
        void isSameDay_ShouldReturnFalse_WhenEitherZonedDateTimeIsNull() {
            // given
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 3, 15, 10, 0, 0, 0, TEHRAN);

            // when & then
            then(DateUtils.isSameDay(dateTime, null))
                    .as("Null second zoned date-time should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, dateTime))
                    .as("Null first zoned date-time should yield false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when Java util dates fall on the same day")
        void isSameDay_ShouldReturnTrue_WhenJavaUtilDatesFallOnSameDay() {
            // given
            Date date1 = Date.from(Instant.parse("2024-03-15T10:00:00Z"));
            Date date2 = Date.from(Instant.parse("2024-03-15T22:00:00Z"));

            // when
            boolean result = DateUtils.isSameDay(date1, date2);

            // then
            then(result)
                    .as("Dates on the same UTC day should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when Java util dates fall on different days")
        void isSameDay_ShouldReturnFalse_WhenJavaUtilDatesFallOnDifferentDays() {
            // given
            Date date1 = Date.from(Instant.parse("2024-03-15T23:00:00Z"));
            Date date2 = Date.from(Instant.parse("2024-03-16T01:00:00Z"));

            // when
            boolean result = DateUtils.isSameDay(date1, date2);

            // then
            then(result)
                    .as("Dates on different UTC days should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either Java util date is null")
        void isSameDay_ShouldReturnFalse_WhenEitherJavaUtilDateIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:00:00Z"));

            // when & then
            then(DateUtils.isSameDay(date, null))
                    .as("Null second date should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, date))
                    .as("Null first date should yield false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when instants fall on the same day")
        void isSameDay_ShouldReturnTrue_WhenInstantsFallOnSameDay() {
            // given
            Instant instant1 = Instant.parse("2024-03-15T00:00:00Z");
            Instant instant2 = Instant.parse("2024-03-15T23:59:59Z");

            // when
            boolean result = DateUtils.isSameDay(instant1, instant2);

            // then
            then(result)
                    .as("Instants on the same UTC day should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when instants fall on different days")
        void isSameDay_ShouldReturnFalse_WhenInstantsFallOnDifferentDays() {
            // given
            Instant instant1 = Instant.parse("2024-03-15T23:59:59Z");
            Instant instant2 = Instant.parse("2024-03-16T00:00:00Z");

            // when
            boolean result = DateUtils.isSameDay(instant1, instant2);

            // then
            then(result)
                    .as("Instants on different UTC days should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either instant is null")
        void isSameDay_ShouldReturnFalse_WhenEitherInstantIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:00:00Z");

            // when & then
            then(DateUtils.isSameDay(instant, null))
                    .as("Null second instant should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, instant))
                    .as("Null first instant should yield false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when Jalali dates are equal")
        void isSameDay_ShouldReturnTrue_WhenJalaliDatesAreEqual() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            boolean result = DateUtils.isSameDay(date, JalaliLocalDate.of(1403, 1, 1));

            // then
            then(result)
                    .as("Equal Jalali dates should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when Jalali dates differ")
        void isSameDay_ShouldReturnFalse_WhenJalaliDatesDiffer() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            boolean result = DateUtils.isSameDay(date, JalaliLocalDate.of(1403, 1, 2));

            // then
            then(result)
                    .as("Different Jalali dates should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either Jalali date is null")
        void isSameDay_ShouldReturnFalse_WhenEitherJalaliDateIsNull() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(DateUtils.isSameDay(date, null))
                    .as("Null second Jalali date should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, date))
                    .as("Null first Jalali date should yield false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when Jalali date-times fall on the same day")
        void isSameDay_ShouldReturnTrue_WhenJalaliDateTimesFallOnSameDay() {
            // given
            JalaliLocalDateTime dateTime1 = JalaliLocalDateTime.of(1403, 1, 1, 10, 0);
            JalaliLocalDateTime dateTime2 = JalaliLocalDateTime.of(1403, 1, 1, 22, 30);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Jalali date-times on the same day should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when Jalali date-times fall on different days")
        void isSameDay_ShouldReturnFalse_WhenJalaliDateTimesFallOnDifferentDays() {
            // given
            JalaliLocalDateTime dateTime1 = JalaliLocalDateTime.of(1403, 1, 1, 10, 0);
            JalaliLocalDateTime dateTime2 = JalaliLocalDateTime.of(1403, 1, 2, 10, 0);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Jalali date-times on different days should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either Jalali date-time is null")
        void isSameDay_ShouldReturnFalse_WhenEitherJalaliDateTimeIsNull() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 0);

            // when & then
            then(DateUtils.isSameDay(dateTime, null))
                    .as("Null second Jalali date-time should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, dateTime))
                    .as("Null first Jalali date-time should yield false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when Jalali zoned date-times fall on the same day")
        void isSameDay_ShouldReturnTrue_WhenJalaliZonedDateTimesFallOnSameDay() {
            // given
            JalaliZonedDateTime dateTime1 = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 0), TEHRAN);
            JalaliZonedDateTime dateTime2 = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 22, 30), TEHRAN);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Jalali zoned date-times on the same day should be the same day")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when Jalali zoned date-times fall on different days")
        void isSameDay_ShouldReturnFalse_WhenJalaliZonedDateTimesFallOnDifferentDays() {
            // given
            JalaliZonedDateTime dateTime1 = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 0), TEHRAN);
            JalaliZonedDateTime dateTime2 = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 2, 10, 0), TEHRAN);

            // when
            boolean result = DateUtils.isSameDay(dateTime1, dateTime2);

            // then
            then(result)
                    .as("Jalali zoned date-times on different days should not be the same day")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when either Jalali zoned date-time is null")
        void isSameDay_ShouldReturnFalse_WhenEitherJalaliZonedDateTimeIsNull() {
            // given
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 0), TEHRAN);

            // when & then
            then(DateUtils.isSameDay(dateTime, null))
                    .as("Null second Jalali zoned date-time should yield false")
                    .isFalse();

            then(DateUtils.isSameDay(null, dateTime))
                    .as("Null first Jalali zoned date-time should yield false")
                    .isFalse();
        }
    }

    @Nested
    class LastDayOfMonth {

        @Test
        @DisplayName("Should find last day of month for a date")
        void lastDayOfMonth_ShouldReturnLastDay_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 2, 10);

            // when
            LocalDate result = DateUtils.lastDayOfMonth(date);

            // then
            then(result)
                    .as("Last day of February should be the leap day")
                    .isEqualTo(LocalDate.of(2024, 2, 29));
        }

        @Test
        @DisplayName("Should return null when date is null")
        void lastDayOfMonth_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDate result = DateUtils.lastDayOfMonth(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should find last day of Jalali month")
        void lastDayOfMonth_ShouldReturnLastJalaliDay_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 15);

            // when
            JalaliLocalDate result = DateUtils.lastDayOfMonth(date);

            // then
            then(result)
                    .as("Last day of Farvardin should be the 31st")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 31));
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void lastDayOfMonth_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDate result = DateUtils.lastDayOfMonth(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class LastDayOfYear {

        @Test
        @DisplayName("Should find last day of year for a date")
        void lastDayOfYear_ShouldReturnLastDay_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            LocalDate result = DateUtils.lastDayOfYear(date);

            // then
            then(result)
                    .as("Last day of the year should be December 31st")
                    .isEqualTo(LocalDate.of(2024, 12, 31));
        }

        @Test
        @DisplayName("Should return null when date is null")
        void lastDayOfYear_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDate result = DateUtils.lastDayOfYear(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should find last day of Jalali year")
        void lastDayOfYear_ShouldReturnLastJalaliDay_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 5, 10);

            // when
            JalaliLocalDate result = DateUtils.lastDayOfYear(date);

            // then
            then(result)
                    .as("Last day of the Jalali year should be Esfand 30th")
                    .isEqualTo(JalaliLocalDate.of(1403, 12, 30));
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void lastDayOfYear_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDate result = DateUtils.lastDayOfYear(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class MonthsBetween {

        @Test
        @DisplayName("Should compute whole months when end is after start")
        void monthsBetween_ShouldReturnPositiveMonths_WhenEndIsAfterStart() {
            // given
            LocalDate start = LocalDate.of(2000, 3, 15);
            LocalDate end = LocalDate.of(2024, 6, 15);

            // when
            long result = DateUtils.monthsBetween(start, end);

            // then
            then(result)
                    .as("Difference should be 291 months")
                    .isEqualTo(291L);
        }

        @Test
        @DisplayName("Should return zero when start date is null")
        void monthsBetween_ShouldReturnZero_WhenStartDateIsNull() {
            // given
            LocalDate start = null;
            LocalDate end = LocalDate.of(2024, 6, 15);

            // when
            long result = DateUtils.monthsBetween(start, end);

            // then
            then(result)
                    .as("Null start should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should return zero when end date is null")
        void monthsBetween_ShouldReturnZero_WhenEndDateIsNull() {
            // given
            LocalDate start = LocalDate.of(2024, 6, 15);
            LocalDate end = null;

            // when
            long result = DateUtils.monthsBetween(start, end);

            // then
            then(result)
                    .as("Null end should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should compute whole Jalali months when end is after start")
        void monthsBetween_ShouldReturnPositiveJalaliMonths_WhenEndIsAfterStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 4, 1);

            // when
            long result = DateUtils.monthsBetween(start, end);

            // then
            then(result)
                    .as("Jalali difference should be three months")
                    .isEqualTo(3L);
        }

        @Test
        @DisplayName("Should compute negative Jalali months when end is before start")
        void monthsBetween_ShouldReturnNegativeJalaliMonths_WhenEndIsBeforeStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 4, 1);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 1);

            // when
            long result = DateUtils.monthsBetween(start, end);

            // then
            then(result)
                    .as("Jalali difference should be -3 months")
                    .isEqualTo(-3L);
        }

        @Test
        @DisplayName("Should return zero when Jalali start date is null")
        void monthsBetween_ShouldReturnZero_WhenJalaliStartDateIsNull() {
            // given
            JalaliLocalDate start = null;
            JalaliLocalDate end = JalaliLocalDate.of(1403, 4, 1);

            // when
            long result = DateUtils.monthsBetween(start, end);

            // then
            then(result)
                    .as("Null Jalali start should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should return zero when Jalali end date is null")
        void monthsBetween_ShouldReturnZero_WhenJalaliEndDateIsNull() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDate end = null;

            // when
            long result = DateUtils.monthsBetween(start, end);

            // then
            then(result)
                    .as("Null Jalali end should yield zero")
                    .isZero();
        }
    }

    @Nested
    class Parse {

        @Test
        @DisplayName("Should parse a date-time string with the given pattern")
        void parse_ShouldParseDateTime_WhenPatternIsGiven() {
            // given
            String input = "2024-03-15T10:30:45";

            // when
            TemporalAccessor result = DateUtils.parse(input, DateUtils.ISO_DATE_TIME_PATTERN);

            // then
            then(LocalDateTime.from(result))
                    .as("Parsed value should match the input date-time")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));
        }

        @Test
        @DisplayName("Should use the default pattern when pattern is null or blank")
        void parse_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "2024-03-15T10:30:45";

            // when & then
            then(LocalDateTime.from(DateUtils.parse(input, null)))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));

            then(LocalDateTime.from(DateUtils.parse(input, "")))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));

            then(LocalDateTime.from(DateUtils.parse(input, "   ")))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should parse in the given zone")
        void parse_ShouldParseInZone_WhenZoneIsGiven() {
            // given
            String input = "2024-03-15T10:30:45";

            // when
            TemporalAccessor result = DateUtils.parse(input, TEHRAN, DateUtils.ISO_DATE_TIME_PATTERN);

            // then
            then(LocalDateTime.from(result))
                    .as("Parsed value should match the input date-time")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should use the system default zone when zone is null")
        void parse_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            String input = "2024-03-15T10:30:45";

            // when
            TemporalAccessor result = DateUtils.parse(input, null, DateUtils.ISO_DATE_TIME_PATTERN);

            // then
            then(LocalDateTime.from(result))
                    .as("Parsed value should match the input date-time")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));
        }

        @Test
        @DisplayName("Should parse using the given locale")
        void parse_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // given
            String input = "15 March 2024 10:30";

            // when
            TemporalAccessor result = DateUtils.parse(input, "d MMMM yyyy HH:mm", Locale.ENGLISH);

            // then
            then(LocalDateTime.from(result))
                    .as("Month name should be parsed with the given locale")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30));
        }

        @Test
        @DisplayName("Should use the default locale when locale is null")
        void parse_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            String input = "2024-03-15T10:30:45";

            // when
            TemporalAccessor result = DateUtils.parse(input, DateUtils.ISO_DATE_TIME_PATTERN, null);

            // then
            then(LocalDateTime.from(result))
                    .as("Parsed value should match the input date-time")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should parse using the given zone and locale")
        void parse_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // given
            String input = "15 March 2024 10:30";

            // when
            TemporalAccessor result = DateUtils.parse(input, TEHRAN, "d MMMM yyyy HH:mm", Locale.ENGLISH);

            // then
            then(LocalDateTime.from(result))
                    .as("Parsed value should match the input date-time")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parse_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // given
            String pattern = DateUtils.DATE_PATTERN;

            // when & then
            then(DateUtils.parse(null, pattern))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parse("", pattern))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parse("   ", pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parse(null, TEHRAN, pattern))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parse("", TEHRAN, pattern))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parse("   ", TEHRAN, pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parse(null, pattern, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parse("", pattern, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parse("   ", pattern, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parse(null, TEHRAN, pattern, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parse("", TEHRAN, pattern, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parse("   ", TEHRAN, pattern, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseJalali {

        @Test
        @DisplayName("Should parse a Jalali date-time string with the given pattern")
        void parseJalali_ShouldParseDateTime_WhenPatternIsGiven() {
            // given
            String input = "1403-01-01 10:30:45";

            // when
            TemporalAccessor result = DateUtils.parseJalali(input, DateUtils.DATE_TIME_PATTERN);

            // then
            then(JalaliLocalDateTime.from(result))
                    .as("Parsed value should match the input Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should use the default Jalali pattern when pattern is null or blank")
        void parseJalali_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "1403-01-01 10:30:45";

            // when & then
            then(JalaliLocalDateTime.from(DateUtils.parseJalali(input, null)))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));

            then(JalaliLocalDateTime.from(DateUtils.parseJalali(input, "")))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));

            then(JalaliLocalDateTime.from(DateUtils.parseJalali(input, "   ")))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should parse Jalali in the given zone")
        void parseJalali_ShouldParseInZone_WhenZoneIsGiven() {
            // given
            String input = "1403-01-01 10:30:45";

            // when
            TemporalAccessor result = DateUtils.parseJalali(
                    input, TEHRAN, DateUtils.DATE_TIME_PATTERN);

            // then
            then(JalaliLocalDateTime.from(result))
                    .as("Parsed value should match the input Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should use the system default zone when zone is null")
        void parseJalali_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            String input = "1403-01-01 10:30:45";

            // when
            TemporalAccessor result = DateUtils.parseJalali(
                    input, null, DateUtils.DATE_TIME_PATTERN);

            // then
            then(JalaliLocalDateTime.from(result))
                    .as("Parsed value should match the input Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should parse Jalali using the given locale")
        void parseJalali_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // given
            String input = "1403/01/15";

            // when
            TemporalAccessor result = DateUtils.parseJalali(input, "yyyy/MM/dd", Locale.ENGLISH);

            // then
            then(JalaliLocalDate.from(result))
                    .as("Parsed value should match the input Jalali date")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 15));
        }

        @Test
        @DisplayName("Should use the default locale when locale is null")
        void parseJalali_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            String input = "1403-01-01 10:30:45";

            // when
            TemporalAccessor result = DateUtils.parseJalali(
                    input, DateUtils.DATE_TIME_PATTERN, null);

            // then
            then(JalaliLocalDateTime.from(result))
                    .as("Parsed value should match the input Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should parse Jalali using the given zone and locale")
        void parseJalali_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // given
            String input = "1403/01/15";

            // when
            TemporalAccessor result = DateUtils.parseJalali(
                    input, TEHRAN, "yyyy/MM/dd", Locale.ENGLISH);

            // then
            then(JalaliLocalDate.from(result))
                    .as("Parsed value should match the input Jalali date")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 15));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseJalali_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // given
            String pattern = DateUtils.DATE_TIME_PATTERN;

            // when & then
            then(DateUtils.parseJalali(null, pattern))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("", pattern))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("   ", pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseJalali(null, TEHRAN, pattern))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("", TEHRAN, pattern))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("   ", TEHRAN, pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseJalali(null, pattern, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("", pattern, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("   ", pattern, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseJalali(null, TEHRAN, pattern, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("", TEHRAN, pattern, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalali("   ", TEHRAN, pattern, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseJalaliToDate {

        @Test
        @DisplayName("Should parse Jalali date-time to Date using the default pattern")
        void parseJalaliToDate_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseJalaliToDate("1403-01-01 10:30:45");

            // then
            then(result)
                    .as("Date should match the system default interpretation")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Date using the given pattern")
        void parseJalaliToDate_ShouldParseWithPattern_WhenPatternIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 4, 3, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseJalaliToDate("1403/01/15 10:30", "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Date should match the parsed Jalali date-time")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Date in the given zone")
        void parseJalaliToDate_ShouldParseInZone_WhenZoneIsGiven() {
            // given
            Instant expected = Instant.parse("2024-03-20T07:00:45Z");

            // when
            Date result = DateUtils.parseJalaliToDate(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, TEHRAN);

            // then
            then(result)
                    .as("Date should match the Tehran interpretation")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Date using the given locale")
        void parseJalaliToDate_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 4, 3, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseJalaliToDate(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Date should match the parsed Jalali date-time")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Date using the given zone and locale")
        void parseJalaliToDate_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // given
            Instant expected = Instant.parse("2024-04-03T07:00:00Z");

            // when
            Date result = DateUtils.parseJalaliToDate(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", TEHRAN, Locale.ENGLISH);

            // then
            then(result)
                    .as("Date should match the Tehran interpretation")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null")
        void parseJalaliToDate_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseJalaliToDate(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseJalaliToDate_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseJalaliToDate(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseJalaliToDate_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "1403-01-01 10:30:45";
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when & then
            then(DateUtils.parseJalaliToDate(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(Date.from(expected));

            then(DateUtils.parseJalaliToDate(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(Date.from(expected));

            then(DateUtils.parseJalaliToDate(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseJalaliToDate_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // given
            String pattern = DateUtils.DATE_TIME_PATTERN;

            // when & then
            then(DateUtils.parseJalaliToDate(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToDate(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToDate("  ", pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToDate(null, pattern, TEHRAN, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToDate("", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToDate("  ", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseJalaliToInstant {

        @Test
        @DisplayName("Should parse Jalali date-time to Instant using the default pattern")
        void parseJalaliToInstant_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseJalaliToInstant("1403-01-01 10:30:45");

            // then
            then(result)
                    .as("Instant should match the system default interpretation")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Instant using the given pattern")
        void parseJalaliToInstant_ShouldParseWithPattern_WhenPatternIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 4, 3, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseJalaliToInstant("1403/01/15 10:30", "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Instant should match the parsed Jalali date-time")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Instant in the given zone")
        void parseJalaliToInstant_ShouldParseInZone_WhenZoneIsGiven() {
            // given
            Instant expected = Instant.parse("2024-03-20T07:00:45Z");

            // when
            Instant result = DateUtils.parseJalaliToInstant(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, TEHRAN);

            // then
            then(result)
                    .as("Instant should match the Tehran interpretation")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Instant using the given locale")
        void parseJalaliToInstant_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 4, 3, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseJalaliToInstant(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Instant should match the parsed Jalali date-time")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse Jalali date-time to Instant using the given zone and locale")
        void parseJalaliToInstant_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // given
            Instant expected = Instant.parse("2024-04-03T07:00:00Z");

            // when
            Instant result = DateUtils.parseJalaliToInstant(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", TEHRAN, Locale.ENGLISH);

            // then
            then(result)
                    .as("Instant should match the Tehran interpretation")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null")
        void parseJalaliToInstant_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseJalaliToInstant(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseJalaliToInstant_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseJalaliToInstant(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseJalaliToInstant_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "1403-01-01 10:30:45";
            Instant expected = LocalDateTime.of(2024, 3, 20, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when & then
            then(DateUtils.parseJalaliToInstant(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseJalaliToInstant(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseJalaliToInstant(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseJalaliToInstant_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // given
            String pattern = DateUtils.DATE_TIME_PATTERN;

            // when & then
            then(DateUtils.parseJalaliToInstant(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToInstant(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToInstant("  ", pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToInstant(null, pattern, TEHRAN, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToInstant("", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseJalaliToInstant("  ", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToDate {

        @Test
        @DisplayName("Should parse date-time to Date using the default pattern")
        void parseToDate_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseToDate("2024-03-15T10:30:45");

            // then
            then(result)
                    .as("Date should match the system default interpretation")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse date-time to Date using the given pattern")
        void parseToDate_ShouldParseWithPattern_WhenPatternIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseToDate("15/03/2024 10:30", "dd/MM/yyyy HH:mm");

            // then
            then(result)
                    .as("Date should match the parsed date-time")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse date-time to Date in the given zone")
        void parseToDate_ShouldParseInZone_WhenZoneIsGiven() {
            // given
            Instant expected = Instant.parse("2024-03-15T10:30:45Z");

            // when
            Date result = DateUtils.parseToDate(
                    "2024-03-15T14:00:45", DateUtils.ISO_DATE_TIME_PATTERN, TEHRAN);

            // then
            then(result)
                    .as("Date should match the Tehran interpretation")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse date-time to Date using the given locale")
        void parseToDate_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseToDate(
                    "15 March 2024 10:30", "d MMMM yyyy HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Date should match the parsed date-time")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should parse date-time to Date using the given zone and locale")
        void parseToDate_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // given
            Instant expected = Instant.parse("2024-03-15T07:00:00Z");

            // when
            Date result = DateUtils.parseToDate(
                    "15 March 2024 10:30", "d MMMM yyyy HH:mm", TEHRAN, Locale.ENGLISH);

            // then
            then(result)
                    .as("Date should match the Tehran interpretation")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null")
        void parseToDate_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseToDate(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToDate_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Date result = DateUtils.parseToDate(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseToDate_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "2024-03-15T10:30:45";
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when & then
            then(DateUtils.parseToDate(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(Date.from(expected));

            then(DateUtils.parseToDate(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(Date.from(expected));

            then(DateUtils.parseToDate(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(Date.from(expected));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToDate_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // given
            String pattern = DateUtils.ISO_DATE_TIME_PATTERN;

            // when & then
            then(DateUtils.parseToDate(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToDate(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToDate("  ", pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseToDate(null, pattern, TEHRAN, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToDate("", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToDate("  ", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToInstant {

        @Test
        @DisplayName("Should parse date-time to Instant using the default pattern")
        void parseToInstant_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseToInstant("2024-03-15T10:30:45");

            // then
            then(result)
                    .as("Instant should match the system default interpretation")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse date-time to Instant using the given pattern")
        void parseToInstant_ShouldParseWithPattern_WhenPatternIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseToInstant("2024/03/15 10:30", "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Instant should match the parsed date-time")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse date-time to Instant in the given zone")
        void parseToInstant_ShouldParseInZone_WhenZoneIsGiven() {
            // given
            Instant expected = Instant.parse("2024-03-15T10:30:45Z");

            // when
            Instant result = DateUtils.parseToInstant(
                    "2024-03-15T14:00:45", DateUtils.ISO_DATE_TIME_PATTERN, TEHRAN);

            // then
            then(result)
                    .as("Instant should match the Tehran interpretation")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse date-time to Instant using the given locale")
        void parseToInstant_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseToInstant(
                    "15 March 2024 10:30", "d MMMM yyyy HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Instant should match the parsed date-time")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should parse date-time to Instant using the given zone and locale")
        void parseToInstant_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // given
            Instant expected = Instant.parse("2024-03-15T07:00:00Z");

            // when
            Instant result = DateUtils.parseToInstant(
                    "15 March 2024 10:30", "d MMMM yyyy HH:mm", TEHRAN, Locale.ENGLISH);

            // then
            then(result)
                    .as("Instant should match the Tehran interpretation")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null")
        void parseToInstant_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseToInstant(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToInstant_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when
            Instant result = DateUtils.parseToInstant(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseToInstant_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "2024-03-15T10:30:45";
            Instant expected = LocalDateTime.of(2024, 3, 15, 10, 30, 45)
                    .atZone(ZoneId.systemDefault()).toInstant();

            // when & then
            then(DateUtils.parseToInstant(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseToInstant(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseToInstant(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToInstant_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // given
            String pattern = DateUtils.ISO_DATE_TIME_PATTERN;

            // when & then
            then(DateUtils.parseToInstant(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToInstant(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToInstant("  ", pattern))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseToInstant(null, pattern, TEHRAN, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToInstant("", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToInstant("  ", pattern, TEHRAN, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToJalaliLocalDate {

        @Test
        @DisplayName("Should parse Jalali date using the default pattern")
        void parseToJalaliLocalDate_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // when
            JalaliLocalDate result = DateUtils.parseToJalaliLocalDate("1403-01-01");

            // then
            then(result)
                    .as("Parsed Jalali date should match the input")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Should parse Jalali date using the given pattern")
        void parseToJalaliLocalDate_ShouldParseWithPattern_WhenPatternIsGiven() {
            // when
            JalaliLocalDate result = DateUtils.parseToJalaliLocalDate("1403/01/15", "yyyy/MM/dd");

            // then
            then(result)
                    .as("Parsed Jalali date should match the input")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 15));
        }

        @Test
        @DisplayName("Should parse Jalali date using the given locale")
        void parseToJalaliLocalDate_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // when
            JalaliLocalDate result = DateUtils.parseToJalaliLocalDate(
                    "15 Farvardin 1403", "d MMMM yyyy", Locale.ENGLISH);

            // then
            then(result)
                    .as("Parsed Jalali date should match the input")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 15));
        }

        @Test
        @DisplayName("Should fall back to the default Jalali pattern when pattern is null or blank")
        void parseToJalaliLocalDate_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "1403-01-01 10:30:45";

            // when & then
            then(DateUtils.parseToJalaliLocalDate(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));

            then(DateUtils.parseToJalaliLocalDate(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));

            then(DateUtils.parseToJalaliLocalDate(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToJalaliLocalDate_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // when
            JalaliLocalDate result = DateUtils.parseToJalaliLocalDate("1403/01/15", "yyyy/MM/dd", null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 15));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToJalaliLocalDate_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // when & then
            then(DateUtils.parseToJalaliLocalDate(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToJalaliLocalDate(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToJalaliLocalDate("  ", "yyyy/MM/dd"))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToJalaliLocalDateTime {

        @Test
        @DisplayName("Should parse Jalali date-time using the default pattern")
        void parseToJalaliLocalDateTime_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // when
            JalaliLocalDateTime result = DateUtils.parseToJalaliLocalDateTime("1403-01-01 10:30:45");

            // then
            then(result)
                    .as("Parsed Jalali date-time should match the input")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should parse Jalali date-time using the given pattern")
        void parseToJalaliLocalDateTime_ShouldParseWithPattern_WhenPatternIsGiven() {
            // when
            JalaliLocalDateTime result = DateUtils.parseToJalaliLocalDateTime(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Parsed Jalali date-time should match the input")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 15, 10, 30));
        }

        @Test
        @DisplayName("Should parse Jalali date-time using the given locale")
        void parseToJalaliLocalDateTime_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // when
            JalaliLocalDateTime result = DateUtils.parseToJalaliLocalDateTime(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Parsed Jalali date-time should match the input")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 15, 10, 30));
        }

        @Test
        @DisplayName("Should fall back to the default Jalali pattern when pattern is null or blank")
        void parseToJalaliLocalDateTime_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "1403-01-01 10:30:45";

            // when & then
            then(DateUtils.parseToJalaliLocalDateTime(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));

            then(DateUtils.parseToJalaliLocalDateTime(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));

            then(DateUtils.parseToJalaliLocalDateTime(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToJalaliLocalDateTime_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // when
            JalaliLocalDateTime result = DateUtils.parseToJalaliLocalDateTime(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 15, 10, 30));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToJalaliLocalDateTime_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // when & then
            then(DateUtils.parseToJalaliLocalDateTime(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToJalaliLocalDateTime(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToJalaliLocalDateTime("  ", "yyyy/MM/dd HH:mm"))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToJalaliZonedDateTime {

        @Test
        @DisplayName("Should parse Jalali date-time to JalaliZonedDateTime using the default pattern")
        void parseToJalaliZonedDateTime_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime("1403-01-01 10:30:45");

            // then
            then(result)
                    .as("Zoned value should use the system default zone")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to JalaliZonedDateTime using the given pattern")
        void parseToJalaliZonedDateTime_ShouldParseWithPattern_WhenPatternIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 15, 10, 30);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Zoned value should use the system default zone")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to JalaliZonedDateTime in the given zone")
        void parseToJalaliZonedDateTime_ShouldParseInZone_WhenZoneIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, TEHRAN);

            // then
            then(result)
                    .as("Zoned value should use the given zone")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, TEHRAN));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to JalaliZonedDateTime using the given locale")
        void parseToJalaliZonedDateTime_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 15, 10, 30);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Zoned value should use the system default zone")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should parse Jalali date-time to JalaliZonedDateTime using the given zone and locale")
        void parseToJalaliZonedDateTime_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 15, 10, 30);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime(
                    "1403/01/15 10:30", "yyyy/MM/dd HH:mm", TEHRAN, Locale.ENGLISH);

            // then
            then(result)
                    .as("Zoned value should use the given zone")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, TEHRAN));
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null")
        void parseToJalaliZonedDateTime_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToJalaliZonedDateTime_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null with locale")
        void parseToJalaliZonedDateTime_ShouldUseSystemDefaultZone_WhenZoneIsNullWithLocale() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.parseToJalaliZonedDateTime(
                    "1403-01-01 10:30:45", DateUtils.DATE_TIME_PATTERN, null,
                    Locale.ENGLISH);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(JalaliZonedDateTime.of(dateTime, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseToJalaliZonedDateTime_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "1403-01-01 10:30:45";
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);
            JalaliZonedDateTime expected = JalaliZonedDateTime.of(dateTime, ZoneId.systemDefault());

            // when & then
            then(DateUtils.parseToJalaliZonedDateTime(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseToJalaliZonedDateTime(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseToJalaliZonedDateTime(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToJalaliZonedDateTime_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // when & then
            then(DateUtils.parseToJalaliZonedDateTime(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToJalaliZonedDateTime(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToJalaliZonedDateTime("  ", "yyyy/MM/dd HH:mm"))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToLocalDate {

        @Test
        @DisplayName("Should parse date using the default pattern")
        void parseToLocalDate_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // when
            LocalDate result = DateUtils.parseToLocalDate("2024-03-15");

            // then
            then(result)
                    .as("Parsed date should match the input")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should parse date using the given pattern")
        void parseToLocalDate_ShouldParseWithPattern_WhenPatternIsGiven() {
            // when
            LocalDate result = DateUtils.parseToLocalDate("15/03/2024", "dd/MM/yyyy");

            // then
            then(result)
                    .as("Parsed date should match the input")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should parse date using the given locale")
        void parseToLocalDate_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // when
            LocalDate result = DateUtils.parseToLocalDate(
                    "15 March 2024", "d MMMM yyyy", Locale.ENGLISH);

            // then
            then(result)
                    .as("Parsed date should match the input")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseToLocalDate_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "2024-03-15T10:30:45";

            // when & then
            then(DateUtils.parseToLocalDate(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(LocalDate.of(2024, 3, 15));

            then(DateUtils.parseToLocalDate(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(LocalDate.of(2024, 3, 15));

            then(DateUtils.parseToLocalDate(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToLocalDate_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // when
            LocalDate result = DateUtils.parseToLocalDate("15/03/2024", "dd/MM/yyyy", null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToLocalDate_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // when & then
            then(DateUtils.parseToLocalDate(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDate(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDate("  ", "dd/MM/yyyy"))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDate(null, "dd/MM/yyyy", Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDate("  ", "dd/MM/yyyy", Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToLocalDateTime {

        @Test
        @DisplayName("Should parse date-time using the default pattern")
        void parseToLocalDateTime_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // when
            LocalDateTime result = DateUtils.parseToLocalDateTime("2024-03-15T10:30:45");

            // then
            then(result)
                    .as("Parsed date-time should match the input")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));
        }

        @Test
        @DisplayName("Should parse date-time using the given pattern")
        void parseToLocalDateTime_ShouldParseWithPattern_WhenPatternIsGiven() {
            // when
            LocalDateTime result = DateUtils.parseToLocalDateTime("2024/03/15 10:30", "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Parsed date-time should match the input")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30));
        }

        @Test
        @DisplayName("Should parse date-time using the given locale")
        void parseToLocalDateTime_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // when
            LocalDateTime result = DateUtils.parseToLocalDateTime(
                    "15 March 2024 10:30", "d MMMM yyyy HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Parsed date-time should match the input")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30));
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseToLocalDateTime_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "2024-03-15T10:30:45";

            // when & then
            then(DateUtils.parseToLocalDateTime(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));

            then(DateUtils.parseToLocalDateTime(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));

            then(DateUtils.parseToLocalDateTime(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30, 45));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToLocalDateTime_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // when
            LocalDateTime result = DateUtils.parseToLocalDateTime(
                    "2024/03/15 10:30", "yyyy/MM/dd HH:mm", null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 10, 30));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToLocalDateTime_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // when & then
            then(DateUtils.parseToLocalDateTime(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDateTime(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDateTime("  ", "yyyy/MM/dd HH:mm"))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDateTime(null, "yyyy/MM/dd HH:mm", Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalDateTime("  ", "yyyy/MM/dd HH:mm", Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToLocalTime {

        @Test
        @DisplayName("Should parse time using the default pattern")
        void parseToLocalTime_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // when
            LocalTime result = DateUtils.parseToLocalTime("10:30:45");

            // then
            then(result)
                    .as("Parsed time should match the input")
                    .isEqualTo(LocalTime.of(10, 30, 45));
        }

        @Test
        @DisplayName("Should parse time using the given pattern")
        void parseToLocalTime_ShouldParseWithPattern_WhenPatternIsGiven() {
            // when
            LocalTime result = DateUtils.parseToLocalTime("10:30", "HH:mm");

            // then
            then(result)
                    .as("Parsed time should match the input")
                    .isEqualTo(LocalTime.of(10, 30));
        }

        @Test
        @DisplayName("Should parse time using the given locale")
        void parseToLocalTime_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // when
            LocalTime result = DateUtils.parseToLocalTime("10:30", "HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Parsed time should match the input")
                    .isEqualTo(LocalTime.of(10, 30));
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseToLocalTime_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "2024-03-15T10:30:45";

            // when & then
            then(DateUtils.parseToLocalTime(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(LocalTime.of(10, 30, 45));

            then(DateUtils.parseToLocalTime(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(LocalTime.of(10, 30, 45));

            then(DateUtils.parseToLocalTime(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(LocalTime.of(10, 30, 45));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToLocalTime_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // when
            LocalTime result = DateUtils.parseToLocalTime("10:30", "HH:mm", null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(LocalTime.of(10, 30));
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToLocalTime_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // when & then
            then(DateUtils.parseToLocalTime(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalTime(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalTime("  ", "HH:mm"))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalTime(null, "HH:mm", Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToLocalTime("  ", "HH:mm", Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class ParseToZonedDateTime {

        @Test
        @DisplayName("Should parse date-time to ZonedDateTime using the default pattern")
        void parseToZonedDateTime_ShouldParseWithDefaultPattern_WhenOnlyInputIsGiven() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime("2024-03-15T10:30:45");

            // then
            then(result)
                    .as("Zoned value should use the system default zone")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should parse date-time to ZonedDateTime using the given pattern")
        void parseToZonedDateTime_ShouldParseWithPattern_WhenPatternIsGiven() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime("2024/03/15 10:30", "yyyy/MM/dd HH:mm");

            // then
            then(result)
                    .as("Zoned value should use the system default zone")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 0, 0, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should parse date-time to ZonedDateTime in the given zone")
        void parseToZonedDateTime_ShouldParseInZone_WhenZoneIsGiven() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, TEHRAN);

            // then
            then(result)
                    .as("Zoned value should use the given zone")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should parse date-time to ZonedDateTime using the given locale")
        void parseToZonedDateTime_ShouldParseWithLocale_WhenLocaleIsGiven() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime(
                    "15 March 2024 10:30", "d MMMM yyyy HH:mm", Locale.ENGLISH);

            // then
            then(result)
                    .as("Zoned value should use the system default zone")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 0, 0, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should parse date-time to ZonedDateTime using the given zone and locale")
        void parseToZonedDateTime_ShouldParseWithZoneAndLocale_WhenBothAreGiven() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime(
                    "15 March 2024 10:30", "d MMMM yyyy HH:mm", TEHRAN, Locale.ENGLISH);

            // then
            then(result)
                    .as("Zoned value should use the given zone")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 0, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null")
        void parseToZonedDateTime_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, (ZoneId) null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should fall back to the default locale when locale is null")
        void parseToZonedDateTime_ShouldUseDefaultLocale_WhenLocaleIsNull() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, (Locale) null);

            // then
            then(result)
                    .as("Null locale should fall back to the default locale")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should fall back to the system default zone when zone is null with locale")
        void parseToZonedDateTime_ShouldUseSystemDefaultZone_WhenZoneIsNullWithLocale() {
            // when
            ZonedDateTime result = DateUtils.parseToZonedDateTime(
                    "2024-03-15T10:30:45", DateUtils.ISO_DATE_TIME_PATTERN, null,
                    Locale.ENGLISH);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, ZoneId.systemDefault()));
        }

        @Test
        @DisplayName("Should fall back to the default pattern when pattern is null or blank")
        void parseToZonedDateTime_ShouldUseDefaultPattern_WhenPatternIsNullOrBlank() {
            // given
            String input = "2024-03-15T10:30:45";
            ZonedDateTime expected = ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, ZoneId.systemDefault());

            // when & then
            then(DateUtils.parseToZonedDateTime(input, null))
                    .as("Null pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseToZonedDateTime(input, ""))
                    .as("Empty pattern should fall back to the default")
                    .isEqualTo(expected);

            then(DateUtils.parseToZonedDateTime(input, "   "))
                    .as("Blank pattern should fall back to the default")
                    .isEqualTo(expected);
        }

        @Test
        @DisplayName("Should return null when input is null or blank")
        void parseToZonedDateTime_ShouldReturnNull_WhenInputIsNullOrBlank() {
            // when & then
            then(DateUtils.parseToZonedDateTime(null))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToZonedDateTime(""))
                    .as("Empty input should yield null")
                    .isNull();

            then(DateUtils.parseToZonedDateTime("  ", "yyyy/MM/dd HH:mm"))
                    .as("Blank input should yield null")
                    .isNull();

            then(DateUtils.parseToZonedDateTime(null, "yyyy/MM/dd HH:mm", TEHRAN, Locale.ENGLISH))
                    .as("Null input should yield null")
                    .isNull();

            then(DateUtils.parseToZonedDateTime("  ", "yyyy/MM/dd HH:mm", TEHRAN, Locale.ENGLISH))
                    .as("Blank input should yield null")
                    .isNull();
        }
    }

    @Nested
    class PeriodBetween {

        @Test
        @DisplayName("Should compute period when end is after start")
        void periodBetween_ShouldReturnPositivePeriod_WhenEndIsAfterStart() {
            // given
            LocalDate start = LocalDate.of(2024, 1, 15);
            LocalDate end = LocalDate.of(2024, 4, 20);

            // when
            Period result = DateUtils.periodBetween(start, end);

            // then
            then(result)
                    .as("Period should be three months and five days")
                    .isEqualTo(Period.of(0, 3, 5));
        }

        @Test
        @DisplayName("Should compute negative period when end is before start")
        void periodBetween_ShouldReturnNegativePeriod_WhenEndIsBeforeStart() {
            // given
            LocalDate start = LocalDate.of(2024, 4, 20);
            LocalDate end = LocalDate.of(2024, 1, 15);

            // when
            Period result = DateUtils.periodBetween(start, end);

            // then
            then(result)
                    .as("Period should be negative three months and five days")
                    .isEqualTo(Period.of(0, -3, -5));
        }

        @Test
        @DisplayName("Should return zero period when a date is null")
        void periodBetween_ShouldReturnZero_WhenDateIsNull() {
            // given
            LocalDate date = LocalDate.of(2024, 1, 15);

            // when & then
            then(DateUtils.periodBetween(null, date))
                    .as("Null start should yield zero period")
                    .isEqualTo(Period.ZERO);

            then(DateUtils.periodBetween(date, null))
                    .as("Null end should yield zero period")
                    .isEqualTo(Period.ZERO);
        }

        @Test
        @DisplayName("Should compute Jalali period when end is after start")
        void periodBetween_ShouldReturnPositiveJalaliPeriod_WhenEndIsAfterStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 15);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 4, 20);

            // when
            JalaliPeriod result = DateUtils.periodBetween(start, end);

            // then
            then(result)
                    .as("Jalali period should be three months and five days")
                    .isEqualTo(JalaliPeriod.of(0, 3, 5));
        }

        @Test
        @DisplayName("Should compute negative Jalali period when end is before start")
        void periodBetween_ShouldReturnNegativeJalaliPeriod_WhenEndIsBeforeStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 4, 20);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 15);

            // when
            JalaliPeriod result = DateUtils.periodBetween(start, end);

            // then
            then(result)
                    .as("Jalali period should be negative three months and five days")
                    .isEqualTo(JalaliPeriod.of(0, -3, -5));
        }

        @Test
        @DisplayName("Should return zero Jalali period when a date is null")
        void periodBetween_ShouldReturnZeroJalaliPeriod_WhenDateIsNull() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 15);

            // when & then
            then(DateUtils.periodBetween(null, date))
                    .as("Null start should yield zero period")
                    .isEqualTo(JalaliPeriod.ZERO);

            then(DateUtils.periodBetween(date, null))
                    .as("Null end should yield zero period")
                    .isEqualTo(JalaliPeriod.ZERO);
        }
    }

    @Nested
    class StartOfDay {

        @Test
        @DisplayName("Should compute start of day for a date")
        void startOfDay_ShouldReturnStartOfDay_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            LocalDateTime result = DateUtils.startOfDay(date);

            // then
            then(result)
                    .as("Start of day should be midnight")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 0, 0));
        }

        @Test
        @DisplayName("Should return null when date is null")
        void startOfDay_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDateTime result = DateUtils.startOfDay(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should compute start of Jalali day")
        void startOfDay_ShouldReturnStartOfJalaliDay_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            JalaliLocalDateTime result = DateUtils.startOfDay(date);

            // then
            then(result)
                    .as("Start of Jalali day should be midnight")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 0, 0));
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void startOfDay_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDateTime result = DateUtils.startOfDay(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class StartOfMonth {

        @Test
        @DisplayName("Should compute start of month for a date")
        void startOfMonth_ShouldReturnStartOfMonth_WhenDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 2, 10);

            // when
            LocalDateTime result = DateUtils.startOfMonth(date);

            // then
            then(result)
                    .as("Start of February should be the 1st at midnight")
                    .isEqualTo(LocalDateTime.of(2024, 2, 1, 0, 0));
        }

        @Test
        @DisplayName("Should return null when date is null")
        void startOfMonth_ShouldReturnNull_WhenDateIsNull() {
            // given
            LocalDate date = null;

            // when
            LocalDateTime result = DateUtils.startOfMonth(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should compute start of Jalali month")
        void startOfMonth_ShouldReturnStartOfJalaliMonth_WhenJalaliDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 15);

            // when
            JalaliLocalDateTime result = DateUtils.startOfMonth(date);

            // then
            then(result)
                    .as("Start of Farvardin should be the 1st at midnight")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 0, 0));
        }

        @Test
        @DisplayName("Should return null when Jalali date is null")
        void startOfMonth_ShouldReturnNull_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            JalaliLocalDateTime result = DateUtils.startOfMonth(date);

            // then
            then(result)
                    .as("Null Jalali date should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToDate {

        @Test
        @DisplayName("Should convert Instant to Date")
        void toDate_ShouldConvertInstant_WhenInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            Date result = DateUtils.toDate(instant);

            // then
            then(result)
                    .as("Date should represent the same instant")
                    .isEqualTo(Date.from(instant));
        }

        @Test
        @DisplayName("Should return null when Instant is null")
        void toDate_ShouldReturnNull_WhenInstantIsNull() {
            // given
            Instant instant = null;

            // when
            Date result = DateUtils.toDate(instant);

            // then
            then(result)
                    .as("Null instant should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert LocalDate to Date in UTC by default")
        void toDate_ShouldConvertLocalDateInUtc_WhenOnlyDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            Date result = DateUtils.toDate(date);

            // then
            then(result)
                    .as("LocalDate should start at UTC midnight")
                    .isEqualTo(Date.from(Instant.parse("2024-03-15T00:00:00Z")));
        }

        @Test
        @DisplayName("Should convert LocalDate to Date in the given zone")
        void toDate_ShouldConvertLocalDateInZone_WhenZoneIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            Date result = DateUtils.toDate(date, TEHRAN);

            // then
            then(result)
                    .as("LocalDate should start at Tehran midnight")
                    .isEqualTo(Date.from(Instant.parse("2024-03-14T20:30:00Z")));
        }

        @Test
        @DisplayName("Should use UTC when zone is null")
        void toDate_ShouldUseUtc_WhenLocalDateZoneIsNull() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            Date result = DateUtils.toDate(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Date.from(Instant.parse("2024-03-15T00:00:00Z")));
        }

        @Test
        @DisplayName("Should return null when LocalDate is null")
        void toDate_ShouldReturnNull_WhenLocalDateIsNull() {
            // given
            LocalDate date = null;

            // when & then
            then(DateUtils.toDate(date))
                    .as("Null LocalDate should yield null")
                    .isNull();

            then(DateUtils.toDate(date, TEHRAN))
                    .as("Null LocalDate should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert LocalDateTime to Date in UTC by default")
        void toDate_ShouldConvertLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            Date result = DateUtils.toDate(dateTime);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in UTC")
                    .isEqualTo(Date.from(Instant.parse("2024-03-15T10:30:45Z")));
        }

        @Test
        @DisplayName("Should convert LocalDateTime to Date in the given zone")
        void toDate_ShouldConvertLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            Date result = DateUtils.toDate(dateTime, TEHRAN);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in Tehran")
                    .isEqualTo(Date.from(Instant.parse("2024-03-15T07:00:45Z")));
        }

        @Test
        @DisplayName("Should use UTC when zone is null")
        void toDate_ShouldUseUtc_WhenLocalDateTimeZoneIsNull() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            Date result = DateUtils.toDate(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Date.from(Instant.parse("2024-03-15T10:30:45Z")));
        }

        @Test
        @DisplayName("Should return null when LocalDateTime is null")
        void toDate_ShouldReturnNull_WhenLocalDateTimeIsNull() {
            // given
            LocalDateTime dateTime = null;

            // when & then
            then(DateUtils.toDate(dateTime))
                    .as("Null LocalDateTime should yield null")
                    .isNull();

            then(DateUtils.toDate(dateTime, TEHRAN))
                    .as("Null LocalDateTime should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to Date")
        void toDate_ShouldConvertEpochMilli_WhenEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T10:30:45Z").toEpochMilli();

            // when
            Date result = DateUtils.toDate(epochMilli);

            // then
            then(result)
                    .as("Date should represent the given epoch millis")
                    .isEqualTo(new Date(epochMilli));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to Date in UTC by default")
        void toDate_ShouldConvertJalaliLocalDateInUtc_WhenOnlyDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            Date result = DateUtils.toDate(date);

            // then
            then(result)
                    .as("Jalali date should start at UTC midnight")
                    .isEqualTo(Date.from(Instant.parse("2024-03-20T00:00:00Z")));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to Date in the given zone")
        void toDate_ShouldConvertJalaliLocalDateInZone_WhenZoneIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            Date result = DateUtils.toDate(date, TEHRAN);

            // then
            then(result)
                    .as("Jalali date should start at Tehran midnight")
                    .isEqualTo(Date.from(Instant.parse("2024-03-19T20:30:00Z")));
        }

        @Test
        @DisplayName("Should use UTC when zone is null for JalaliLocalDate")
        void toDate_ShouldUseUtc_WhenJalaliLocalDateZoneIsNull() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            Date result = DateUtils.toDate(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Date.from(Instant.parse("2024-03-20T00:00:00Z")));
        }

        @Test
        @DisplayName("Should return null when JalaliLocalDate is null")
        void toDate_ShouldReturnNull_WhenJalaliLocalDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when & then
            then(DateUtils.toDate(date))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.toDate(date, TEHRAN))
                    .as("Null Jalali date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to Date in UTC by default")
        void toDate_ShouldConvertJalaliLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            Date result = DateUtils.toDate(dateTime);

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in UTC")
                    .isEqualTo(Date.from(Instant.parse("2024-03-20T10:30:45Z")));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to Date in the given zone")
        void toDate_ShouldConvertJalaliLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            Date result = DateUtils.toDate(dateTime, TEHRAN);

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in Tehran")
                    .isEqualTo(Date.from(Instant.parse("2024-03-20T07:00:45Z")));
        }

        @Test
        @DisplayName("Should use UTC when zone is null for JalaliLocalDateTime")
        void toDate_ShouldUseUtc_WhenJalaliLocalDateTimeZoneIsNull() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            Date result = DateUtils.toDate(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Date.from(Instant.parse("2024-03-20T10:30:45Z")));
        }

        @Test
        @DisplayName("Should return null when JalaliLocalDateTime is null")
        void toDate_ShouldReturnNull_WhenJalaliLocalDateTimeIsNull() {
            // given
            JalaliLocalDateTime dateTime = null;

            // when & then
            then(DateUtils.toDate(dateTime))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.toDate(dateTime, TEHRAN))
                    .as("Null Jalali date-time should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert JalaliZonedDateTime to Date")
        void toDate_ShouldConvertJalaliZonedDateTime_WhenDateTimeIsGiven() {
            // given
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN);

            // when
            Date result = DateUtils.toDate(dateTime);

            // then
            then(result)
                    .as("Date should represent the same instant")
                    .isEqualTo(Date.from(Instant.parse("2024-03-20T07:00:45Z")));
        }

        @Test
        @DisplayName("Should return null when JalaliZonedDateTime is null")
        void toDate_ShouldReturnNull_WhenJalaliZonedDateTimeIsNull() {
            // given
            JalaliZonedDateTime dateTime = null;

            // when
            Date result = DateUtils.toDate(dateTime);

            // then
            then(result)
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();
        }
    }

    @Nested
    class Today {

        @Test
        @DisplayName("Should return current date in the system default zone")
        void today_ShouldReturnCurrentDate_WhenNoZoneIsGiven() {
            // when
            LocalDate result = DateUtils.today();

            // then
            then(result)
                    .as("Today should match the system default date")
                    .isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("Should return current date in the given zone")
        void today_ShouldReturnCurrentDate_WhenZoneIsGiven() {
            // when
            LocalDate result = DateUtils.today(TEHRAN);

            // then
            then(result)
                    .as("Today should match the date in Tehran")
                    .isEqualTo(LocalDate.now(TEHRAN));
        }

        @Test
        @DisplayName("Should use the system default zone when zone is null")
        void today_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // when
            LocalDate result = DateUtils.today(null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(LocalDate.now());
        }
    }

    @Nested
    class TodayJalali {

        @Test
        @DisplayName("Should return current Jalali date in the system default zone")
        void todayJalali_ShouldReturnCurrentDate_WhenNoZoneIsGiven() {
            // when
            JalaliLocalDate result = DateUtils.todayJalali();

            // then
            then(result)
                    .as("Today should match the system default Jalali date")
                    .isEqualTo(JalaliLocalDate.now());
        }

        @Test
        @DisplayName("Should return current Jalali date in the given zone")
        void todayJalali_ShouldReturnCurrentDate_WhenZoneIsGiven() {
            // when
            JalaliLocalDate result = DateUtils.todayJalali(TEHRAN);

            // then
            then(result)
                    .as("Today should match the Jalali date in Tehran")
                    .isEqualTo(JalaliLocalDate.now(TEHRAN));
        }

        @Test
        @DisplayName("Should use the system default zone when zone is null")
        void todayJalali_ShouldUseSystemDefaultZone_WhenZoneIsNull() {
            // when
            JalaliLocalDate result = DateUtils.todayJalali(null);

            // then
            then(result)
                    .as("Null zone should fall back to the system default")
                    .isEqualTo(JalaliLocalDate.now());
        }
    }

    @Nested
    class ToEpochMilli {

        @Test
        @DisplayName("Should convert Instant to epoch milliseconds")
        void toEpochMilli_ShouldConvertInstant_WhenInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            long result = DateUtils.toEpochMilli(instant);

            // then
            then(result)
                    .as("Epoch millis should match the instant")
                    .isEqualTo(instant.toEpochMilli());
        }

        @Test
        @DisplayName("Should return zero when Instant is null")
        void toEpochMilli_ShouldReturnZero_WhenInstantIsNull() {
            // given
            Instant instant = null;

            // when
            long result = DateUtils.toEpochMilli(instant);

            // then
            then(result)
                    .as("Null instant should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should convert Date to epoch milliseconds")
        void toEpochMilli_ShouldConvertDate_WhenDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));

            // when
            long result = DateUtils.toEpochMilli(date);

            // then
            then(result)
                    .as("Epoch millis should match the date")
                    .isEqualTo(date.getTime());
        }

        @Test
        @DisplayName("Should return zero when Date is null")
        void toEpochMilli_ShouldReturnZero_WhenDateIsNull() {
            // given
            Date date = null;

            // when
            long result = DateUtils.toEpochMilli(date);

            // then
            then(result)
                    .as("Null date should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should convert LocalDate to epoch milliseconds in UTC by default")
        void toEpochMilli_ShouldConvertLocalDateInUtc_WhenOnlyDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            long result = DateUtils.toEpochMilli(date);

            // then
            then(result)
                    .as("LocalDate should start at UTC midnight")
                    .isEqualTo(Instant.parse("2024-03-15T00:00:00Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should convert LocalDate to epoch milliseconds in the given zone")
        void toEpochMilli_ShouldConvertLocalDateInZone_WhenZoneIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            long result = DateUtils.toEpochMilli(date, TEHRAN);

            // then
            then(result)
                    .as("LocalDate should start at Tehran midnight")
                    .isEqualTo(Instant.parse("2024-03-14T20:30:00Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should use UTC when LocalDate zone is null")
        void toEpochMilli_ShouldUseUtc_WhenLocalDateZoneIsNull() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            long result = DateUtils.toEpochMilli(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-15T00:00:00Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should return zero when LocalDate is null")
        void toEpochMilli_ShouldReturnZero_WhenLocalDateIsNull() {
            // given
            LocalDate date = null;

            // when
            long result = DateUtils.toEpochMilli(date);

            // then
            then(result)
                    .as("Null LocalDate should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should convert LocalDateTime to epoch milliseconds in UTC by default")
        void toEpochMilli_ShouldConvertLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            long result = DateUtils.toEpochMilli(dateTime);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in UTC")
                    .isEqualTo(Instant.parse("2024-03-15T10:30:45Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should convert LocalDateTime to epoch milliseconds in the given zone")
        void toEpochMilli_ShouldConvertLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            long result = DateUtils.toEpochMilli(dateTime, TEHRAN);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in Tehran")
                    .isEqualTo(Instant.parse("2024-03-15T07:00:45Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should use UTC when LocalDateTime zone is null")
        void toEpochMilli_ShouldUseUtc_WhenLocalDateTimeZoneIsNull() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            long result = DateUtils.toEpochMilli(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-15T10:30:45Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should return zero when LocalDateTime is null")
        void toEpochMilli_ShouldReturnZero_WhenLocalDateTimeIsNull() {
            // given
            LocalDateTime dateTime = null;

            // when
            long result = DateUtils.toEpochMilli(dateTime);

            // then
            then(result)
                    .as("Null LocalDateTime should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to epoch milliseconds in UTC by default")
        void toEpochMilli_ShouldConvertJalaliLocalDateInUtc_WhenOnlyDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            long result = DateUtils.toEpochMilli(date);

            // then
            then(result)
                    .as("Jalali date should start at UTC midnight")
                    .isEqualTo(Instant.parse("2024-03-20T00:00:00Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to epoch milliseconds in the given zone")
        void toEpochMilli_ShouldConvertJalaliLocalDateInZone_WhenZoneIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            long result = DateUtils.toEpochMilli(date, TEHRAN);

            // then
            then(result)
                    .as("Jalali date should start at Tehran midnight")
                    .isEqualTo(Instant.parse("2024-03-19T20:30:00Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should use UTC when JalaliLocalDate zone is null")
        void toEpochMilli_ShouldUseUtc_WhenJalaliLocalDateZoneIsNull() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            long result = DateUtils.toEpochMilli(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-20T00:00:00Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should return zero when JalaliLocalDate is null")
        void toEpochMilli_ShouldReturnZero_WhenJalaliLocalDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when
            long result = DateUtils.toEpochMilli(date);

            // then
            then(result)
                    .as("Null Jalali date should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to epoch milliseconds in UTC by default")
        void toEpochMilli_ShouldConvertJalaliLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            long result = DateUtils.toEpochMilli(dateTime);

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in UTC")
                    .isEqualTo(Instant.parse("2024-03-20T10:30:45Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to epoch milliseconds in the given zone")
        void toEpochMilli_ShouldConvertJalaliLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            long result = DateUtils.toEpochMilli(dateTime, TEHRAN);

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in Tehran")
                    .isEqualTo(Instant.parse("2024-03-20T07:00:45Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should use UTC when JalaliLocalDateTime zone is null")
        void toEpochMilli_ShouldUseUtc_WhenJalaliLocalDateTimeZoneIsNull() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            long result = DateUtils.toEpochMilli(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-20T10:30:45Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should return zero when JalaliLocalDateTime is null")
        void toEpochMilli_ShouldReturnZero_WhenJalaliLocalDateTimeIsNull() {
            // given
            JalaliLocalDateTime dateTime = null;

            // when
            long result = DateUtils.toEpochMilli(dateTime);

            // then
            then(result)
                    .as("Null Jalali date-time should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should convert JalaliZonedDateTime to epoch milliseconds")
        void toEpochMilli_ShouldConvertJalaliZonedDateTime_WhenDateTimeIsGiven() {
            // given
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN);

            // when
            long result = DateUtils.toEpochMilli(dateTime);

            // then
            then(result)
                    .as("Epoch millis should match the instant")
                    .isEqualTo(Instant.parse("2024-03-20T07:00:45Z").toEpochMilli());
        }

        @Test
        @DisplayName("Should return zero when JalaliZonedDateTime is null")
        void toEpochMilli_ShouldReturnZero_WhenJalaliZonedDateTimeIsNull() {
            // given
            JalaliZonedDateTime dateTime = null;

            // when
            long result = DateUtils.toEpochMilli(dateTime);

            // then
            then(result)
                    .as("Null Jalali zoned date-time should yield zero")
                    .isZero();
        }
    }

    @Nested
    class ToInstant {

        @Test
        @DisplayName("Should convert Date to Instant")
        void toInstant_ShouldConvertDate_WhenDateIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");
            Date date = Date.from(instant);

            // when
            Instant result = DateUtils.toInstant(date);

            // then
            then(result)
                    .as("Instant should match the date")
                    .isEqualTo(instant);
        }

        @Test
        @DisplayName("Should return null when Date is null")
        void toInstant_ShouldReturnNull_WhenDateIsNull() {
            // given
            Date date = null;

            // when
            Instant result = DateUtils.toInstant(date);

            // then
            then(result)
                    .as("Null date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert LocalDate to Instant in UTC by default")
        void toInstant_ShouldConvertLocalDateInUtc_WhenOnlyDateIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            Instant result = DateUtils.toInstant(date);

            // then
            then(result)
                    .as("LocalDate should start at UTC midnight")
                    .isEqualTo(Instant.parse("2024-03-15T00:00:00Z"));
        }

        @Test
        @DisplayName("Should convert LocalDate to Instant in the given zone")
        void toInstant_ShouldConvertLocalDateInZone_WhenZoneIsGiven() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            Instant result = DateUtils.toInstant(date, TEHRAN);

            // then
            then(result)
                    .as("LocalDate should start at Tehran midnight")
                    .isEqualTo(Instant.parse("2024-03-14T20:30:00Z"));
        }

        @Test
        @DisplayName("Should use UTC when LocalDate zone is null")
        void toInstant_ShouldUseUtc_WhenLocalDateZoneIsNull() {
            // given
            LocalDate date = LocalDate.of(2024, 3, 15);

            // when
            Instant result = DateUtils.toInstant(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-15T00:00:00Z"));
        }

        @Test
        @DisplayName("Should return null when LocalDate is null")
        void toInstant_ShouldReturnNull_WhenLocalDateIsNull() {
            // given
            LocalDate date = null;

            // when & then
            then(DateUtils.toInstant(date))
                    .as("Null LocalDate should yield null")
                    .isNull();

            then(DateUtils.toInstant(date, TEHRAN))
                    .as("Null LocalDate should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert LocalDateTime to Instant in UTC by default")
        void toInstant_ShouldConvertLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            Instant result = DateUtils.toInstant(dateTime);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in UTC")
                    .isEqualTo(Instant.parse("2024-03-15T10:30:45Z"));
        }

        @Test
        @DisplayName("Should convert LocalDateTime to Instant in the given zone")
        void toInstant_ShouldConvertLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            Instant result = DateUtils.toInstant(dateTime, TEHRAN);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in Tehran")
                    .isEqualTo(Instant.parse("2024-03-15T07:00:45Z"));
        }

        @Test
        @DisplayName("Should use UTC when LocalDateTime zone is null")
        void toInstant_ShouldUseUtc_WhenLocalDateTimeZoneIsNull() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            Instant result = DateUtils.toInstant(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-15T10:30:45Z"));
        }

        @Test
        @DisplayName("Should return null when LocalDateTime is null")
        void toInstant_ShouldReturnNull_WhenLocalDateTimeIsNull() {
            // given
            LocalDateTime dateTime = null;

            // when & then
            then(DateUtils.toInstant(dateTime))
                    .as("Null LocalDateTime should yield null")
                    .isNull();

            then(DateUtils.toInstant(dateTime, TEHRAN))
                    .as("Null LocalDateTime should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to Instant")
        void toInstant_ShouldConvertEpochMilli_WhenEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T10:30:45Z").toEpochMilli();

            // when
            Instant result = DateUtils.toInstant(epochMilli);

            // then
            then(result)
                    .as("Instant should match the epoch millis")
                    .isEqualTo(Instant.parse("2024-03-15T10:30:45Z"));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to Instant in UTC by default")
        void toInstant_ShouldConvertJalaliLocalDateInUtc_WhenOnlyDateIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            Instant result = DateUtils.toInstant(date);

            // then
            then(result)
                    .as("Jalali date should start at UTC midnight")
                    .isEqualTo(Instant.parse("2024-03-20T00:00:00Z"));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to Instant in the given zone")
        void toInstant_ShouldConvertJalaliLocalDateInZone_WhenZoneIsGiven() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            Instant result = DateUtils.toInstant(date, TEHRAN);

            // then
            then(result)
                    .as("Jalali date should start at Tehran midnight")
                    .isEqualTo(Instant.parse("2024-03-19T20:30:00Z"));
        }

        @Test
        @DisplayName("Should use UTC when JalaliLocalDate zone is null")
        void toInstant_ShouldUseUtc_WhenJalaliLocalDateZoneIsNull() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1403, 1, 1);

            // when
            Instant result = DateUtils.toInstant(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-20T00:00:00Z"));
        }

        @Test
        @DisplayName("Should return null when JalaliLocalDate is null")
        void toInstant_ShouldReturnNull_WhenJalaliLocalDateIsNull() {
            // given
            JalaliLocalDate date = null;

            // when & then
            then(DateUtils.toInstant(date))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.toInstant(date, TEHRAN))
                    .as("Null Jalali date should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to Instant in UTC by default")
        void toInstant_ShouldConvertJalaliLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            Instant result = DateUtils.toInstant(dateTime);

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in UTC")
                    .isEqualTo(Instant.parse("2024-03-20T10:30:45Z"));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to Instant in the given zone")
        void toInstant_ShouldConvertJalaliLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            Instant result = DateUtils.toInstant(dateTime, TEHRAN);

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in Tehran")
                    .isEqualTo(Instant.parse("2024-03-20T07:00:45Z"));
        }

        @Test
        @DisplayName("Should use UTC when JalaliLocalDateTime zone is null")
        void toInstant_ShouldUseUtc_WhenJalaliLocalDateTimeZoneIsNull() {
            // given
            JalaliLocalDateTime dateTime = JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45);

            // when
            Instant result = DateUtils.toInstant(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(Instant.parse("2024-03-20T10:30:45Z"));
        }

        @Test
        @DisplayName("Should return null when JalaliLocalDateTime is null")
        void toInstant_ShouldReturnNull_WhenJalaliLocalDateTimeIsNull() {
            // given
            JalaliLocalDateTime dateTime = null;

            // when & then
            then(DateUtils.toInstant(dateTime))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.toInstant(dateTime, TEHRAN))
                    .as("Null Jalali date-time should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should convert JalaliZonedDateTime to Instant")
        void toInstant_ShouldConvertJalaliZonedDateTime_WhenDateTimeIsGiven() {
            // given
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN);

            // when
            Instant result = DateUtils.toInstant(dateTime);

            // then
            then(result)
                    .as("Instant should match the Jalali zoned date-time")
                    .isEqualTo(Instant.parse("2024-03-20T07:00:45Z"));
        }

        @Test
        @DisplayName("Should return null when JalaliZonedDateTime is null")
        void toInstant_ShouldReturnNull_WhenJalaliZonedDateTimeIsNull() {
            // given
            JalaliZonedDateTime dateTime = null;

            // when
            Instant result = DateUtils.toInstant(dateTime);

            // then
            then(result)
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToJalaliLocalDate {

        @Test
        @DisplayName("Should convert Gregorian LocalDate to JalaliLocalDate")
        void toJalaliLocalDate_ShouldConvertLocalDate_WhenLocalDateIsGiven() {
            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(LocalDate.of(2024, 3, 20));

            // then
            then(result)
                    .as("Gregorian date should map to Farvardin 1st")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Should convert Gregorian LocalDateTime to JalaliLocalDate")
        void toJalaliLocalDate_ShouldConvertLocalDateTime_WhenLocalDateTimeIsGiven() {
            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(
                    LocalDateTime.of(2024, 3, 20, 10, 30, 45));

            // then
            then(result)
                    .as("Gregorian date-time should map to Farvardin 1st")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Should convert Date to JalaliLocalDate in UTC by default")
        void toJalaliLocalDate_ShouldConvertDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-19T22:00:00Z");
            Date date = Date.from(instant);

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(date);

            // then
            then(result)
                    .as("UTC date should map to Esfand 29th")
                    .isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Should convert Date to JalaliLocalDate in the given zone")
        void toJalaliLocalDate_ShouldConvertDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-19T22:00:00Z"));

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(date, TEHRAN);

            // then
            then(result)
                    .as("Tehran date should map to Farvardin 1st")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Should use UTC when Date zone is null")
        void toJalaliLocalDate_ShouldUseUtc_WhenDateZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-19T22:00:00Z"));

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Should convert Instant to JalaliLocalDate in UTC by default")
        void toJalaliLocalDate_ShouldConvertInstantInUtc_WhenOnlyInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-19T22:00:00Z");

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(instant);

            // then
            then(result)
                    .as("UTC instant should map to Esfand 29th")
                    .isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Should convert Instant to JalaliLocalDate in the given zone")
        void toJalaliLocalDate_ShouldConvertInstantInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-19T22:00:00Z");

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(instant, TEHRAN);

            // then
            then(result)
                    .as("Tehran instant should map to Farvardin 1st")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Should use UTC when Instant zone is null")
        void toJalaliLocalDate_ShouldUseUtc_WhenInstantZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-19T22:00:00Z");

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(instant, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to JalaliLocalDate in UTC by default")
        void toJalaliLocalDate_ShouldConvertEpochMilliInUtc_WhenOnlyEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-19T22:00:00Z").toEpochMilli();

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(epochMilli);

            // then
            then(result)
                    .as("UTC epoch millis should map to Esfand 29th")
                    .isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to JalaliLocalDate in the given zone")
        void toJalaliLocalDate_ShouldConvertEpochMilliInZone_WhenZoneIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-19T22:00:00Z").toEpochMilli();

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(epochMilli, TEHRAN);

            // then
            then(result)
                    .as("Tehran epoch millis should map to Farvardin 1st")
                    .isEqualTo(JalaliLocalDate.of(1403, 1, 1));
        }

        @Test
        @DisplayName("Should use UTC when epoch milli zone is null")
        void toJalaliLocalDate_ShouldUseUtc_WhenEpochMilliZoneIsNull() {
            // given
            long epochMilli = Instant.parse("2024-03-19T22:00:00Z").toEpochMilli();

            // when
            JalaliLocalDate result = DateUtils.toJalaliLocalDate(epochMilli, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliLocalDate.of(1402, 12, 29));
        }

        @Test
        @DisplayName("Should return null when source is null")
        void toJalaliLocalDate_ShouldReturnNull_WhenSourceIsNull() {
            // given
            LocalDate localDate = null;
            LocalDateTime localDateTime = null;
            Date date = null;
            Instant instant = null;

            // when & then
            then(DateUtils.toJalaliLocalDate(localDate))
                    .as("Null LocalDate should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDate(localDateTime))
                    .as("Null LocalDateTime should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDate(date))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDate(date, TEHRAN))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDate(instant))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDate(instant, TEHRAN))
                    .as("Null Instant should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToJalaliLocalDateTime {

        @Test
        @DisplayName("Should convert Gregorian LocalDateTime to JalaliLocalDateTime")
        void toJalaliLocalDateTime_ShouldConvertLocalDateTime_WhenLocalDateTimeIsGiven() {
            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(
                    LocalDateTime.of(2024, 3, 20, 10, 30, 45));

            // then
            then(result)
                    .as("Gregorian date-time should map to Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should convert Date to JalaliLocalDateTime in UTC by default")
        void toJalaliLocalDateTime_ShouldConvertDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-20T10:30:45Z"));

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(date);

            // then
            then(result)
                    .as("UTC date should map to Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should convert Date to JalaliLocalDateTime in the given zone")
        void toJalaliLocalDateTime_ShouldConvertDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-20T10:30:45Z"));

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(date, TEHRAN);

            // then
            then(result)
                    .as("Tehran date should map to Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 14, 0, 45));
        }

        @Test
        @DisplayName("Should use UTC when Date zone is null")
        void toJalaliLocalDateTime_ShouldUseUtc_WhenDateZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-20T10:30:45Z"));

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should convert Instant to JalaliLocalDateTime in UTC by default")
        void toJalaliLocalDateTime_ShouldConvertInstantInUtc_WhenOnlyInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-20T10:30:45Z");

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(instant);

            // then
            then(result)
                    .as("UTC instant should map to Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should convert Instant to JalaliLocalDateTime in the given zone")
        void toJalaliLocalDateTime_ShouldConvertInstantInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-20T10:30:45Z");

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(instant, TEHRAN);

            // then
            then(result)
                    .as("Tehran instant should map to Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 14, 0, 45));
        }

        @Test
        @DisplayName("Should use UTC when Instant zone is null")
        void toJalaliLocalDateTime_ShouldUseUtc_WhenInstantZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-20T10:30:45Z");

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(instant, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to JalaliLocalDateTime in UTC by default")
        void toJalaliLocalDateTime_ShouldConvertEpochMilliInUtc_WhenOnlyEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-20T10:30:45Z").toEpochMilli();

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(epochMilli);

            // then
            then(result)
                    .as("UTC epoch millis should map to Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to JalaliLocalDateTime in the given zone")
        void toJalaliLocalDateTime_ShouldConvertEpochMilliInZone_WhenZoneIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-20T10:30:45Z").toEpochMilli();

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(epochMilli, TEHRAN);

            // then
            then(result)
                    .as("Tehran epoch millis should map to Jalali date-time")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 14, 0, 45));
        }

        @Test
        @DisplayName("Should use UTC when epoch milli zone is null")
        void toJalaliLocalDateTime_ShouldUseUtc_WhenEpochMilliZoneIsNull() {
            // given
            long epochMilli = Instant.parse("2024-03-20T10:30:45Z").toEpochMilli();

            // when
            JalaliLocalDateTime result = DateUtils.toJalaliLocalDateTime(epochMilli, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));
        }

        @Test
        @DisplayName("Should return null when source is null")
        void toJalaliLocalDateTime_ShouldReturnNull_WhenSourceIsNull() {
            // given
            LocalDateTime localDateTime = null;
            Date date = null;
            Instant instant = null;

            // when & then
            then(DateUtils.toJalaliLocalDateTime(localDateTime))
                    .as("Null LocalDateTime should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDateTime(date))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDateTime(date, TEHRAN))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDateTime(instant))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toJalaliLocalDateTime(instant, TEHRAN))
                    .as("Null Instant should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToJalaliZonedDateTime {

        @Test
        @DisplayName("Should convert Gregorian ZonedDateTime to JalaliZonedDateTime")
        void toJalaliZonedDateTime_ShouldConvertZonedDateTime_WhenZonedDateTimeIsGiven() {
            // given
            ZonedDateTime dateTime = ZonedDateTime.of(2024, 3, 20, 10, 30, 45, 0, TEHRAN);

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(dateTime);

            // then
            then(result)
                    .as("Gregorian zoned date-time should map to Jalali zoned date-time")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN));
        }

        @Test
        @DisplayName("Should convert Date to JalaliZonedDateTime in UTC by default")
        void toJalaliZonedDateTime_ShouldConvertDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-20T10:30:45Z"));

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(date);

            // then
            then(result)
                    .as("UTC date should map to UTC Jalali zoned date-time")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should convert Date to JalaliZonedDateTime in the given zone")
        void toJalaliZonedDateTime_ShouldConvertDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-20T10:30:45Z"));

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(date, TEHRAN);

            // then
            then(result)
                    .as("Tehran date should map to Tehran Jalali zoned date-time")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 14, 0, 45), TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when Date zone is null")
        void toJalaliZonedDateTime_ShouldUseUtc_WhenDateZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-20T10:30:45Z"));

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should convert Instant to JalaliZonedDateTime in UTC by default")
        void toJalaliZonedDateTime_ShouldConvertInstantInUtc_WhenOnlyInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-20T10:30:45Z");

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(instant);

            // then
            then(result)
                    .as("UTC instant should map to UTC Jalali zoned date-time")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should convert Instant to JalaliZonedDateTime in the given zone")
        void toJalaliZonedDateTime_ShouldConvertInstantInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-20T10:30:45Z");

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(instant, TEHRAN);

            // then
            then(result)
                    .as("Tehran instant should map to Tehran Jalali zoned date-time")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 14, 0, 45), TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when Instant zone is null")
        void toJalaliZonedDateTime_ShouldUseUtc_WhenInstantZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-20T10:30:45Z");

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(instant, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should convert Gregorian LocalDateTime to JalaliZonedDateTime in UTC by default")
        void toJalaliZonedDateTime_ShouldConvertLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 20, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(dateTime);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in UTC")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should convert Gregorian LocalDateTime to JalaliZonedDateTime in the given zone")
        void toJalaliZonedDateTime_ShouldConvertLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 20, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(dateTime, TEHRAN);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in Tehran")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when LocalDateTime zone is null")
        void toJalaliZonedDateTime_ShouldUseUtc_WhenLocalDateTimeZoneIsNull() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 20, 10, 30, 45);

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to JalaliZonedDateTime in UTC by default")
        void toJalaliZonedDateTime_ShouldConvertEpochMilliInUtc_WhenOnlyEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-20T10:30:45Z").toEpochMilli();

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(epochMilli);

            // then
            then(result)
                    .as("UTC epoch millis should map to UTC Jalali zoned date-time")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to JalaliZonedDateTime in the given zone")
        void toJalaliZonedDateTime_ShouldConvertEpochMilliInZone_WhenZoneIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-20T10:30:45Z").toEpochMilli();

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(epochMilli, TEHRAN);

            // then
            then(result)
                    .as("Tehran epoch millis should map to Tehran Jalali zoned date-time")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 14, 0, 45), TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when epoch milli zone is null")
        void toJalaliZonedDateTime_ShouldUseUtc_WhenEpochMilliZoneIsNull() {
            // given
            long epochMilli = Instant.parse("2024-03-20T10:30:45Z").toEpochMilli();

            // when
            JalaliZonedDateTime result = DateUtils.toJalaliZonedDateTime(epochMilli, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(JalaliZonedDateTime.of(
                            JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), UTC));
        }

        @Test
        @DisplayName("Should return null when source is null")
        void toJalaliZonedDateTime_ShouldReturnNull_WhenSourceIsNull() {
            // given
            ZonedDateTime zonedDateTime = null;
            Date date = null;
            Instant instant = null;
            LocalDateTime localDateTime = null;

            // when & then
            then(DateUtils.toJalaliZonedDateTime(zonedDateTime))
                    .as("Null ZonedDateTime should yield null")
                    .isNull();

            then(DateUtils.toJalaliZonedDateTime(date))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toJalaliZonedDateTime(date, TEHRAN))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toJalaliZonedDateTime(instant))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toJalaliZonedDateTime(instant, TEHRAN))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toJalaliZonedDateTime(localDateTime))
                    .as("Null LocalDateTime should yield null")
                    .isNull();

            then(DateUtils.toJalaliZonedDateTime(localDateTime, TEHRAN))
                    .as("Null LocalDateTime should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToLocalDate {

        @Test
        @DisplayName("Should convert Date to LocalDate in UTC by default")
        void toLocalDate_ShouldConvertDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T22:30:00Z"));

            // when
            LocalDate result = DateUtils.toLocalDate(date);

            // then
            then(result)
                    .as("UTC date should be March 15th")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should convert Date to LocalDate in the given zone")
        void toLocalDate_ShouldConvertDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T22:30:00Z"));

            // when
            LocalDate result = DateUtils.toLocalDate(date, TEHRAN);

            // then
            then(result)
                    .as("Tehran date should be March 16th")
                    .isEqualTo(LocalDate.of(2024, 3, 16));
        }

        @Test
        @DisplayName("Should use UTC when Date zone is null")
        void toLocalDate_ShouldUseUtc_WhenDateZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T22:30:00Z"));

            // when
            LocalDate result = DateUtils.toLocalDate(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should convert Instant to LocalDate in UTC by default")
        void toLocalDate_ShouldConvertInstantInUtc_WhenOnlyInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T22:30:00Z");

            // when
            LocalDate result = DateUtils.toLocalDate(instant);

            // then
            then(result)
                    .as("UTC instant should be March 15th")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should convert Instant to LocalDate in the given zone")
        void toLocalDate_ShouldConvertInstantInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T22:30:00Z");

            // when
            LocalDate result = DateUtils.toLocalDate(instant, TEHRAN);

            // then
            then(result)
                    .as("Tehran instant should be March 16th")
                    .isEqualTo(LocalDate.of(2024, 3, 16));
        }

        @Test
        @DisplayName("Should use UTC when Instant zone is null")
        void toLocalDate_ShouldUseUtc_WhenInstantZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-15T22:30:00Z");

            // when
            LocalDate result = DateUtils.toLocalDate(instant, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to LocalDate in UTC by default")
        void toLocalDate_ShouldConvertEpochMilliInUtc_WhenOnlyEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T22:30:00Z").toEpochMilli();

            // when
            LocalDate result = DateUtils.toLocalDate(epochMilli);

            // then
            then(result)
                    .as("UTC epoch millis should be March 15th")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to LocalDate in the given zone")
        void toLocalDate_ShouldConvertEpochMilliInZone_WhenZoneIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T22:30:00Z").toEpochMilli();

            // when
            LocalDate result = DateUtils.toLocalDate(epochMilli, TEHRAN);

            // then
            then(result)
                    .as("Tehran epoch millis should be March 16th")
                    .isEqualTo(LocalDate.of(2024, 3, 16));
        }

        @Test
        @DisplayName("Should use UTC when epoch milli zone is null")
        void toLocalDate_ShouldUseUtc_WhenEpochMilliZoneIsNull() {
            // given
            long epochMilli = Instant.parse("2024-03-15T22:30:00Z").toEpochMilli();

            // when
            LocalDate result = DateUtils.toLocalDate(epochMilli, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalDate.of(2024, 3, 15));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to LocalDate")
        void toLocalDate_ShouldConvertJalaliLocalDate_WhenJalaliDateIsGiven() {
            // when
            LocalDate result = DateUtils.toLocalDate(JalaliLocalDate.of(1403, 1, 1));

            // then
            then(result)
                    .as("Farvardin 1st should map to March 20th")
                    .isEqualTo(LocalDate.of(2024, 3, 20));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to LocalDate")
        void toLocalDate_ShouldConvertJalaliLocalDateTime_WhenJalaliDateTimeIsGiven() {
            // when
            LocalDate result = DateUtils.toLocalDate(JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));

            // then
            then(result)
                    .as("Farvardin 1st should map to March 20th")
                    .isEqualTo(LocalDate.of(2024, 3, 20));
        }

        @Test
        @DisplayName("Should convert JalaliZonedDateTime to LocalDate")
        void toLocalDate_ShouldConvertJalaliZonedDateTime_WhenJalaliZonedDateTimeIsGiven() {
            // given
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN);

            // when
            LocalDate result = DateUtils.toLocalDate(dateTime);

            // then
            then(result)
                    .as("Farvardin 1st should map to March 20th")
                    .isEqualTo(LocalDate.of(2024, 3, 20));
        }

        @Test
        @DisplayName("Should return null when source is null")
        void toLocalDate_ShouldReturnNull_WhenSourceIsNull() {
            // given
            Date date = null;
            Instant instant = null;
            JalaliLocalDate jalaliDate = null;
            JalaliLocalDateTime jalaliDateTime = null;
            JalaliZonedDateTime jalaliZonedDateTime = null;

            // when & then
            then(DateUtils.toLocalDate(date))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toLocalDate(date, TEHRAN))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toLocalDate(instant))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toLocalDate(instant, TEHRAN))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toLocalDate(jalaliDate))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.toLocalDate(jalaliDateTime))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.toLocalDate(jalaliZonedDateTime))
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToLocalDateTime {

        @Test
        @DisplayName("Should convert Date to LocalDateTime in UTC by default")
        void toLocalDateTime_ShouldConvertDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T22:30:00Z"));

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(date);

            // then
            then(result)
                    .as("UTC date-time should be March 15th at 22:30")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 22, 30));
        }

        @Test
        @DisplayName("Should convert Date to LocalDateTime in the given zone")
        void toLocalDateTime_ShouldConvertDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T22:30:00Z"));

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(date, TEHRAN);

            // then
            then(result)
                    .as("Tehran date-time should be March 16th at 02:00")
                    .isEqualTo(LocalDateTime.of(2024, 3, 16, 2, 0));
        }

        @Test
        @DisplayName("Should use UTC when Date zone is null")
        void toLocalDateTime_ShouldUseUtc_WhenDateZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T22:30:00Z"));

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 22, 30));
        }

        @Test
        @DisplayName("Should convert Instant to LocalDateTime in UTC by default")
        void toLocalDateTime_ShouldConvertInstantInUtc_WhenOnlyInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T22:30:00Z");

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(instant);

            // then
            then(result)
                    .as("UTC instant should be March 15th at 22:30")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 22, 30));
        }

        @Test
        @DisplayName("Should convert Instant to LocalDateTime in the given zone")
        void toLocalDateTime_ShouldConvertInstantInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T22:30:00Z");

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(instant, TEHRAN);

            // then
            then(result)
                    .as("Tehran instant should be March 16th at 02:00")
                    .isEqualTo(LocalDateTime.of(2024, 3, 16, 2, 0));
        }

        @Test
        @DisplayName("Should use UTC when Instant zone is null")
        void toLocalDateTime_ShouldUseUtc_WhenInstantZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-15T22:30:00Z");

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(instant, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 22, 30));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to LocalDateTime in UTC by default")
        void toLocalDateTime_ShouldConvertEpochMilliInUtc_WhenOnlyEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T22:30:00Z").toEpochMilli();

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(epochMilli);

            // then
            then(result)
                    .as("UTC epoch millis should be March 15th at 22:30")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 22, 30));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to LocalDateTime in the given zone")
        void toLocalDateTime_ShouldConvertEpochMilliInZone_WhenZoneIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T22:30:00Z").toEpochMilli();

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(epochMilli, TEHRAN);

            // then
            then(result)
                    .as("Tehran epoch millis should be March 16th at 02:00")
                    .isEqualTo(LocalDateTime.of(2024, 3, 16, 2, 0));
        }

        @Test
        @DisplayName("Should use UTC when epoch milli zone is null")
        void toLocalDateTime_ShouldUseUtc_WhenEpochMilliZoneIsNull() {
            // given
            long epochMilli = Instant.parse("2024-03-15T22:30:00Z").toEpochMilli();

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(epochMilli, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalDateTime.of(2024, 3, 15, 22, 30));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to LocalDateTime at start of day")
        void toLocalDateTime_ShouldConvertJalaliLocalDate_WhenJalaliDateIsGiven() {
            // when
            LocalDateTime result = DateUtils.toLocalDateTime(JalaliLocalDate.of(1403, 1, 1));

            // then
            then(result)
                    .as("Farvardin 1st should map to March 20th at midnight")
                    .isEqualTo(LocalDateTime.of(2024, 3, 20, 0, 0));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to LocalDateTime")
        void toLocalDateTime_ShouldConvertJalaliLocalDateTime_WhenJalaliDateTimeIsGiven() {
            // when
            LocalDateTime result = DateUtils.toLocalDateTime(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));

            // then
            then(result)
                    .as("Farvardin 1st should map to March 20th at 10:30:45")
                    .isEqualTo(LocalDateTime.of(2024, 3, 20, 10, 30, 45));
        }

        @Test
        @DisplayName("Should convert JalaliZonedDateTime to LocalDateTime")
        void toLocalDateTime_ShouldConvertJalaliZonedDateTime_WhenJalaliZonedDateTimeIsGiven() {
            // given
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN);

            // when
            LocalDateTime result = DateUtils.toLocalDateTime(dateTime);

            // then
            then(result)
                    .as("Farvardin 1st should map to March 20th at 10:30:45")
                    .isEqualTo(LocalDateTime.of(2024, 3, 20, 10, 30, 45));
        }

        @Test
        @DisplayName("Should return null when source is null")
        void toLocalDateTime_ShouldReturnNull_WhenSourceIsNull() {
            // given
            Date date = null;
            Instant instant = null;
            JalaliLocalDate jalaliDate = null;
            JalaliLocalDateTime jalaliDateTime = null;
            JalaliZonedDateTime jalaliZonedDateTime = null;

            // when & then
            then(DateUtils.toLocalDateTime(date))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toLocalDateTime(date, TEHRAN))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toLocalDateTime(instant))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toLocalDateTime(instant, TEHRAN))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toLocalDateTime(jalaliDate))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.toLocalDateTime(jalaliDateTime))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.toLocalDateTime(jalaliZonedDateTime))
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToLocalTime {

        @Test
        @DisplayName("Should convert Date to LocalTime in UTC by default")
        void toLocalTime_ShouldConvertDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));

            // when
            LocalTime result = DateUtils.toLocalTime(date);

            // then
            then(result)
                    .as("UTC time should be 10:30:45")
                    .isEqualTo(LocalTime.of(10, 30, 45));
        }

        @Test
        @DisplayName("Should convert Date to LocalTime in the given zone")
        void toLocalTime_ShouldConvertDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));

            // when
            LocalTime result = DateUtils.toLocalTime(date, TEHRAN);

            // then
            then(result)
                    .as("Tehran time should be 14:00:45")
                    .isEqualTo(LocalTime.of(14, 0, 45));
        }

        @Test
        @DisplayName("Should use UTC when Date zone is null")
        void toLocalTime_ShouldUseUtc_WhenDateZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));

            // when
            LocalTime result = DateUtils.toLocalTime(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalTime.of(10, 30, 45));
        }

        @Test
        @DisplayName("Should convert Instant to LocalTime in UTC by default")
        void toLocalTime_ShouldConvertInstantInUtc_WhenOnlyInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            LocalTime result = DateUtils.toLocalTime(instant);

            // then
            then(result)
                    .as("UTC time should be 10:30:45")
                    .isEqualTo(LocalTime.of(10, 30, 45));
        }

        @Test
        @DisplayName("Should convert Instant to LocalTime in the given zone")
        void toLocalTime_ShouldConvertInstantInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            LocalTime result = DateUtils.toLocalTime(instant, TEHRAN);

            // then
            then(result)
                    .as("Tehran time should be 14:00:45")
                    .isEqualTo(LocalTime.of(14, 0, 45));
        }

        @Test
        @DisplayName("Should use UTC when Instant zone is null")
        void toLocalTime_ShouldUseUtc_WhenInstantZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            LocalTime result = DateUtils.toLocalTime(instant, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(LocalTime.of(10, 30, 45));
        }

        @Test
        @DisplayName("Should return null when source is null")
        void toLocalTime_ShouldReturnNull_WhenSourceIsNull() {
            // given
            Date date = null;
            Instant instant = null;

            // when & then
            then(DateUtils.toLocalTime(date))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toLocalTime(date, TEHRAN))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toLocalTime(instant))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toLocalTime(instant, TEHRAN))
                    .as("Null Instant should yield null")
                    .isNull();
        }
    }

    @Nested
    class ToZonedDateTime {

        @Test
        @DisplayName("Should convert Date to ZonedDateTime in UTC by default")
        void toZonedDateTime_ShouldConvertDateInUtc_WhenOnlyDateIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(date);

            // then
            then(result)
                    .as("UTC zoned date-time should match the instant")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert Date to ZonedDateTime in the given zone")
        void toZonedDateTime_ShouldConvertDateInZone_WhenZoneIsGiven() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(date, TEHRAN);

            // then
            then(result)
                    .as("Tehran zoned date-time should match the instant")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 14, 0, 45, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when Date zone is null")
        void toZonedDateTime_ShouldUseUtc_WhenDateZoneIsNull() {
            // given
            Date date = Date.from(Instant.parse("2024-03-15T10:30:45Z"));

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(date, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert Instant to ZonedDateTime in UTC by default")
        void toZonedDateTime_ShouldConvertInstantInUtc_WhenOnlyInstantIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(instant);

            // then
            then(result)
                    .as("UTC zoned date-time should match the instant")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert Instant to ZonedDateTime in the given zone")
        void toZonedDateTime_ShouldConvertInstantInZone_WhenZoneIsGiven() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(instant, TEHRAN);

            // then
            then(result)
                    .as("Tehran zoned date-time should match the instant")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 14, 0, 45, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when Instant zone is null")
        void toZonedDateTime_ShouldUseUtc_WhenInstantZoneIsNull() {
            // given
            Instant instant = Instant.parse("2024-03-15T10:30:45Z");

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(instant, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert LocalDateTime to ZonedDateTime in UTC by default")
        void toZonedDateTime_ShouldConvertLocalDateTimeInUtc_WhenOnlyDateTimeIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(dateTime);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert LocalDateTime to ZonedDateTime in the given zone")
        void toZonedDateTime_ShouldConvertLocalDateTimeInZone_WhenZoneIsGiven() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(dateTime, TEHRAN);

            // then
            then(result)
                    .as("LocalDateTime should be interpreted in Tehran")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when LocalDateTime zone is null")
        void toZonedDateTime_ShouldUseUtc_WhenLocalDateTimeZoneIsNull() {
            // given
            LocalDateTime dateTime = LocalDateTime.of(2024, 3, 15, 10, 30, 45);

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(dateTime, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to ZonedDateTime in UTC by default")
        void toZonedDateTime_ShouldConvertEpochMilliInUtc_WhenOnlyEpochMilliIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T10:30:45Z").toEpochMilli();

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(epochMilli);

            // then
            then(result)
                    .as("UTC zoned date-time should match the epoch millis")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert epoch milliseconds to ZonedDateTime in the given zone")
        void toZonedDateTime_ShouldConvertEpochMilliInZone_WhenZoneIsGiven() {
            // given
            long epochMilli = Instant.parse("2024-03-15T10:30:45Z").toEpochMilli();

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(epochMilli, TEHRAN);

            // then
            then(result)
                    .as("Tehran zoned date-time should match the epoch millis")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 14, 0, 45, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when epoch milli zone is null")
        void toZonedDateTime_ShouldUseUtc_WhenEpochMilliZoneIsNull() {
            // given
            long epochMilli = Instant.parse("2024-03-15T10:30:45Z").toEpochMilli();

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(epochMilli, null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 15, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to ZonedDateTime in UTC by default")
        void toZonedDateTime_ShouldConvertJalaliLocalDateInUtc_WhenOnlyJalaliDateIsGiven() {
            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(JalaliLocalDate.of(1403, 1, 1));

            // then
            then(result)
                    .as("Farvardin 1st should start at UTC midnight")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 20, 0, 0, 0, 0, UTC));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDate to ZonedDateTime in the given zone")
        void toZonedDateTime_ShouldConvertJalaliLocalDateInZone_WhenZoneIsGiven() {
            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(JalaliLocalDate.of(1403, 1, 1), TEHRAN);

            // then
            then(result)
                    .as("Farvardin 1st should start at Tehran midnight")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 20, 0, 0, 0, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when JalaliLocalDate zone is null")
        void toZonedDateTime_ShouldUseUtc_WhenJalaliLocalDateZoneIsNull() {
            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(JalaliLocalDate.of(1403, 1, 1), null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 20, 0, 0, 0, 0, UTC));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to ZonedDateTime in UTC by default")
        void toZonedDateTime_ShouldConvertJalaliLocalDateTimeInUtc_WhenOnlyJalaliDateTimeIsGiven() {
            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45));

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 20, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert JalaliLocalDateTime to ZonedDateTime in the given zone")
        void toZonedDateTime_ShouldConvertJalaliLocalDateTimeInZone_WhenZoneIsGiven() {
            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN);

            // then
            then(result)
                    .as("Jalali date-time should be interpreted in Tehran")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 20, 10, 30, 45, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should use UTC when JalaliLocalDateTime zone is null")
        void toZonedDateTime_ShouldUseUtc_WhenJalaliLocalDateTimeZoneIsNull() {
            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), null);

            // then
            then(result)
                    .as("Null zone should fall back to UTC")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 20, 10, 30, 45, 0, UTC));
        }

        @Test
        @DisplayName("Should convert JalaliZonedDateTime to ZonedDateTime")
        void toZonedDateTime_ShouldConvertJalaliZonedDateTime_WhenJalaliZonedDateTimeIsGiven() {
            // given
            JalaliZonedDateTime dateTime = JalaliZonedDateTime.of(
                    JalaliLocalDateTime.of(1403, 1, 1, 10, 30, 45), TEHRAN);

            // when
            ZonedDateTime result = DateUtils.toZonedDateTime(dateTime);

            // then
            then(result)
                    .as("Jalali zoned date-time should map to Gregorian zoned date-time")
                    .isEqualTo(ZonedDateTime.of(2024, 3, 20, 10, 30, 45, 0, TEHRAN));
        }

        @Test
        @DisplayName("Should return null when source is null")
        void toZonedDateTime_ShouldReturnNull_WhenSourceIsNull() {
            // given
            Date date = null;
            Instant instant = null;
            LocalDateTime localDateTime = null;
            JalaliLocalDate jalaliDate = null;
            JalaliLocalDateTime jalaliDateTime = null;
            JalaliZonedDateTime jalaliZonedDateTime = null;

            // when & then
            then(DateUtils.toZonedDateTime(date))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(date, TEHRAN))
                    .as("Null Date should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(instant))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(instant, TEHRAN))
                    .as("Null Instant should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(localDateTime))
                    .as("Null LocalDateTime should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(localDateTime, TEHRAN))
                    .as("Null LocalDateTime should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(jalaliDate))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(jalaliDate, TEHRAN))
                    .as("Null Jalali date should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(jalaliDateTime))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(jalaliDateTime, TEHRAN))
                    .as("Null Jalali date-time should yield null")
                    .isNull();

            then(DateUtils.toZonedDateTime(jalaliZonedDateTime))
                    .as("Null Jalali zoned date-time should yield null")
                    .isNull();
        }
    }

    @Nested
    class YearsBetween {

        @Test
        @DisplayName("Should compute whole years when end is after start")
        void yearsBetween_ShouldReturnPositiveYears_WhenEndIsAfterStart() {
            // given
            LocalDate start = LocalDate.of(2000, 3, 15);
            LocalDate end = LocalDate.of(2024, 6, 15);

            // when
            long result = DateUtils.yearsBetween(start, end);

            // then
            then(result)
                    .as("Difference should be 24 years")
                    .isEqualTo(24L);
        }

        @Test
        @DisplayName("Should compute negative years when end is before start")
        void yearsBetween_ShouldReturnNegativeYears_WhenEndIsBeforeStart() {
            // given
            LocalDate start = LocalDate.of(2024, 6, 15);
            LocalDate end = LocalDate.of(2000, 3, 15);

            // when
            long result = DateUtils.yearsBetween(start, end);

            // then
            then(result)
                    .as("Difference should be -24 years")
                    .isEqualTo(-24L);
        }

        @Test
        @DisplayName("Should return zero when a date is null")
        void yearsBetween_ShouldReturnZero_WhenDateIsNull() {
            // given
            LocalDate date = LocalDate.of(2000, 3, 15);

            // when & then
            then(DateUtils.yearsBetween(null, date))
                    .as("Null start should yield zero")
                    .isZero();

            then(DateUtils.yearsBetween(date, null))
                    .as("Null end should yield zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should compute whole Jalali years when end is after start")
        void yearsBetween_ShouldReturnPositiveJalaliYears_WhenEndIsAfterStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1402, 1, 1);
            JalaliLocalDate end = JalaliLocalDate.of(1403, 1, 1);

            // when
            long result = DateUtils.yearsBetween(start, end);

            // then
            then(result)
                    .as("Jalali difference should be one year")
                    .isEqualTo(1L);
        }

        @Test
        @DisplayName("Should compute negative Jalali years when end is before start")
        void yearsBetween_ShouldReturnNegativeJalaliYears_WhenEndIsBeforeStart() {
            // given
            JalaliLocalDate start = JalaliLocalDate.of(1403, 1, 1);
            JalaliLocalDate end = JalaliLocalDate.of(1402, 1, 1);

            // when
            long result = DateUtils.yearsBetween(start, end);

            // then
            then(result)
                    .as("Jalali difference should be -1 year")
                    .isEqualTo(-1L);
        }

        @Test
        @DisplayName("Should return zero when a Jalali date is null")
        void yearsBetween_ShouldReturnZero_WhenJalaliDateIsNull() {
            // given
            JalaliLocalDate date = JalaliLocalDate.of(1402, 1, 1);

            // when & then
            then(DateUtils.yearsBetween(null, date))
                    .as("Null Jalali start should yield zero")
                    .isZero();

            then(DateUtils.yearsBetween(date, null))
                    .as("Null Jalali end should yield zero")
                    .isZero();
        }
    }
}
