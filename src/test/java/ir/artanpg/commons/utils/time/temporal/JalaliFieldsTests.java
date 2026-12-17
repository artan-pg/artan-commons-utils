package ir.artanpg.commons.utils.time.temporal;

import ir.artanpg.commons.utils.time.JalaliLocalDate;
import ir.artanpg.commons.utils.time.format.JalaliDateTimeFormatter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Locale;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliFields}.
 *
 * @author Mohammad Yazdian
 */
class JalaliFieldsTests {

    @Nested
    class ConstructorTests {

        @Test
        @DisplayName("Throw unsupported operation exception when invoked directly")
        void constructor_ShouldThrowUnsupportedOperationExceptionWhenInvokedDirectly() throws NoSuchMethodException {
            // given
            var constructor = JalaliFields.class.getDeclaredConstructor();
            constructor.setAccessible(true);

            // when & then
            thenThrownBy(constructor::newInstance)
                    .as("Reject construction of the utility class")
                    .cause().isInstanceOf(UnsupportedOperationException.class)
                    .hasMessage("This class cannot be instantiated");
        }
    }

    @Nested
    class ToStringTests {

        @Test
        @DisplayName("Render canonical text when value is defined")
        void toString_ShouldRenderCanonicalTextWhenValueIsDefined() {
            // given
            var value = JalaliFields.QUARTER_OF_YEAR;

            // when
            var result = value.toString();

            // then
            then(result).as("Render canonical text").isEqualTo("QuarterOfYear");
        }
    }

    @Nested
    class GetBaseUnitTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void getBaseUnit_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            //give

