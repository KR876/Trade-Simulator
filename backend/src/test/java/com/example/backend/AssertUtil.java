package com.example.backend;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.fail;

public class AssertUtil {
    private AssertUtil() {
        throw new IllegalStateException("Utility class");
    }

    public static void assertBigDecimalClose(double expected, BigDecimal actual) {
        assertBigDecimalClose(BigDecimal.valueOf(expected), actual);
    }

    public static void assertBigDecimalClose(BigDecimal expected, BigDecimal actual) {
        BigDecimal difference = actual.subtract(expected).abs();
        if (difference.compareTo(BigDecimal.valueOf(0.01)) > 0) {
            fail("Expected " + expected + " but got " + actual + ", which differs by more than 0.01");
        }
    }
}
