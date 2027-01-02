
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MonthlySettlementServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final YearMonth MONTH =
            YearMonth.of(2027, 1);

    private static final MonthlySettlementService service =
            createService();

    public static void main(String[] args) {

        // CENTRALIZED SETTLEMENT TESTS

        runTest("Centralized equal rent with expenses", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result = calculate(
                    f, List.of(f.expense("300")));

            assertEquals(f.house.getHouseId(), result.getHouseId());
            assertEquals(MONTH, result.getYearMonth());

            assertEquals(SettlementMode.CENTRALIZED,
                    result.getSettlementMode());

            assertEquals(3, result.getMonthlyBills().size());
            assertEquals(2, result.getSettlements().size());
            assertEquals(0, result.getRentPayments().size());

            assertAmount("600",
                    findBill(result, f.admin).getFinalPayableAmount());

            assertAmount("900",
                    findBill(result, f.rahul).getFinalPayableAmount());

            assertAmount("900",
                    findBill(result, f.aman).getFinalPayableAmount());

            assertSettlement(result, f.rahul, f.admin, "900");
            assertSettlement(result, f.aman, f.admin, "900");
        });

        runTest("Centralized without expenses", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result =
                    calculate(f, List.of());

            assertEquals(3, result.getMonthlyBills().size());
            assertEquals(2, result.getSettlements().size());
            assertEquals(0, result.getRentPayments().size());

            assertSettlement(result, f.rahul, f.admin, "800");
            assertSettlement(result, f.aman, f.admin, "800");

            assertAmount("2400", totalBills(result));
        });

        runTest("Centralized reimbursement to member", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            Expense expense = createExpense(
                    f.rahul, "1500", MONTH.atDay(5));

            MonthlySettlementResult result =
                    calculate(f, List.of(expense));

            assertAmount("-200",
                    findBill(result, f.rahul)
                            .getFinalPayableAmount());

            assertSettlement(result, f.admin, f.rahul, "200");
            assertSettlement(result, f.aman, f.admin, "1300");

            assertEquals(0, result.getRentPayments().size());
        });

        runTest("Centralized single member house", () -> {

            HouseMember admin = createMember("Atul");

            House house = new House(
                    "Single House",
                    new BigDecimal("2400"),
                    SettlementMode.CENTRALIZED,
                    admin,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result =
                    service.generateMonthlySettlement(
                            house,
                            List.of(),
                            MONTH,
                            RentSplitType.EQUAL,
                            null
                    );

            assertEquals(1, result.getMonthlyBills().size());
            assertEquals(0, result.getSettlements().size());
            assertEquals(0, result.getRentPayments().size());

            assertAmount("2400", totalBills(result));
        });


        // PEER-TO-PEER ADMIN RENT TESTS

        runTest("P2P admin rent with expenses", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result =
                    calculate(f, List.of(f.expense("300")));

            assertEquals(2, result.getSettlements().size());
            assertEquals(2, result.getRentPayments().size());

            assertSettlement(result, f.rahul, f.admin, "100");
            assertSettlement(result, f.aman, f.admin, "100");

            assertRentPayment(
                    result, f.rahul,
                    f.admin.getMemberId(),
                    "800", RentPaymentMode.ADMIN);

            assertRentPayment(
                    result, f.aman,
                    f.admin.getMemberId(),
                    "800", RentPaymentMode.ADMIN);

            assertAmount("1600", totalRentPayments(result));
        });

        runTest("P2P admin rent without expenses", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result =
                    calculate(f, List.of());

            assertEquals(0, result.getSettlements().size());
            assertEquals(2, result.getRentPayments().size());

            assertAmount("1600", totalRentPayments(result));
            assertAmount("2400", totalBills(result));
        });

        runTest("P2P admin self-payment prevented", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result =
                    calculate(f, List.of(f.expense("300")));

            for (RentPayment payment : result.getRentPayments()) {

                if (payment.getMemberId().equals(
                        f.admin.getMemberId())) {

                    throw new AssertionError(
                            "Admin self-payment generated");
                }
            }
        });


        // PEER-TO-PEER LANDLORD RENT TESTS

        runTest("P2P landlord rent with expenses", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            MonthlySettlementResult result =
                    calculate(f, List.of(f.expense("300")));

            assertEquals(2, result.getSettlements().size());
            assertEquals(3, result.getRentPayments().size());

            assertSettlement(result, f.rahul, f.admin, "100");
            assertSettlement(result, f.aman, f.admin, "100");

            assertRentPayment(
                    result, f.admin, null,
                    "800", RentPaymentMode.LANDLORD);

            assertRentPayment(
                    result, f.rahul, null,
                    "800", RentPaymentMode.LANDLORD);

            assertRentPayment(
                    result, f.aman, null,
                    "800", RentPaymentMode.LANDLORD);

            assertAmount("2400", totalRentPayments(result));
        });

        runTest("P2P landlord rent without expenses", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            MonthlySettlementResult result =
                    calculate(f, List.of());

            assertEquals(0, result.getSettlements().size());
            assertEquals(3, result.getRentPayments().size());

            assertAmount("2400", totalRentPayments(result));
        });

        runTest("Unregistered landlord recipient is null", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            MonthlySettlementResult result =
                    calculate(f, List.of());

            for (RentPayment payment : result.getRentPayments()) {

                assertEquals(null, payment.getRecipientId());

                assertEquals(RentPaymentMode.LANDLORD,
                        payment.getRentPaymentMode());
            }
        });


        // CUSTOM RENT TESTS

        runTest("Centralized custom rent", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result =
                    service.generateMonthlySettlement(
                            f.house,
                            List.of(f.expense("300")),
                            MONTH,
                            RentSplitType.CUSTOM,
                            f.customRents("1000", "800", "600")
                    );

            assertAmount("800",
                    findBill(result, f.admin)
                            .getFinalPayableAmount());

            assertAmount("900",
                    findBill(result, f.rahul)
                            .getFinalPayableAmount());

            assertAmount("700",
                    findBill(result, f.aman)
                            .getFinalPayableAmount());

            assertSettlement(result, f.rahul, f.admin, "900");
            assertSettlement(result, f.aman, f.admin, "700");

            assertEquals(0, result.getRentPayments().size());
        });

        runTest("P2P admin custom rent", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.ADMIN);

            MonthlySettlementResult result =
                    service.generateMonthlySettlement(
                            f.house,
                            List.of(f.expense("300")),
                            MONTH,
                            RentSplitType.CUSTOM,
                            f.customRents("1000", "800", "600")
                    );

            assertRentPayment(
                    result, f.rahul,
                    f.admin.getMemberId(),
                    "800", RentPaymentMode.ADMIN);

            assertRentPayment(
                    result, f.aman,
                    f.admin.getMemberId(),
                    "600", RentPaymentMode.ADMIN);

            assertAmount("1400", totalRentPayments(result));
        });

        runTest("P2P landlord custom rent with zero share", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            MonthlySettlementResult result =
                    service.generateMonthlySettlement(
                            f.house,
                            List.of(),
                            MONTH,
                            RentSplitType.CUSTOM,
                            f.customRents("1200", "0", "1200")
                    );

            assertEquals(2, result.getRentPayments().size());

            assertRentPayment(
                    result, f.admin, null,
                    "1200", RentPaymentMode.LANDLORD);

            assertRentPayment(
                    result, f.aman, null,
                    "1200", RentPaymentMode.LANDLORD);

            assertAmount("2400", totalRentPayments(result));
        });


        // MONTHLY FILTERING TESTS

        runTest("Previous month expenses excluded", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            List<Expense> expenses = List.of(
                    f.expense("300"),
                    createExpense(
                            f.admin,
                            "600",
                            MONTH.minusMonths(1).atDay(5))
            );

            MonthlySettlementResult result =
                    calculate(f, expenses);

            assertAmount("300", totalExpenseShares(result));
            assertAmount("300", totalPaid(result));

            assertSettlement(result, f.rahul, f.admin, "900");
        });

        runTest("Future month expenses excluded", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            List<Expense> expenses = List.of(
                    f.expense("300"),
                    createExpense(
                            f.admin,
                            "900",
                            MONTH.plusMonths(1).atDay(5))
            );

            MonthlySettlementResult result =
                    calculate(f, expenses);

            assertAmount("300", totalExpenseShares(result));
            assertAmount("300", totalPaid(result));
        });

        runTest("Month boundary dates handled correctly", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            List<Expense> expenses = List.of(
                    createExpense(
                            f.admin, "100", MONTH.atDay(1)),

                    createExpense(
                            f.admin, "200", MONTH.atEndOfMonth()),

                    createExpense(
                            f.admin, "500",
                            MONTH.atDay(1).minusDays(1)),

                    createExpense(
                            f.admin, "600",
                            MONTH.atEndOfMonth().plusDays(1))
            );

            MonthlySettlementResult result =
                    calculate(f, expenses);

            assertAmount("300", totalExpenseShares(result));
            assertAmount("300", totalPaid(result));
        });


        // FINANCIAL CONSISTENCY TESTS

        runTest("Expense shares equal actual expenses", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            List<Expense> expenses = List.of(
                    createExpense(f.admin, "100", MONTH.atDay(5)),
                    createExpense(f.rahul, "200", MONTH.atDay(8)),
                    createExpense(f.aman, "50", MONTH.atDay(10))
            );

            MonthlySettlementResult result =
                    calculate(f, expenses);

            assertAmount("350", totalExpenseShares(result));
            assertAmount("350", totalPaid(result));

            assertAmount("0",
                    totalExpenseShares(result)
                            .subtract(totalPaid(result)));

            assertExpenseSettlementConsistency(result);
        });

        runTest("Total rent shares equal house rent", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            MonthlySettlementResult result =
                    calculate(f, List.of(f.expense("300")));

            BigDecimal totalRent = BigDecimal.ZERO;

            for (MonthlyBill bill : result.getMonthlyBills()) {

                totalRent = totalRent.add(
                        bill.getRentShareAmount());
            }

            assertAmount("2400", totalRent);
            assertAmount("2400", totalRentPayments(result));
        });

        runTest("Monthly bills sum equals total rent", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            List<Expense> expenses = List.of(
                    createExpense(f.admin, "150", MONTH.atDay(5)),
                    createExpense(f.rahul, "250", MONTH.atDay(10)),
                    createExpense(f.aman, "350", MONTH.atDay(15))
            );

            MonthlySettlementResult result =
                    calculate(f, expenses);

            assertAmount("2400", totalBills(result));
        });

        runTest("Rounding preserves exact financial totals", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            f.house.setMonthlyRent(new BigDecimal("1000"));

            MonthlySettlementResult result =
                    calculate(f, List.of(f.expense("100")));

            assertAmount("100", totalExpenseShares(result));
            assertAmount("100", totalPaid(result));
            assertAmount("1000", totalBills(result));
            assertAmount("1000", totalRentPayments(result));

            assertExpenseSettlementConsistency(result);

            int extraCentCount = 0;

            for (RentPayment payment : result.getRentPayments()) {

                BigDecimal amount = payment.getAmount();

                if (amount.compareTo(
                        new BigDecimal("333.34")) == 0) {

                    extraCentCount++;

                } else {

                    assertAmount("333.33", amount);
                }
            }

            assertEquals(1, extraCentCount);
        });


        // INVALID INPUT TESTS

        runTest("Null house rejected", () -> {

            expectException(() ->
                    service.generateMonthlySettlement(
                            null,
                            List.of(),
                            MONTH,
                            RentSplitType.EQUAL,
                            null
                    ));
        });

        runTest("Null expenses rejected", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            expectException(() ->
                    calculate(f, null));
        });

        runTest("Null billing month rejected", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateMonthlySettlement(
                            f.house,
                            List.of(),
                            null,
                            RentSplitType.EQUAL,
                            null
                    ));
        });

        runTest("Null rent split type rejected", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateMonthlySettlement(
                            f.house,
                            List.of(),
                            MONTH,
                            null,
                            null
                    ));
        });

        runTest("Null custom rent map rejected", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateMonthlySettlement(
                            f.house,
                            List.of(),
                            MONTH,
                            RentSplitType.CUSTOM,
                            null
                    ));
        });

        runTest("Empty custom rent map rejected", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            expectException(() ->
                    service.generateMonthlySettlement(
                            f.house,
                            List.of(),
                            MONTH,
                            RentSplitType.CUSTOM,
                            new HashMap<>()
                    ));
        });

        runTest("Null expense element rejected", () -> {

            Fixture f = new Fixture(
                    SettlementMode.CENTRALIZED,
                    RentPaymentMode.ADMIN);

            List<Expense> expenses = Arrays.asList(
                    f.expense("300"),
                    null
            );

            expectException(() ->
                    calculate(f, expenses));
        });

        runTest("Expense from unknown member rejected", () -> {

            Fixture f = new Fixture(
                    SettlementMode.PEER_TO_PEER,
                    RentPaymentMode.LANDLORD);

            HouseMember outsider = createMember("Outsider");

            Expense expense = createExpense(
                    outsider, "300", MONTH.atDay(5));

            expectException(() ->
                    calculate(f, List.of(expense)));
        });


        // NULL DEPENDENCY TESTS

        runTest("Null ExpenseSplitService rejected", () -> {

            expectException(() ->
                    new MonthlySettlementService(
                            null,
                            new BalanceService(),
                            new RentSplitService(),
                            new MonthlyBillService(),
                            createManager(),
                            new RentPaymentService()
                    ));
        });

        runTest("Null BalanceService rejected", () -> {

            expectException(() ->
                    new MonthlySettlementService(
                            new ExpenseSplitService(),
                            null,
                            new RentSplitService(),
                            new MonthlyBillService(),
                            createManager(),
                            new RentPaymentService()
                    ));
        });

        runTest("Null RentSplitService rejected", () -> {

            expectException(() ->
                    new MonthlySettlementService(
                            new ExpenseSplitService(),
                            new BalanceService(),
                            null,
                            new MonthlyBillService(),
                            createManager(),
                            new RentPaymentService()
                    ));
        });

        runTest("Null MonthlyBillService rejected", () -> {

            expectException(() ->
                    new MonthlySettlementService(
                            new ExpenseSplitService(),
                            new BalanceService(),
                            new RentSplitService(),
                            null,
                            createManager(),
                            new RentPaymentService()
                    ));
        });

        runTest("Null SettlementManager rejected", () -> {

            expectException(() ->
                    new MonthlySettlementService(
                            new ExpenseSplitService(),
                            new BalanceService(),
                            new RentSplitService(),
                            new MonthlyBillService(),
                            null,
                            new RentPaymentService()
                    ));
        });

        runTest("Null RentPaymentService rejected", () -> {

            expectException(() ->
                    new MonthlySettlementService(
                            new ExpenseSplitService(),
                            new BalanceService(),
                            new RentSplitService(),
                            new MonthlyBillService(),
                            createManager(),
                            null
                    ));
        });


        // FINAL SUMMARY

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }


    // SERVICE SETUP

    private static SettlementManager createManager() {

        return new SettlementManager(
                new SettlementService(),
                new CentralizedSettlementService()
        );
    }

    private static MonthlySettlementService createService() {

        return new MonthlySettlementService(
                new ExpenseSplitService(),
                new BalanceService(),
                new RentSplitService(),
                new MonthlyBillService(),
                createManager(),
                new RentPaymentService()
        );
    }


    // TEST FIXTURE

    private static class Fixture {

        private final HouseMember admin = createMember("Atul");
        private final HouseMember rahul = createMember("Rahul");
        private final HouseMember aman = createMember("Aman");

        private final House house;

        private Fixture(
                SettlementMode settlementMode,
                RentPaymentMode rentPaymentMode) {

            house = new House(
                    "Queens House",
                    new BigDecimal("2400"),
                    settlementMode,
                    admin,
                    rentPaymentMode
            );

            house.addMember(rahul);
            house.addMember(aman);
        }

        private Expense expense(String amount) {

            return createExpense(
                    admin,
                    amount,
                    MONTH.atDay(5)
            );
        }

        private Map<String, BigDecimal> customRents(
                String adminRent,
                String rahulRent,
                String amanRent) {

            Map<String, BigDecimal> rents = new HashMap<>();

            rents.put(admin.getMemberId(),
                    new BigDecimal(adminRent));

            rents.put(rahul.getMemberId(),
                    new BigDecimal(rahulRent));

            rents.put(aman.getMemberId(),
                    new BigDecimal(amanRent));

            return rents;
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

    private static Expense createExpense(
            HouseMember payer,
            String amount,
            LocalDate date) {

        return new Expense(
                ExpenseType.GROCERY,
                payer.getMemberId(),
                "Test grocery expense",
                new BigDecimal(amount),
                date
        );
    }

    private static MonthlySettlementResult calculate(
            Fixture fixture,
            List<Expense> expenses) {

        return service.generateMonthlySettlement(
                fixture.house,
                expenses,
                MONTH,
                RentSplitType.EQUAL,
                null
        );
    }

    private static MonthlyBill findBill(
            MonthlySettlementResult result,
            HouseMember member) {

        for (MonthlyBill bill : result.getMonthlyBills()) {

            if (bill.getMemberId().equals(member.getMemberId())) {

                return bill;
            }
        }

        throw new AssertionError("Monthly bill not found");
    }

    private static void assertSettlement(
            MonthlySettlementResult result,
            HouseMember from,
            HouseMember to,
            String amount) {

        for (Settlement settlement : result.getSettlements()) {

            if (settlement.getFromMemberId()
                    .equals(from.getMemberId())

                    && settlement.getToMemberId()
                    .equals(to.getMemberId())) {

                assertAmount(amount, settlement.getAmount());

                return;
            }
        }

        throw new AssertionError("Expected settlement not found");
    }

    private static void assertRentPayment(
            MonthlySettlementResult result,
            HouseMember member,
            String recipientId,
            String amount,
            RentPaymentMode mode) {

        for (RentPayment payment : result.getRentPayments()) {

            if (payment.getMemberId()
                    .equals(member.getMemberId())) {

                assertEquals(recipientId, payment.getRecipientId());
                assertAmount(amount, payment.getAmount());
                assertEquals(mode, payment.getRentPaymentMode());

                return;
            }
        }

        throw new AssertionError("Expected rent payment not found");
    }

    private static BigDecimal totalBills(
            MonthlySettlementResult result) {

        BigDecimal total = BigDecimal.ZERO;

        for (MonthlyBill bill : result.getMonthlyBills()) {

            total = total.add(bill.getFinalPayableAmount());
        }

        return total;
    }

    private static BigDecimal totalExpenseShares(
            MonthlySettlementResult result) {

        BigDecimal total = BigDecimal.ZERO;

        for (MonthlyBill bill : result.getMonthlyBills()) {

            total = total.add(bill.getExpenseShareAmount());
        }

        return total;
    }

    private static BigDecimal totalPaid(
            MonthlySettlementResult result) {

        BigDecimal total = BigDecimal.ZERO;

        for (MonthlyBill bill : result.getMonthlyBills()) {

            total = total.add(bill.getAlreadyPaidAmount());
        }

        return total;
    }

    private static BigDecimal totalRentPayments(
            MonthlySettlementResult result) {

        BigDecimal total = BigDecimal.ZERO;

        for (RentPayment payment : result.getRentPayments()) {

            total = total.add(payment.getAmount());
        }

        return total;
    }

    private static void assertExpenseSettlementConsistency(
            MonthlySettlementResult result) {

        Map<String, BigDecimal> balances = new HashMap<>();

        for (MonthlyBill bill : result.getMonthlyBills()) {

            balances.put(
                    bill.getMemberId(),
                    bill.getExpenseShareAmount()
                            .subtract(bill.getAlreadyPaidAmount())
            );
        }

        for (Settlement settlement : result.getSettlements()) {

            String from = settlement.getFromMemberId();
            String to = settlement.getToMemberId();

            if (!balances.containsKey(from)
                    || !balances.containsKey(to)) {

                throw new AssertionError(
                        "Unknown member in settlement");
            }

            balances.put(
                    from,
                    balances.get(from)
                            .subtract(settlement.getAmount())
            );

            balances.put(
                    to,
                    balances.get(to)
                            .add(settlement.getAmount())
            );
        }

        for (BigDecimal balance : balances.values()) {

            assertAmount("0", balance);
        }
    }


    // ASSERTION METHODS

    private static void assertEquals(
            Object expected, Object actual) {

        if (!Objects.equals(expected, actual)) {

            throw new AssertionError(
                    "Expected: " + expected +
                            ", Actual: " + actual
            );
        }
    }

    private static void assertAmount(
            String expected, BigDecimal actual) {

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
