import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

public class CentralizedSettlementServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final CentralizedSettlementService service =
            new CentralizedSettlementService();

    private static final YearMonth MONTH =
            YearMonth.of(2026, 12);

    private static final String ADMIN = "M1";

    public static void main(String[] args) {

        runTest("Normal centralized settlement", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "500"),
                    bill("M2", "400"),
                    bill("M3", "-100"),
                    bill("M4", "0")
            ));

            assertSize(2, result);
            assertSettlement(result.get(0), "M2", "M1", "400");
            assertSettlement(result.get(1), "M1", "M3", "100");
        });

        runTest("All members owe money", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "500"),
                    bill("M2", "300"),
                    bill("M3", "200")
            ));

            assertSize(2, result);
            assertSettlement(result.get(0), "M2", "M1", "300");
            assertSettlement(result.get(1), "M3", "M1", "200");
        });

        runTest("Multiple reimbursements", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "500"),
                    bill("M2", "-100"),
                    bill("M3", "-200")
            ));

            assertSize(2, result);
            assertSettlement(result.get(0), "M1", "M2", "100");
            assertSettlement(result.get(1), "M1", "M3", "200");
        });

        runTest("All payable amounts zero", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "0"),
                    bill("M2", "0"),
                    bill("M3", "0")
            ));

            assertSize(0, result);
        });

        runTest("Positive admin amount ignored", () -> {
            assertSize(0, calculate(List.of(
                    bill("M1", "500")
            )));
        });

        runTest("Negative admin amount ignored", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "-100"),
                    bill("M2", "500")
            ));

            assertSize(1, result);
            assertSettlement(result.get(0), "M2", "M1", "500");
        });

        runTest("Zero admin amount", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "0"),
                    bill("M2", "200")
            ));

            assertSize(1, result);
            assertSettlement(result.get(0), "M2", "M1", "200");
        });

        runTest("Zero member amount ignored", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "500"),
                    bill("M2", "0"),
                    bill("M3", "200")
            ));

            assertSize(1, result);
            assertSettlement(result.get(0), "M3", "M1", "200");
        });

        runTest("Decimal accuracy", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "500.25"),
                    bill("M2", "333.33"),
                    bill("M3", "-125.75")
            ));

            assertSize(2, result);
            assertSettlement(result.get(0), "M2", "M1", "333.33");
            assertSettlement(result.get(1), "M1", "M3", "125.75");
        });

        runTest("One cent settlement", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M1", "500"),
                    bill("M2", "0.01"),
                    bill("M3", "-0.01")
            ));

            assertSize(2, result);
            assertSettlement(result.get(0), "M2", "M1", "0.01");
            assertSettlement(result.get(1), "M1", "M3", "0.01");
        });

        runTest("Admin at end of list", () -> {
            List<Settlement> result = calculate(List.of(
                    bill("M2", "400"),
                    bill("M3", "-100"),
                    bill("M1", "500")
            ));

            assertSize(2, result);
            assertSettlement(result.get(0), "M2", "M1", "400");
            assertSettlement(result.get(1), "M1", "M3", "100");
        });

        runTest("Different admin ID", () -> {
            List<Settlement> result = service.calculateSettlements(
                    "M2",
                    List.of(
                            bill("M1", "400"),
                            bill("M2", "500"),
                            bill("M3", "-100")
                    )
            );

            assertSize(2, result);
            assertSettlement(result.get(0), "M1", "M2", "400");
            assertSettlement(result.get(1), "M2", "M3", "100");
        });

        runTest("Historical billing month", () -> {
            YearMonth oldMonth = YearMonth.of(2025, 10);

            List<Settlement> result = calculate(List.of(
                    bill("M1", "500", oldMonth),
                    bill("M2", "400", oldMonth)
            ));

            assertSize(1, result);
            assertSettlement(result.get(0), "M2", "M1", "400");
        });

        runTest("Null monthly bills list", () ->
                expectException(() -> calculate(null)));

        runTest("Empty monthly bills list", () ->
                expectException(() -> calculate(List.of())));

        runTest("Null admin ID", () ->
                expectException(() -> service.calculateSettlements(
                        null, List.of(bill("M1", "500")))));

        runTest("Empty admin ID", () ->
                expectException(() -> service.calculateSettlements(
                        "", List.of(bill("M1", "500")))));

        runTest("Blank admin ID", () ->
                expectException(() -> service.calculateSettlements(
                        "   ", List.of(bill("M1", "500")))));

        runTest("Null MonthlyBill object", () ->
                expectException(() -> calculate(Arrays.asList(
                        bill("M1", "500"),
                        null
                ))));

        runTest("Duplicate member ID", () ->
                expectException(() -> calculate(List.of(
                        bill("M1", "500"),
                        bill("M2", "200"),
                        bill("M2", "300")
                ))));

        runTest("Duplicate admin ID", () ->
                expectException(() -> calculate(List.of(
                        bill("M1", "500"),
                        bill("M1", "300")
                ))));

        runTest("Admin not found", () ->
                expectException(() -> calculate(List.of(
                        bill("M2", "500"),
                        bill("M3", "300")
                ))));

        runTest("Different billing months", () ->
                expectException(() -> calculate(List.of(
                        bill("M1", "500", MONTH),
                        bill("M2", "300", MONTH.minusMonths(1))
                ))));

        runTest("Same month but different years", () ->
                expectException(() -> calculate(List.of(
                        bill("M1", "500", MONTH),
                        bill("M2", "300", MONTH.minusYears(1))
                ))));

        runTest("Input list remains unchanged", () -> {
            List<MonthlyBill> bills = new ArrayList<>(List.of(
                    bill("M1", "500"),
                    bill("M2", "300"),
                    bill("M3", "-100")
            ));

            List<MonthlyBill> original = new ArrayList<>(bills);

            calculate(bills);

            if (!bills.equals(original)) {
                throw new AssertionError("Input list was modified");
            }
        });

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }

    private static MonthlyBill bill(String id, String payable) {
        return bill(id, payable, MONTH);
    }

    private static MonthlyBill bill(
            String id, String payable, YearMonth month) {

        BigDecimal amount = new BigDecimal(payable);

        BigDecimal rent = amount.max(BigDecimal.ZERO);
        BigDecimal paid = amount.negate().max(BigDecimal.ZERO);

        return new MonthlyBill(
                id,
                BigDecimal.ZERO,
                rent,
                paid,
                month
        );
    }

    private static List<Settlement> calculate(
            List<MonthlyBill> bills) {

        return service.calculateSettlements(ADMIN, bills);
    }

    private static void assertSize(
            int expected, List<Settlement> result) {

        if (result.size() != expected) {
            throw new AssertionError(
                    "Expected size: " + expected +
                            ", Actual: " + result.size());
        }
    }

    private static void assertSettlement(
            Settlement settlement,
            String expectedFrom,
            String expectedTo,
            String expectedAmount) {

        if (!expectedFrom.equals(settlement.getFromMemberId())) {
            throw new AssertionError("Incorrect sender");
        }

        if (!expectedTo.equals(settlement.getToMemberId())) {
            throw new AssertionError("Incorrect receiver");
        }

        if (new BigDecimal(expectedAmount)
                .compareTo(settlement.getAmount()) != 0) {

            throw new AssertionError(
                    "Expected amount: " + expectedAmount +
                            ", Actual: " + settlement.getAmount());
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