import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Runs every public method whose name starts with "test" in each test class.
 * Exits with code 1 if anything fails, so it can be used in scripts and CI.
 */
public class TestRunner {

    private static final String[] TEST_CLASSES = {
        "GradeCalculatorTest",
        "StudentManagerTest",
        "FileStudentStorageTest"
    };

    public static void main(String[] args) throws Exception {

        int passed = 0;
        int failed = 0;

        for (String className : TEST_CLASSES) {

            Class<?> type = Class.forName(className);

            for (Method method : type.getDeclaredMethods()) {

                if (!method.getName().startsWith("test")) {
                    continue;
                }

                Object instance = type.getDeclaredConstructor().newInstance();
                String label = className + "." + method.getName();

                try {
                    method.invoke(instance);
                    System.out.println("PASS  " + label);
                    passed++;

                } catch (InvocationTargetException e) {
                    System.out.println("FAIL  " + label + "  ->  "
                            + e.getCause());
                    failed++;
                }
            }
        }

        System.out.println("\n" + passed + " passed, " + failed + " failed");

        if (failed > 0) {
            System.exit(1);
        }
    }
}
