import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

public class MonthlyBillServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final MonthlyBillService service =
            new MonthlyBillService();

    private static final YearMonth MONTH = YearMonth.of(2026, 12);

    private static final List<String> IDS =
            List.of("M1", "M2", "M3");

    private static final List<MemberBalance> BALANCES = List.of(
            balance("M1", "200", "100"),
            balance("M2", "100", "100"),
            balance("M3", "0", "100")
    );

    private static final List<RentSplit> RENTS = List.of(
            rent("M1", "500"),
            rent("M2", "500"),
            rent("M3", "500")
    );

    public static void main(String[] args) {

        runTest("Normal monthly bill generation", () -> {
            List<MonthlyBill> bills = generate(IDS, BALANCES, RENTS);

            assertSize(3, bills);

            assertAmount("400", bills.get(0).getFinalPayableAmount());
            assertAmount("500", bills.get(1).getFinalPayableAmount());
            assertAmount("600", bills.get(2).getFinalPayableAmount());
        });

        runTest("Correct member order", () -> {
            List<MonthlyBill> bills = generate(IDS, BALANCES, RENTS);

            for (int i = 0; i < IDS.size(); i++) {
                if (!IDS.get(i).equals(bills.get(i).getMemberId())) {
                    throw new AssertionError("Incorrect member order");
                }
            }
        });

        runTest("Shuffled input lists", () -> {
            List<MemberBalance> shuffledBalances =
                    new ArrayList<>(BALANCES);

            List<RentSplit> shuffledRents =
                    new ArrayList<>(RENTS);

            Collections.reverse(shuffledBalances);
            Collections.rotate(shuffledRents, 1);

            List<MonthlyBill> bills =
                    generate(IDS, shuffledBalances, shuffledRents);

            assertAmount("400", bills.get(0).getFinalPayableAmount());
            assertAmount("500", bills.get(1).getFinalPayableAmount());
            assertAmount("600", bills.get(2).getFinalPayableAmount());
        });

        runTest("Billing month preserved", () -> {
            for (MonthlyBill bill : generate(IDS, BALANCES, RENTS)) {
                if (!MONTH.equals(bill.getBillingMonth())) {
                    throw new AssertionError("Incorrect billing month");
                }
            }
        });

        runTest("Total payable amount", () -> {
            BigDecimal total = BigDecimal.ZERO;

            for (MonthlyBill bill : generate(IDS, BALANCES, RENTS)) {
                total = total.add(bill.getFinalPayableAmount());
            }

            assertAmount("1500", total);
        });

        runTest("No household expenses", () -> {
            List<MemberBalance> balances = List.of(
                    balance("M1", "0", "0"),
                    balance("M2", "0", "0"),
                    balance("M3", "0", "0")
            );

            for (MonthlyBill bill : generate(IDS, balances, RENTS)) {
                assertAmount("500", bill.getFinalPayableAmount());
            }
        });

        runTest("Negative payable amount", () -> {
            List<MonthlyBill> bills = generate(
                    List.of("M1", "M2"),
                    List.of(
                            balance("M1", "800", "400"),
                            balance("M2", "0", "400")
                    ),
                    List.of(
                            rent("M1", "200"),
                            rent("M2", "200")
                    )
            );

            assertAmount("-200", bills.get(0).getFinalPayableAmount());
            assertAmount("600", bills.get(1).getFinalPayableAmount());
        });

        runTest("Zero payable amount", () -> {
            List<MonthlyBill> bills = generate(
                    List.of("M1", "M2"),
                    List.of(
                            balance("M1", "400", "200"),
                            balance("M2", "0", "200")
                    ),
                    List.of(
                            rent("M1", "200"),
                            rent("M2", "200")
                    )
            );

            assertAmount("0", bills.get(0).getFinalPayableAmount());
            assertAmount("400", bills.get(1).getFinalPayableAmount());
        });

        runTest("Decimal accuracy", () -> {
            List<MonthlyBill> bills = generate(
                    List.of("M1"),
                    List.of(balance("M1", "50.25", "50.25")),
                    List.of(rent("M1", "333.33"))
            );

            assertAmount("333.33", bills.get(0).getFinalPayableAmount());
        });

        runTest("Custom rent amounts", () -> {
            List<RentSplit> customRents = List.of(
                    rent("M1", "700"),
                    rent("M2", "500"),
                    rent("M3", "300")
            );

            List<MonthlyBill> bills =
                    generate(IDS, BALANCES, customRents);

            assertAmount("600", bills.get(0).getFinalPayableAmount());
            assertAmount("500", bills.get(1).getFinalPayableAmount());
            assertAmount("400", bills.get(2).getFinalPayableAmount());
        });

        runTest("Null member list", () ->
                expectException(() ->
                        generate(null, BALANCES, RENTS)));

        runTest("Empty member list", () ->
                expectException(() ->
                        generate(List.of(), BALANCES, RENTS)));

        runTest("Null balance list", () ->
                expectException(() ->
                        generate(IDS, null, RENTS)));

        runTest("Empty balance list", () ->
                expectException(() ->
                        generate(IDS, List.of(), RENTS)));

        runTest("Null rent list", () ->
                expectException(() ->
                        generate(IDS, BALANCES, null)));

        runTest("Empty rent list", () ->
                expectException(() ->
                        generate(IDS, BALANCES, List.of())));

        runTest("Null billing month", () ->
                expectException(() ->
                        service.generateMonthlyBills(
                                IDS, BALANCES, RENTS, null)));

        runTest("Null member ID", () ->
                expectException(() ->
                        generate(
                                Arrays.asList("M1", null, "M3"),
                                BALANCES, RENTS)));

        runTest("Blank member ID", () ->
                expectException(() ->
                        generate(
                                List.of("M1", "  ", "M3"),
                                BALANCES, RENTS)));

        runTest("Duplicate member IDs", () ->
                expectException(() ->
                        generate(
                                List.of("M1", "M1", "M3"),
                                BALANCES, RENTS)));

        runTest("Null MemberBalance object", () -> {
            List<MemberBalance> invalid = new ArrayList<>(BALANCES);
            invalid.set(1, null);

            expectException(() -> generate(IDS, invalid, RENTS));
        });

        runTest("Null RentSplit object", () -> {
            List<RentSplit> invalid = new ArrayList<>(RENTS);
            invalid.set(1, null);

            expectException(() -> generate(IDS, BALANCES, invalid));
        });

        runTest("Duplicate MemberBalance", () -> {
            List<MemberBalance> invalid = new ArrayList<>(BALANCES);
            invalid.add(balance("M1", "300", "100"));

            expectException(() -> generate(IDS, invalid, RENTS));
        });

        runTest("Duplicate RentSplit", () -> {
            List<RentSplit> invalid = new ArrayList<>(RENTS);
            invalid.add(rent("M1", "700"));

            expectException(() -> generate(IDS, BALANCES, invalid));
        });

        runTest("Missing MemberBalance", () ->
                expectException(() ->
                        generate(
                                IDS,
                                BALANCES.subList(0, 2),
                                RENTS)));

        runTest("Missing RentSplit", () ->
                expectException(() ->
                        generate(
                                IDS,
                                BALANCES,
                                RENTS.subList(0, 2))));

        runTest("Extra MemberBalance", () -> {
            List<MemberBalance> invalid = new ArrayList<>(BALANCES);
            invalid.add(balance("M4", "0", "0"));

            expectException(() -> generate(IDS, invalid, RENTS));
        });

        runTest("Extra RentSplit", () -> {
            List<RentSplit> invalid = new ArrayList<>(RENTS);
            invalid.add(rent("M4", "100"));

            expectException(() -> generate(IDS, BALANCES, invalid));
        });

        runTest("Same size but incorrect balance IDs", () -> {
            List<MemberBalance> invalid = new ArrayList<>(BALANCES);
            invalid.set(2, balance("M4", "0", "100"));

            expectException(() -> generate(IDS, invalid, RENTS));
        });

        runTest("Same size but incorrect rent IDs", () -> {
            List<RentSplit> invalid = new ArrayList<>(RENTS);
            invalid.set(2, rent("M4", "500"));

            expectException(() -> generate(IDS, BALANCES, invalid));
        });

        runTest("Input lists remain unchanged", () -> {
            List<String> ids = new ArrayList<>(IDS);
            List<MemberBalance> balances = new ArrayList<>(BALANCES);
            List<RentSplit> rents = new ArrayList<>(RENTS);

            generate(ids, balances, rents);

            if (!ids.equals(IDS)
                    || !balances.equals(BALANCES)
                    || !rents.equals(RENTS)) {

                throw new AssertionError("Input lists were modified");
            }
        });

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }

    private static List<MonthlyBill> generate(
            List<String> ids,
            List<MemberBalance> balances,
            List<RentSplit> rents) {

        return service.generateMonthlyBills(
                ids, balances, rents, MONTH);
    }

    private static MemberBalance balance(
            String id, String paid, String share) {

        return new MemberBalance(
                id, new BigDecimal(paid), new BigDecimal(share));
    }

    private static RentSplit rent(String id, String amount) {

        return new RentSplit(id, new BigDecimal(amount));
    }

    private static void assertAmount(
            String expected, BigDecimal actual) {

        if (new BigDecimal(expected).compareTo(actual) != 0) {
            throw new AssertionError(
                    "Expected: " + expected + ", Actual: " + actual);
        }
    }

    private static void assertSize(
            int expected, List<MonthlyBill> bills) {

        if (bills.size() != expected) {
            throw new AssertionError(
                    "Expected size: " + expected +
                            ", Actual: " + bills.size());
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