            // when & then
            then(JalaliFields.QUARTER_OF_YEAR.getBaseUnit())
                    .as("QuarterOfYear")
                    .isEqualTo(JalaliUnits.QUARTER_YEARS);
            then(JalaliFields.DAY_OF_QUARTER.getBaseUnit())
                    .as("DayOfQuarter")
                    .isEqualTo(ChronoUnit.DAYS);
            then(JalaliFields.WEEK_OF_YEAR.getBaseUnit())
                    .as("WeekOfYear")
                    .isEqualTo(ChronoUnit.WEEKS);
            then(JalaliFields.WEEK_OF_MONTH.getBaseUnit())
                    .as("WeekOfMonth")
                    .isEqualTo(ChronoUnit.WEEKS);
            then(JalaliFields.DAY_OF_WEEK.getBaseUnit())
                    .as("PersianDayOfWeek")
                    .isEqualTo(ChronoUnit.DAYS);
            then(JalaliFields.EPOCH_MONTH.getBaseUnit())
                    .as("EpochMonth")
                    .isEqualTo(ChronoUnit.MONTHS);
            then(JalaliFields.DAYS_SINCE_NOWRUZ.getBaseUnit())
                    .as("DaysSinceNowruz")
                    .isEqualTo(ChronoUnit.DAYS);
            then(JalaliFields.WEEK_BASED_YEAR.getBaseUnit())
                    .as("WeekBasedYear")
                    .isEqualTo(JalaliUnits.WEEK_BASED_YEARS);
        }
    }

    @Nested
    class GetRangeUnitTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void getRangeUnit_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            //give

            // when & then
            then(JalaliFields.QUARTER_OF_YEAR.getRangeUnit()).as("QuarterOfYear").isEqualTo(ChronoUnit.YEARS);
            then(JalaliFields.DAY_OF_QUARTER.getRangeUnit()).as("DayOfQuarter").isEqualTo(JalaliUnits.QUARTER_YEARS);
            then(JalaliFields.WEEK_OF_YEAR.getRangeUnit()).as("WeekOfYear").isEqualTo(JalaliUnits.WEEK_BASED_YEARS);
            then(JalaliFields.WEEK_OF_MONTH.getRangeUnit()).as("WeekOfMonth").isEqualTo(ChronoUnit.MONTHS);
            then(JalaliFields.DAY_OF_WEEK.getRangeUnit()).as("PersianDayOfWeek").isEqualTo(ChronoUnit.WEEKS);
            then(JalaliFields.EPOCH_MONTH.getRangeUnit()).as("EpochMonth").isEqualTo(ChronoUnit.FOREVER);
            then(JalaliFields.DAYS_SINCE_NOWRUZ.getRangeUnit()).as("DaysSinceNowruz").isEqualTo(ChronoUnit.YEARS);
            then(JalaliFields.WEEK_BASED_YEAR.getRangeUnit()).as("WeekBasedYear").isEqualTo(ChronoUnit.FOREVER);
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void range_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            //give

            // when & then
            then(JalaliFields.QUARTER_OF_YEAR.range()).as("QuarterOfYear").isEqualTo(ValueRange.of(1, 4));
            then(JalaliFields.DAY_OF_QUARTER.range()).as("DayOfQuarter").isEqualTo(ValueRange.of(1, 89, 93));
            then(JalaliFields.WEEK_OF_YEAR.range()).as("WeekOfYear").isEqualTo(ValueRange.of(1, 52, 53));
            then(JalaliFields.WEEK_OF_MONTH.range()).as("WeekOfMonth").isEqualTo(ValueRange.of(1, 5, 6));
            then(JalaliFields.DAY_OF_WEEK.range()).as("PersianDayOfWeek").isEqualTo(ValueRange.of(1, 7));
            then(JalaliFields.EPOCH_MONTH.range()).as("EpochMonth").isEqualTo(ValueRange.of(0, 38123));
            then(JalaliFields.DAYS_SINCE_NOWRUZ.range()).as("DaysSinceNowruz").isEqualTo(ValueRange.of(0, 364, 365));
            then(JalaliFields.WEEK_BASED_YEAR.range()).as("WeekBasedYear").isEqualTo(ValueRange.of(0, 3178));
        }
    }

    @Nested
    class IsSupportedByTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void isSupportedBy_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(JalaliFields.QUARTER_OF_YEAR.isSupportedBy(date)).as("QuarterOfYear").isTrue();
            then(JalaliFields.DAY_OF_QUARTER.isSupportedBy(date)).as("DayOfQuarter").isTrue();
            then(JalaliFields.WEEK_OF_YEAR.isSupportedBy(date)).as("WeekOfYear").isTrue();
            then(JalaliFields.WEEK_OF_MONTH.isSupportedBy(date)).as("WeekOfMonth").isTrue();
            then(JalaliFields.DAY_OF_WEEK.isSupportedBy(date)).as("PersianDayOfWeek").isTrue();
            then(JalaliFields.EPOCH_MONTH.isSupportedBy(date)).as("EpochMonth").isTrue();
            then(JalaliFields.DAYS_SINCE_NOWRUZ.isSupportedBy(date)).as("DaysSinceNowruz").isTrue();
            then(JalaliFields.WEEK_BASED_YEAR.isSupportedBy(date)).as("WeekBasedYear").isTrue();
        }
    }

    @Nested
    class GetFromTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void getFrom_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(JalaliFields.QUARTER_OF_YEAR.getFrom(date)).as("QuarterOfYear").isEqualTo(1L);
            then(JalaliFields.DAY_OF_QUARTER.getFrom(date)).as("DayOfQuarter").isEqualTo(1L);
            then(JalaliFields.WEEK_OF_YEAR.getFrom(date)).as("WeekOfYear").isEqualTo(53L);
            then(JalaliFields.WEEK_OF_MONTH.getFrom(date)).as("WeekOfMonth").isEqualTo(1L);
            then(JalaliFields.DAY_OF_WEEK.getFrom(date)).as("PersianDayOfWeek").isEqualTo(5L);
            then(JalaliFields.EPOCH_MONTH.getFrom(date)).as("EpochMonth").isEqualTo(16824L);
            then(JalaliFields.DAYS_SINCE_NOWRUZ.getFrom(date)).as("DaysSinceNowruz").isEqualTo(0L);
            then(JalaliFields.WEEK_BASED_YEAR.getFrom(date)).as("WeekBasedYear").isEqualTo(1402L);
        }

        @Test
        @DisplayName("Reject input when source is Gregorian")
        void getFrom_ShouldThrowUnsupportedTemporalTypeExceptionWhenSourceIsGregorian() {
            //give

            // when & then
            thenThrownBy(() -> JalaliFields.WEEK_OF_YEAR.getFrom(LocalDate.EPOCH))
                    .as("Reject input when source is Gregorian")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: WeekOfYear");
        }
    }

    @Nested
    class AdjustIntoTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void adjustInto_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when & then
            then(date.with(JalaliFields.QUARTER_OF_YEAR, 2).get(JalaliFields.QUARTER_OF_YEAR))
                    .as("QuarterOfYear")
                    .isEqualTo(2);
            then(date.with(JalaliFields.DAY_OF_QUARTER, 20).get(JalaliFields.DAY_OF_QUARTER))
                    .as("DayOfQuarter")
                    .isEqualTo(20);
            then(date.with(JalaliFields.WEEK_OF_YEAR, 2).get(JalaliFields.WEEK_OF_YEAR))
                    .as("WeekOfYear")
                    .isEqualTo(2);
            then(date.with(JalaliFields.WEEK_OF_MONTH, 2).get(JalaliFields.WEEK_OF_MONTH))
                    .as("WeekOfMonth")
                    .isEqualTo(2);
            then(date.with(JalaliFields.DAY_OF_WEEK, 7).get(JalaliFields.DAY_OF_WEEK))
                    .as("PersianDayOfWeek")
                    .isEqualTo(7);
            then(date.with(JalaliFields.EPOCH_MONTH, 0).get(JalaliFields.EPOCH_MONTH))
                    .as("EpochMonth")
                    .isEqualTo(0);
            then(date.with(JalaliFields.DAYS_SINCE_NOWRUZ, 365).get(JalaliFields.DAYS_SINCE_NOWRUZ))
                    .as("DaysSinceNowruz")
                    .isEqualTo(365);
            then(date.with(JalaliFields.WEEK_BASED_YEAR, 1403).get(JalaliFields.WEEK_BASED_YEAR))
                    .as("WeekBasedYear")
                    .isEqualTo(1403);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12})
        @DisplayName("Stay in month when weeks are partial")
        void adjustInto_ShouldStayInMonthWhenWeeksArePartial(int month) {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);
            var week = JalaliFields.WEEK_OF_MONTH;

            // when & then
            then(date.withDayOfMonth(4).with(week, 1)).as("Partial first week").isEqualTo(date);
            then(date.withDayOfMonth(4).with(week, 3)).as("Full third week").isEqualTo(date.withDayOfMonth(11));

            var first = date.withMonth(month);
            for (int day = 1; day <= first.lengthOfMonth(); day++) {
                for (int target = 1; target <= first.range(week).getMaximum(); target++) {
                    var adjusted = first.withDayOfMonth(day).with(week, target);

                    then(adjusted.getMonthValue()).as("Month retained").isEqualTo(month);
                    then(adjusted.get(week)).as("Week selected").isEqualTo(target);
                }
            }
        }
    }

    @Nested
    class RangeRefinedByTests {

        @Test
        @DisplayName("Use actual season length when year varies")
        void rangeRefinedBy_ShouldUseActualSeasonLengthWhenYearVaries() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);
            var field = JalaliFields.DAY_OF_QUARTER;

            // when & then
            then(date.withMonth(1).range(field))
                    .as("Quarter containing month 1")
                    .isEqualTo(ValueRange.of(1, 93));
            then(date.withMonth(4).range(field))
                    .as("Quarter containing month 4")
                    .isEqualTo(ValueRange.of(1, 93));
            then(date.withMonth(7).range(field))
                    .as("Quarter containing month 7")
                    .isEqualTo(ValueRange.of(1, 90));
            then(date.withMonth(10).range(field))
                    .as("Quarter containing month 10")
                    .isEqualTo(ValueRange.of(1, 90));
            then(date.minusYears(1).withMonth(12).range(field))
                    .as("Quarter containing month 12")
                    .isEqualTo(ValueRange.of(1, 89));
        }
    }

    @Nested
    class ResolveTests {

        @Test
        @DisplayName("Resolve quarter when day is last of summer")
        void resolve_ShouldResolveQuarterWhenDayIsLastOfSummer() {
            // given
            var date = JalaliLocalDate.of(1403, 1, 1);

            // when
            var result = JalaliDateTimeFormatter.ofPattern("uuuu-Q-R", Locale.US).parseDate("1403-2-93");

            // then
            then(result).as("Resolve quarter").isEqualTo(date.withMonth(6).withDayOfMonth(31));
        }
    }

    @Nested
    class IsDateBasedTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void isDateBased_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            //give

            // when & then
            then(JalaliFields.QUARTER_OF_YEAR.isDateBased()).as("QuarterOfYear").isTrue();
            then(JalaliFields.DAY_OF_QUARTER.isDateBased()).as("DayOfQuarter").isTrue();
            then(JalaliFields.WEEK_OF_YEAR.isDateBased()).as("WeekOfYear").isTrue();
            then(JalaliFields.WEEK_OF_MONTH.isDateBased()).as("WeekOfMonth").isTrue();
            then(JalaliFields.DAY_OF_WEEK.isDateBased()).as("PersianDayOfWeek").isTrue();
            then(JalaliFields.EPOCH_MONTH.isDateBased()).as("EpochMonth").isTrue();
            then(JalaliFields.DAYS_SINCE_NOWRUZ.isDateBased()).as("DaysSinceNowruz").isTrue();
            then(JalaliFields.WEEK_BASED_YEAR.isDateBased()).as("WeekBasedYear").isTrue();
        }
    }

    @Nested
    class IsTimeBasedTests {

        @Test
        @DisplayName("Expose field semantics when using jalali calendar")
        void isTimeBased_ShouldExposeFieldSemanticsWhenUsingJalaliCalendar() {
            //give

            // when & then
            then(JalaliFields.QUARTER_OF_YEAR.isTimeBased()).as("QuarterOfYear").isFalse();
            then(JalaliFields.DAY_OF_QUARTER.isTimeBased()).as("DayOfQuarter").isFalse();
            then(JalaliFields.WEEK_OF_YEAR.isTimeBased()).as("WeekOfYear").isFalse();
            then(JalaliFields.WEEK_OF_MONTH.isTimeBased()).as("WeekOfMonth").isFalse();
            then(JalaliFields.DAY_OF_WEEK.isTimeBased()).as("PersianDayOfWeek").isFalse();
            then(JalaliFields.EPOCH_MONTH.isTimeBased()).as("EpochMonth").isFalse();
            then(JalaliFields.DAYS_SINCE_NOWRUZ.isTimeBased()).as("DaysSinceNowruz").isFalse();
            then(JalaliFields.WEEK_BASED_YEAR.isTimeBased()).as("WeekBasedYear").isFalse();
        }
    }
}
