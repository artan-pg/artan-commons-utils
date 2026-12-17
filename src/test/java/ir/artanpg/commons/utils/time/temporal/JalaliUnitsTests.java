package ir.artanpg.commons.utils.time.temporal;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.chrono.JalaliChronology;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoField;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliUnits}.
 *
 * @author Mohammad Yazdian
 */
class JalaliUnitsTests {

    @Nested
    class GetDurationTests {

        @Test
        @DisplayName("Describe calendar units when queried")
        void getDuration_ShouldDescribeCalendarUnitsWhenQueried() {
            //give

            // when & then
            then(JalaliUnits.QUARTER_YEARS.getDuration())
                    .as("QUARTER_YEARS metadata")
                    .isEqualTo(Duration.ofSeconds(7889238));
            then(JalaliUnits.WEEK_BASED_YEARS.getDuration())
                    .as("WEEK_BASED_YEARS metadata")
                    .isEqualTo(Duration.ofSeconds(31556952));
        }
    }

    @Nested
    class IsDurationEstimatedTests {

        @Test
        @DisplayName("Describe calendar units when queried")
        void isDurationEstimated_ShouldDescribeCalendarUnitsWhenQueried() {
            //give

            // when & then
            then(JalaliUnits.QUARTER_YEARS.isDurationEstimated()).as("QUARTER_YEARS metadata").isTrue();
            then(JalaliUnits.WEEK_BASED_YEARS.isDurationEstimated()).as("WEEK_BASED_YEARS metadata").isTrue();
        }
    }

    @Nested
    class IsDateBasedTests {

        @Test
        @DisplayName("Describe calendar units when queried")
        void isDateBased_ShouldDescribeCalendarUnitsWhenQueried() {
            //give

            // when & then
            then(JalaliUnits.QUARTER_YEARS.isDateBased()).as("QUARTER_YEARS metadata").isTrue();
            then(JalaliUnits.WEEK_BASED_YEARS.isDateBased()).as("WEEK_BASED_YEARS metadata").isTrue();
        }
    }

    @Nested
    class IsTimeBasedTests {

        @Test
        @DisplayName("Describe calendar units when queried")
        void isTimeBased_ShouldDescribeCalendarUnitsWhenQueried() {
            //give

            // when & then
            then(JalaliUnits.QUARTER_YEARS.isTimeBased()).as("QUARTER_YEARS metadata").isFalse();
            then(JalaliUnits.WEEK_BASED_YEARS.isTimeBased()).as("WEEK_BASED_YEARS metadata").isFalse();
        }
    }

    @Nested
    class IsSupportedByTests {

        @Test
        @DisplayName("Describe calendar units when queried")
        void isSupportedBy_ShouldDescribeCalendarUnitsWhenQueried() {
            // given
            var start = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(JalaliUnits.QUARTER_YEARS.isSupportedBy(start)).as("QUARTER_YEARS metadata").isTrue();
            then(JalaliUnits.WEEK_BASED_YEARS.isSupportedBy(start)).as("WEEK_BASED_YEARS metadata").isTrue();
        }

        @Test
        @DisplayName("Reject quarter when month unit is missing")
        void isSupportedBy_ShouldRejectQuarterWhenMonthUnitIsMissing() {
            // given
            var temporal = new MonthOnlyTemporal();

            // when & then
            then(JalaliUnits.QUARTER_YEARS.isSupportedBy(temporal)).as("Quarter requires month unit").isFalse();
        }
    }

    @Nested
    class AddToTests {

        @Test
        @DisplayName("Reject input when iso quarter requested")
        void addTo_ShouldThrowUnsupportedTemporalTypeExceptionWhenIsoQuarterRequested() {
            // given
            var iso = LocalDate.EPOCH;

            // when & then
            thenThrownBy(() -> JalaliUnits.QUARTER_YEARS.addTo(iso, 1))
                    .as("Reject input when iso quarter requested")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: QUARTER_YEARS");
        }

        @Test
        @DisplayName("Reject input when iso week year requested")
        void addTo_ShouldThrowUnsupportedTemporalTypeExceptionWhenIsoWeekYearRequested() {
            // given
            var iso = LocalDate.EPOCH;

            // when & then
            thenThrownBy(() -> JalaliUnits.WEEK_BASED_YEARS.addTo(iso, 1))
                    .as("Reject input when iso week year requested")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: WEEK_BASED_YEARS");
        }

        @Test
        @DisplayName("Clamp only at destination when adding quarters")
        void addTo_ShouldClampOnlyAtDestinationWhenAddingQuarters() {
            // given
            var start = JalaliLocalDate.of(1403, 6, 31);

            // when & then
            then(start.plus(1, JalaliUnits.QUARTER_YEARS))
                    .as("Short month")
                    .isEqualTo(JalaliLocalDate.of(1403, 9, 30));
            then(start.plus(3, JalaliUnits.QUARTER_YEARS))
                    .as("Long destination")
                    .isEqualTo(JalaliLocalDate.of(1404, 3, 31));
        }

