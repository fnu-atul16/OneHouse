import java.math.BigDecimal;
import java.time.YearMonth;

public class MonthlyBillTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final YearMonth MONTH = YearMonth.of(2026, 12);

    public static void main(String[] args) {

        runTest("Normal monthly bill", () -> {
            MonthlyBill bill = createBill("100", "500", "50");
            assertAmount("550", bill.getFinalPayableAmount());
        });

        runTest("No household expenses", () -> {
            MonthlyBill bill = createBill("0", "500", "0");
            assertAmount("500", bill.getFinalPayableAmount());
        });

        runTest("Fully settled bill", () -> {
            MonthlyBill bill = createBill("100", "500", "600");
            assertAmount("0", bill.getFinalPayableAmount());
        });

        runTest("Negative payable amount", () -> {
            MonthlyBill bill = createBill("100", "500", "700");
            assertAmount("-100", bill.getFinalPayableAmount());
        });

        runTest("All amounts zero", () -> {
            MonthlyBill bill = createBill("0", "0", "0");
            assertAmount("0", bill.getFinalPayableAmount());
        });

        runTest("Decimal calculation", () -> {
            MonthlyBill bill = createBill("50.25", "333.33", "20.10");
            assertAmount("363.48", bill.getFinalPayableAmount());
        });

        runTest("Trailing decimal zeros", () -> {
            MonthlyBill bill = createBill("100.000", "500.000", "50.000");
            assertAmount("550", bill.getFinalPayableAmount());
        });

        runTest("Getter validation", () -> {
            MonthlyBill bill = createBill("100", "500", "50");

            if (!"M1".equals(bill.getMemberId())) {
                throw new AssertionError("Incorrect member ID");
            }

            assertAmount("100", bill.getExpenseShareAmount());
            assertAmount("500", bill.getRentShareAmount());
            assertAmount("50", bill.getAlreadyPaidAmount());

            if (!MONTH.equals(bill.getBillingMonth())) {
                throw new AssertionError("Incorrect billing month");
            }
        });

        runTest("Null member ID", () ->
                expectException(() -> new MonthlyBill(
                        null, bd("100"), bd("500"), bd("50"), MONTH)));

        runTest("Empty member ID", () ->
                expectException(() -> new MonthlyBill(
                        "", bd("100"), bd("500"), bd("50"), MONTH)));

        runTest("Blank member ID", () ->
                expectException(() -> new MonthlyBill(
                        "   ", bd("100"), bd("500"), bd("50"), MONTH)));

        runTest("Null expense share", () ->
                expectException(() -> new MonthlyBill(
                        "M1", null, bd("500"), bd("50"), MONTH)));

        runTest("Null rent share", () ->
                expectException(() -> new MonthlyBill(
                        "M1", bd("100"), null, bd("50"), MONTH)));

        runTest("Null already paid amount", () ->
                expectException(() -> new MonthlyBill(
                        "M1", bd("100"), bd("500"), null, MONTH)));

        runTest("Null billing month", () ->
                expectException(() -> new MonthlyBill(
                        "M1", bd("100"), bd("500"), bd("50"), null)));

        runTest("Negative expense share", () ->
                expectException(() -> createBill("-100", "500", "50")));

        runTest("Negative rent share", () ->
                expectException(() -> createBill("100", "-500", "50")));

        runTest("Negative already paid amount", () ->
                expectException(() -> createBill("100", "500", "-50")));

        runTest("Invalid expense precision", () ->
                expectException(() -> createBill("100.001", "500", "50")));

        runTest("Invalid rent precision", () ->
                expectException(() -> createBill("100", "500.001", "50")));

        runTest("Invalid paid amount precision", () ->
                expectException(() -> createBill("100", "500", "50.001")));

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }

    private static MonthlyBill createBill(
            String expense, String rent, String paid) {

        return new MonthlyBill(
                "M1", bd(expense), bd(rent), bd(paid), MONTH);
    }

    private static BigDecimal bd(String amount) {
        return new BigDecimal(amount);
    }

    private static void assertAmount(
            String expected, BigDecimal actual) {

        if (bd(expected).compareTo(actual) != 0) {
            throw new AssertionError(
                    "Expected: " + expected + ", Actual: " + actual);
        }
    }

    private static void expectException(Runnable action) {

        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return;
        }

        throw new AssertionError("Expected IllegalArgumentException");
    }

    private static void runTest(String name, Runnable test) {

        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);

        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println("FAIL: " + name + " - " + e.getMessage());
        }
    }
}