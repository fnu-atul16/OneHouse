
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class MonthlySettlementResultTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final String HOUSE_ID = "house-101";

    private static final YearMonth BILLING_MONTH =
            YearMonth.of(2027, 1);

    public static void main(String[] args) {

        // VALID RESULT TESTS

        runTest("Valid centralized result", () -> {

            MonthlySettlementResult result =
                    createCentralizedResult();

            assertEquals(HOUSE_ID, result.getHouseId());
            assertEquals(BILLING_MONTH, result.getYearMonth());

            assertEquals(SettlementMode.CENTRALIZED,
                    result.getSettlementMode());

            assertEquals(2, result.getMonthlyBills().size());
            assertEquals(1, result.getSettlements().size());
            assertEquals(0, result.getRentPayments().size());
        });

        runTest("Valid peer-to-peer admin result", () -> {

            MonthlySettlementResult result =
                    createPeerToPeerResult();

            assertEquals(HOUSE_ID, result.getHouseId());
            assertEquals(BILLING_MONTH, result.getYearMonth());

            assertEquals(SettlementMode.PEER_TO_PEER,
                    result.getSettlementMode());

            assertEquals(2, result.getMonthlyBills().size());
            assertEquals(1, result.getSettlements().size());
            assertEquals(1, result.getRentPayments().size());

            assertEquals(RentPaymentMode.ADMIN,
                    result.getRentPayments()
                            .get(0).getRentPaymentMode());
        });

        runTest("Valid peer-to-peer landlord result", () -> {

            List<RentPayment> rentPayments = List.of(
                    new RentPayment(
                            "Atul",
                            null,
                            new BigDecimal("600"),
                            RentPaymentMode.LANDLORD),

                    new RentPayment(
                            "Rahul",
                            null,
                            new BigDecimal("600"),
                            RentPaymentMode.LANDLORD)
            );

            MonthlySettlementResult result =
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            rentPayments
                    );

            assertEquals(2, result.getRentPayments().size());

            for (RentPayment payment : result.getRentPayments()) {

                assertEquals(null, payment.getRecipientId());

                assertEquals(RentPaymentMode.LANDLORD,
                        payment.getRentPaymentMode());
            }
        });

        runTest("Empty payment lists allowed", () -> {

            MonthlyBill bill = new MonthlyBill(
                    "Atul",
                    BigDecimal.ZERO,
                    new BigDecimal("1200"),
                    BigDecimal.ZERO,
                    BILLING_MONTH
            );

            MonthlySettlementResult result =
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            List.of(bill),
                            List.of(),
                            List.of()
                    );

            assertEquals(0, result.getSettlements().size());
            assertEquals(0, result.getRentPayments().size());
        });


        // BASIC CONSTRUCTOR VALIDATIONS

        runTest("Null house ID rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            null,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Empty house ID rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            "",
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Blank house ID rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            "   ",
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Null billing month rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            null,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Null settlement mode rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            null,
                            createMonthlyBills(),
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Null monthly bills rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            null,
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Empty monthly bills rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            List.of(),
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Null settlements rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            null,
                            createRentPayments()
                    ));
        });

        runTest("Null rent payments rejected", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            null
                    ));
        });


        // NULL ELEMENT VALIDATIONS

        runTest("Null monthly bill element rejected", () -> {

            List<MonthlyBill> bills = Arrays.asList(
                    createMonthlyBills().get(0),
                    null
            );

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            bills,
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Null settlement element rejected", () -> {

            List<Settlement> settlements = Arrays.asList(
                    createSettlements().get(0),
                    null
            );

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            settlements,
                            createRentPayments()
                    ));
        });

        runTest("Null rent payment element rejected", () -> {

            List<RentPayment> rentPayments = Arrays.asList(
                    createRentPayments().get(0),
                    null
            );

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            rentPayments
                    ));
        });


        // BILLING MONTH VALIDATIONS

        runTest("Different billing month rejected", () -> {

            MonthlyBill wrongMonthBill = new MonthlyBill(
                    "Atul",
                    new BigDecimal("100"),
                    new BigDecimal("600"),
                    new BigDecimal("200"),
                    BILLING_MONTH.minusMonths(1)
            );

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            List.of(wrongMonthBill),
                            createSettlements(),
                            createRentPayments()
                    ));
        });

        runTest("Mixed billing months rejected", () -> {

            List<MonthlyBill> bills =
                    new ArrayList<>(createMonthlyBills());

            bills.add(new MonthlyBill(
                    "Aman",
                    new BigDecimal("100"),
                    new BigDecimal("600"),
                    BigDecimal.ZERO,
                    BILLING_MONTH.minusYears(1)
            ));

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            bills,
                            createSettlements(),
                            createRentPayments()
                    ));
        });


        // BUSINESS RULE VALIDATION

        runTest("Centralized mode rejects rent payments", () -> {

            expectIllegalArgument(() ->
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.CENTRALIZED,
                            createMonthlyBills(),
                            createCentralizedSettlements(),
                            createRentPayments()
                    ));
        });


        // DEFENSIVE COPYING TESTS

        runTest("Monthly bills defensively copied", () -> {

            List<MonthlyBill> originalBills =
                    new ArrayList<>(createMonthlyBills());

            List<MonthlyBill> expected =
                    new ArrayList<>(originalBills);

            MonthlySettlementResult result =
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            originalBills,
                            createSettlements(),
                            createRentPayments()
                    );

            originalBills.clear();

            assertEquals(0, originalBills.size());
            assertEquals(2, result.getMonthlyBills().size());
            assertEquals(expected, result.getMonthlyBills());
        });

        runTest("Settlements defensively copied", () -> {

            List<Settlement> originalSettlements =
                    new ArrayList<>(createSettlements());

            List<Settlement> expected =
                    new ArrayList<>(originalSettlements);

            MonthlySettlementResult result =
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            originalSettlements,
                            createRentPayments()
                    );

            originalSettlements.clear();

            assertEquals(0, originalSettlements.size());
            assertEquals(1, result.getSettlements().size());
            assertEquals(expected, result.getSettlements());
        });

        runTest("Rent payments defensively copied", () -> {

            List<RentPayment> originalRentPayments =
                    new ArrayList<>(createRentPayments());

            List<RentPayment> expected =
                    new ArrayList<>(originalRentPayments);

            MonthlySettlementResult result =
                    new MonthlySettlementResult(
                            HOUSE_ID,
                            BILLING_MONTH,
                            SettlementMode.PEER_TO_PEER,
                            createMonthlyBills(),
                            createSettlements(),
                            originalRentPayments
                    );

            originalRentPayments.clear();

            assertEquals(0, originalRentPayments.size());
            assertEquals(1, result.getRentPayments().size());
            assertEquals(expected, result.getRentPayments());
        });


        // UNMODIFIABLE GETTER LIST TESTS

        runTest("Monthly bill getter list cannot be modified", () -> {

            MonthlySettlementResult result =
                    createPeerToPeerResult();

            expectUnsupportedOperation(() ->
                    result.getMonthlyBills().add(
                            createMonthlyBills().get(0)));

            expectUnsupportedOperation(() ->
                    result.getMonthlyBills().remove(0));

            expectUnsupportedOperation(() ->
                    result.getMonthlyBills().clear());

            assertEquals(2, result.getMonthlyBills().size());
        });

        runTest("Settlement getter list cannot be modified", () -> {

            MonthlySettlementResult result =
                    createPeerToPeerResult();

            expectUnsupportedOperation(() ->
                    result.getSettlements().add(
                            createSettlements().get(0)));

            expectUnsupportedOperation(() ->
                    result.getSettlements().remove(0));

            expectUnsupportedOperation(() ->
                    result.getSettlements().clear());

            assertEquals(1, result.getSettlements().size());
        });

        runTest("Rent payment getter list cannot be modified", () -> {

            MonthlySettlementResult result =
                    createPeerToPeerResult();

            expectUnsupportedOperation(() ->
                    result.getRentPayments().add(
                            createRentPayments().get(0)));

            expectUnsupportedOperation(() ->
                    result.getRentPayments().remove(0));

            expectUnsupportedOperation(() ->
                    result.getRentPayments().clear());

            assertEquals(1, result.getRentPayments().size());
        });


        // FINAL SUMMARY

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }


    // TEST FIXTURES

    private static List<MonthlyBill> createMonthlyBills() {

        return List.of(

                new MonthlyBill(
                        "Atul",
                        new BigDecimal("100"),
                        new BigDecimal("600"),
                        new BigDecimal("200"),
                        BILLING_MONTH),

                new MonthlyBill(
                        "Rahul",
                        new BigDecimal("100"),
                        new BigDecimal("600"),
                        BigDecimal.ZERO,
                        BILLING_MONTH)
        );
    }

    private static List<Settlement> createSettlements() {

        return List.of(
                new Settlement(
                        "Rahul",
                        "Atul",
                        new BigDecimal("100")
                )
        );
    }

    private static List<Settlement> createCentralizedSettlements() {

        return List.of(
                new Settlement(
                        "Rahul",
                        "Atul",
                        new BigDecimal("700")
                )
        );
    }

    private static List<RentPayment> createRentPayments() {

        return List.of(
                new RentPayment(
                        "Rahul",
                        "Atul",
                        new BigDecimal("600"),
                        RentPaymentMode.ADMIN
                )
        );
    }

    private static MonthlySettlementResult createPeerToPeerResult() {

        return new MonthlySettlementResult(
                HOUSE_ID,
                BILLING_MONTH,
                SettlementMode.PEER_TO_PEER,
                createMonthlyBills(),
                createSettlements(),
                createRentPayments()
        );
    }

    private static MonthlySettlementResult createCentralizedResult() {

        return new MonthlySettlementResult(
                HOUSE_ID,
                BILLING_MONTH,
                SettlementMode.CENTRALIZED,
                createMonthlyBills(),
                createCentralizedSettlements(),
                List.of()
        );
    }


    // ASSERTION HELPERS

    private static void assertEquals(
            Object expected, Object actual) {

        if (!Objects.equals(expected, actual)) {

            throw new AssertionError(
                    "Expected: " + expected +
                            ", Actual: " + actual
            );
        }
    }

    private static void expectIllegalArgument(Runnable action) {

        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return;
        }

        throw new AssertionError(
                "Expected IllegalArgumentException"
        );
    }

    private static void expectUnsupportedOperation(
            Runnable action) {

        try {
            action.run();
        } catch (UnsupportedOperationException e) {
            return;
        }

        throw new AssertionError(
                "Expected UnsupportedOperationException"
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
