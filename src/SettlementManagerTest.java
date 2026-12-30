import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

public class SettlementManagerTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        SettlementManager manager = new SettlementManager(
                new SettlementService(),
                new CentralizedSettlementService()
        );

        // 1. Peer-to-peer settlement

        runTest("Peer-to-peer settlement", () -> {
            House house = createHouse(SettlementMode.PEER_TO_PEER);

            List<MemberBalance> balances = createBalances(house);

            List<Settlement> result = manager.calculateSettlements(
                    house, balances, createBills(house)
            );

            assertEquals(1, result.size());

            assertSettlement(
                    result.get(0),
                    getRahul(house).getMemberId(),
                    house.getAdminId(),
                    "50"
            );
        });


        // 2. Centralized settlement

        runTest("Centralized settlement", () -> {
            House house = createHouse(SettlementMode.CENTRALIZED);

            List<Settlement> result = manager.calculateSettlements(
                    house, createBalances(house), createBills(house)
            );

            assertEquals(1, result.size());

            assertSettlement(
                    result.get(0),
                    getRahul(house).getMemberId(),
                    house.getAdminId(),
                    "1250"
            );
        });


        // 3. Change settlement mode

        runTest("Change settlement mode", () -> {
            House house = createHouse(SettlementMode.PEER_TO_PEER);

            List<MemberBalance> balances = createBalances(house);
            List<MonthlyBill> bills = createBills(house);

            List<Settlement> firstResult =
                    manager.calculateSettlements(
                            house, balances, bills
                    );

            assertEquals(1, firstResult.size());
            assertAmount("50", firstResult.get(0).getAmount());

            house.setSettlementMode(SettlementMode.CENTRALIZED);

            List<Settlement> secondResult =
                    manager.calculateSettlements(
                            house, balances, bills
                    );

            assertEquals(1, secondResult.size());
            assertAmount("1250", secondResult.get(0).getAmount());

            house.setSettlementMode(SettlementMode.PEER_TO_PEER);

            List<Settlement> thirdResult =
                    manager.calculateSettlements(
                            house, balances, bills
                    );

            assertEquals(1, thirdResult.size());
            assertAmount("50", thirdResult.get(0).getAmount());
        });


        // 4. Null house

        runTest("Null house rejected", () ->
                expectException(() ->
                        manager.calculateSettlements(null, null, null)
                )
        );


        // 5. Null peer-to-peer service

        runTest("Null SettlementService rejected", () ->
                expectException(() ->
                        new SettlementManager(
                                null,
                                new CentralizedSettlementService()
                        )
                )
        );


        // 6. Null centralized service

        runTest("Null CentralizedSettlementService rejected", () ->
                expectException(() ->
                        new SettlementManager(
                                new SettlementService(),
                                null
                        )
                )
        );


        // 7. Both services null

        runTest("Both services null rejected", () ->
                expectException(() ->
                        new SettlementManager(null, null)
                )
        );


        // 8. Unused monthly bills can be null

        runTest("P2P accepts null monthly bills", () -> {
            House house = createHouse(SettlementMode.PEER_TO_PEER);

            List<Settlement> result = manager.calculateSettlements(
                    house, createBalances(house), null
            );

            assertEquals(1, result.size());
            assertAmount("50", result.get(0).getAmount());
        });


        // 9. Unused member balances can be null

        runTest("Centralized accepts null member balances", () -> {
            House house = createHouse(SettlementMode.CENTRALIZED);

            List<Settlement> result = manager.calculateSettlements(
                    house, null, createBills(house)
            );

            assertEquals(1, result.size());
            assertAmount("1250", result.get(0).getAmount());
        });


        // 10. Required member balances cannot be null

        runTest("P2P rejects null member balances", () -> {
            House house = createHouse(SettlementMode.PEER_TO_PEER);

            expectException(() ->
                    manager.calculateSettlements(
                            house, null, createBills(house)
                    )
            );
        });


        // 11. Required monthly bills cannot be null

        runTest("Centralized rejects null monthly bills", () -> {
            House house = createHouse(SettlementMode.CENTRALIZED);

            expectException(() ->
                    manager.calculateSettlements(
                            house, createBalances(house), null
                    )
            );
        });


        // 12. Empty peer-to-peer balances

        runTest("P2P accepts empty balances", () -> {
            House house = createHouse(SettlementMode.PEER_TO_PEER);

            List<Settlement> result = manager.calculateSettlements(
                    house, List.of(), null
            );

            assertEquals(0, result.size());
        });


        // 13. Empty centralized bills

        runTest("Centralized rejects empty bills", () -> {
            House house = createHouse(SettlementMode.CENTRALIZED);

            expectException(() ->
                    manager.calculateSettlements(
                            house, null, List.of()
                    )
            );
        });


        // 14. Centralized settlement after admin transfer

        runTest("Settlement after admin transfer", () -> {
            House house = createHouse(SettlementMode.CENTRALIZED);

            String oldAdminId = house.getAdminId();
            String newAdminId = getRahul(house).getMemberId();

            List<MonthlyBill> bills = createBills(house);

            house.transferAdmin(newAdminId);

            List<Settlement> result = manager.calculateSettlements(
                    house, null, bills
            );

            assertEquals(1, result.size());

            assertSettlement(
                    result.get(0),
                    oldAdminId,
                    newAdminId,
                    "1150"
            );
        });


        // 15. Peer-to-peer zero balances

        runTest("P2P zero balances", () -> {
            House house = createHouse(SettlementMode.PEER_TO_PEER);

            List<MemberBalance> balances = List.of(
                    new MemberBalance(
                            house.getAdminId(),
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    ),
                    new MemberBalance(
                            getRahul(house).getMemberId(),
                            BigDecimal.ZERO,
                            BigDecimal.ZERO
                    )
            );

            List<Settlement> result = manager.calculateSettlements(
                    house, balances, null
            );

            assertEquals(0, result.size());
        });


        // FINAL SUMMARY

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        if (failed > 0) {
            throw new AssertionError("Some tests failed");
        }
    }


    // HELPER METHODS

    private static House createHouse(SettlementMode mode) {

        HouseMember admin = new HouseMember(
                "Atul",
                "atul@example.com",
                "1234567890",
                "2003-09-16"
        );

        House house = new House(
                "Queens House",
                new BigDecimal("2400"),
                mode,
                admin,
                RentPaymentMode.ADMIN);

        HouseMember rahul = new HouseMember(
                "Rahul",
                "rahul@example.com",
                "2345678901",
                "2002-05-12"
        );

        house.addMember(rahul);

        // Store Rahul's reference for test fixtures
        rahulMember = rahul;

        return house;
    }

    private static HouseMember rahulMember;

    private static HouseMember getRahul(House house) {
        return house.findMember(rahulMember.getMemberId());
    }


    private static List<MemberBalance> createBalances(House house) {

        return List.of(
                new MemberBalance(
                        house.getAdminId(),
                        new BigDecimal("100"),
                        new BigDecimal("50")
                ),

                new MemberBalance(
                        getRahul(house).getMemberId(),
                        BigDecimal.ZERO,
                        new BigDecimal("50")
                )
        );
    }


    private static List<MonthlyBill> createBills(House house) {

        YearMonth month = YearMonth.of(2026, 12);

        return List.of(
                new MonthlyBill(
                        house.getAdminId(),
                        new BigDecimal("50"),
                        new BigDecimal("1200"),
                        new BigDecimal("100"),
                        month
                ),

                new MonthlyBill(
                        getRahul(house).getMemberId(),
                        new BigDecimal("50"),
                        new BigDecimal("1200"),
                        BigDecimal.ZERO,
                        month
                )
        );
    }


    private static void assertSettlement(
            Settlement settlement,
            String expectedFrom,
            String expectedTo,
            String expectedAmount) {

        assertEquals(
                expectedFrom,
                settlement.getFromMemberId()
        );

        assertEquals(
                expectedTo,
                settlement.getToMemberId()
        );

        assertAmount(
                expectedAmount,
                settlement.getAmount()
        );
    }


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
                    "Expected: " + expected +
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