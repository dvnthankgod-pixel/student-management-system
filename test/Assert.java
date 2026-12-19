/** Minimal assertion helpers so the tests need nothing beyond the JDK. */
public class Assert {

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        boolean same = (expected == null) ? actual == null : expected.equals(actual);
        if (!same) {
            throw new AssertionError(message + " (expected: <" + expected
                    + "> but was: <" + actual + ">)");
        }
    }

    public static void assertNull(Object value, String message) {
        assertTrue(value == null, message + " (expected null)");
    }

    public static void assertNotNull(Object value, String message) {
        assertTrue(value != null, message + " (expected a value)");
    }

    public static void assertEquals(double expected, double actual,
                                    double tolerance, String message) {
        if (Math.abs(expected - actual) > tolerance) {
            throw new AssertionError(message + " (expected: <" + expected
                    + "> but was: <" + actual + ">)");
        }
    }
}
