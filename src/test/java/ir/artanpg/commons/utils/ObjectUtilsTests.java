package ir.artanpg.commons.utils;

import lombok.SneakyThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.assertj.core.api.BDDAssertions.assertThat;
import static org.assertj.core.api.BDDAssertions.thenThrownBy;

/**
 * Unit tests for {@link ObjectUtils}.
 *
 * @author Mohammad Yazdian
 */
class ObjectUtilsTests {

    @Nested
    class ConstructorTests {

        @SneakyThrows
        @Test
        @DisplayName("Should throw UnsupportedOperationException when instantiated")
        void constructor_ShouldThrowUnsupportedOperationException_WhenInvokedReflectively() {
            // given
            Constructor<ObjectUtils> constructor = ObjectUtils.class.getDeclaredConstructor();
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
    class Cast {

        @Test
        @DisplayName("Should return null when object is null")
        void cast_ShouldReturnNull_WhenObjectIsNull() {
            // given
            Object obj = null;
            Class<String> type = String.class;

            // when
            String result = ObjectUtils.cast(obj, type);

            // then
            assertThat(result)
                    .as("Null object should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should return null when object is not instance of type")
        void cast_ShouldReturnNull_WhenObjectIsNotInstanceOfType() {
            // given
            Object obj = 42;
            Class<String> type = String.class;

            // when
            String result = ObjectUtils.cast(obj, type);

            // then
            assertThat(result)
                    .as("Non-matching type should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should return casted object when instance matches")
        void cast_ShouldReturnCastedObject_WhenInstanceMatches() {
            // given
            Object obj = "hello";
            Class<String> type = String.class;

            // when
            String result = ObjectUtils.cast(obj, type);

            // then
            assertThat(result)
                    .as("Matching type should return the object")
                    .isEqualTo("hello");
        }

        @Test
        @DisplayName("Should throw NullPointerException when type is null")
        void cast_ShouldThrowNullPointerException_WhenTypeIsNull() {
            // given
            Object obj = "test";

            // when & then
            thenThrownBy(() -> ObjectUtils.cast(obj, null))
                    .as("Null type should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The type cannot be null");
        }
    }

    @Nested
    class Compare {

        @Test
        @DisplayName("Should return zero when both values are null")
        void compare_ShouldReturnZero_WhenBothValuesAreNull() {
            // given
            String v1 = null;
            String v2 = null;

            // when
            int result = ObjectUtils.compare(v1, v2);

            // then
            assertThat(result)
                    .as("Both null should compare equal")
                    .isZero();
        }

        @Test
        @DisplayName("Should return negative when first is null")
        void compare_ShouldReturnNegative_WhenFirstIsNull() {
            // given
            String v1 = null;
            String v2 = "b";

            // when
            int result = ObjectUtils.compare(v1, v2);

            // then
            assertThat(result)
                    .as("Null first should be less")
                    .isNegative();
        }

        @Test
        @DisplayName("Should return positive when second is null")
        void compare_ShouldReturnPositive_WhenSecondIsNull() {
            // given
            String v1 = "a";
            String v2 = null;

            // when
            int result = ObjectUtils.compare(v1, v2);

            // then
            assertThat(result)
                    .as("Null second should be greater")
                    .isPositive();
        }

        @Test
        @DisplayName("Should return zero when values are equal")
        void compare_ShouldReturnZero_WhenValuesAreEqual() {
            // given
            String v1 = "abc";
            String v2 = "abc";

            // when
            int result = ObjectUtils.compare(v1, v2);

            // then
            assertThat(result)
                    .as("Equal values should return zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should return negative when first is less")
        void compare_ShouldReturnNegative_WhenFirstIsLess() {
            // given
            String v1 = "a";
            String v2 = "b";

            // when
            int result = ObjectUtils.compare(v1, v2);

            // then
            assertThat(result)
                    .as("First less should return negative")
                    .isNegative();
        }

        @Test
        @DisplayName("Should return positive when first is greater")
        void compare_ShouldReturnPositive_WhenFirstIsGreater() {
            // given
            String v1 = "b";
            String v2 = "a";

            // when
            int result = ObjectUtils.compare(v1, v2);

            // then
            assertThat(result)
                    .as("First greater should return positive")
                    .isPositive();
        }
    }

    @Nested
    class DefaultIfNull {

        @Test
        @DisplayName("Should return value when not null")
        void defaultIfNull_ShouldReturnValue_WhenValueIsNotNull() {
            // given
            String value = "present";
            String defaultValue = "default";

            // when
            String result = ObjectUtils.defaultIfNull(value, defaultValue);

            // then
            assertThat(result)
                    .as("Non-null value should be returned")
                    .isEqualTo("present");
        }

        @Test
        @DisplayName("Should return default when value is null")
        void defaultIfNull_ShouldReturnDefault_WhenValueIsNull() {
            // given
            String value = null;
            String defaultValue = "default";

            // when
            String result = ObjectUtils.defaultIfNull(value, defaultValue);

            // then
            assertThat(result)
                    .as("Null value should yield default")
                    .isEqualTo("default");
        }

        @Test
        @DisplayName("Should return value when not null for supplier overload")
        void defaultIfNull_ShouldReturnValue_WhenValueIsNotNullForSupplier() {
            // given
            String value = "present";
            Supplier<String> supplier = () -> "fromSupplier";

            // when
            String result = ObjectUtils.defaultIfNull(value, supplier);

            // then
            assertThat(result)
                    .as("Non-null value should ignore supplier")
                    .isEqualTo("present");
        }

        @Test
        @DisplayName("Should return null when value and supplier are null")
        void defaultIfNull_ShouldReturnNull_WhenValueAndSupplierAreNull() {
            // given
            String value = null;
            Supplier<String> supplier = null;

            // when
            String result = ObjectUtils.defaultIfNull(value, supplier);

            // then
            assertThat(result)
                    .as("Null supplier should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should return supplier result when value is null")
        void defaultIfNull_ShouldReturnSupplierResult_WhenValueIsNull() {
            // given
            String value = null;
            Supplier<String> supplier = () -> "fromSupplier";

            // when
            String result = ObjectUtils.defaultIfNull(value, supplier);

            // then
            assertThat(result)
                    .as("Supplier should provide default")
                    .isEqualTo("fromSupplier");
        }
    }

    @Nested
    class Equals {

        @SuppressWarnings("UnnecessaryLocalVariable")
        @Test
        @DisplayName("Should return true when both are same instance")
        void equals_ShouldReturnTrue_WhenBothAreSameInstance() {
            // given
            Object a = "same";
            Object b = a;

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Same instance should be equal")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return true when both are null")
        void equals_ShouldReturnTrue_WhenBothAreNull() {
            // given
            Object a = null;
            Object b = null;

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Both null should be equal")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when one is null")
        void equals_ShouldReturnFalse_WhenOneIsNull() {
            // given
            Object a = "a";
            Object b = null;

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("One null should not be equal")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when second is null")
        void equals_ShouldReturnFalse_WhenSecondIsNull() {
            // given
            Object a = null;
            Object b = "b";

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Second null should not be equal")
                    .isFalse();
        }

        @SuppressWarnings("StringOperationCanBeSimplified")
        @Test
        @DisplayName("Should return true when objects are equal")
        void equals_ShouldReturnTrue_WhenObjectsAreEqual() {
            // given
            Object a = "abc";
            Object b = new String("abc");

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Equal content should match")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return true for equal object arrays")
        void equals_ShouldReturnTrue_WhenObjectArraysAreDeepEqual() {
            // given
            Object[] a = {"a", "b"};
            Object[] b = {"a", "b"};

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Deep equal arrays should match")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return true for equal primitive arrays")
        void equals_ShouldReturnTrue_WhenPrimitiveArraysAreEqual() {
            // given
            int[] a = {1, 2, 3};
            int[] b = {1, 2, 3};

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Equal primitive arrays should match")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when objects are not equal and not arrays")
        void equals_ShouldReturnFalse_WhenObjectsAreNotEqualAndNotArrays() {
            // given
            Object a = "abc";
            Object b = "xyz";

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Non-equal non-array objects should return false")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true for all primitive array types when equal")
        void equals_ShouldReturnTrue_WhenAllPrimitiveArrayTypesAreEqual() {
            // given
            boolean[] boolA = {true, false};
            boolean[] boolB = {true, false};
            byte[] byteA = {1, 2};
            byte[] byteB = {1, 2};
            char[] charA = {'a', 'b'};
            char[] charB = {'a', 'b'};
            short[] shortA = {1, 2};
            short[] shortB = {1, 2};
            int[] intA = {1, 2};
            int[] intB = {1, 2};
            long[] longA = {1L, 2L};
            long[] longB = {1L, 2L};
            float[] floatA = {1.0f, 2.0f};
            float[] floatB = {1.0f, 2.0f};
            double[] doubleA = {1.0, 2.0};
            double[] doubleB = {1.0, 2.0};

            // when & then
            assertThat(ObjectUtils.equals(boolA, boolB))
                    .as("boolean arrays equal")
                    .isTrue();
            assertThat(ObjectUtils.equals(byteA, byteB))
                    .as("byte arrays equal")
                    .isTrue();
            assertThat(ObjectUtils.equals(charA, charB))
                    .as("char arrays equal")
                    .isTrue();
            assertThat(ObjectUtils.equals(shortA, shortB))
                    .as("short arrays equal")
                    .isTrue();
            assertThat(ObjectUtils.equals(intA, intB))
                    .as("int arrays equal")
                    .isTrue();
            assertThat(ObjectUtils.equals(longA, longB))
                    .as("long arrays equal")
                    .isTrue();
            assertThat(ObjectUtils.equals(floatA, floatB))
                    .as("float arrays equal")
                    .isTrue();
            assertThat(ObjectUtils.equals(doubleA, doubleB))
                    .as("double arrays equal")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false for all primitive array types when not equal")
        void equals_ShouldReturnFalse_WhenAllPrimitiveArrayTypesAreNotEqual() {
            // given
            boolean[] boolA = {true, false};
            boolean[] boolB = {false, true};
            byte[] byteA = {1, 2};
            byte[] byteB = {2, 3};
            char[] charA = {'a', 'b'};
            char[] charB = {'b', 'c'};
            short[] shortA = {1, 2};
            short[] shortB = {2, 3};
            int[] intA = {1, 2};
            int[] intB = {2, 3};
            long[] longA = {1L, 2L};
            long[] longB = {2L, 3L};
            float[] floatA = {1.0f, 2.0f};
            float[] floatB = {2.0f, 3.0f};
            double[] doubleA = {1.0, 2.0};
            double[] doubleB = {2.0, 3.0};

            // when & then
            assertThat(ObjectUtils.equals(boolA, boolB))
                    .as("boolean arrays not equal")
                    .isFalse();
            assertThat(ObjectUtils.equals(byteA, byteB))
                    .as("byte arrays not equal")
                    .isFalse();
            assertThat(ObjectUtils.equals(charA, charB))
                    .as("char arrays not equal")
                    .isFalse();
            assertThat(ObjectUtils.equals(shortA, shortB))
                    .as("short arrays not equal")
                    .isFalse();
            assertThat(ObjectUtils.equals(intA, intB))
                    .as("int arrays not equal")
                    .isFalse();
            assertThat(ObjectUtils.equals(longA, longB))
                    .as("long arrays not equal")
                    .isFalse();
            assertThat(ObjectUtils.equals(floatA, floatB))
                    .as("float arrays not equal")
                    .isFalse();
            assertThat(ObjectUtils.equals(doubleA, doubleB))
                    .as("double arrays not equal")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false for object arrays that are not deeply equal")
        void equals_ShouldReturnFalse_WhenObjectArraysAreNotDeeplyEqual() {
            // given
            Object[] a = {"a", "b"};
            Object[] b = {"a", "c"};

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Deep non-equal arrays should not match")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false for object arrays with different lengths")
        void equals_ShouldReturnFalse_WhenObjectArraysHaveDifferentLengths() {
            // given
            Object[] a = {"a", "b"};
            Object[] b = {"a"};

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Arrays with different lengths should not match")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when primitive array types differ")
        void equals_ShouldReturnFalse_WhenPrimitiveArrayTypesDiffer() {
            // given
            int[] a = {1, 2};
            long[] b = {1L, 2L};

            // when & then
            assertThat(ObjectUtils.equals(a, b))
                    .as("Different primitive array types should not match")
                    .isFalse();
            assertThat(ObjectUtils.equals(b, a))
                    .as("Different primitive array types should not match in reverse")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when primitive array is compared to a non-array")
        void equals_ShouldReturnFalse_WhenPrimitiveArrayComparedToNonArray() {
            // given
            int[] array = {1, 2};
            String notArray = "not an array";

            // when & then
            assertThat(ObjectUtils.equals(array, notArray))
                    .as("Primitive array should not equal a non-array")
                    .isFalse();
            assertThat(ObjectUtils.equals(notArray, array))
                    .as("A non-array should not equal a primitive array")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when object array is compared to a non-array")
        void equals_ShouldReturnFalse_WhenObjectArrayComparedToNonArray() {
            // given
            Object[] array = {"a", "b"};
            String notArray = "not an array";

            // when & then
            assertThat(ObjectUtils.equals(array, notArray))
                    .as("Object array should not equal a non-array")
                    .isFalse();
            assertThat(ObjectUtils.equals(notArray, array))
                    .as("A non-array should not equal an object array")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when object array is compared to a primitive array")
        void equals_ShouldReturnFalse_WhenObjectArrayComparedToPrimitiveArray() {
            // given
            Object[] objectArray = {1, 2};
            int[] primitiveArray = {1, 2};

            // when & then
            assertThat(ObjectUtils.equals(objectArray, primitiveArray))
                    .as("Object array should not equal a primitive array")
                    .isFalse();
            assertThat(ObjectUtils.equals(primitiveArray, objectArray))
                    .as("Primitive array should not equal an object array")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return true when reference array types are compatible")
        void equals_ShouldReturnTrue_WhenReferenceArrayTypesAreCompatible() {
            // given
            String[] a = {"a", "b"};
            Object[] b = {"a", "b"};

            // when
            boolean result = ObjectUtils.equals(a, b);

            // then
            assertThat(result)
                    .as("Covariant reference arrays with equal contents should match")
                    .isTrue();
        }
    }

    @Nested
    class FindCause {

        @Test
        @DisplayName("Should return null when throwable is null")
        void findCause_ShouldReturnNull_WhenThrowableIsNull() {
            // given
            Throwable throwable = null;
            Class<IOException> type = IOException.class;

            // when
            IOException result = ObjectUtils.findCause(throwable, type);

            // then
            assertThat(result)
                    .as("Null throwable should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should return matching cause")
        void findCause_ShouldReturnMatchingCause_WhenFound() {
            // given
            IOException cause = new IOException("io");
            RuntimeException wrapper = new RuntimeException(cause);

            // when
            IOException result = ObjectUtils.findCause(wrapper, IOException.class);

            // then
            assertThat(result)
                    .as("Matching cause should be found")
                    .isSameAs(cause);
        }

        @Test
        @DisplayName("Should return null when no matching cause")
        void findCause_ShouldReturnNull_WhenNoMatch() {
            // given
            RuntimeException ex = new RuntimeException("runtime");

            // when
            IOException result = ObjectUtils.findCause(ex, IOException.class);

            // then
            assertThat(result)
                    .as("No match should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should throw NullPointerException when type is null")
        void findCause_ShouldThrowNullPointerException_WhenTypeIsNull() {
            // given
            Throwable throwable = new RuntimeException();

            // when & then
            thenThrownBy(() -> ObjectUtils.findCause(throwable, null))
                    .as("Null type should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The type cannot be null");
        }
    }

    @Nested
    class GetCauseChain {

        @Test
        @DisplayName("Should return empty list when throwable is null")
        void getCauseChain_ShouldReturnEmptyList_WhenThrowableIsNull() {
            // given
            Throwable throwable = null;

            // when
            List<Throwable> result = ObjectUtils.getCauseChain(throwable);

            // then
            assertThat(result)
                    .as("Null should yield empty list")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should return chain including self")
        void getCauseChain_ShouldReturnChain_WhenCausesExist() {
            // given
            IOException root = new IOException("root");
            RuntimeException mid = new RuntimeException(root);
            Exception top = new Exception(mid);

            // when
            List<Throwable> result = ObjectUtils.getCauseChain(top);

            // then
            assertThat(result)
                    .as("Chain should contain all causes")
                    .containsExactly(top, mid, root);
        }

        @Test
        @DisplayName("Should stop on cyclic chain")
        void getCauseChain_ShouldStopOnCycle_WhenCyclic() {
            // given
            RuntimeException a = new RuntimeException();
            RuntimeException b = new RuntimeException(a);
            a.initCause(b);

            // when
            List<Throwable> result = ObjectUtils.getCauseChain(a);

            // then
            assertThat(result)
                    .as("Cycle should be handled without infinite loop")
                    .hasSize(2);
        }
    }

    @Nested
    class GetRootCause {

        @Test
        @DisplayName("Should return null when throwable is null")
        void getRootCause_ShouldReturnNull_WhenThrowableIsNull() {
            // given
            Throwable throwable = null;

            // when
            Throwable result = ObjectUtils.getRootCause(throwable);

            // then
            assertThat(result)
                    .as("Null should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should return self when no cause")
        void getRootCause_ShouldReturnSelf_WhenNoCause() {
            // given
            RuntimeException ex = new RuntimeException("solo");

            // when
            Throwable result = ObjectUtils.getRootCause(ex);

            // then
            assertThat(result)
                    .as("No cause should return self")
                    .isSameAs(ex);
        }

        @Test
        @DisplayName("Should return last cause")
        void getRootCause_ShouldReturnLast_WhenCausesExist() {
            // given
            IOException root = new IOException("root");
            RuntimeException top = new RuntimeException(root);

            // when
            Throwable result = ObjectUtils.getRootCause(top);

            // then
            assertThat(result)
                    .as("Should return root cause")
                    .isSameAs(root);
        }
    }

    @Nested
    class GetStackTraceAsString {

        @Test
        @DisplayName("Should return empty string when throwable is null")
        void getStackTraceAsString_ShouldReturnEmpty_WhenThrowableIsNull() {
            // given
            Throwable throwable = null;

            // when
            String result = ObjectUtils.getStackTraceAsString(throwable);

            // then
            assertThat(result)
                    .as("Null should yield empty string")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should return stack trace string")
        void getStackTraceAsString_ShouldReturnTrace_WhenThrowablePresent() {
            // given
            RuntimeException ex = new RuntimeException("test");

            // when
            String result = ObjectUtils.getStackTraceAsString(ex);

            // then
            assertThat(result)
                    .as("Should contain exception message")
                    .contains("test")
                    .contains("RuntimeException");
        }
    }

    @Nested
    class HashCode {

        @Test
        @DisplayName("Should return zero when object is null")
        void hashCode_ShouldReturnZero_WhenObjectIsNull() {
            // given
            Object obj = null;

            // when
            int result = ObjectUtils.hashCode(obj);

            // then
            assertThat(result)
                    .as("Null should hash to zero")
                    .isZero();
        }

        @Test
        @DisplayName("Should return object hashCode when not array")
        void hashCode_ShouldReturnObjectHash_WhenNotArray() {
            // given
            String obj = "abc";

            // when
            int result = ObjectUtils.hashCode(obj);

            // then
            assertThat(result)
                    .as("Should match Object.hashCode")
                    .isEqualTo(obj.hashCode());
        }

        @Test
        @DisplayName("Should return deep hash for object array")
        void hashCode_ShouldReturnDeepHash_WhenObjectArray() {
            // given
            Object[] arr = {"a", "b"};

            // when
            int result = ObjectUtils.hashCode(arr);

            // then
            assertThat(result)
                    .as("Should match deepHashCode")
                    .isEqualTo(Arrays.deepHashCode(arr));
        }

        @Test
        @DisplayName("Should return hash for other primitive array types")
        void hashCode_ShouldReturnHash_WhenOtherPrimitiveArrayTypes() {
            // given
            boolean[] boolArr = {true, false};
            byte[] byteArr = {1, 2};
            char[] charArr = {'a', 'b'};
            short[] shortArr = {1, 2};
            int[] intArr = {1, 2};
            long[] longArr = {1L, 2L};
            float[] floatArr = {1.0f, 2.0f};
            double[] doubleArr = {1.0, 2.0};

            // when & then
            assertThat(ObjectUtils.hashCode(boolArr))
                    .as("boolean array hash")
                    .isEqualTo(Arrays.hashCode(boolArr));
            assertThat(ObjectUtils.hashCode(byteArr))
                    .as("byte array hash")
                    .isEqualTo(Arrays.hashCode(byteArr));
            assertThat(ObjectUtils.hashCode(charArr))
                    .as("char array hash")
                    .isEqualTo(Arrays.hashCode(charArr));
            assertThat(ObjectUtils.hashCode(shortArr))
                    .as("short array hash")
                    .isEqualTo(Arrays.hashCode(shortArr));
            assertThat(ObjectUtils.hashCode(intArr))
                    .as("int array hash")
                    .isEqualTo(Arrays.hashCode(intArr));
            assertThat(ObjectUtils.hashCode(longArr))
                    .as("long array hash")
                    .isEqualTo(Arrays.hashCode(longArr));
            assertThat(ObjectUtils.hashCode(floatArr))
                    .as("float array hash")
                    .isEqualTo(Arrays.hashCode(floatArr));
            assertThat(ObjectUtils.hashCode(doubleArr))
                    .as("double array hash")
                    .isEqualTo(Arrays.hashCode(doubleArr));
        }
    }

    @Nested
    class IdentityToString {

        @Test
        @DisplayName("Should return null constant when object is null")
        void identityToString_ShouldReturnNullConstant_WhenObjectIsNull() {
            // given
            Object obj = null;

            // when
            String result = ObjectUtils.identityToString(obj);

            // then
            assertThat(result)
                    .as("Null should yield StringUtils.NULL")
                    .isEqualTo("null");
        }

        @Test
        @DisplayName("Should return identity string when object present")
        void identityToString_ShouldReturnIdentity_WhenObjectPresent() {
            // given
            Object obj = new Object();

            // when
            String result = ObjectUtils.identityToString(obj);

            // then
            assertThat(result)
                    .as("Should contain class and hex hash")
                    .startsWith("java.lang.Object@");
        }
    }

    @Nested
    class IfNotNull {

        @Test
        @DisplayName("Should do nothing when value is null")
        void ifNotNull_ShouldDoNothing_WhenValueIsNull() {
            // given
            String value = null;
            List<String> collector = new ArrayList<>();
            Consumer<String> action = collector::add;

            // when
            ObjectUtils.ifNotNull(value, action);

            // then
            assertThat(collector)
                    .as("Action should not be called for null")
                    .isEmpty();
        }

        @Test
        @DisplayName("Should execute action when value is not null")
        void ifNotNull_ShouldExecuteAction_WhenValueIsNotNull() {
            // given
            String value = "test";
            List<String> collector = new ArrayList<>();
            Consumer<String> action = collector::add;

            // when
            ObjectUtils.ifNotNull(value, action);

            // then
            assertThat(collector)
                    .as("Action should be called with value")
                    .containsExactly("test");
        }

        @Test
        @DisplayName("Should throw NullPointerException when action is null")
        void ifNotNull_ShouldThrowNullPointerException_WhenActionIsNull() {
            // given
            String value = "test";

            // when & then
            thenThrownBy(() -> ObjectUtils.ifNotNull(value, null))
                    .as("Null action should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The action cannot be null");
        }
    }

    @Nested
    class IsCheckedException {

        @Test
        @DisplayName("Should return true for checked exception")
        void isCheckedException_ShouldReturnTrue_WhenChecked() {
            // given
            Exception ex = new IOException();

            // when
            boolean result = ObjectUtils.isCheckedException(ex);

            // then
            assertThat(result)
                    .as("IOException is checked")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false for runtime exception")
        void isCheckedException_ShouldReturnFalse_WhenRuntime() {
            // given
            RuntimeException ex = new RuntimeException();

            // when
            boolean result = ObjectUtils.isCheckedException(ex);

            // then
            assertThat(result)
                    .as("RuntimeException is unchecked")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false for error")
        void isCheckedException_ShouldReturnFalse_WhenError() {
            // given
            Error ex = new Error();

            // when
            boolean result = ObjectUtils.isCheckedException(ex);

            // then
            assertThat(result)
                    .as("Error is unchecked")
                    .isFalse();
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Should throw NullPointerException when throwable is null")
        void isCheckedException_ShouldThrowNullPointerException_WhenNull() {
            // given
            Throwable ex = null;

            // when & then
            thenThrownBy(() -> ObjectUtils.isCheckedException(ex))
                    .as("Null throwable should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The throwable cannot be null");
        }
    }

    @Nested
    class IsCompatibleWithThrowsClause {

        @Test
        @DisplayName("Should return true for unchecked exception")
        void isCompatibleWithThrowsClause_ShouldReturnTrue_WhenUnchecked() {
            // given
            RuntimeException ex = new RuntimeException();
            List<Class<?>> declared = List.of(IOException.class);

            // when
            boolean result = ObjectUtils.isCompatibleWithThrowsClause(ex, declared);

            // then
            assertThat(result)
                    .as("Unchecked should always be compatible")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return true when declared matches")
        void isCompatibleWithThrowsClause_ShouldReturnTrue_WhenDeclaredMatches() {
            // given
            IOException ex = new IOException();
            List<Class<?>> declared = List.of(Exception.class);

            // when
            boolean result = ObjectUtils.isCompatibleWithThrowsClause(ex, declared);

            // then
            assertThat(result)
                    .as("Matching declared type should be compatible")
                    .isTrue();
        }

        @Test
        @DisplayName("Should return false when no match")
        void isCompatibleWithThrowsClause_ShouldReturnFalse_WhenNoMatch() {
            // given
            IOException ex = new IOException();
            List<Class<?>> declared = List.of(RuntimeException.class);

            // when
            boolean result = ObjectUtils.isCompatibleWithThrowsClause(ex, declared);

            // then
            assertThat(result)
                    .as("No matching declared type should fail")
                    .isFalse();
        }

        @Test
        @DisplayName("Should return false when declared is null")
        void isCompatibleWithThrowsClause_ShouldReturnFalse_WhenDeclaredNull() {
            // given
            IOException ex = new IOException();

            // when
            boolean result = ObjectUtils.isCompatibleWithThrowsClause(ex, (Iterable<Class<?>>) null);

            // then
            assertThat(result)
                    .as("Null declared should fail for checked")
                    .isFalse();
        }

        @Test
        @DisplayName("Should ignore null elements in declared")
        void isCompatibleWithThrowsClause_ShouldIgnoreNullElements_WhenPresent() {
            // given
            IOException ex = new IOException();
            List<Class<?>> declared = new ArrayList<>();
            declared.add(null);
            declared.add(Exception.class);

            // when
            boolean result = ObjectUtils.isCompatibleWithThrowsClause(ex, declared);

            // then
            assertThat(result)
                    .as("Null elements should be ignored")
                    .isTrue();
        }

        @Test
        @DisplayName("Should work with varargs overload")
        void isCompatibleWithThrowsClause_ShouldWork_WhenVarargs() {
            // given
            IOException ex = new IOException();

            // when
            boolean result = ObjectUtils.isCompatibleWithThrowsClause(ex, Exception.class);

            // then
            assertThat(result)
                    .as("Varargs should match iterable behavior")
                    .isTrue();
        }

        @Test
        @DisplayName("Should handle null varargs")
        void isCompatibleWithThrowsClause_ShouldHandleNullVarargs_WhenNull() {
            // given
            IOException ex = new IOException();

            // when
            boolean result = ObjectUtils.isCompatibleWithThrowsClause(ex, (Class<?>[]) null);

            // then
            assertThat(result)
                    .as("Null varargs should fail for checked")
                    .isFalse();
        }
    }

    @Nested
    class MapIfNotNull {

        @Test
        @DisplayName("Should return null when value is null")
        void mapIfNotNull_ShouldReturnNull_WhenValueIsNull() {
            // given
            String value = null;
            Function<String, Integer> mapper = String::length;

            // when
            Integer result = ObjectUtils.mapIfNotNull(value, mapper);

            // then
            assertThat(result)
                    .as("Null value should yield null")
                    .isNull();
        }

        @Test
        @DisplayName("Should apply mapper when value present")
        void mapIfNotNull_ShouldApplyMapper_WhenValuePresent() {
            // given
            String value = "abc";
            Function<String, Integer> mapper = String::length;

            // when
            Integer result = ObjectUtils.mapIfNotNull(value, mapper);

            // then
            assertThat(result)
                    .as("Mapper should be applied")
                    .isEqualTo(3);
        }

        @Test
        @DisplayName("Should throw when mapper is null")
        void mapIfNotNull_ShouldThrowNullPointerException_WhenMapperIsNull() {
            // given
            String value = "abc";

            // when & then
            thenThrownBy(() -> ObjectUtils.mapIfNotNull(value, null))
                    .as("Null mapper should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The mapper cannot be null");
        }

        @Test
        @DisplayName("Should return default when mapped result is null")
        void mapIfNotNull_ShouldReturnDefault_WhenMappedIsNull() {
            // given
            String value = null;
            Function<String, Integer> mapper = String::length;
            Integer defaultValue = 0;

            // when
            Integer result = ObjectUtils.mapIfNotNull(value, mapper, defaultValue);

            // then
            assertThat(result)
                    .as("Null map should yield default")
                    .isZero();
        }

        @Test
        @DisplayName("Should return mapped when non-null")
        void mapIfNotNull_ShouldReturnMapped_WhenNonNull() {
            // given
            String value = "abc";
            Function<String, Integer> mapper = String::length;
            Integer defaultValue = 0;

            // when
            Integer result = ObjectUtils.mapIfNotNull(value, mapper, defaultValue);

            // then
            assertThat(result)
                    .as("Non-null map should be returned")
                    .isEqualTo(3);
        }
    }

    @Nested
    class RequireInstanceOf {

        @Test
        @DisplayName("Should return casted object when matches")
        void requireInstanceOf_ShouldReturnCasted_WhenMatches() {
            // given
            Object obj = "hello";
            Class<String> type = String.class;

            // when
            String result = ObjectUtils.requireInstanceOf(obj, type);

            // then
            assertThat(result)
                    .as("Matching instance should be returned")
                    .isEqualTo("hello");
        }

        @Test
        @DisplayName("Should throw IllegalArgumentException when not instance")
        void requireInstanceOf_ShouldThrowIllegalArgumentException_WhenNotInstance() {
            // given
            Object obj = 42;
            Class<String> type = String.class;

            // when & then
            thenThrownBy(() -> ObjectUtils.requireInstanceOf(obj, type))
                    .as("Non-matching should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Expected an instance of");
        }

        @Test
        @DisplayName("Should throw when object is null")
        void requireInstanceOf_ShouldThrowIllegalArgumentException_WhenObjectNull() {
            // given
            Object obj = null;
            Class<String> type = String.class;

            // when & then
            thenThrownBy(() -> ObjectUtils.requireInstanceOf(obj, type))
                    .as("Null object should throw")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Expected an instance of");
        }

        @Test
        @DisplayName("Should throw NullPointerException when type is null")
        void requireInstanceOf_ShouldThrowNullPointerException_WhenTypeNull() {
            // given
            Object obj = "test";

            // when & then
            thenThrownBy(() -> ObjectUtils.requireInstanceOf(obj, null))
                    .as("Null type should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The type cannot be null");
        }

        @Test
        @DisplayName("Should use custom message on failure")
        void requireInstanceOf_ShouldUseMessage_WhenNotInstance() {
            // given
            Object obj = 42;
            Class<String> type = String.class;
            String message = "custom message";

            // when & then
            thenThrownBy(() -> ObjectUtils.requireInstanceOf(obj, type, message))
                    .as("Custom message should be used")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("custom message");
        }
    }

    @Nested
    class RequireNonNullOrElse {

        @Test
        @DisplayName("Should return value when not null")
        void requireNonNullOrElse_ShouldReturnValue_WhenNotNull() {
            // given
            String value = "present";
            String defaultObj = "default";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = ObjectUtils.requireNonNullOrElse(value, defaultObj, supplier);

            // then
            assertThat(result)
                    .as("Non-null value should be returned")
                    .isEqualTo("present");
        }

        @Test
        @DisplayName("Should return default when value null and default non-null")
        void requireNonNullOrElse_ShouldReturnDefault_WhenValueNull() {
            // given
            String value = null;
            String defaultObj = "default";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = ObjectUtils.requireNonNullOrElse(value, defaultObj, supplier);

            // then
            assertThat(result)
                    .as("Should fall back to default")
                    .isEqualTo("default");
        }

        @Test
        @DisplayName("Should throw when both null for supplier overload")
        void requireNonNullOrElse_ShouldThrow_WhenBothNullWithSupplier() {
            // given
            String value = null;
            String defaultObj = null;
            Supplier<IllegalArgumentException> supplier = () -> new IllegalArgumentException("both null");

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNullOrElse(value, defaultObj, supplier))
                    .as("Both null should throw from supplier")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("both null");
        }

        @Test
        @DisplayName("Should throw NullPointerException when supplier null")
        void requireNonNullOrElse_ShouldThrowNullPointerException_WhenSupplierNull() {
            // given
            String value = null;
            String defaultObj = null;

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNullOrElse(value, defaultObj, (Supplier<RuntimeException>) null))
                    .as("Null supplier should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The exception supplier cannot be null");
        }

        @Test
        @DisplayName("Should return value for message overload")
        void requireNonNullOrElse_ShouldReturnValue_WhenNotNullForMessage() {
            // given
            String value = "present";
            String defaultObj = "default";
            String message = "fail";

            // when
            String result = ObjectUtils.requireNonNullOrElse(value, defaultObj, message);

            // then
            assertThat(result)
                    .as("Non-null should be returned")
                    .isEqualTo("present");
        }

        @Test
        @DisplayName("Should return default for message overload when value is null")
        void requireNonNullOrElse_ShouldReturnDefault_WhenValueIsNullForMessage() {
            // given
            String value = null;
            String defaultObj = "default";
            String message = "fail";

            // when
            String result = ObjectUtils.requireNonNullOrElse(value, defaultObj, message);

            // then
            assertThat(result)
                    .as("Null value should yield non-null default")
                    .isEqualTo("default");
        }

        @Test
        @DisplayName("Should return value for exception overload")
        void requireNonNullOrElse_ShouldReturnValue_WhenNotNullForException() {
            // given
            String value = "present";
            String defaultObj = "default";
            RuntimeException exception = new IllegalStateException("fail");

            // when
            String result = ObjectUtils.requireNonNullOrElse(value, defaultObj, exception);

            // then
            assertThat(result)
                    .as("Non-null value should be returned")
                    .isEqualTo("present");
        }

        @Test
        @DisplayName("Should return default for exception overload when value is null")
        void requireNonNullOrElse_ShouldReturnDefault_WhenValueIsNullForException() {
            // given
            String value = null;
            String defaultObj = "default";
            RuntimeException exception = new IllegalStateException("fail");

            // when
            String result = ObjectUtils.requireNonNullOrElse(value, defaultObj, exception);

            // then
            assertThat(result)
                    .as("Null value should yield non-null default")
                    .isEqualTo("default");
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Should throw IllegalArgumentException when both null for message")
        void requireNonNullOrElse_ShouldThrowIllegalArgumentException_WhenBothNullForMessage() {
            // given
            String value = null;
            String defaultObj = null;
            String message = "both null";

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNullOrElse(value, defaultObj, message))
                    .as("Both null should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("both null");
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Should throw provided exception when both null")
        void requireNonNullOrElse_ShouldThrowProvidedException_WhenBothNull() {
            // given
            String value = null;
            String defaultObj = null;
            RuntimeException exception = new IllegalStateException("fail");

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNullOrElse(value, defaultObj, exception))
                    .as("Should throw the provided exception")
                    .isSameAs(exception);
        }

        @SuppressWarnings("ResultOfMethodCallIgnored")
        @Test
        @DisplayName("Should throw NullPointerException when exception param null")
        void requireNonNullOrElse_ShouldThrowNullPointerException_WhenExceptionParamNull() {
            // given
            String value = null;
            String defaultObj = null;

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNullOrElse(value, defaultObj, (RuntimeException) null))
                    .as("Null exception param should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The exception parameter cannot be null");
        }
    }

    @Nested
    class RequireNonNull {

        @Test
        @DisplayName("Should return value when not null for supplier")
        void requireNonNull_ShouldReturnValue_WhenNotNullForSupplier() {
            // given
            String value = "ok";
            Supplier<RuntimeException> supplier = IllegalArgumentException::new;

            // when
            String result = ObjectUtils.requireNonNull(value, supplier);

            // then
            assertThat(result)
                    .as("Non-null should be returned")
                    .isEqualTo("ok");
        }

        @Test
        @DisplayName("Should throw from supplier when null")
        void requireNonNull_ShouldThrowFromSupplier_WhenNull() {
            // given
            String value = null;
            Supplier<IllegalArgumentException> supplier = () -> new IllegalArgumentException("null value");

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNull(value, supplier))
                    .as("Null should throw from supplier")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("null value");
        }

        @Test
        @DisplayName("Should throw NullPointerException when supplier returns null")
        void requireNonNull_ShouldThrowNullPointerException_WhenSupplierReturnsNull() {
            // given
            String value = null;
            Supplier<RuntimeException> supplier = () -> null;

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNull(value, supplier))
                    .as("Supplier returning null should throw NPE")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The exception supplier returned null");
        }

        @Test
        @DisplayName("Should throw NullPointerException when supplier is null")
        void requireNonNull_ShouldThrowNullPointerException_WhenSupplierIsNull() {
            // given
            String value = null;

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNull(value, (Supplier<RuntimeException>) null))
                    .as("Null supplier should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The exception supplier cannot be null");
        }

        @Test
        @DisplayName("Should return value for message overload")
        void requireNonNull_ShouldReturnValue_WhenNotNullForMessage() {
            // given
            String value = "ok";
            String message = "fail";

            // when
            String result = ObjectUtils.requireNonNull(value, message);

            // then
            assertThat(result)
                    .as("Non-null should be returned")
                    .isEqualTo("ok");
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw IllegalArgumentException when null for message")
        void requireNonNull_ShouldThrowIllegalArgumentException_WhenNullForMessage() {
            // given
            String value = null;
            String message = "null value";

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNull(value, message))
                    .as("Null should throw with message")
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("null value");
        }

        @Test
        @DisplayName("Should return value for exception overload")
        void requireNonNull_ShouldReturnValue_WhenNotNullForException() {
            // given
            String value = "ok";
            RuntimeException exception = new IllegalStateException("fail");

            // when
            String result = ObjectUtils.requireNonNull(value, exception);

            // then
            assertThat(result)
                    .as("Non-null should be returned")
                    .isEqualTo("ok");
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw provided exception when null")
        void requireNonNull_ShouldThrowProvidedException_WhenNull() {
            // given
            String value = null;
            RuntimeException exception = new IllegalStateException("fail");

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNull(value, exception))
                    .as("Should throw the provided exception")
                    .isSameAs(exception);
        }

        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("Should throw NullPointerException when exception param null")
        void requireNonNull_ShouldThrowNullPointerException_WhenExceptionParamNull() {
            // given
            String value = null;

            // when & then
            thenThrownBy(() -> ObjectUtils.requireNonNull(value, (RuntimeException) null))
                    .as("Null exception param should throw")
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("The exception parameter cannot be null");
        }
    }

    @Nested
    class ToString {

        @Test
        @DisplayName("Should return null constant when object is null")
        void toString_ShouldReturnNullConstant_WhenObjectIsNull() {
            // given
            Object value = null;

            // when
            String result = ObjectUtils.toString(value);

            // then
            assertThat(result)
                    .as("Null should yield StringUtils.NULL")
                    .isEqualTo("null");
        }

        @Test
        @DisplayName("Should return deep string for object array")
        void toString_ShouldReturnDeepString_WhenObjectArray() {
            // given
            Object[] arr = {"a", "b"};

            // when
            String result = ObjectUtils.toString(arr);

            // then
            assertThat(result)
                    .as("Should match deepToString")
                    .isEqualTo(Arrays.deepToString(arr));
        }

        @Test
        @DisplayName("Should return object toString for normal object")
        void toString_ShouldReturnObjectToString_WhenNormalObject() {
            // given
            String value = "hello";

            // when
            String result = ObjectUtils.toString(value);

            // then
            assertThat(result)
                    .as("Should match Object.toString")
                    .isEqualTo("hello");
        }

        @Test
        @DisplayName("Should return nullDefault when object is null")
        void toString_ShouldReturnNullDefault_WhenObjectIsNull() {
            // given
            Object obj = null;
            String nullDefault = "N/A";

            // when
            String result = ObjectUtils.toString(obj, nullDefault);

            // then
            assertThat(result)
                    .as("Null should yield nullDefault")
                    .isEqualTo("N/A");
        }

        @Test
        @DisplayName("Should return toString when object present")
        void toString_ShouldReturnToString_WhenObjectPresent() {
            // given
            Object obj = "hello";
            String nullDefault = "N/A";

            // when
            String result = ObjectUtils.toString(obj, nullDefault);

            // then
            assertThat(result)
                    .as("Present object should use toString")
                    .isEqualTo("hello");
        }

        @Test
        @DisplayName("Should return string for all primitive array types")
        void toString_ShouldReturnString_WhenAllPrimitiveArrayTypes() {
            // given
            boolean[] boolArr = {true, false};
            byte[] byteArr = {1, 2};
            char[] charArr = {'a', 'b'};
            short[] shortArr = {1, 2};
            int[] intArr = {1, 2};
            long[] longArr = {1L, 2L};
            float[] floatArr = {1.0f, 2.0f};
            double[] doubleArr = {1.0, 2.0};

            // when & then
            assertThat(ObjectUtils.toString(boolArr))
                    .as("boolean array toString")
                    .isEqualTo(Arrays.toString(boolArr));
            assertThat(ObjectUtils.toString(byteArr))
                    .as("byte array toString")
                    .isEqualTo(Arrays.toString(byteArr));
            assertThat(ObjectUtils.toString(charArr))
                    .as("char array toString")
                    .isEqualTo(Arrays.toString(charArr));
            assertThat(ObjectUtils.toString(shortArr))
                    .as("short array toString")
                    .isEqualTo(Arrays.toString(shortArr));
            assertThat(ObjectUtils.toString(longArr))
                    .as("long array toString")
                    .isEqualTo(Arrays.toString(longArr));
            assertThat(ObjectUtils.toString(intArr))
                    .as("int array toString")
                    .isEqualTo(Arrays.toString(longArr));
            assertThat(ObjectUtils.toString(floatArr))
                    .as("float array toString")
                    .isEqualTo(Arrays.toString(floatArr));
            assertThat(ObjectUtils.toString(doubleArr))
                    .as("double array toString")
                    .isEqualTo(Arrays.toString(doubleArr));
        }
    }

    // -------------------------------------------------------------------------
    // Helpers and test doubles
    // -------------------------------------------------------------------------
}
