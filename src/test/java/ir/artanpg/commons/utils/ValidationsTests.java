package ir.artanpg.commons.utils;

import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.assertj.core.api.BDDAssertions.assertThat;
import static org.assertj.core.api.BDDAssertions.thenCode;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link Validations}.
 *
 * @author Mohammad Yazdian
 */
class ValidationsTests {

    @Nested
    class ConstructorTests {

        @SneakyThrows
        @Test
        @DisplayName("Should throw UnsupportedOperationException when instantiated")
        void constructor_ShouldThrowUnsupportedOperationException_WhenInvokedReflectively() {
            // given
            Constructor<Validations> constructor = Validations.class.getDeclaredConstructor();
            constructor.setAccessible(true);

            // when & then
            thenThrownBy(constructor::newInstance)
                    .as("Reflective instantiation should fail")
                    .isInstanceOf(InvocationTargetException.class)
                    .hasCauseInstanceOf(UnsupportedOperationException.class)
                    .hasRootCauseMessage("This class cannot be instantiated");
        }
    }

    @Nested
    class ExclusiveBetween {

        @Test
        @DisplayName("Should not throw when double value is in range")
        void exclusiveBetween_ShouldNotThrow_WhenDoubleValueIsInRange() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 5.0;

            // when & then
            thenCode(() -> Validations.exclusiveBetween(start, end, value))
                    .as("In-range double should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when double value equals start")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueEqualsStart() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 0.0;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value))
                    .as("Value equal to start should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 0.0 is not in the specified exclusive range of 0.0 to 10.0");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when double value equals end")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueEqualsEnd() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 10.0;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value))
                    .as("Value equal to end should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 10.0 is not in the specified exclusive range of 0.0 to 10.0");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when double value is NaN")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsNaN() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = Double.NaN;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value))
                    .as("NaN double should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value NaN is not in the specified exclusive range of 0.0 to 10.0");
        }

        @Test
        @DisplayName("Should not throw when double value is in range with message")
        void exclusiveBetween_ShouldNotThrow_WhenDoubleValueIsInRangeWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 5.0;

            // when & then
            thenCode(() -> Validations.exclusiveBetween(start, end, value, "out of range"))
                    .as("In-range double with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with message when double value is out of range")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsOutOfRangeWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 10.0;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value, "out of range"))
                    .as("Out-of-range double should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should throw with message when double value equals start")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueEqualsStartWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 0.0;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value, "out of range"))
                    .as("Value equal to start should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should throw with message when double value is NaN")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsNaNWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = Double.NaN;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value, "not a number"))
                    .as("NaN double should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("not a number");
        }

        @Test
        @DisplayName("Should not throw when long value is in range")
        void exclusiveBetween_ShouldNotThrow_WhenLongValueIsInRange() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 5L;

            // when & then
            thenCode(() -> Validations.exclusiveBetween(start, end, value))
                    .as("In-range long should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when long value equals start")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueEqualsStart() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 0L;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value))
                    .as("Value equal to start should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 0 is not in the specified exclusive range of 0 to 10");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when long value equals end")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueEqualsEnd() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 10L;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value))
                    .as("Value equal to end should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 10 is not in the specified exclusive range of 0 to 10");
        }

        @Test
        @DisplayName("Should not throw when long value is in range with message")
        void exclusiveBetween_ShouldNotThrow_WhenLongValueIsInRangeWithMessage() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 5L;

            // when & then
            thenCode(() -> Validations.exclusiveBetween(start, end, value, "out of range"))
                    .as("In-range long with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with message when long value is out of range")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueIsOutOfRangeWithMessage() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 10L;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value, "out of range"))
                    .as("Out-of-range long should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should throw with message when long value equals start")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueEqualsStartWithMessage() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 0L;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value, "out of range"))
                    .as("Value equal to start should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should not throw when comparable value is in range")
        void exclusiveBetween_ShouldNotThrow_WhenComparableValueIsInRange() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 5;

            // when & then
            thenCode(() -> Validations.exclusiveBetween(start, end, value))
                    .as("In-range comparable should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when comparable value equals start")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenComparableValueEqualsStart() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 1;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value))
                    .as("Value equal to start should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 1 is not in the specified exclusive range of 1 to 10");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when comparable value equals end")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenComparableValueEqualsEnd() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 10;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value))
                    .as("Value equal to end should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 10 is not in the specified exclusive range of 1 to 10");
        }

        @Test
        @DisplayName("Should not throw when comparable value is in range with message")
        void exclusiveBetween_ShouldNotThrow_WhenComparableValueIsInRangeWithMessage() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 5;

            // when & then
            thenCode(() -> Validations.exclusiveBetween(start, end, value, "out of range"))
                    .as("In-range comparable with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should not format the message when comparable value is out of range")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 10;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value, "value %d is out of range"))
                    .as("Out-of-range comparable should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("value %d is out of range");
        }

        @Test
        @DisplayName("Should not format the message when comparable value equals start")
        void exclusiveBetween_ShouldThrowIllegalArgumentException_WhenMessageHasFormatSpecifierAndEqualsStart() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 1;

            // when & then
            thenThrownBy(() -> Validations.exclusiveBetween(start, end, value, "value %d is out of range"))
                    .as("Value equal to start should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("value %d is out of range");
        }
    }

    @Nested
    class HasLength {

        @Test
        @DisplayName("Should not throw when string has length with default message")
        void hasLength_ShouldNotThrow_WhenStringHasLengthWithDefaultMessage() {
            // given
            String text = "abc";

            // when & then
            thenCode(() -> Validations.hasLength(text))
                    .as("Non-empty string should pass with default message")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is null with default message")
        void hasLength_ShouldThrowIllegalArgumentException_WhenStringIsNullWithDefaultMessage() {
            // given
            String text = null;

            // when & then
            thenThrownBy(() -> Validations.hasLength(text))
                    .as("Null string should throw with default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated string is empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is empty with default message")
        void hasLength_ShouldThrowIllegalArgumentException_WhenStringIsEmptyWithDefaultMessage() {
            // given
            String text = "";

            // when & then
            thenThrownBy(() -> Validations.hasLength(text))
                    .as("Empty string should throw with default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated string is empty");
        }

        @Test
        @DisplayName("Should not throw when string has length")
        void hasLength_ShouldNotThrow_WhenStringHasLength() {
            // given
            String text = "abc";

            // when & then
            thenCode(() -> Validations.hasLength(text, "must not be empty"))
                    .as("Non-empty string should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should not throw when string is whitespace")
        void hasLength_ShouldNotThrow_WhenStringIsWhitespace() {
            // given
            String text = "   ";

            // when & then
            thenCode(() -> Validations.hasLength(text, "must not be empty"))
                    .as("Whitespace string should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is null")
        void hasLength_ShouldThrowIllegalArgumentException_WhenStringIsNull() {
            // given
            String text = null;

            // when & then
            thenThrownBy(() -> Validations.hasLength(text, "must not be empty"))
                    .as("Null string should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must not be empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is empty")
        void hasLength_ShouldThrowIllegalArgumentException_WhenStringIsEmpty() {
            // given
            String text = "";

            // when & then
            thenThrownBy(() -> Validations.hasLength(text, "must not be empty"))
                    .as("Empty string should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must not be empty");
        }

        @Test
        @DisplayName("Should not throw when string has length with supplier")
        void hasLength_ShouldNotThrow_WhenStringHasLengthWithSupplier() {
            // given
            String text = "abc";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenCode(() -> Validations.hasLength(text, supplier))
                    .as("Non-empty string with supplier should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw supplied exception when string is null")
        void hasLength_ShouldThrowIllegalArgumentException_WhenStringIsNullWithSupplier() {
            // given
            String text = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.hasLength(text, supplier))
                    .as("Null string should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when string is empty")
        void hasLength_ShouldThrowIllegalArgumentException_WhenStringIsEmptyWithSupplier() {
            // given
            String text = "";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.hasLength(text, supplier))
                    .as("Empty string should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class HasText {

        @Test
        @DisplayName("Should not throw when string has text with default message")
        void hasText_ShouldNotThrow_WhenStringHasTextWithDefaultMessage() {
            // given
            String text = "abc";

            // when & then
            thenCode(() -> Validations.hasText(text))
                    .as("String with text should pass with default message")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is null with default message")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsNullWithDefaultMessage() {
            // given
            String text = null;

            // when & then
            thenThrownBy(() -> Validations.hasText(text))
                    .as("Null string should throw with default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated string is blank");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is empty with default message")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsEmptyWithDefaultMessage() {
            // given
            String text = "";

            // when & then
            thenThrownBy(() -> Validations.hasText(text))
                    .as("Empty string should throw with default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated string is blank");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is blank with default message")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsBlankWithDefaultMessage() {
            // given
            String text = "   ";

            // when & then
            thenThrownBy(() -> Validations.hasText(text))
                    .as("Blank string should throw with default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated string is blank");
        }

        @Test
        @DisplayName("Should not throw when string has text")
        void hasText_ShouldNotThrow_WhenStringHasText() {
            // given
            String text = "abc";

            // when & then
            thenCode(() -> Validations.hasText(text, "must not be blank"))
                    .as("String with text should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is null")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsNull() {
            // given
            String text = null;

            // when & then
            thenThrownBy(() -> Validations.hasText(text, "must not be blank"))
                    .as("Null string should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must not be blank");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is empty")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsEmpty() {
            // given
            String text = "";

            // when & then
            thenThrownBy(() -> Validations.hasText(text, "must not be blank"))
                    .as("Empty string should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must not be blank");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when string is blank")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsBlank() {
            // given
            String text = "   ";

            // when & then
            thenThrownBy(() -> Validations.hasText(text, "must not be blank"))
                    .as("Blank string should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must not be blank");
        }

        @Test
        @DisplayName("Should not throw when string has text with supplier")
        void hasText_ShouldNotThrow_WhenStringHasTextWithSupplier() {
            // given
            String text = "abc";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenCode(() -> Validations.hasText(text, supplier))
                    .as("String with text and supplier should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw supplied exception when string is null")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsNullWithSupplier() {
            // given
            String text = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.hasText(text, supplier))
                    .as("Null string should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when string is empty")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsEmptyWithSupplier() {
            // given
            String text = "";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.hasText(text, supplier))
                    .as("Empty string should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when string is blank")
        void hasText_ShouldThrowIllegalArgumentException_WhenStringIsBlankWithSupplier() {
            // given
            String text = "   ";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.hasText(text, supplier))
                    .as("Blank string should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class InclusiveBetween {

        @Test
        @DisplayName("Should not throw when double value is in range")
        void inclusiveBetween_ShouldNotThrow_WhenDoubleValueIsInRange() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 5.0;

            // when & then
            thenCode(() -> Validations.inclusiveBetween(start, end, value))
                    .as("In-range double should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when double value is below start")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsBelowStart() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = -1.0;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value))
                    .as("Below-range double should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value -1.0 is not in the specified inclusive range of 0.0 to 10.0");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when double value is above end")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsAboveEnd() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 11.0;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value))
                    .as("Above-range double should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 11.0 is not in the specified inclusive range of 0.0 to 10.0");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when double value is NaN")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsNaN() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = Double.NaN;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value))
                    .as("NaN double should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value NaN is not in the specified inclusive range of 0.0 to 10.0");
        }

        @Test
        @DisplayName("Should not throw when double value is in range with message")
        void inclusiveBetween_ShouldNotThrow_WhenDoubleValueIsInRangeWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 5.0;

            // when & then
            thenCode(() -> Validations.inclusiveBetween(start, end, value, "out of range"))
                    .as("In-range double with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with message when double value is out of range")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsOutOfRangeWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = -1.0;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value, "out of range"))
                    .as("Out-of-range double should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should throw with message when double value is above end")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsAboveEndWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = 11.0;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value, "out of range"))
                    .as("Above-range double should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should throw with message when double value is NaN")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenDoubleValueIsNaNWithMessage() {
            // given
            double start = 0.0;
            double end = 10.0;
            double value = Double.NaN;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value, "not a number"))
                    .as("NaN double should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("not a number");
        }

        @Test
        @DisplayName("Should not throw when long value is in range")
        void inclusiveBetween_ShouldNotThrow_WhenLongValueIsInRange() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 5L;

            // when & then
            thenCode(() -> Validations.inclusiveBetween(start, end, value))
                    .as("In-range long should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when long value is below start")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueIsBelowStart() {
            // given
            long start = 0L;
            long end = 10L;
            long value = -1L;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value))
                    .as("Below-range long should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value -1 is not in the specified inclusive range of 0 to 10");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when long value is above end")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueIsAboveEnd() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 11L;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value))
                    .as("Above-range long should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 11 is not in the specified inclusive range of 0 to 10");
        }

        @Test
        @DisplayName("Should not throw when long value is in range with message")
        void inclusiveBetween_ShouldNotThrow_WhenLongValueIsInRangeWithMessage() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 5L;

            // when & then
            thenCode(() -> Validations.inclusiveBetween(start, end, value, "out of range"))
                    .as("In-range long with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with message when long value is out of range")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueIsOutOfRangeWithMessage() {
            // given
            long start = 0L;
            long end = 10L;
            long value = 11L;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value, "out of range"))
                    .as("Out-of-range long should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should throw with message when long value is below start")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenLongValueIsBelowStartWithMessage() {
            // given
            long start = 0L;
            long end = 10L;
            long value = -1L;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value, "out of range"))
                    .as("Below-range long should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("out of range");
        }

        @Test
        @DisplayName("Should not throw when comparable value is in range")
        void inclusiveBetween_ShouldNotThrow_WhenComparableValueIsInRange() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 5;

            // when & then
            thenCode(() -> Validations.inclusiveBetween(start, end, value))
                    .as("In-range comparable should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when comparable value is below start")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenComparableValueIsBelowStart() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 0;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value))
                    .as("Below-range comparable should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 0 is not in the specified inclusive range of 1 to 10");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when comparable value is above end")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenComparableValueIsAboveEnd() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 11;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value))
                    .as("Above-range comparable should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The value 11 is not in the specified inclusive range of 1 to 10");
        }

        @Test
        @DisplayName("Should not throw when comparable value is in range with message")
        void inclusiveBetween_ShouldNotThrow_WhenComparableValueIsInRangeWithMessage() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 5;

            // when & then
            thenCode(() -> Validations.inclusiveBetween(start, end, value, "out of range"))
                    .as("In-range comparable with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should not format the message when comparable value is out of range")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 0;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value, "value %d is out of range"))
                    .as("Out-of-range comparable should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("value %d is out of range");
        }

        @Test
        @DisplayName("Should not format the message when comparable value is above end")
        void inclusiveBetween_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifierAndValueAboveEnd() {
            // given
            Integer start = 1;
            Integer end = 10;
            Integer value = 11;

            // when & then
            thenThrownBy(() -> Validations.inclusiveBetween(start, end, value, "value %d is out of range"))
                    .as("Above-range comparable should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("value %d is out of range");
        }
    }

    @Nested
    class IsAssignableFrom {

        @Test
        @DisplayName("Should not throw when subtype is assignable to supertype")
        void isAssignableFrom_ShouldNotThrow_WhenSubTypeIsAssignable() {
            // given
            Class<?> superType = Number.class;
            Class<?> subType = Integer.class;

            // when & then
            thenCode(() -> Validations.isAssignableFrom(superType, subType))
                    .as("Assignable subtype should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when subtype is not assignable")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenSubTypeIsNotAssignable() {
            // given
            Class<?> superType = Integer.class;
            Class<?> subType = String.class;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType))
                    .as("Non-assignable subtype should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("class java.lang.String is not assignable to class java.lang.Integer");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when subtype is null")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenSubTypeIsNull() {
            // given
            Class<?> superType = Number.class;
            Class<?> subType = null;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType))
                    .as("Null subtype should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("null is not assignable to class java.lang.Number");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when supertype is null")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenSuperTypeIsNull() {
            // given
            Class<?> subType = Integer.class;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(null, subType))
                    .as("Null supertype should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Supertype to check against must not be null");
        }

        @Test
        @DisplayName("Should not throw when subtype is assignable with message")
        void isAssignableFrom_ShouldNotThrow_WhenSubTypeIsAssignableWithMessage() {
            // given
            Class<?> superType = Number.class;
            Class<?> subType = Integer.class;

            // when & then
            thenCode(() -> Validations.isAssignableFrom(superType, subType, "expected"))
                    .as("Assignable subtype with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw default message when message is empty")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenMessageIsEmpty() {
            // given
            Class<?> superType = Integer.class;
            Class<?> subType = String.class;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType, ""))
                    .as("Empty message should yield default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("class java.lang.String is not assignable to class java.lang.Integer");
        }

        @Test
        @DisplayName("Should append default message when message ends with separator")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenMessageEndsWithSeparator() {
            // given
            Class<?> superType = Integer.class;
            Class<?> subType = String.class;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType, "prefix."))
                    .as("Separator message should append default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("prefix. class java.lang.String is not assignable to class java.lang.Integer");
        }

        @Test
        @DisplayName("Should append subtype name when message ends with space")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenMessageEndsWithSpace() {
            // given
            Class<?> superType = Integer.class;
            Class<?> subType = String.class;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType, "prefix "))
                    .as("Space message should append subtype name directly")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("prefix class java.lang.String");
        }

        @Test
        @DisplayName("Should append subtype name with colon when message has no separator")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenMessageHasNoSeparator() {
            // given
            Class<?> superType = Integer.class;
            Class<?> subType = String.class;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType, "prefix"))
                    .as("Plain message should append subtype name after colon")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("prefix: class java.lang.String");
        }

        @Test
        @DisplayName("Should not throw when subtype is assignable with supplier")
        void isAssignableFrom_ShouldNotThrow_WhenSubTypeIsAssignableWithSupplier() {
            // given
            Class<?> superType = Number.class;
            Class<?> subType = Integer.class;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenCode(() -> Validations.isAssignableFrom(superType, subType, supplier))
                    .as("Assignable subtype with supplier should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw supplied exception when subtype is not assignable")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenSubTypeIsNotAssignableWithSupplier() {
            // given
            Class<?> superType = Integer.class;
            Class<?> subType = String.class;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType, supplier))
                    .as("Non-assignable subtype should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when supertype is null with supplier")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenSuperTypeIsNullWithSupplier() {
            // given
            Class<?> subType = Integer.class;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(null, subType, supplier))
                    .as("Null supertype with supplier should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Supertype to check against must not be null");
        }

        @Test
        @DisplayName("Should throw supplied exception when subtype is null")
        void isAssignableFrom_ShouldThrowIllegalArgumentException_WhenSubTypeIsNullWithSupplier() {
            // given
            Class<?> superType = Number.class;
            Class<?> subType = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isAssignableFrom(superType, subType, supplier))
                    .as("Null subtype with supplier should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class IsBlank {

        @Test
        @DisplayName("Should return character sequence when it is null")
        void isBlank_ShouldReturnChars_WhenCharsIsNull() {
            // given
            String chars = null;

            // when
            String result = Validations.isBlank(chars);

            // then
            assertThat(result)
                    .as("Null character sequence should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return character sequence when it is empty")
        void isBlank_ShouldReturnChars_WhenCharsIsEmpty() {
            // given
            String chars = "";

            // when
            String result = Validations.isBlank(chars);

            // then
            assertThat(result)
                    .as("Empty character sequence should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should return character sequence when it is blank")
        void isBlank_ShouldReturnChars_WhenCharsIsBlank() {
            // given
            String chars = "   ";

            // when
            String result = Validations.isBlank(chars);

            // then
            assertThat(result)
                    .as("Blank character sequence should be returned")
                    .isEqualTo("   ");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence has text")
        void isBlank_ShouldThrowIllegalArgumentException_WhenCharsHasText() {
            // given
            String chars = "abc";

            // when & then
            thenThrownBy(() -> Validations.isBlank(chars))
                    .as("Character sequence with text should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The character sequence is not blank");
        }

        @Test
        @DisplayName("Should return character sequence when it is blank with message")
        void isBlank_ShouldReturnChars_WhenCharsIsBlankWithMessage() {
            // given
            String chars = "   ";

            // when
            String result = Validations.isBlank(chars, "must be blank");

            // then
            assertThat(result)
                    .as("Blank character sequence should be returned")
                    .isEqualTo("   ");
        }

        @Test
        @DisplayName("Should not format the message when character sequence has text")
        void isBlank_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            String chars = "abc";

            // when & then
            thenThrownBy(() -> Validations.isBlank(chars, "field %s is not blank"))
                    .as("Character sequence with text should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is not blank");
        }

        @Test
        @DisplayName("Should return character sequence when it is blank with supplier")
        void isBlank_ShouldReturnChars_WhenCharsIsBlankWithSupplier() {
            // given
            String chars = "   ";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = Validations.isBlank(chars, supplier);

            // then
            assertThat(result)
                    .as("Blank character sequence should be returned")
                    .isEqualTo("   ");
        }

        @Test
        @DisplayName("Should return character sequence when it is null with supplier")
        void isBlank_ShouldReturnChars_WhenCharsIsNullWithSupplier() {
            // given
            String chars = null;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = Validations.isBlank(chars, supplier);

            // then
            assertThat(result)
                    .as("Null character sequence should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should throw supplied exception when character sequence has text")
        void isBlank_ShouldThrowIllegalArgumentException_WhenCharsHasTextWithSupplier() {
            // given
            String chars = "abc";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isBlank(chars, supplier))
                    .as("Character sequence with text should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class IsEmpty {

        @Test
        @DisplayName("Should return character sequence when it is null")
        void isEmpty_ShouldReturnChars_WhenCharsIsNull() {
            // given
            String chars = null;

            // when
            String result = Validations.isEmpty(chars);

            // then
            assertThat(result)
                    .as("Null character sequence should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return character sequence when it is empty")
        void isEmpty_ShouldReturnChars_WhenCharsIsEmpty() {
            // given
            String chars = "";

            // when
            String result = Validations.isEmpty(chars);

            // then
            assertThat(result)
                    .as("Empty character sequence should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenCharsIsNotEmpty() {
            // given
            String chars = "abc";

            // when & then
            thenThrownBy(() -> Validations.isEmpty(chars))
                    .as("Non-empty character sequence should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The character sequence is not empty");
        }

        @Test
        @DisplayName("Should return character sequence when it is empty with message")
        void isEmpty_ShouldReturnChars_WhenCharsIsEmptyWithMessage() {
            // given
            String chars = "";

            // when
            String result = Validations.isEmpty(chars, "must be empty");

            // then
            assertThat(result)
                    .as("Empty character sequence should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should not format the message when character sequence is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenCharsMessageIsVerbatim() {
            // given
            String chars = "abc";

            // when & then
            thenThrownBy(() -> Validations.isEmpty(chars, "field %s is not empty"))
                    .as("Non-empty character sequence should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is not empty");
        }

        @Test
        @DisplayName("Should return character sequence when it is null with supplier")
        void isEmpty_ShouldReturnChars_WhenCharsIsNullWithSupplier() {
            // given
            String chars = null;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = Validations.isEmpty(chars, supplier);

            // then
            assertThat(result)
                    .as("Null character sequence should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return character sequence when it is empty with supplier")
        void isEmpty_ShouldReturnChars_WhenCharsIsEmptyWithSupplier() {
            // given
            String chars = "";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = Validations.isEmpty(chars, supplier);

            // then
            assertThat(result)
                    .as("Empty character sequence should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw supplied exception when character sequence is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenCharsIsNotEmptyWithSupplier() {
            // given
            String chars = "abc";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(chars, supplier))
                    .as("Non-empty character sequence should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should return array when it is null")
        void isEmpty_ShouldReturnArray_WhenArrayIsNull() {
            // given
            String[] array = null;

            // when
            String[] result = Validations.isEmpty(array);

            // then
            assertThat(result)
                    .as("Null array should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return array when it is empty")
        void isEmpty_ShouldReturnArray_WhenArrayIsEmpty() {
            // given
            String[] array = new String[0];

            // when
            String[] result = Validations.isEmpty(array);

            // then
            assertThat(result)
                    .as("Empty array should be returned")
                    .isEmpty();
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Should throw IllegalArgumentException when array is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenArrayIsNotEmpty() {
            // given
            String[] array = {"a"};

            // when & then
            thenThrownBy(() -> Validations.isEmpty(array))
                    .as("Non-empty array should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The array is not empty");
        }

        @Test
        @DisplayName("Should return array when it is empty with message")
        void isEmpty_ShouldReturnArray_WhenArrayIsEmptyWithMessage() {
            // given
            String[] array = new String[0];

            // when
            String[] result = Validations.isEmpty(array, "must be empty");

            // then
            assertThat(result)
                    .as("Empty array should be returned")
                    .isEmpty();
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Should not format the message when array is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenArrayMessageIsVerbatim() {
            // given
            String[] array = {"a"};

            // when & then
            thenThrownBy(() -> Validations.isEmpty(array, "field %s is not empty"))
                    .as("Non-empty array should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is not empty");
        }

        @Test
        @DisplayName("Should return array when it is null with supplier")
        void isEmpty_ShouldReturnArray_WhenArrayIsNullWithSupplier() {
            // given
            String[] array = null;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String[] result = Validations.isEmpty(array, supplier);

            // then
            assertThat(result)
                    .as("Null array should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return array when it is empty with supplier")
        void isEmpty_ShouldReturnArray_WhenArrayIsEmptyWithSupplier() {
            // given
            String[] array = new String[0];
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String[] result = Validations.isEmpty(array, supplier);

            // then
            assertThat(result)
                    .as("Empty array should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw supplied exception when array is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenArrayIsNotEmptyWithSupplier() {
            // given
            String[] array = {"a"};
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(array, supplier))
                    .as("Non-empty array should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should return collection when it is null")
        void isEmpty_ShouldReturnCollection_WhenCollectionIsNull() {
            // given
            List<String> collection = null;

            // when
            List<String> result = Validations.isEmpty(collection);

            // then
            assertThat(result)
                    .as("Null collection should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return collection when it is empty")
        void isEmpty_ShouldReturnCollection_WhenCollectionIsEmpty() {
            // given
            List<String> collection = List.of();

            // when
            List<String> result = Validations.isEmpty(collection);

            // then
            assertThat(result)
                    .as("Empty collection should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when collection is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenCollectionIsNotEmpty() {
            // given
            List<String> collection = List.of("a");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(collection))
                    .as("Non-empty collection should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The collection is not empty");
        }

        @Test
        @DisplayName("Should return collection when it is empty with message")
        void isEmpty_ShouldReturnCollection_WhenCollectionIsEmptyWithMessage() {
            // given
            List<String> collection = List.of();

            // when
            List<String> result = Validations.isEmpty(collection, "must be empty");

            // then
            assertThat(result)
                    .as("Empty collection should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should not format the message when collection is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenCollectionMessageIsVerbatim() {
            // given
            List<String> collection = List.of("a");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(collection, "field %s is not empty"))
                    .as("Non-empty collection should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is not empty");
        }

        @Test
        @DisplayName("Should return collection when it is null with supplier")
        void isEmpty_ShouldReturnCollection_WhenCollectionIsNullWithSupplier() {
            // given
            List<String> collection = null;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            List<String> result = Validations.isEmpty(collection, supplier);

            // then
            assertThat(result)
                    .as("Null collection should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return collection when it is empty with supplier")
        void isEmpty_ShouldReturnCollection_WhenCollectionIsEmptyWithSupplier() {
            // given
            List<String> collection = List.of();
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            List<String> result = Validations.isEmpty(collection, supplier);

            // then
            assertThat(result)
                    .as("Empty collection should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw supplied exception when collection is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenCollectionIsNotEmptyWithSupplier() {
            // given
            List<String> collection = List.of("a");
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(collection, supplier))
                    .as("Non-empty collection should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should return map when it is null")
        void isEmpty_ShouldReturnMap_WhenMapIsNull() {
            // given
            Map<String, String> map = null;

            // when
            Map<String, String> result = Validations.isEmpty(map);

            // then
            assertThat(result)
                    .as("Null map should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return map when it is empty")
        void isEmpty_ShouldReturnMap_WhenMapIsEmpty() {
            // given
            Map<String, String> map = Map.of();

            // when
            Map<String, String> result = Validations.isEmpty(map);

            // then
            assertThat(result)
                    .as("Empty map should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when map is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenMapIsNotEmpty() {
            // given
            Map<String, String> map = Map.of("k", "v");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(map))
                    .as("Non-empty map should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated map is not empty");
        }

        @Test
        @DisplayName("Should return map when it is empty with message")
        void isEmpty_ShouldReturnMap_WhenMapIsEmptyWithMessage() {
            // given
            Map<String, String> map = Map.of();

            // when
            Map<String, String> result = Validations.isEmpty(map, "must be empty");

            // then
            assertThat(result)
                    .as("Empty map should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should not format the message when map is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenMapMessageIsVerbatim() {
            // given
            Map<String, String> map = Map.of("k", "v");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(map, "field %s is not empty"))
                    .as("Non-empty map should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is not empty");
        }

        @Test
        @DisplayName("Should return map when it is null with supplier")
        void isEmpty_ShouldReturnMap_WhenMapIsNullWithSupplier() {
            // given
            Map<String, String> map = null;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            Map<String, String> result = Validations.isEmpty(map, supplier);

            // then
            assertThat(result)
                    .as("Null map should be returned")
                    .isNull();
        }

        @Test
        @DisplayName("Should return map when it is empty with supplier")
        void isEmpty_ShouldReturnMap_WhenMapIsEmptyWithSupplier() {
            // given
            Map<String, String> map = Map.of();
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            Map<String, String> result = Validations.isEmpty(map, supplier);

            // then
            assertThat(result)
                    .as("Empty map should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw supplied exception when map is not empty")
        void isEmpty_ShouldThrowIllegalArgumentException_WhenMapIsNotEmptyWithSupplier() {
            // given
            Map<String, String> map = Map.of("k", "v");
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isEmpty(map, supplier))
                    .as("Non-empty map should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @SuppressWarnings("DataFlowIssue")
    @Nested
    class IsFalse {

        @Test
        @DisplayName("Should not throw when expression is false")
        void isFalse_ShouldNotThrow_WhenExpressionIsFalse() {
            // given
            boolean expression = false;

            // when & then
            thenCode(() -> Validations.isFalse(expression))
                    .as("False expression should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when expression is true")
        void isFalse_ShouldThrowIllegalArgumentException_WhenExpressionIsFalse() {
            // given
            boolean expression = true;

            // when & then
            thenThrownBy(() -> Validations.isFalse(expression))
                    .as("True expression should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated expression is true");
        }

        @Test
        @DisplayName("Should not throw when expression is false with message")
        void isFalse_ShouldNotThrow_WhenExpressionIsTrueWithMessage() {
            // given
            boolean expression = false;

            // when & then
            thenCode(() -> Validations.isFalse(expression, "must be ready"))
                    .as("False expression with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with verbatim message when expression is True")
        void isFalse_ShouldThrowIllegalArgumentException_WhenFalseWithMessage() {
            // given
            boolean expression = true;

            // when & then
            thenThrownBy(() -> Validations.isFalse(expression, "must be ready"))
                    .as("True expression should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must be ready");
        }

        @Test
        @DisplayName("Should not format the message when expression is true")
        void isFalse_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            boolean expression = true;

            // when & then
            thenThrownBy(() -> Validations.isFalse(expression, "expression %d is invalid"))
                    .as("True expression should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("expression %d is invalid");
        }

        @Test
        @DisplayName("Should not throw when expression is false with supplier")
        void isFalse_ShouldNotThrow_WhenExpressionIsTrueWithSupplier() {
            // given
            boolean expression = false;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenCode(() -> Validations.isFalse(expression, supplier))
                    .as("False expression with supplier should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with supplied exception when expression is true")
        void isFalse_ShouldThrowIllegalArgumentException_WhenFalseWithSupplier() {
            // given
            boolean expression = true;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isFalse(expression, supplier))
                    .as("True expression should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class IsInstanceOf {

        @Test
        @DisplayName("Should not throw when object is instance of type")
        void isInstanceOf_ShouldNotThrow_WhenObjectIsInstanceOfType() {
            // given
            Object obj = "text";

            // when & then
            thenCode(() -> Validations.isInstanceOf(String.class, obj))
                    .as("Matching instance should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when object is not instance")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenObjectIsNotInstance() {
            // given
            Object obj = "text";

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(Integer.class, obj))
                    .as("Non-matching instance should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Object of class [java.lang.String] must be an instance of class java.lang.Integer");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when object is null")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenObjectIsNull() {
            // given
            Object obj = null;

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(Integer.class, obj))
                    .as("Null object should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Object of class [null] must be an instance of class java.lang.Integer");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when type is null")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenTypeIsNull() {
            // given
            Object obj = "text";

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(null, obj))
                    .as("Null type should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Type to check against must not be null");
        }

        @Test
        @DisplayName("Should not throw when object is instance with message")
        void isInstanceOf_ShouldNotThrow_WhenObjectIsInstanceWithMessage() {
            // given
            Object obj = "text";

            // when & then
            thenCode(() -> Validations.isInstanceOf(String.class, obj, "expected"))
                    .as("Matching instance with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw default message when message is empty")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenMessageIsEmpty() {
            // given
            Object obj = "text";

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(Integer.class, obj, ""))
                    .as("Empty message should yield default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Object of class [java.lang.String] must be an instance of class java.lang.Integer");
        }

        @Test
        @DisplayName("Should append default message when message ends with separator")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenMessageEndsWithSeparator() {
            // given
            Object obj = "text";

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(Integer.class, obj, "prefix:"))
                    .as("Separator message should append default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("prefix: Object of class [java.lang.String] "
                            + "must be an instance of class java.lang.Integer");
        }

        @Test
        @DisplayName("Should append type name when message ends with space")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenMessageEndsWithSpace() {
            // given
            Object obj = "text";

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(Integer.class, obj, "prefix "))
                    .as("Space message should append type name directly")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("prefix java.lang.String");
        }

        @Test
        @DisplayName("Should append type name with colon when message has no separator")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenMessageHasNoSeparator() {
            // given
            Object obj = "text";

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(Integer.class, obj, "prefix"))
                    .as("Plain message should append type name after colon")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("prefix: java.lang.String");
        }

        @Test
        @DisplayName("Should not throw when object is instance with supplier")
        void isInstanceOf_ShouldNotThrow_WhenObjectIsInstanceWithSupplier() {
            // given
            Object obj = "text";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenCode(() -> Validations.isInstanceOf(String.class, obj, supplier))
                    .as("Matching instance with supplier should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw supplied exception when object is not an instance")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenObjectIsNotInstanceWithSupplier() {
            // given
            Object obj = "text";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(Integer.class, obj, supplier))
                    .as("Non-instance object should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when type is null with supplier")
        void isInstanceOf_ShouldThrowIllegalArgumentException_WhenTypeIsNullWithSupplier() {
            // given
            Object obj = "text";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenThrownBy(() -> Validations.isInstanceOf(null, obj, supplier))
                    .as("Null type with supplier should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Type to check against must not be null");
        }
    }

    @Nested
    class IsNull {

        @Test
        @DisplayName("Should not throw when object is null with default message")
        void isNull_ShouldNotThrow_WhenObjectIsNullWithDefaultMessage() {
            // given
            Object object = null;

            // when & then
            thenCode(() -> Validations.isNull(object))
                    .as("Null object should pass with default message")
                    .doesNotThrowAnyException();
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw IllegalArgumentException when object is not null with default message")
        void isNull_ShouldThrowIllegalArgumentException_WhenObjectIsNotNullWithDefaultMessage() {
            // given
            Object object = "present";

            // when & then
            thenThrownBy(() -> Validations.isNull(object))
                    .as("Non-null object should throw with default message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The input value must be null");
        }

        @Test
        @DisplayName("Should not throw when object is null")
        void isNull_ShouldNotThrow_WhenObjectIsNull() {
            // given
            Object object = null;

            // when & then
            thenCode(() -> Validations.isNull(object, "must be null"))
                    .as("Null object should pass")
                    .doesNotThrowAnyException();
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw IllegalArgumentException when object is not null")
        void isNull_ShouldThrowIllegalArgumentException_WhenObjectIsNotNull() {
            // given
            Object object = "present";

            // when & then
            thenThrownBy(() -> Validations.isNull(object, "must be null"))
                    .as("Non-null object should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must be null");
        }

        @Test
        @DisplayName("Should not throw when object is null with supplier")
        void isNull_ShouldNotThrow_WhenObjectIsNullWithSupplier() {
            // given
            Object object = null;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenCode(() -> Validations.isNull(object, supplier))
                    .as("Null object with supplier should pass")
                    .doesNotThrowAnyException();
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw supplied exception when object is not null")
        void isNull_ShouldThrowIllegalArgumentException_WhenObjectIsNotNullWithSupplier() {
            // given
            Object object = "present";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isNull(object, supplier))
                    .as("Non-null object with supplier should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @SuppressWarnings("DataFlowIssue")
    @Nested
    class IsTrue {

        @Test
        @DisplayName("Should not throw when expression is true")
        void isTrue_ShouldNotThrow_WhenExpressionIsTrue() {
            // given
            boolean expression = true;

            // when & then
            thenCode(() -> Validations.isTrue(expression))
                    .as("True expression should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when expression is false")
        void isTrue_ShouldThrowIllegalArgumentException_WhenExpressionIsFalse() {
            // given
            boolean expression = false;

            // when & then
            thenThrownBy(() -> Validations.isTrue(expression))
                    .as("False expression should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated expression is false");
        }

        @Test
        @DisplayName("Should not throw when expression is true with message")
        void isTrue_ShouldNotThrow_WhenExpressionIsTrueWithMessage() {
            // given
            boolean expression = true;

            // when & then
            thenCode(() -> Validations.isTrue(expression, "must be true"))
                    .as("True expression with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with verbatim message when expression is false")
        void isTrue_ShouldThrowIllegalArgumentException_WhenFalseWithMessage() {
            // given
            boolean expression = false;

            // when & then
            thenThrownBy(() -> Validations.isTrue(expression, "must be true"))
                    .as("False expression should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must be true");
        }

        @Test
        @DisplayName("Should not format the message when expression is false")
        void isTrue_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            boolean expression = false;

            // when & then
            thenThrownBy(() -> Validations.isTrue(expression, "value %d is invalid"))
                    .as("False expression should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("value %d is invalid");
        }

        @Test
        @DisplayName("Should not throw when expression is true with supplier")
        void isTrue_ShouldNotThrow_WhenExpressionIsTrueWithSupplier() {
            // given
            boolean expression = true;
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when & then
            thenCode(() -> Validations.isTrue(expression, supplier))
                    .as("True expression with supplier should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with supplied exception when expression is false")
        void isTrue_ShouldThrowIllegalArgumentException_WhenFalseWithSupplier() {
            // given
            boolean expression = false;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.isTrue(expression, supplier))
                    .as("False expression should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class MatchesPattern {

        @Test
        @DisplayName("Should not throw when input matches pattern")
        void matchesPattern_ShouldNotThrow_WhenInputMatchesPattern() {
            // given
            String input = "abc";
            String pattern = "[a-z]+";

            // when & then
            thenCode(() -> Validations.matchesPattern(input, pattern))
                    .as("Matching input should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when input does not match")
        void matchesPattern_ShouldThrowIllegalArgumentException_WhenInputDoesNotMatch() {
            // given
            String input = "123";
            String pattern = "[a-z]+";

            // when & then
            thenThrownBy(() -> Validations.matchesPattern(input, pattern))
                    .as("Non-matching input should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The string 123 does not match the pattern [a-z]+");
        }

        @Test
        @DisplayName("Should not throw when input matches pattern with message")
        void matchesPattern_ShouldNotThrow_WhenInputMatchesPatternWithMessage() {
            // given
            String input = "abc";
            String pattern = "[a-z]+";

            // when & then
            thenCode(() -> Validations.matchesPattern(input, pattern, "must match"))
                    .as("Matching input with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with verbatim message when input does not match")
        void matchesPattern_ShouldThrowIllegalArgumentException_WhenInputDoesNotMatchWithMessage() {
            // given
            String input = "123";
            String pattern = "[a-z]+";

            // when & then
            thenThrownBy(() -> Validations.matchesPattern(input, pattern, "must match"))
                    .as("Non-matching input should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must match");
        }

        @Test
        @DisplayName("Should not format the message when input does not match")
        void matchesPattern_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            String input = "123";
            String pattern = "[a-z]+";

            // when & then
            thenThrownBy(() -> Validations.matchesPattern(input, pattern, "%s must match %s"))
                    .as("Non-matching input should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("%s must match %s");
        }
    }

    @Nested
    class NoNullElements {

        @Test
        @DisplayName("Should return array when it has no null elements")
        void noNullElements_ShouldReturnArray_WhenArrayHasNoNullElements() {
            // given
            String[] array = {"a", "b"};

            // when
            String[] result = Validations.noNullElements(array);

            // then
            assertThat(result)
                    .as("Array without null elements should be returned")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should return empty array when array is empty")
        void noNullElements_ShouldReturnArray_WhenArrayIsEmpty() {
            // given
            String[] array = new String[0];

            // when
            String[] result = Validations.noNullElements(array);

            // then
            assertThat(result)
                    .as("Empty array should be returned")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when array contains null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenArrayContainsNull() {
            // given
            String[] array = {"a", null};

            // when & then
            thenThrownBy(() -> Validations.noNullElements(array))
                    .as("Array with null element should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated array contains null element at index: 1");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when array is null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenArrayIsNull() {
            // given
            String[] array = null;

            // when & then
            thenThrownBy(() -> Validations.noNullElements(array))
                    .as("Null array should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated array contains null element at index: %d");
        }

        @Test
        @DisplayName("Should return array when it has no null elements with message")
        void noNullElements_ShouldReturnArray_WhenArrayHasNoNullElementsWithMessage() {
            // given
            String[] array = {"a", "b"};

            // when
            String[] result = Validations.noNullElements(array, "must not contain null");

            // then
            assertThat(result)
                    .as("Array without null elements should be returned")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should not format the message when array contains null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenArrayMessageIsVerbatim() {
            // given
            String[] array = {"a", null};

            // when & then
            thenThrownBy(() -> Validations.noNullElements(array, "null element in %s at index %d"))
                    .as("Array with null element should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("null element in %s at index %d");
        }

        @Test
        @DisplayName("Should return array when it has no null elements with supplier")
        void noNullElements_ShouldReturnArray_WhenArrayHasNoNullElementsWithSupplier() {
            // given
            String[] array = {"a", "b"};
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String[] result = Validations.noNullElements(array, supplier);

            // then
            assertThat(result)
                    .as("Array without null elements should be returned")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should throw supplied exception when array contains null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenArrayContainsNullWithSupplier() {
            // given
            String[] array = {"a", null};
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.noNullElements(array, supplier))
                    .as("Array with null element should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should return iterable when it has no null elements")
        void noNullElements_ShouldReturnIterable_WhenIterableHasNoNullElements() {
            // given
            List<String> iterable = List.of("a", "b");

            // when
            List<String> result = Validations.noNullElements(iterable);

            // then
            assertThat(result)
                    .as("Iterable without null elements should be returned")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when iterable contains null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenIterableContainsNull() {
            // given
            List<String> iterable = Arrays.asList("a", null);

            // when & then
            thenThrownBy(() -> Validations.noNullElements(iterable))
                    .as("Iterable with null element should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated collection contains null element at index: 1");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when iterable is null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenIterableIsNull() {
            // given
            List<String> iterable = null;

            // when & then
            thenThrownBy(() -> Validations.noNullElements(iterable))
                    .as("Null iterable should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated collection contains null element at index: %d");
        }

        @Test
        @DisplayName("Should return iterable when it has no null elements with message")
        void noNullElements_ShouldReturnIterable_WhenIterableHasNoNullElementsWithMessage() {
            // given
            List<String> iterable = List.of("a", "b");

            // when
            List<String> result = Validations.noNullElements(iterable, "must not contain null");

            // then
            assertThat(result)
                    .as("Iterable without null elements should be returned")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should not format the message when iterable contains null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenIterableMessageIsVerbatim() {
            // given
            List<String> iterable = Arrays.asList("a", null);

            // when & then
            thenThrownBy(() -> Validations.noNullElements(iterable, "null element in %s at index %d"))
                    .as("Iterable with null element should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("null element in %s at index %d");
        }

        @Test
        @DisplayName("Should return iterable when it has no null elements with supplier")
        void noNullElements_ShouldReturnIterable_WhenIterableHasNoNullElementsWithSupplier() {
            // given
            List<String> iterable = List.of("a", "b");
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            List<String> result = Validations.noNullElements(iterable, supplier);

            // then
            assertThat(result)
                    .as("Iterable without null elements should be returned")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should throw supplied exception when iterable contains null")
        void noNullElements_ShouldThrowIllegalArgumentException_WhenIterableContainsNullWithSupplier() {
            // given
            List<String> iterable = Arrays.asList("a", null);
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.noNullElements(iterable, supplier))
                    .as("Iterable with null element should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class NotBlank {

        @Test
        @DisplayName("Should return character sequence when it has text")
        void notBlank_ShouldReturnChars_WhenCharsHasText() {
            // given
            String chars = "abc";

            // when
            String result = Validations.notBlank(chars);

            // then
            assertThat(result)
                    .as("Character sequence with text should be returned")
                    .isEqualTo("abc");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence is null")
        void notBlank_ShouldThrowIllegalArgumentException_WhenCharsIsNull() {
            // given
            String chars = null;

            // when & then
            thenThrownBy(() -> Validations.notBlank(chars))
                    .as("Null character sequence should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated character sequence is blank");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence is empty")
        void notBlank_ShouldThrowIllegalArgumentException_WhenCharsIsEmpty() {
            // given
            String chars = "";

            // when & then
            thenThrownBy(() -> Validations.notBlank(chars))
                    .as("Empty character sequence should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated character sequence is blank");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence is blank")
        void notBlank_ShouldThrowIllegalArgumentException_WhenCharsIsBlank() {
            // given
            String chars = "   ";

            // when & then
            thenThrownBy(() -> Validations.notBlank(chars))
                    .as("Blank character sequence should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated character sequence is blank");
        }

        @Test
        @DisplayName("Should return character sequence with message when it has text")
        void notBlank_ShouldReturnChars_WhenCharsHasTextWithMessage() {
            // given
            String chars = "abc";

            // when
            String result = Validations.notBlank(chars, "must not be blank");

            // then
            assertThat(result)
                    .as("Character sequence with text should be returned")
                    .isEqualTo("abc");
        }

        @Test
        @DisplayName("Should not format the message when character sequence is blank")
        void notBlank_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            String chars = "   ";

            // when & then
            thenThrownBy(() -> Validations.notBlank(chars, "field %s is blank"))
                    .as("Blank character sequence should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is blank");
        }

        @Test
        @DisplayName("Should return character sequence when it has text with supplier")
        void notBlank_ShouldReturnChars_WhenCharsHasTextWithSupplier() {
            // given
            String chars = "abc";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = Validations.notBlank(chars, supplier);

            // then
            assertThat(result)
                    .as("Character sequence with text should be returned")
                    .isEqualTo("abc");
        }

        @Test
        @DisplayName("Should throw supplied exception when character sequence is null")
        void notBlank_ShouldThrowIllegalArgumentException_WhenCharsIsNullWithSupplier() {
            // given
            String chars = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notBlank(chars, supplier))
                    .as("Null character sequence should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when character sequence is blank")
        void notBlank_ShouldThrowIllegalArgumentException_WhenCharsIsBlankWithSupplier() {
            // given
            String chars = "   ";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notBlank(chars, supplier))
                    .as("Blank character sequence should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class NotEmpty {

        @Test
        @DisplayName("Should return character sequence when not empty")
        void notEmpty_ShouldReturnChars_WhenCharsIsNotEmpty() {
            // given
            String chars = "abc";

            // when
            String result = Validations.notEmpty(chars);

            // then
            assertThat(result)
                    .as("Non-empty character sequence should be returned")
                    .isEqualTo("abc");
        }

        @Test
        @DisplayName("Should return character sequence when blank")
        void notEmpty_ShouldReturnChars_WhenCharsIsBlank() {
            // given
            String chars = "   ";

            // when
            String result = Validations.notEmpty(chars);

            // then
            assertThat(result)
                    .as("Blank character sequence is not empty")
                    .isEqualTo("   ");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCharsIsNull() {
            // given
            String chars = null;

            // when & then
            thenThrownBy(() -> Validations.notEmpty(chars))
                    .as("Null character sequence should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated character sequence is empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCharsIsEmpty() {
            // given
            String chars = "";

            // when & then
            thenThrownBy(() -> Validations.notEmpty(chars))
                    .as("Empty character sequence should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated character sequence is empty");
        }

        @Test
        @DisplayName("Should return character sequence with message when not empty")
        void notEmpty_ShouldReturnChars_WhenCharsIsNotEmptyWithMessage() {
            // given
            String chars = "abc";

            // when
            String result = Validations.notEmpty(chars, "must not be empty");

            // then
            assertThat(result)
                    .as("Non-empty character sequence should be returned")
                    .isEqualTo("abc");
        }

        @Test
        @DisplayName("Should throw with message when character sequence is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCharsIsEmptyWithMessage() {
            // given
            String chars = "";

            // when & then
            thenThrownBy(() -> Validations.notEmpty(chars, "must not be empty"))
                    .as("Empty character sequence should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must not be empty");
        }

        @Test
        @DisplayName("Should not format the message when character sequence is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCharsMessageIsVerbatim() {
            // given
            String chars = null;

            // when & then
            thenThrownBy(() -> Validations.notEmpty(chars, "field %s is empty"))
                    .as("Null character sequence should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is empty");
        }

        @Test
        @DisplayName("Should return character sequence when not empty with supplier")
        void notEmpty_ShouldReturnChars_WhenCharsIsNotEmptyWithSupplier() {
            // given
            String chars = "abc";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = Validations.notEmpty(chars, supplier);

            // then
            assertThat(result)
                    .as("Non-empty character sequence should be returned")
                    .isEqualTo("abc");
        }

        @Test
        @DisplayName("Should throw supplied exception when character sequence is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCharsIsNullWithSupplier() {
            // given
            String chars = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(chars, supplier))
                    .as("Null character sequence should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when character sequence is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCharsIsEmptyWithSupplier() {
            // given
            String chars = "";
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(chars, supplier))
                    .as("Empty character sequence should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should return array when not empty")
        void notEmpty_ShouldReturnArray_WhenArrayIsNotEmpty() {
            // given
            String[] array = {"a"};

            // when
            String[] result = Validations.notEmpty(array);

            // then
            assertThat(result)
                    .as("Non-empty array should be returned")
                    .containsExactly("a");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when array is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenArrayIsNull() {
            // given
            String[] array = null;

            // when & then
            thenThrownBy(() -> Validations.notEmpty(array))
                    .as("Null array should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated array is empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when array is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenArrayIsEmpty() {
            // given
            String[] array = new String[0];

            // when & then
            thenThrownBy(() -> Validations.notEmpty(array))
                    .as("Empty array should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated array is empty");
        }

        @Test
        @DisplayName("Should return array with message when not empty")
        void notEmpty_ShouldReturnArray_WhenArrayIsNotEmptyWithMessage() {
            // given
            String[] array = {"a"};

            // when
            String[] result = Validations.notEmpty(array, "must not be empty");

            // then
            assertThat(result)
                    .as("Non-empty array should be returned")
                    .containsExactly("a");
        }

        @Test
        @DisplayName("Should not format the message when array is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenArrayMessageIsVerbatim() {
            // given
            String[] array = new String[0];

            // when & then
            thenThrownBy(() -> Validations.notEmpty(array, "field %s is empty"))
                    .as("Empty array should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is empty");
        }

        @Test
        @DisplayName("Should return array when not empty with supplier")
        void notEmpty_ShouldReturnArray_WhenArrayIsNotEmptyWithSupplier() {
            // given
            String[] array = {"a"};
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String[] result = Validations.notEmpty(array, supplier);

            // then
            assertThat(result)
                    .as("Non-empty array should be returned")
                    .containsExactly("a");
        }

        @Test
        @DisplayName("Should throw supplied exception when array is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenArrayIsNullWithSupplier() {
            // given
            String[] array = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(array, supplier))
                    .as("Null array should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when array is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenArrayIsEmptyWithSupplier() {
            // given
            String[] array = new String[0];
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(array, supplier))
                    .as("Empty array should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should return collection when not empty")
        void notEmpty_ShouldReturnCollection_WhenCollectionIsNotEmpty() {
            // given
            List<String> collection = List.of("a");

            // when
            List<String> result = Validations.notEmpty(collection);

            // then
            assertThat(result)
                    .as("Non-empty collection should be returned")
                    .containsExactly("a");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when collection is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCollectionIsNull() {
            // given
            List<String> collection = null;

            // when & then
            thenThrownBy(() -> Validations.notEmpty(collection))
                    .as("Null collection should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated collection is empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when collection is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCollectionIsEmpty() {
            // given
            List<String> collection = List.of();

            // when & then
            thenThrownBy(() -> Validations.notEmpty(collection))
                    .as("Empty collection should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated collection is empty");
        }

        @Test
        @DisplayName("Should return collection with message when not empty")
        void notEmpty_ShouldReturnCollection_WhenCollectionIsNotEmptyWithMessage() {
            // given
            List<String> collection = List.of("a");

            // when
            List<String> result = Validations.notEmpty(collection, "must not be empty");

            // then
            assertThat(result)
                    .as("Non-empty collection should be returned")
                    .containsExactly("a");
        }

        @Test
        @DisplayName("Should not format the message when collection is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCollectionMessageIsVerbatim() {
            // given
            List<String> collection = List.of();

            // when & then
            thenThrownBy(() -> Validations.notEmpty(collection, "field %s is empty"))
                    .as("Empty collection should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is empty");
        }

        @Test
        @DisplayName("Should return collection when not empty with supplier")
        void notEmpty_ShouldReturnCollection_WhenCollectionIsNotEmptyWithSupplier() {
            // given
            List<String> collection = List.of("a");
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            List<String> result = Validations.notEmpty(collection, supplier);

            // then
            assertThat(result)
                    .as("Non-empty collection should be returned")
                    .containsExactly("a");
        }

        @Test
        @DisplayName("Should throw supplied exception when collection is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCollectionIsNullWithSupplier() {
            // given
            List<String> collection = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(collection, supplier))
                    .as("Null collection should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when collection is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenCollectionIsEmptyWithSupplier() {
            // given
            List<String> collection = List.of();
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(collection, supplier))
                    .as("Empty collection should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should return map when not empty")
        void notEmpty_ShouldReturnMap_WhenMapIsNotEmpty() {
            // given
            Map<String, String> map = Map.of("k", "v");

            // when
            Map<String, String> result = Validations.notEmpty(map);

            // then
            assertThat(result)
                    .as("Non-empty map should be returned")
                    .containsEntry("k", "v");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when map is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenMapIsNull() {
            // given
            Map<String, String> map = null;

            // when & then
            thenThrownBy(() -> Validations.notEmpty(map))
                    .as("Null map should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated map is empty");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when map is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenMapIsEmpty() {
            // given
            Map<String, String> map = Map.of();

            // when & then
            thenThrownBy(() -> Validations.notEmpty(map))
                    .as("Empty map should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated map is empty");
        }

        @Test
        @DisplayName("Should return map with message when not empty")
        void notEmpty_ShouldReturnMap_WhenMapIsNotEmptyWithMessage() {
            // given
            Map<String, String> map = Map.of("k", "v");

            // when
            Map<String, String> result = Validations.notEmpty(map, "must not be empty");

            // then
            assertThat(result)
                    .as("Non-empty map should be returned")
                    .containsEntry("k", "v");
        }

        @Test
        @DisplayName("Should not format the message when map is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenMapMessageIsVerbatim() {
            // given
            Map<String, String> map = Map.of();

            // when & then
            thenThrownBy(() -> Validations.notEmpty(map, "field %s is empty"))
                    .as("Empty map should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is empty");
        }

        @Test
        @DisplayName("Should return map when not empty with supplier")
        void notEmpty_ShouldReturnMap_WhenMapIsNotEmptyWithSupplier() {
            // given
            Map<String, String> map = Map.of("k", "v");
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            Map<String, String> result = Validations.notEmpty(map, supplier);

            // then
            assertThat(result)
                    .as("Non-empty map should be returned")
                    .containsEntry("k", "v");
        }

        @Test
        @DisplayName("Should throw supplied exception when map is null")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenMapIsNullWithSupplier() {
            // given
            Map<String, String> map = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(map, supplier))
                    .as("Null map should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }

        @Test
        @DisplayName("Should throw supplied exception when map is empty")
        void notEmpty_ShouldThrowIllegalArgumentException_WhenMapIsEmptyWithSupplier() {
            // given
            Map<String, String> map = Map.of();
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notEmpty(map, supplier))
                    .as("Empty map should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class NotNaN {

        @Test
        @DisplayName("Should not throw when value is not NaN")
        void notNaN_ShouldNotThrow_WhenValueIsNotNaN() {
            // given
            double value = 1.0;

            // when & then
            thenCode(() -> Validations.notNaN(value))
                    .as("Numeric value should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when value is NaN")
        void notNaN_ShouldThrowIllegalArgumentException_WhenValueIsNaN() {
            // given
            double value = Double.NaN;

            // when & then
            thenThrownBy(() -> Validations.notNaN(value))
                    .as("NaN value should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The validated value is not a number");
        }

        @Test
        @DisplayName("Should not throw when value is not NaN with message")
        void notNaN_ShouldNotThrow_WhenValueIsNotNaNWithMessage() {
            // given
            double value = 1.0;

            // when & then
            thenCode(() -> Validations.notNaN(value, "must be a number"))
                    .as("Numeric value with message should pass")
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should throw with message when value is NaN")
        void notNaN_ShouldThrowIllegalArgumentException_WhenValueIsNaNWithMessage() {
            // given
            double value = Double.NaN;

            // when & then
            thenThrownBy(() -> Validations.notNaN(value, "must be a number"))
                    .as("NaN value should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must be a number");
        }

        @Test
        @DisplayName("Should not format the message when value is NaN")
        void notNaN_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            double value = Double.NaN;

            // when & then
            thenThrownBy(() -> Validations.notNaN(value, "field %s is not a number"))
                    .as("NaN value should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("field %s is not a number");
        }
    }

    @Nested
    class NotNull {

        @Test
        @DisplayName("Should return object when not null")
        void notNull_ShouldReturnObject_WhenObjectIsNotNull() {
            // given
            String object = "present";

            // when
            String result = Validations.notNull(object);

            // then
            assertThat(result)
                    .as("Non-null object should be returned")
                    .isEqualTo("present");
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw IllegalArgumentException when object is null")
        void notNull_ShouldThrowIllegalArgumentException_WhenObjectIsNull() {
            // given
            String object = null;

            // when & then
            thenThrownBy(() -> Validations.notNull(object))
                    .as("Null object should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The input value cannot be null");
        }

        @Test
        @DisplayName("Should return object when not null with message")
        void notNull_ShouldReturnObject_WhenObjectIsNotNullWithMessage() {
            // given
            String object = "present";

            // when
            String result = Validations.notNull(object, "must not be null");

            // then
            assertThat(result)
                    .as("Non-null object should be returned")
                    .isEqualTo("present");
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw with verbatim message when object is null")
        void notNull_ShouldThrowIllegalArgumentException_WhenObjectIsNullWithMessage() {
            // given
            String object = null;

            // when & then
            thenThrownBy(() -> Validations.notNull(object, "must not be null"))
                    .as("Null object should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("must not be null");
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should not format the message when object is null")
        void notNull_ShouldThrowIllegalArgumentException_WhenMessageContainsFormatSpecifier() {
            // given
            String object = null;

            // when & then
            thenThrownBy(() -> Validations.notNull(object, "name of %s is required"))
                    .as("Null object should use message verbatim")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("name of %s is required");
        }

        @Test
        @DisplayName("Should return object when not null with supplier")
        void notNull_ShouldReturnObject_WhenObjectIsNotNullWithSupplier() {
            // given
            String object = "present";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = Validations.notNull(object, supplier);

            // then
            assertThat(result)
                    .as("Non-null object should be returned")
                    .isEqualTo("present");
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw supplied exception when object is null")
        void notNull_ShouldThrowIllegalArgumentException_WhenObjectIsNullWithSupplier() {
            // given
            String object = null;
            Supplier<RuntimeException> supplier = () -> new IllegalArgumentException("supplied");

            // when & then
            thenThrownBy(() -> Validations.notNull(object, supplier))
                    .as("Null object should throw supplied exception")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("supplied");
        }
    }

    @Nested
    class ValidIndex {

        @Test
        @DisplayName("Should return character sequence when index is valid")
        void validIndex_ShouldReturnChars_WhenIndexIsValid() {
            // given
            String chars = "abc";

            // when
            String result = Validations.validIndex(chars, 1);

            // then
            assertThat(result)
                    .as("Valid index should return character sequence")
                    .isEqualTo("abc");
        }

        @Test
        @DisplayName("Should throw IndexOutOfBoundsException when index is negative")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenIndexIsNegative() {
            // given
            String chars = "abc";

            // when & then
            thenThrownBy(() -> Validations.validIndex(chars, -1))
                    .as("Negative index should throw")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("The validated character sequence index is invalid: -1");
        }

        @Test
        @DisplayName("Should throw IndexOutOfBoundsException when index is too large")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenIndexIsTooLarge() {
            // given
            String chars = "abc";

            // when & then
            thenThrownBy(() -> Validations.validIndex(chars, 3))
                    .as("Out of range index should throw")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("The validated character sequence index is invalid: 3");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when character sequence is null")
        void validIndex_ShouldThrowIllegalArgumentException_WhenCharsIsNull() {
            // given
            String chars = null;

            // when & then
            thenThrownBy(() -> Validations.validIndex(chars, 0))
                    .as("Null character sequence should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The character sequence cannot be null");
        }

        @Test
        @DisplayName("Should not format the message when index is invalid")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenCharsMessageIsVerbatim() {
            // given
            String chars = "abc";

            // when & then
            thenThrownBy(() -> Validations.validIndex(chars, 5, "index %d is invalid"))
                    .as("Invalid index should use message verbatim")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("index %d is invalid");
        }

        @Test
        @DisplayName("Should return array when index is valid")
        void validIndex_ShouldReturnArray_WhenIndexIsValid() {
            // given
            String[] array = {"a", "b"};

            // when
            String[] result = Validations.validIndex(array, 1);

            // then
            assertThat(result)
                    .as("Valid index should return array")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should throw IndexOutOfBoundsException when array index is negative")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenArrayIndexIsNegative() {
            // given
            String[] array = {"a", "b"};

            // when & then
            thenThrownBy(() -> Validations.validIndex(array, -1))
                    .as("Negative array index should throw")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("The validated array index is invalid: -1");
        }

        @Test
        @DisplayName("Should throw IndexOutOfBoundsException when array index is too large")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenArrayIndexIsTooLarge() {
            // given
            String[] array = {"a", "b"};

            // when & then
            thenThrownBy(() -> Validations.validIndex(array, 2))
                    .as("Out of range array index should throw")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("The validated array index is invalid: 2");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when array is null")
        void validIndex_ShouldThrowIllegalArgumentException_WhenArrayIsNull() {
            // given
            String[] array = null;

            // when & then
            thenThrownBy(() -> Validations.validIndex(array, 0))
                    .as("Null array should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The array cannot be null");
        }

        @Test
        @DisplayName("Should not format the message when array index is invalid")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenArrayMessageIsVerbatim() {
            // given
            String[] array = {"a", "b"};

            // when & then
            thenThrownBy(() -> Validations.validIndex(array, 5, "index %d is invalid"))
                    .as("Invalid array index should use message verbatim")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("index %d is invalid");
        }

        @Test
        @DisplayName("Should return collection when index is valid")
        void validIndex_ShouldReturnCollection_WhenIndexIsValid() {
            // given
            List<String> collection = List.of("a", "b");

            // when
            List<String> result = Validations.validIndex(collection, 1);

            // then
            assertThat(result)
                    .as("Valid index should return collection")
                    .containsExactly("a", "b");
        }

        @Test
        @DisplayName("Should throw IndexOutOfBoundsException when collection index is negative")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenCollectionIndexIsNegative() {
            // given
            List<String> collection = List.of("a", "b");

            // when & then
            thenThrownBy(() -> Validations.validIndex(collection, -1))
                    .as("Negative collection index should throw")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("The validated collection index is invalid: -1");
        }

        @Test
        @DisplayName("Should throw IndexOutOfBoundsException when collection index is too large")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenCollectionIndexIsTooLarge() {
            // given
            List<String> collection = List.of("a", "b");

            // when & then
            thenThrownBy(() -> Validations.validIndex(collection, 2))
                    .as("Out of range collection index should throw")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("The validated collection index is invalid: 2");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when collection is null")
        void validIndex_ShouldThrowIllegalArgumentException_WhenCollectionIsNull() {
            // given
            List<String> collection = null;

            // when & then
            thenThrownBy(() -> Validations.validIndex(collection, 0))
                    .as("Null collection should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("The collection cannot be null");
        }

        @Test
        @DisplayName("Should not format the message when collection index is invalid")
        void validIndex_ShouldThrowIndexOutOfBoundsException_WhenCollectionMessageIsVerbatim() {
            // given
            List<String> collection = List.of("a", "b");

            // when & then
            thenThrownBy(() -> Validations.validIndex(collection, 5, "index %d is invalid"))
                    .as("Invalid collection index should use message verbatim")
                    .isInstanceOf(IndexOutOfBoundsException.class)
                    .hasMessage("index %d is invalid");
        }
    }

    // -------------------------------------------------------------------------
    // Helpers and test doubles
    // -------------------------------------------------------------------------
}
