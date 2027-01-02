
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class RentPaymentServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final RentPaymentService service =
            new RentPaymentService();

    public static void main(String[] args) {

        // ADMIN PAYMENT TESTS

        runTest("Equal rent payment to admin", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("800", "800", "800"));

            assertEquals(2, payments.size());
            assertAmount("1600", totalPayments(payments));

            assertPayment(payments.get(0),
                    f.rahul.getMemberId(),
                    f.admin.getMemberId(),
                    "800", RentPaymentMode.ADMIN);

            assertPayment(payments.get(1),
                    f.aman.getMemberId(),
                    f.admin.getMemberId(),
                    "800", RentPaymentMode.ADMIN);
        });

        runTest("Custom rent payment to admin", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("1000", "800", "600"));

            assertEquals(2, payments.size());

            assertPayment(payments.get(0),
                    f.rahul.getMemberId(),
                    f.admin.getMemberId(),
                    "800", RentPaymentMode.ADMIN);

            assertPayment(payments.get(1),
                    f.aman.getMemberId(),
                    f.admin.getMemberId(),
                    "600", RentPaymentMode.ADMIN);

            assertAmount("1400", totalPayments(payments));
        });

        runTest("Admin self-payment skipped", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("800", "800", "800"));

            for (RentPayment payment : payments) {
                if (payment.getMemberId().equals(
                        f.admin.getMemberId())) {
                    throw new AssertionError(
                            "Admin self-payment generated");
                }
            }
        });

        runTest("Zero member rent skipped in admin mode", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("1200", "0", "1200"));

            assertEquals(1, payments.size());

            assertPayment(payments.get(0),
                    f.aman.getMemberId(),
                    f.admin.getMemberId(),
                    "1200", RentPaymentMode.ADMIN);
        });

        runTest("Admin with zero rent share", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("0", "1200", "1200"));

            assertEquals(2, payments.size());
            assertAmount("2400", totalPayments(payments));
        });

        runTest("Admin pays entire house rent", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("2400", "0", "0"));

            assertEquals(0, payments.size());
        });

        runTest("Single member admin house", () -> {
            HouseMember admin = createMember("Atul");

            House house = new House(
                    "Single House",
                    new BigDecimal("2400"),
                    SettlementMode.PEER_TO_PEER,
                    admin,
                    RentPaymentMode.ADMIN);

            List<RentSplit> splits = List.of(
                    new RentSplit(admin.getMemberId(),
                            new BigDecimal("2400")));

            assertEquals(0,
                    service.generateRentPayments(
                            house, splits).size());
        });


        // LANDLORD PAYMENT TESTS

        runTest("Equal rent payment to landlord", () -> {
            Fixture f = new Fixture(RentPaymentMode.LANDLORD);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("800", "800", "800"));

            assertEquals(3, payments.size());
            assertAmount("2400", totalPayments(payments));

            assertPayment(payments.get(0),
                    f.admin.getMemberId(), null,
                    "800", RentPaymentMode.LANDLORD);

            assertPayment(payments.get(1),
                    f.rahul.getMemberId(), null,
                    "800", RentPaymentMode.LANDLORD);

            assertPayment(payments.get(2),
                    f.aman.getMemberId(), null,
                    "800", RentPaymentMode.LANDLORD);
        });

        runTest("Custom rent payment to landlord", () -> {
            Fixture f = new Fixture(RentPaymentMode.LANDLORD);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("1000", "800", "600"));

            assertEquals(3, payments.size());

            assertPayment(payments.get(0),
                    f.admin.getMemberId(), null,
                    "1000", RentPaymentMode.LANDLORD);

            assertPayment(payments.get(1),
                    f.rahul.getMemberId(), null,
                    "800", RentPaymentMode.LANDLORD);

            assertPayment(payments.get(2),
                    f.aman.getMemberId(), null,
                    "600", RentPaymentMode.LANDLORD);

            assertAmount("2400", totalPayments(payments));
        });

        runTest("Zero rent skipped in landlord mode", () -> {
            Fixture f = new Fixture(RentPaymentMode.LANDLORD);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("1200", "0", "1200"));

            assertEquals(2, payments.size());
            assertAmount("2400", totalPayments(payments));

            assertPayment(payments.get(0),
                    f.admin.getMemberId(), null,
                    "1200", RentPaymentMode.LANDLORD);

            assertPayment(payments.get(1),
                    f.aman.getMemberId(), null,
                    "1200", RentPaymentMode.LANDLORD);
        });

        runTest("Single member landlord house", () -> {
            HouseMember admin = createMember("Atul");

            House house = new House(
                    "Single House",
                    new BigDecimal("2400"),
                    SettlementMode.PEER_TO_PEER,
                    admin,
                    RentPaymentMode.LANDLORD);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            house,
                            List.of(new RentSplit(
                                    admin.getMemberId(),
                                    new BigDecimal("2400"))));

            assertEquals(1, payments.size());

            assertPayment(payments.get(0),
                    admin.getMemberId(), null,
                    "2400", RentPaymentMode.LANDLORD);
        });

        runTest("Decimal rent amounts preserved", () -> {
            Fixture f = new Fixture(RentPaymentMode.LANDLORD);

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house,
                            f.splits("799.99", "800.01", "800.00"));

            assertEquals(3, payments.size());
            assertAmount("799.99", payments.get(0).getAmount());
            assertAmount("800.01", payments.get(1).getAmount());
            assertAmount("800.00", payments.get(2).getAmount());
            assertAmount("2400", totalPayments(payments));
        });


        // INPUT VALIDATION TESTS

        runTest("Null house rejected", () ->
                expectException(() ->
                        service.generateRentPayments(
                                null, new ArrayList<>())));

        runTest("Centralized house rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            f.house.setSettlementMode(SettlementMode.CENTRALIZED);

            expectException(() ->
                    service.generateRentPayments(
                            f.house, f.splits("800", "800", "800")));
        });

        runTest("Null rent split list rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateRentPayments(f.house, null));
        });

        runTest("Empty rent split list rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateRentPayments(
                            f.house, new ArrayList<>()));
        });

        runTest("Null rent split object rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentSplit> splits = Arrays.asList(
                    new RentSplit(f.admin.getMemberId(),
                            new BigDecimal("800")),
                    null,
                    new RentSplit(f.aman.getMemberId(),
                            new BigDecimal("1600")));

            expectException(() ->
                    service.generateRentPayments(f.house, splits));
        });

        runTest("Duplicate member rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentSplit> splits = List.of(
                    new RentSplit(f.admin.getMemberId(),
                            new BigDecimal("800")),
                    new RentSplit(f.rahul.getMemberId(),
                            new BigDecimal("800")),
                    new RentSplit(f.rahul.getMemberId(),
                            new BigDecimal("800")));

            expectException(() ->
                    service.generateRentPayments(f.house, splits));
        });

        runTest("Unknown member rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentSplit> splits = List.of(
                    new RentSplit(f.admin.getMemberId(),
                            new BigDecimal("800")),
                    new RentSplit(f.rahul.getMemberId(),
                            new BigDecimal("800")),
                    new RentSplit("unknown-member",
                            new BigDecimal("800")));

            expectException(() ->
                    service.generateRentPayments(f.house, splits));
        });

        runTest("Missing member rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentSplit> splits = List.of(
                    new RentSplit(f.admin.getMemberId(),
                            new BigDecimal("1200")),
                    new RentSplit(f.rahul.getMemberId(),
                            new BigDecimal("1200")));

            expectException(() ->
                    service.generateRentPayments(f.house, splits));
        });

        runTest("Total rent below house rent rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateRentPayments(
                            f.house, f.splits("700", "700", "700")));
        });

        runTest("Total rent above house rent rejected", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateRentPayments(
                            f.house, f.splits("900", "900", "900")));
        });


        // CONFIGURATION AND CONSISTENCY TESTS

        runTest("Admin transfer changes payment recipient", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            f.house.transferAdmin(f.rahul.getMemberId());

            List<RentPayment> payments =
                    service.generateRentPayments(
                            f.house, f.splits("800", "800", "800"));

            assertEquals(2, payments.size());

            assertPayment(payments.get(0),
                    f.admin.getMemberId(),
                    f.rahul.getMemberId(),
                    "800", RentPaymentMode.ADMIN);

            assertPayment(payments.get(1),
                    f.aman.getMemberId(),
                    f.rahul.getMemberId(),
                    "800", RentPaymentMode.ADMIN);
        });

        runTest("Changing rent payment mode changes instructions", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentSplit> splits =
                    f.splits("800", "800", "800");

            List<RentPayment> adminPayments =
                    service.generateRentPayments(f.house, splits);

            assertEquals(2, adminPayments.size());

            f.house.setRentPaymentMode(RentPaymentMode.LANDLORD);

            List<RentPayment> landlordPayments =
                    service.generateRentPayments(f.house, splits);

            assertEquals(3, landlordPayments.size());
            assertAmount("2400", totalPayments(landlordPayments));

            for (RentPayment payment : landlordPayments) {
                assertEquals(null, payment.getRecipientId());
                assertEquals(RentPaymentMode.LANDLORD,
                        payment.getRentPaymentMode());
            }

            // Previously generated instructions remain unchanged
            assertEquals(f.admin.getMemberId(),
                    adminPayments.get(0).getRecipientId());

            assertEquals(RentPaymentMode.ADMIN,
                    adminPayments.get(0).getRentPaymentMode());
        });

        runTest("Original rent split list remains unchanged", () -> {
            Fixture f = new Fixture(RentPaymentMode.ADMIN);

            List<RentSplit> splits = new ArrayList<>(
                    f.splits("800", "800", "800"));

            List<RentSplit> original = new ArrayList<>(splits);

            service.generateRentPayments(f.house, splits);

            assertEquals(original, splits);
            assertEquals(3, splits.size());

            for (RentSplit split : splits) {
                assertAmount("800", split.getRentAmount());
            }
        });


        // FINAL SUMMARY

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }


    // TEST FIXTURE

    private static class Fixture {

        private final HouseMember admin = createMember("Atul");
        private final HouseMember rahul = createMember("Rahul");
        private final HouseMember aman = createMember("Aman");

        private final House house;

        private Fixture(RentPaymentMode mode) {

            house = new House(
                    "Queens House",
                    new BigDecimal("2400"),
                    SettlementMode.PEER_TO_PEER,
                    admin,
                    mode);

            house.addMember(rahul);
            house.addMember(aman);
        }

        private List<RentSplit> splits(
                String adminRent,
                String rahulRent,
                String amanRent) {

            return List.of(
                    new RentSplit(admin.getMemberId(),
                            new BigDecimal(adminRent)),
                    new RentSplit(rahul.getMemberId(),
                            new BigDecimal(rahulRent)),
                    new RentSplit(aman.getMemberId(),
                            new BigDecimal(amanRent))
            );
        }
    }


    // HELPER METHODS

    private static HouseMember createMember(String name) {
        return new HouseMember(
                name,
                name.toLowerCase() + "@example.com",
                "1234567890",
                "2003-09-16"
        );
    }

    private static BigDecimal totalPayments(
            List<RentPayment> payments) {

        BigDecimal total = BigDecimal.ZERO;

        for (RentPayment payment : payments) {
            total = total.add(payment.getAmount());
        }

        return total;
    }

    private static void assertPayment(
            RentPayment payment,
            String memberId,
            String recipientId,
            String amount,
            RentPaymentMode mode) {

        assertEquals(memberId, payment.getMemberId());
        assertEquals(recipientId, payment.getRecipientId());
        assertAmount(amount, payment.getAmount());
        assertEquals(mode, payment.getRentPaymentMode());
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
