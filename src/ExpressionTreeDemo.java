import java.util.HashMap;
import java.util.Map;

/**
 * Demonstration and test driver for {@link ExpressionTree}.
 * Runs the assignment walkthrough, additional valid test cases,
 * and invalid input recovery tests with PASS/FAIL reporting.
 */
public class ExpressionTreeDemo {

    private static final double EPSILON = 1e-9;
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== CKC212 Assignment 2: Expression Tree Demo ===\n");

        runWalkthrough();
        runValidTests();
        runInvalidTests();

        System.out.println("=================================================");
        System.out.println("Test Summary: " + passed + " PASSED, " + failed + " FAILED");
        System.out.println("=================================================");
    }

    /**
     * Runs the required walkthrough: "3 4 + x 2 - *" with x = 5.0.
     * Prints original traversals and evaluation BEFORE calling simplify().
     */
    private static void runWalkthrough() {
        System.out.println("--- 1. Required Walkthrough: 3 4 + x 2 - * (x = 5.0) ---");
        String postfix = "3 4 + x 2 - *";
        Map<String, Double> vars = Map.of("x", 5.0);

        ExpressionTree tree = new ExpressionTree(postfix);

        System.out.println("[Before simplify]");
        checkString("Walkthrough prefix (before)", "* + 3.0 4.0 - x 2.0", tree.prefixTraversal());
        checkString("Walkthrough infix (before)", "((3.0 + 4.0) * (x - 2.0))", tree.infixTraversal());
        checkString("Walkthrough postfix (before)", "3.0 4.0 + x 2.0 - *", tree.postfixTraversal());
        checkDouble("Walkthrough evaluate (before)", 21.0, tree.evaluate(vars));

        System.out.println("\n[Simplifying tree]");
        tree.simplify();

        System.out.println("\n[After simplify]");
        checkString("Walkthrough prefix (after)", "* 7.0 - x 2.0", tree.prefixTraversal());
        checkString("Walkthrough infix (after)", "(7.0 * (x - 2.0))", tree.infixTraversal());
        checkString("Walkthrough postfix (after)", "7.0 x 2.0 - *", tree.postfixTraversal());
        checkDouble("Walkthrough evaluate (after)", 21.0, tree.evaluate(vars));
        System.out.println();
    }

    /**
     * Tests valid expression shapes, operand ordering, negative/decimal literals,
     * multi-character case-sensitive variables, single-node trees, and constant folding.
     */
    private static void runValidTests() {
        System.out.println("--- 2. Additional Valid Test Cases ---");

        // Nested constant folding (2 + 3 -> 5, then 5 * 4 -> 20)
        verifyValidCase(
                "Nested constant folding",
                "2 3 + 4 * x +",
                Map.of("x", 6.0),
                "(((2.0 + 3.0) * 4.0) + x)",
                "(20.0 + x)",
                "+ 20.0 x",
                "20.0 x +",
                26.0
        );

        // Non-commutative '-' and '/' with variables
        verifyValidCase(
                "Non-commutative subtraction & division",
                "a b - c /",
                Map.of("a", 10.0, "b", 2.0, "c", 4.0),
                "((a - b) / c)",
                "((a - b) / c)",
                "/ - a b c",
                "a b - c /",
                2.0
        );

        // Negative numbers and decimals folding to a single root leaf
        verifyValidCase(
                "Negative & decimal all-constant expression",
                "-3.5 1.5 + 2 *",
                Map.of(),
                "((-3.5 + 1.5) * 2.0)",
                "-4.0",
                "-4.0",
                "-4.0",
                -4.0
        );

        // Standalone '-' operator vs. negative literal operand
        verifyValidCase(
                "Subtraction of negative literal",
                "10 -2 - 4 /",
                Map.of(),
                "((10.0 - -2.0) / 4.0)",
                "3.0",
                "3.0",
                "3.0",
                3.0
        );

        // Multi-character and case-sensitive variable identifiers
        verifyValidCase(
                "Multi-character & case-sensitive variables",
                "item_count total2 * X +",
                Map.of("item_count", 3.0, "total2", 4.0, "X", 5.0),
                "((item_count * total2) + X)",
                "((item_count * total2) + X)",
                "+ * item_count total2 X",
                "item_count total2 * X +",
                17.0
        );

        // Single constant leaf with null variable map
        verifyValidCase(
                "Single constant leaf (null map)",
                "42",
                null,
                "42.0",
                "42.0",
                "42.0",
                "42.0",
                42.0
        );

        // Single variable leaf
        verifyValidCase(
                "Single variable leaf",
                "z",
                Map.of("z", -7.5),
                "z",
                "z",
                "z",
                "z",
                -7.5
        );

        // Pure constant folding leaves variable subtree (x * 0.0) untouched
        verifyValidCase(
                "No algebraic folding on variable * 0",
                "x 0 *",
                Map.of("x", 9.0),
                "(x * 0.0)",
                "(x * 0.0)",
                "* x 0.0",
                "x 0.0 *",
                0.0
        );

        System.out.println();
    }

    /**
     * Tests malformed postfix inputs, invalid tokens, missing/null variables,
     * and division by zero—catching each exception and continuing execution.
     */
    private static void runInvalidTests() {
        System.out.println("--- 3. Invalid Input & Error Recovery Tests ---");

        // Parsing errors (must throw IllegalArgumentException)
        checkThrows("Null expression", IllegalArgumentException.class, () -> new ExpressionTree(null));
        checkThrows("Empty string", IllegalArgumentException.class, () -> new ExpressionTree(""));
        checkThrows("Whitespace only", IllegalArgumentException.class, () -> new ExpressionTree("   \t  "));
        checkThrows("Insufficient operands (3 +)", IllegalArgumentException.class, () -> new ExpressionTree("3 +"));
        checkThrows("Operator on empty stack (+)", IllegalArgumentException.class, () -> new ExpressionTree("+"));
        checkThrows("Missing operand mid-expression (3 4 + *)", IllegalArgumentException.class, () -> new ExpressionTree("3 4 + *"));
        checkThrows("Leftover nodes (3 4 5 +)", IllegalArgumentException.class, () -> new ExpressionTree("3 4 5 +"));
        checkThrows("No operator (3 4)", IllegalArgumentException.class, () -> new ExpressionTree("3 4"));
        checkThrows("Unsupported operator (3 4 ^)", IllegalArgumentException.class, () -> new ExpressionTree("3 4 ^"));
        checkThrows("Invalid token (2x 3 +)", IllegalArgumentException.class, () -> new ExpressionTree("2x 3 +"));
        checkThrows("Non-finite literal (3 NaN +)", IllegalArgumentException.class, () -> new ExpressionTree("3 NaN +"));
        checkThrows("Java float suffix (3 4d +)", IllegalArgumentException.class, () -> new ExpressionTree("3 4d +"));

        // Variable map errors during evaluation
        checkThrows("Missing variable (case mismatch)", IllegalArgumentException.class, () -> {
            ExpressionTree t = new ExpressionTree("x 2 +");
            t.evaluate(Map.of("X", 5.0));
        });

        Map<String, Double> nullEntryMap = new HashMap<>();
        nullEntryMap.put("x", null);
        checkThrows("Null variable value in map", IllegalArgumentException.class, () -> {
            ExpressionTree t = new ExpressionTree("x 2 +");
            t.evaluate(nullEntryMap);
        });

        // Division by zero during evaluation and simplification
        checkThrows("Division by zero (x = 0.0)", ArithmeticException.class, () -> {
            ExpressionTree t = new ExpressionTree("10 x /");
            t.evaluate(Map.of("x", 0.0));
        });
        checkThrows("Division by negative zero (x = -0.0)", ArithmeticException.class, () -> {
            ExpressionTree t = new ExpressionTree("10 x /");
            t.evaluate(Map.of("x", -0.0));
        });
        checkThrows("Division by zero during simplify (5 0 /)", ArithmeticException.class, () -> {
            ExpressionTree t = new ExpressionTree("5 0 /");
            t.simplify();
        });

        // Verify program recovers cleanly after all invalid tests
        System.out.println("\n[Post-error recovery check]");
        ExpressionTree recovery = new ExpressionTree("1 2 +");
        checkDouble("Recovery evaluate (1 2 +)", 3.0, recovery.evaluate(Map.of()));
        System.out.println();
    }

    private static void verifyValidCase(
            String label,
            String postfix,
            Map<String, Double> vars,
            String expectedInfixBefore,
            String expectedInfixAfter,
            String expectedPrefixAfter,
            String expectedPostfixAfter,
            double expectedValue) {
        System.out.println("\nCase: " + label + " | Input: \"" + postfix + "\"");
        ExpressionTree tree = new ExpressionTree(postfix);
        checkString(label + " infix (before)", expectedInfixBefore, tree.infixTraversal());
        checkDouble(label + " eval (before)", expectedValue, tree.evaluate(vars));

        tree.simplify();
        checkString(label + " prefix (after)", expectedPrefixAfter, tree.prefixTraversal());
        checkString(label + " infix (after)", expectedInfixAfter, tree.infixTraversal());
        checkString(label + " postfix (after)", expectedPostfixAfter, tree.postfixTraversal());
        checkDouble(label + " eval (after)", expectedValue, tree.evaluate(vars));
    }

    private static void checkString(String testName, String expected, String actual) {
        boolean ok = expected.equals(actual);
        recordResult(testName, ok, "\"" + expected + "\"", "\"" + actual + "\"");
    }

    private static void checkDouble(String testName, double expected, double actual) {
        boolean ok = Math.abs(expected - actual) < EPSILON;
        recordResult(testName, ok, String.valueOf(expected), String.valueOf(actual));
    }

    private static void checkThrows(
            String testName, Class<? extends Throwable> expectedType, Runnable action) {
        try {
            action.run();
            recordResult(testName, false, expectedType.getSimpleName(), "no exception thrown");
        } catch (Throwable ex) {
            boolean ok = expectedType.isInstance(ex);
            String actualInfo = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            recordResult(testName, ok, expectedType.getSimpleName(), actualInfo);
        }
    }

    private static void recordResult(String testName, boolean ok, String expected, String actual) {
        if (ok) {
            passed++;
            System.out.println("  [PASS] " + testName + " | Expected: " + expected + " | Actual: " + actual);
        } else {
            failed++;
            System.out.println("  [FAIL] " + testName + " | Expected: " + expected + " | Actual: " + actual);
        }
    }
}