        @Test
        @DisplayName("Reject input when quarter count overflows")
        void addTo_ShouldThrowArithmeticExceptionWhenQuarterCountOverflows() {
            // given
            var start = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            thenThrownBy(() -> start.plus(Long.MAX_VALUE, JalaliUnits.QUARTER_YEARS))
                    .as("Reject input when quarter count overflows")
                    .isInstanceOf(ArithmeticException.class)
                    .hasMessage("long overflow");
        }

        @Test
        @DisplayName("Keep weekday when week53 is missing")
        void addTo_ShouldKeepWeekdayWhenWeek53IsMissing() {
            // given
            var start = JalaliLocalDate.of(1403, 1, 1);
            var source = start.atTime(LocalTime.NOON).atZone(ZoneOffset.UTC);

            // when
            var result = source.plus(1, JalaliUnits.WEEK_BASED_YEARS);

            // then
            then(source.get(JalaliFields.WEEK_OF_YEAR)).as("Original week").isEqualTo(53);
            then(result.get(JalaliFields.WEEK_BASED_YEAR)).as("Next week year").isEqualTo(1403);
            then(result.get(JalaliFields.WEEK_OF_YEAR)).as("Last week").isEqualTo(52);
            then(result.getDayOfWeek()).as("Same weekday").isEqualTo(source.getDayOfWeek());
            then(result.toLocalTime()).as("Same clock time").isEqualTo(LocalTime.NOON);
            then(result.getZone()).as("Same zone").isEqualTo(ZoneOffset.UTC);
        }
    }

    @Nested
    class BetweenTests {

        @Test
        @DisplayName("Reject input when iso quarter requested")
        void between_ShouldThrowUnsupportedTemporalTypeExceptionWhenIsoQuarterRequested() {
            // given
            var iso = LocalDate.EPOCH;

            // when & then
            thenThrownBy(() -> JalaliUnits.QUARTER_YEARS.between(iso, iso))
                    .as("Reject input when iso quarter requested")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: QUARTER_YEARS");
        }

        @Test
        @DisplayName("Reject input when iso week year requested")
        void between_ShouldThrowUnsupportedTemporalTypeExceptionWhenIsoWeekYearRequested() {
            // given
            var iso = LocalDate.EPOCH;

            // when & then
            thenThrownBy(() -> JalaliUnits.WEEK_BASED_YEARS.between(iso, iso))
                    .as("Reject input when iso week year requested")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported unit: WEEK_BASED_YEARS");
        }

        @Test
        @DisplayName("Count weeks from Saturday when crossing nowruz")
        void between_ShouldCountWeeksFromSaturdayWhenCrossingNowruz() {
            // given
            var start = JalaliLocalDate.of(1403, 1, 1);
            var unit = JalaliUnits.WEEK_BASED_YEARS;

            // when & then
            then(start.until(start.plusDays(2), unit)).as("Friday").isEqualTo(0L);
            then(unit.between(start, start.plusDays(3))).as("Saturday").isEqualTo(1L);
            then(unit.between(start.plusDays(3), start)).as("Reverse order").isEqualTo(-1L);
        }

        @Test
        @DisplayName("Count whole quarters when time is partial")
        void between_ShouldCountWholeQuartersWhenTimeIsPartial() {
            // given
            var start = JalaliLocalDate.of(1403, 1, 1);
            var unit = JalaliUnits.QUARTER_YEARS;
            var end = start.plusMonths(3).atTime(LocalTime.NOON);

            // when & then
            then(unit.between(start, end)).as("Mixed types").isEqualTo(1L);
            then(start.atTime(LocalTime.NOON).until(end.minusNanos(1), unit)).as("Partial quarter").isEqualTo(0L);
            then(end.minus(1, unit)).as("Reverse adjustment").isEqualTo(start.atTime(LocalTime.NOON));
        }
    }

    // -------------------------------------------------------------------------
    // Helpers and test doubles
    // -------------------------------------------------------------------------

    private record MonthOnlyTemporal() implements Temporal {

        @Override
        public boolean isSupported(TemporalUnit unit) {
            return false;
        }

        @Override
        public boolean isSupported(TemporalField field) {
            return field == ChronoField.MONTH_OF_YEAR;
        }

        @Override
        public long getLong(TemporalField field) {
            return 1L;
        }

        @Override
        public Temporal with(TemporalField field, long newValue) {
            return this;
        }

        @Override
        public Temporal plus(long amountToAdd, TemporalUnit unit) {
            return this;
        }

        @Override
        public long until(Temporal endExclusive, TemporalUnit unit) {
            return 0L;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <R> R query(TemporalQuery<R> query) {
            return query == TemporalQueries.chronology() ? (R) JalaliChronology.INSTANCE : null;
        }
    }
}
