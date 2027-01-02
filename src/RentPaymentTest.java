
import java.math.BigDecimal;
import java.util.Objects;

public class RentPaymentTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        // VALID PAYMENT TESTS

        runTest("Valid admin payment", () -> {
            RentPayment payment = new RentPayment(
                    "Rahul", "Atul",
                    new BigDecimal("600"),
                    RentPaymentMode.ADMIN);

            assertEquals("Rahul", payment.getMemberId());
            assertEquals("Atul", payment.getRecipientId());
            assertAmount("600", payment.getAmount());
            assertEquals(RentPaymentMode.ADMIN,
                    payment.getRentPaymentMode());
        });

        runTest("Registered landlord payment", () -> {
            RentPayment payment = new RentPayment(
                    "Rahul", "Landlord123",
                    new BigDecimal("600"),
                    RentPaymentMode.LANDLORD);

            assertEquals("Rahul", payment.getMemberId());
            assertEquals("Landlord123", payment.getRecipientId());
            assertAmount("600", payment.getAmount());
            assertEquals(RentPaymentMode.LANDLORD,
                    payment.getRentPaymentMode());
        });

        runTest("Unregistered landlord payment", () -> {
            RentPayment payment = new RentPayment(
                    "Rahul", null,
                    new BigDecimal("600"),
                    RentPaymentMode.LANDLORD);

            assertEquals(null, payment.getRecipientId());
            assertAmount("600", payment.getAmount());
            assertEquals(RentPaymentMode.LANDLORD,
                    payment.getRentPaymentMode());
        });

        runTest("Decimal amount accepted", () -> {
            RentPayment payment = createPayment("600.75");
            assertAmount("600.75", payment.getAmount());
        });

        runTest("One cent accepted", () -> {
            RentPayment payment = createPayment("0.01");
            assertAmount("0.01", payment.getAmount());
        });

        runTest("Trailing zeros accepted", () -> {
            RentPayment payment = createPayment("600.5000");
            assertAmount("600.50", payment.getAmount());
        });


        // MEMBER ID VALIDATION

        runTest("Null member ID rejected", () ->
                expectException(() -> new RentPayment(
                        null, "Atul",
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN)));

        runTest("Empty member ID rejected", () ->
                expectException(() -> new RentPayment(
                        "", "Atul",
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN)));

        runTest("Blank member ID rejected", () ->
                expectException(() -> new RentPayment(
                        "   ", "Atul",
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN)));


        // AMOUNT VALIDATION

        runTest("Null amount rejected", () ->
                expectException(() -> new RentPayment(
                        "Rahul", "Atul", null,
                        RentPaymentMode.ADMIN)));

        runTest("Zero amount rejected", () ->
                expectException(() -> createPayment("0")));

        runTest("Negative amount rejected", () ->
                expectException(() -> createPayment("-600")));

        runTest("Invalid decimal precision rejected", () ->
                expectException(() -> createPayment("600.123")));

        runTest("Fraction of a cent rejected", () ->
                expectException(() -> createPayment("0.001")));


        // PAYMENT MODE VALIDATION

        runTest("Null payment mode rejected", () ->
                expectException(() -> new RentPayment(
                        "Rahul", "Atul",
                        new BigDecimal("600"), null)));


        // ADMIN RECIPIENT VALIDATION

        runTest("Null admin recipient rejected", () ->
                expectException(() -> new RentPayment(
                        "Rahul", null,
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN)));

        runTest("Empty admin recipient rejected", () ->
                expectException(() -> new RentPayment(
                        "Rahul", "",
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN)));

        runTest("Blank admin recipient rejected", () ->
                expectException(() -> new RentPayment(
                        "Rahul", "   ",
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN)));


        // LANDLORD RECIPIENT VALIDATION

        runTest("Blank landlord recipient rejected", () ->
                expectException(() -> new RentPayment(
                        "Rahul", "   ",
                        new BigDecimal("600"),
                        RentPaymentMode.LANDLORD)));


        // SELF-PAYMENT VALIDATION

        runTest("Admin self-payment rejected", () ->
                expectException(() -> new RentPayment(
                        "Atul", new String("Atul"),
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN)));


        // FINAL SUMMARY

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }


    // HELPER METHODS

    private static RentPayment createPayment(String amount) {
        return new RentPayment(
                "Rahul",
                "Atul",
                new BigDecimal(amount),
                RentPaymentMode.ADMIN
        );
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    "Expected: " + expected +
                            ", Actual: " + actual
            );
        }
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        if (new BigDecimal(expected).compareTo(actual) != 0) {
            throw new AssertionError(
                    "Expected amount: " + expected +
                            ", Actual: " + actual
            );
        }
    }

    private static void expectException(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return;
        }

        throw new AssertionError(
                "Expected IllegalArgumentException"
        );
    }

    private static void runTest(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println(
                    "FAIL: " + name + " - " + e.getMessage()
            );
        }
    }
}
