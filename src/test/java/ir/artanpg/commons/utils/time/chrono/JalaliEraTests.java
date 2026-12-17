package ir.artanpg.commons.utils.time.chrono;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.DateTimeException;
import java.time.format.TextStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Locale;

import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenCode;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link JalaliEra}.
 *
 * @author Mohammad Yazdian
 */
class JalaliEraTests {

    @Nested
    class GetDisplayNameTests {

        @Test
        @DisplayName("Select localized text when locale is persian")
        void getDisplayName_ShouldSelectLocalizedTextWhenLocaleIsPersian() {
            // given
            var value = JalaliEra.AHS;
            var locale = Locale.forLanguageTag("fa-IR");

            // when & then
            then(value.getDisplayName(TextStyle.FULL, locale))
                    .as("FULL label")
                    .isEqualTo("هجری شمسی");
            then(value.getDisplayName(TextStyle.FULL_STANDALONE, locale))
                    .as("FULL_STANDALONE label")
                    .isEqualTo("هجری شمسی");
            then(value.getDisplayName(TextStyle.SHORT, locale))
                    .as("SHORT label")
                    .isEqualTo("ه.ش.");
            then(value.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                    .as("SHORT_STANDALONE label")
                    .isEqualTo("ه.ش.");
            then(value.getDisplayName(TextStyle.NARROW, locale))
                    .as("NARROW label")
                    .isEqualTo("ش");
            then(value.getDisplayName(TextStyle.NARROW_STANDALONE, locale))
                    .as("NARROW_STANDALONE label")
                    .isEqualTo("ش");
        }

        @Test
        @DisplayName("Select localized text when locale is english")
        void getDisplayName_ShouldSelectLocalizedTextWhenLocaleIsEnglish() {
            // given
            var value = JalaliEra.AHS;
            var locale = Locale.US;

            // when & then
            then(value.getDisplayName(TextStyle.FULL, locale))
                    .as("FULL label")
                    .isEqualTo("Anno Hegirae Solar");
            then(value.getDisplayName(TextStyle.FULL_STANDALONE, locale))
                    .as("FULL_STANDALONE label")
                    .isEqualTo("Anno Hegirae Solar");
            then(value.getDisplayName(TextStyle.SHORT, locale))
                    .as("SHORT label")
                    .isEqualTo("AHS");
            then(value.getDisplayName(TextStyle.SHORT_STANDALONE, locale))
                    .as("SHORT_STANDALONE label")
                    .isEqualTo("AHS");
            then(value.getDisplayName(TextStyle.NARROW, locale))
                    .as("NARROW label")
                    .isEqualTo("A");
            then(value.getDisplayName(TextStyle.NARROW_STANDALONE, locale))
                    .as("NARROW_STANDALONE label")
                    .isEqualTo("A");
        }
    }

    @Nested
    class GetValueTests {

        @Test
        @DisplayName("Return calendar number when called")
        void getValue_ShouldReturnCalendarNumberWhenCalled() {
            // given
            var value = JalaliEra.AHS;

            // when
            var result = value.getValue();

            // then
            then(result).as("Return calendar number").isEqualTo(1);
        }
    }

    @Nested
    class OfTests {

        @Test
        @DisplayName("Return constant when number is valid")
        void of_ShouldReturnConstantWhenNumberIsValid() {
            //give

            // when
            var result = JalaliEra.of(1);

            // then
            then(result).as("Return constant").isEqualTo(JalaliEra.AHS);
        }

        @Test
        @DisplayName("Throw date time exception when below minimum")
        void of_ShouldThrowDateTimeExceptionWhenBelowMinimum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliEra.of(0))
                    .as("Reject input when below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali era: 0");
        }

        @Test
        @DisplayName("Throw date time exception when above maximum")
        void of_ShouldThrowDateTimeExceptionWhenAboveMaximum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliEra.of(2))
                    .as("Reject input when above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali era: 2");
        }
    }

    @Nested
    class RequireValidTests {

        @Test
        @DisplayName("Accept valid era value")
        void requireValid_ShouldNotThrowWhenNumberIsValid() {
            //give

            // when & then
            thenCode(() -> JalaliEra.requireValid(1))
                    .as("Accept valid era")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Reject era value when below minimum")
        void requireValid_ShouldThrowDateTimeExceptionWhenBelowMinimum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliEra.requireValid(0))
                    .as("Reject input when below minimum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali era: 0");
        }

        @Test
        @DisplayName("Reject era value when above maximum")
        void requireValid_ShouldThrowDateTimeExceptionWhenAboveMaximum() {
            //give

            // when & then
            thenThrownBy(() -> JalaliEra.requireValid(2))
                    .as("Reject input when above maximum")
                    .isInstanceOf(DateTimeException.class)
                    .hasMessage("Invalid Jalali era: 2");
        }
    }

    @Nested
    class RangeTests {

        @Test
        @DisplayName("Return valid interval when field is native")
        void range_ShouldReturnValidIntervalWhenFieldIsNative() {
            // given
            var value = JalaliEra.AHS;

            // when
            var result = value.range(ChronoField.ERA);

            // then
            then(result).as("Return valid interval").isEqualTo(ValueRange.of(1, 1));
        }

        @Test
        @DisplayName("Throw unsupported temporal type exception when field is not an era")
        void range_ShouldThrowUnsupportedTemporalTypeExceptionWhenFieldIsNotAnEra() {
            // given
            var value = JalaliEra.AHS;

            // when & then
            thenThrownBy(() -> value.range(ChronoField.YEAR))
                    .as("Reject input when field is not an era")
                    .isInstanceOf(UnsupportedTemporalTypeException.class)
                    .hasMessage("Unsupported field: Year");
        }

        @Test
        @DisplayName("Delegate to field when field is custom")
        void range_ShouldDelegateWhenFieldIsCustom() {
            // given
            var value = JalaliEra.AHS;
            var field = new RangeField();

            // when
            var result = value.range(field);

            // then
            then(result).as("Delegate to custom field").isEqualTo(ValueRange.of(1, 3));
        }
    }

    // -------------------------------------------------------------------------
    // Helpers and test doubles
    // -------------------------------------------------------------------------

    private static final class RangeField implements TemporalField {

        @Override
        public TemporalUnit getBaseUnit() {
            return ChronoUnit.DAYS;
        }

        @Override
        public TemporalUnit getRangeUnit() {
            return ChronoUnit.YEARS;
        }

        @Override
        public ValueRange range() {
            return ValueRange.of(1, 3);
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
        public boolean isSupportedBy(TemporalAccessor temporal) {
            return true;
        }

        @Override
        public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
            return range();
        }

        @Override
        public long getFrom(TemporalAccessor temporal) {
            return 1;
        }

        @Override
        public <R extends Temporal> R adjustInto(R temporal, long newValue) {
            return temporal;
        }
    }
}
