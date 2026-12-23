import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class RentSplitServiceTest {

    private static final RentSplitService service =
            new RentSplitService();

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        List<String> members = List.of("M1", "M2", "M3");

        // ==============================
        // EQUAL RENT SPLITTING TESTS
        // ==============================

        System.out.println("\n===== EQUAL RENT TESTS =====\n");

        runTest("1. Equal rent without remainder", () -> {
            List<RentSplit> result = service.splitEqually(
                    members, new BigDecimal("900.00"));

            assertSplits(result, members, "300", "300", "300");
        });

        runTest("2. Equal rent with remaining cents", () -> {
            List<RentSplit> result = service.splitEqually(
                    members, new BigDecimal("1000.00"));

            assertSplits(result, members,
                    "333.34", "333.33", "333.33");
        });

        runTest("3. Single member", () -> {
            List<RentSplit> result = service.splitEqually(
                    List.of("M1"), new BigDecimal("1500"));

            assertSplits(result, List.of("M1"), "1500");
        });

        runTest("4. Rent smaller than member count in cents", () -> {
            List<RentSplit> result = service.splitEqually(
                    members, new BigDecimal("0.01"));

            assertSplits(result, members, "0.01", "0", "0");
        });

        runTest("5. Valid trailing zeros", () -> {
            List<RentSplit> result = service.splitEqually(
                    members, new BigDecimal("900.0000"));

            assertSplits(result, members, "300", "300", "300");
        });

        runTest("6. Null member list", () ->
                expectException(() ->
                        service.splitEqually(
                                null, new BigDecimal("900"))));

        runTest("7. Empty member list", () ->
                expectException(() ->
                        service.splitEqually(
                                List.of(), new BigDecimal("900"))));

        runTest("8. Null total rent", () ->
                expectException(() ->
                        service.splitEqually(members, null)));

        runTest("9. Zero total rent", () ->
                expectException(() ->
                        service.splitEqually(
                                members, BigDecimal.ZERO)));

        runTest("10. Negative total rent", () ->
                expectException(() ->
                        service.splitEqually(
                                members, new BigDecimal("-900"))));

        runTest("11. Invalid decimal precision", () ->
                expectException(() ->
                        service.splitEqually(
                                members, new BigDecimal("900.125"))));

        runTest("12. Duplicate member IDs", () ->
                expectException(() ->
                        service.splitEqually(
                                List.of("M1", "M2", "M1"),
                                new BigDecimal("900"))));

        runTest("13. Null member ID", () ->
                expectException(() ->
                        service.splitEqually(
                                Arrays.asList("M1", null, "M3"),
                                new BigDecimal("900"))));

        runTest("14. Blank member ID", () ->
                expectException(() ->
                        service.splitEqually(
                                List.of("M1", "   ", "M3"),
                                new BigDecimal("900"))));


        // ==============================
        // CUSTOM RENT SPLITTING TESTS
        // ==============================

        System.out.println("\n===== CUSTOM RENT TESTS =====\n");

        runTest("15. Valid custom rent", () -> {
            List<RentSplit> result = service.splitCustom(
                    members,
                    new BigDecimal("1500"),
                    createCustomRents("700", "500", "300"));

            assertSplits(result, members, "700", "500", "300");
        });

        runTest("16. Zero rent for individual member", () -> {
            List<RentSplit> result = service.splitCustom(
                    members,
                    new BigDecimal("1500"),
                    createCustomRents("1000", "500", "0"));

            assertSplits(result, members, "1000", "500", "0");
        });

        runTest("17. Custom rent with decimal amounts", () -> {
            List<RentSplit> result = service.splitCustom(
                    members,
                    new BigDecimal("1000"),
                    createCustomRents(
                            "333.34", "333.33", "333.33"));

            assertSplits(result, members,
                    "333.34", "333.33", "333.33");
        });

        runTest("18. Custom rent with trailing zeros", () -> {
            List<RentSplit> result = service.splitCustom(
                    members,
                    new BigDecimal("1500.00"),
                    createCustomRents(
                            "700.0000", "500.00", "300.000"));

            assertSplits(result, members, "700", "500", "300");
        });

        runTest("19. Null custom rent map", () ->
                expectException(() ->
                        service.splitCustom(
                                members,
                                new BigDecimal("1500"),
                                null)));

        runTest("20. Empty custom rent map", () ->
                expectException(() ->
                        service.splitCustom(
                                members,
                                new BigDecimal("1500"),
                                new HashMap<>())));

        runTest("21. Missing member", () -> {
            HashMap<String, BigDecimal> rents =
                    createCustomRents("700", "500", "300");

            rents.remove("M3");

            expectException(() ->
                    service.splitCustom(
                            members, new BigDecimal("1500"), rents));
        });

        runTest("22. Unknown extra member", () -> {
            HashMap<String, BigDecimal> rents =
                    createCustomRents("700", "500", "300");

            rents.put("M4", new BigDecimal("100"));

            expectException(() ->
                    service.splitCustom(
                            members, new BigDecimal("1600"), rents));
        });

        runTest("23. Same size but incorrect member IDs", () -> {
            HashMap<String, BigDecimal> rents =
                    createCustomRents("700", "500", "300");

            rents.remove("M3");
            rents.put("M4", new BigDecimal("300"));

            expectException(() ->
                    service.splitCustom(
                            members, new BigDecimal("1500"), rents));
        });

        runTest("24. Negative individual rent", () ->
                expectException(() ->
                        service.splitCustom(
                                members,
                                new BigDecimal("1500"),
                                createCustomRents(
                                        "1700", "-200", "0"))));

        runTest("25. Null individual rent", () -> {
            HashMap<String, BigDecimal> rents =
                    createCustomRents("700", "500", "300");

            rents.put("M2", null);

            expectException(() ->
                    service.splitCustom(
                            members, new BigDecimal("1500"), rents));
        });

        runTest("26. Invalid individual rent precision", () ->
                expectException(() ->
                        service.splitCustom(
                                members,
                                new BigDecimal("1500"),
                                createCustomRents(
                                        "700.125", "499.875", "300"))));

        runTest("27. Assigned rent below total rent", () ->
                expectException(() ->
                        service.splitCustom(
                                members,
                                new BigDecimal("1500"),
                                createCustomRents(
                                        "600", "500", "300"))));

        runTest("28. Assigned rent above total rent", () ->
                expectException(() ->
                        service.splitCustom(
                                members,
                                new BigDecimal("1500"),
                                createCustomRents(
                                        "800", "500", "300"))));

        runTest("29. Duplicate member IDs in custom split", () ->
                expectException(() ->
                        service.splitCustom(
                                List.of("M1", "M2", "M1"),
                                new BigDecimal("1500"),
                                createCustomRents(
                                        "700", "500", "300"))));


        // ==============================
        // FINAL TEST SUMMARY
        // ==============================

        System.out.println("\n==============================");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("==============================");

        if (failed > 0) {
            throw new AssertionError(failed + " test(s) failed");
        }
    }


    // ==============================
    // HELPER METHODS
    // ==============================

    private static HashMap<String, BigDecimal> createCustomRents(
            String rent1, String rent2, String rent3) {

        HashMap<String, BigDecimal> rents = new HashMap<>();

        rents.put("M1", new BigDecimal(rent1));
        rents.put("M2", new BigDecimal(rent2));
        rents.put("M3", new BigDecimal(rent3));

        return rents;
    }

    private static void assertSplits(
            List<RentSplit> result,
            List<String> expectedMembers,
            String... expectedAmounts) {

        if (result == null) {
            throw new AssertionError("Result cannot be null");
        }

        if (result.size() != expectedMembers.size()
                || result.size() != expectedAmounts.length) {
            throw new AssertionError("Incorrect number of rent splits");
        }

        BigDecimal actualTotal = BigDecimal.ZERO;
        BigDecimal expectedTotal = BigDecimal.ZERO;

        for (int i = 0; i < result.size(); i++) {

            RentSplit split = result.get(i);

            if (!expectedMembers.get(i).equals(split.getMemberId())) {
                throw new AssertionError(
                        "Incorrect member ID at index " + i);
            }

            BigDecimal expectedAmount =
                    new BigDecimal(expectedAmounts[i]);

            if (split.getRentAmount().compareTo(expectedAmount) != 0) {
                throw new AssertionError(
                        "Expected " + expectedAmount
                                + " but received "
                                + split.getRentAmount());
            }

            actualTotal = actualTotal.add(split.getRentAmount());
            expectedTotal = expectedTotal.add(expectedAmount);
        }

        if (actualTotal.compareTo(expectedTotal) != 0) {
            throw new AssertionError("Incorrect total rent");
        }
    }

    private static void expectException(Runnable action) {

        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return;
        }

        throw new AssertionError(
                "Expected IllegalArgumentException was not thrown");
    }

    private static void runTest(String name, Runnable test) {

        try {
            test.run();
            passed++;
            System.out.println("PASS: " + name);

        } catch (AssertionError | Exception e) {
            failed++;
            System.out.println("FAIL: " + name);
            System.out.println("Reason: " + e.getMessage());
        }
    }
}
