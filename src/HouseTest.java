import java.math.BigDecimal;

public class HouseTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        // HOUSE CREATION TESTS

        runTest("House creation", () -> {
            House house = createHouse();

            assertEquals("Queens House", house.getHouseName());
            assertAmount("2400", house.getMonthlyRent());

            if (house.getHouseId() == null ||
                    house.getHouseId().isBlank()) {
                throw new AssertionError("Invalid house ID");
            }
        });

        runTest("Creator becomes admin", () -> {
            HouseMember admin = createMember("Atul");
            House house = createHouse(admin);

            assertEquals(admin.getMemberId(), house.getAdminId());
        });

        runTest("Admin automatically added as member", () -> {
            HouseMember admin = createMember("Atul");
            House house = createHouse(admin);

            assertEquals(1, house.getMemberCount());
            assertEquals(admin, house.findMember(admin.getMemberId()));
        });

        runTest("Null admin rejected", () ->
                expectException(() -> createHouse(null)));


        // SETTLEMENT MODE TESTS

        runTest("Centralized settlement mode", () -> {
            House house = createHouse();

            assertEquals(
                    SettlementMode.CENTRALIZED,
                    house.getSettlementMode()
            );
        });

        runTest("Peer-to-peer settlement mode", () -> {
            House house = new House(
                    "Queens House",
                    new BigDecimal("2400"),
                    SettlementMode.PEER_TO_PEER,
                    createMember("Atul"),
                    RentPaymentMode.ADMIN);

            assertEquals(
                    SettlementMode.PEER_TO_PEER,
                    house.getSettlementMode()
            );
        });

        runTest("Change settlement mode", () -> {
            House house = createHouse();

            house.setSettlementMode(SettlementMode.PEER_TO_PEER);

            assertEquals(
                    SettlementMode.PEER_TO_PEER,
                    house.getSettlementMode()
            );
        });

        runTest("Null settlement mode in constructor", () ->
                expectException(() -> new House(
                        "Queens House",
                        new BigDecimal("2400"),
                        null,
                        createMember("Atul"),
                        RentPaymentMode.ADMIN)));

        runTest("Null settlement mode in setter", () -> {
            House house = createHouse();

            expectException(() -> house.setSettlementMode(null));

            assertEquals(
                    SettlementMode.CENTRALIZED,
                    house.getSettlementMode()
            );
        });


        // MEMBER MANAGEMENT TESTS

        runTest("Add members", () -> {
            House house = createHouse();

            house.addMember(createMember("Rahul"));
            house.addMember(createMember("Aman"));

            assertEquals(3, house.getMemberCount());
        });

        runTest("Find member", () -> {
            House house = createHouse();
            HouseMember rahul = createMember("Rahul");

            house.addMember(rahul);

            assertEquals(
                    rahul,
                    house.findMember(rahul.getMemberId())
            );
        });

        runTest("Remove regular member", () -> {
            House house = createHouse();
            HouseMember rahul = createMember("Rahul");

            house.addMember(rahul);
            house.removeMember(rahul);

            assertEquals(1, house.getMemberCount());

            expectException(() ->
                    house.findMember(rahul.getMemberId()));
        });

        runTest("Duplicate member rejected", () -> {
            House house = createHouse();
            HouseMember rahul = createMember("Rahul");

            house.addMember(rahul);

            expectException(() -> house.addMember(rahul));

            assertEquals(2, house.getMemberCount());
        });

        runTest("Duplicate admin rejected", () -> {
            HouseMember admin = createMember("Atul");
            House house = createHouse(admin);

            expectException(() -> house.addMember(admin));

            assertEquals(1, house.getMemberCount());
        });

        runTest("Null member rejected", () -> {
            House house = createHouse();

            expectException(() -> house.addMember(null));
        });

        runTest("Unknown member ID rejected", () -> {
            House house = createHouse();

            expectException(() ->
                    house.findMember("invalid-id"));
        });

        runTest("Null member ID rejected", () -> {
            House house = createHouse();

            expectException(() -> house.findMember(null));
        });

        runTest("Blank member ID rejected", () -> {
            House house = createHouse();

            expectException(() -> house.findMember("   "));
        });

        runTest("Remove unknown member rejected", () -> {
            House house = createHouse();

            expectException(() ->
                    house.removeMember(createMember("Unknown")));
        });

        runTest("Remove null member rejected", () -> {
            House house = createHouse();

            expectException(() -> house.removeMember(null));
        });


        // ADMIN MANAGEMENT TESTS

        runTest("Cannot remove current admin", () -> {
            HouseMember admin = createMember("Atul");
            House house = createHouse(admin);

            expectException(() -> house.removeMember(admin));

            assertEquals(1, house.getMemberCount());
            assertEquals(admin.getMemberId(), house.getAdminId());
        });

        runTest("Successful admin transfer", () -> {
            House house = createHouse();
            HouseMember rahul = createMember("Rahul");

            house.addMember(rahul);
            house.transferAdmin(rahul.getMemberId());

            assertEquals(rahul.getMemberId(), house.getAdminId());
        });

        runTest("Transfer preserves all members", () -> {
            HouseMember atul = createMember("Atul");
            HouseMember rahul = createMember("Rahul");

            House house = createHouse(atul);
            house.addMember(rahul);

            house.transferAdmin(rahul.getMemberId());

            assertEquals(2, house.getMemberCount());
            assertEquals(atul, house.findMember(atul.getMemberId()));
            assertEquals(rahul, house.findMember(rahul.getMemberId()));
        });

        runTest("Old admin can be removed after transfer", () -> {
            HouseMember atul = createMember("Atul");
            HouseMember rahul = createMember("Rahul");

            House house = createHouse(atul);
            house.addMember(rahul);

            house.transferAdmin(rahul.getMemberId());
            house.removeMember(atul);

            assertEquals(1, house.getMemberCount());
            assertEquals(rahul.getMemberId(), house.getAdminId());
        });

        runTest("New admin cannot be removed", () -> {
            House house = createHouse();
            HouseMember rahul = createMember("Rahul");

            house.addMember(rahul);
            house.transferAdmin(rahul.getMemberId());

            expectException(() -> house.removeMember(rahul));

            assertEquals(2, house.getMemberCount());
        });

        runTest("Transfer to null ID rejected", () -> {
            House house = createHouse();
            String originalAdmin = house.getAdminId();

            expectException(() -> house.transferAdmin(null));

            assertEquals(originalAdmin, house.getAdminId());
        });

        runTest("Transfer to empty ID rejected", () -> {
            House house = createHouse();
            String originalAdmin = house.getAdminId();

            expectException(() -> house.transferAdmin(""));

            assertEquals(originalAdmin, house.getAdminId());
        });

        runTest("Transfer to blank ID rejected", () -> {
            House house = createHouse();
            String originalAdmin = house.getAdminId();

            expectException(() -> house.transferAdmin("   "));

            assertEquals(originalAdmin, house.getAdminId());
        });

        runTest("Transfer to current admin rejected", () -> {
            House house = createHouse();
            String originalAdmin = house.getAdminId();

            expectException(() ->
                    house.transferAdmin(originalAdmin));

            assertEquals(originalAdmin, house.getAdminId());
        });

        runTest("Transfer to unknown member rejected", () -> {
            House house = createHouse();
            String originalAdmin = house.getAdminId();

            expectException(() ->
                    house.transferAdmin("unknown-id"));

            assertEquals(originalAdmin, house.getAdminId());
        });

        runTest("Transfer to removed member rejected", () -> {
            House house = createHouse();
            HouseMember rahul = createMember("Rahul");

            house.addMember(rahul);
            house.removeMember(rahul);

            String originalAdmin = house.getAdminId();

            expectException(() ->
                    house.transferAdmin(rahul.getMemberId()));

            assertEquals(originalAdmin, house.getAdminId());
        });

        runTest("Multiple admin transfers", () -> {
            House house = createHouse();

            HouseMember rahul = createMember("Rahul");
            HouseMember aman = createMember("Aman");

            house.addMember(rahul);
            house.addMember(aman);

            house.transferAdmin(rahul.getMemberId());
            house.transferAdmin(aman.getMemberId());

            assertEquals(aman.getMemberId(), house.getAdminId());
            assertEquals(3, house.getMemberCount());
        });


        // RENT MANAGEMENT TESTS

        runTest("Update monthly rent", () -> {
            House house = createHouse();

            house.setMonthlyRent(new BigDecimal("3000"));

            assertAmount("3000", house.getMonthlyRent());
        });

        runTest("Negative rent rejected", () -> {
            House house = createHouse();

            expectException(() ->
                    house.setMonthlyRent(new BigDecimal("-500")));

            assertAmount("2400", house.getMonthlyRent());
        });

        runTest("Zero rent rejected", () -> {
            House house = createHouse();

            expectException(() ->
                    house.setMonthlyRent(BigDecimal.ZERO));

            assertAmount("2400", house.getMonthlyRent());
        });

        runTest("Null rent rejected", () -> {
            House house = createHouse();

            expectException(() -> house.setMonthlyRent(null));

            assertAmount("2400", house.getMonthlyRent());
        });

        runTest("Invalid constructor rent rejected", () ->
                expectException(() -> new House(
                        "Queens House",
                        new BigDecimal("-100"),
                        SettlementMode.CENTRALIZED,
                        createMember("Atul"),
                        RentPaymentMode.ADMIN)));

        runTest("Decimal rent accepted", () -> {
            House house = createHouse();

            house.setMonthlyRent(new BigDecimal("2400.50"));

            assertAmount("2400.50", house.getMonthlyRent());
        });

        runTest("Update house name", () -> {
            House house = createHouse();

            house.setHouseName("Brooklyn House");

            assertEquals("Brooklyn House", house.getHouseName());
        });


        // RENT PAYMENT MODE TESTS

        runTest("Centralized with ADMIN rent mode", () -> {
            House house = createHouse();

            assertEquals(SettlementMode.CENTRALIZED,
                    house.getSettlementMode());

            assertEquals(RentPaymentMode.ADMIN,
                    house.getRentPaymentMode());
        });

        runTest("Centralized with LANDLORD rejected", () -> {
            expectException(() -> new House(
                    "Queens House",
                    new BigDecimal("2400"),
                    SettlementMode.CENTRALIZED,
                    createMember("Atul"),
                    RentPaymentMode.LANDLORD
            ));
        });

        runTest("Peer-to-peer with ADMIN rent mode", () -> {
            House house = new House(
                    "Queens House",
                    new BigDecimal("2400"),
                    SettlementMode.PEER_TO_PEER,
                    createMember("Atul"),
                    RentPaymentMode.ADMIN
            );

            assertEquals(RentPaymentMode.ADMIN,
                    house.getRentPaymentMode());
        });

        runTest("Peer-to-peer with LANDLORD rent mode", () -> {
            House house = new House(
                    "Queens House",
                    new BigDecimal("2400"),
                    SettlementMode.PEER_TO_PEER,
                    createMember("Atul"),
                    RentPaymentMode.LANDLORD
            );

            assertEquals(RentPaymentMode.LANDLORD,
                    house.getRentPaymentMode());
        });

        runTest("Null rent mode in constructor rejected", () -> {
            expectException(() -> new House(
                    "Queens House",
                    new BigDecimal("2400"),
                    SettlementMode.PEER_TO_PEER,
                    createMember("Atul"),
                    null
            ));
        });

        runTest("Null rent mode in setter rejected", () -> {
            House house = createHouse();

            expectException(() ->
                    house.setRentPaymentMode(null));

            assertEquals(RentPaymentMode.ADMIN,
                    house.getRentPaymentMode());
        });

        runTest("Centralized cannot change rent mode to LANDLORD", () -> {
            House house = createHouse();

            expectException(() ->
                    house.setRentPaymentMode(RentPaymentMode.LANDLORD));
        });

        runTest("Peer-to-peer ADMIN to LANDLORD", () -> {
            House house = createHouse();

            house.setSettlementMode(SettlementMode.PEER_TO_PEER);
            house.setRentPaymentMode(RentPaymentMode.LANDLORD);

            assertEquals(RentPaymentMode.LANDLORD,
                    house.getRentPaymentMode());
        });

        runTest("Peer-to-peer LANDLORD to ADMIN", () -> {
            House house = createHouse();

            house.setSettlementMode(SettlementMode.PEER_TO_PEER);
            house.setRentPaymentMode(RentPaymentMode.LANDLORD);
            house.setRentPaymentMode(RentPaymentMode.ADMIN);

            assertEquals(RentPaymentMode.ADMIN,
                    house.getRentPaymentMode());
        });

        runTest("Switching to centralized automatically sets ADMIN", () -> {
            House house = createHouse();

            house.setSettlementMode(SettlementMode.PEER_TO_PEER);
            house.setRentPaymentMode(RentPaymentMode.LANDLORD);

            house.setSettlementMode(SettlementMode.CENTRALIZED);

            assertEquals(SettlementMode.CENTRALIZED,
                    house.getSettlementMode());

            assertEquals(RentPaymentMode.ADMIN,
                    house.getRentPaymentMode());
        });

        runTest("Switching to peer-to-peer preserves ADMIN rent mode", () -> {
            House house = createHouse();

            house.setSettlementMode(SettlementMode.PEER_TO_PEER);

            assertEquals(SettlementMode.PEER_TO_PEER,
                    house.getSettlementMode());

            assertEquals(RentPaymentMode.ADMIN,
                    house.getRentPaymentMode());
        });

        runTest("Rejected setter preserves existing configuration", () -> {
            House house = createHouse();

            expectException(() ->
                    house.setRentPaymentMode(RentPaymentMode.LANDLORD));

            assertEquals(SettlementMode.CENTRALIZED,
                    house.getSettlementMode());

            assertEquals(RentPaymentMode.ADMIN,
                    house.getRentPaymentMode());
        });



        // FINAL SUMMARY

        System.out.println("\n========== TEST SUMMARY ==========");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }


    // HELPER METHODS

    private static House createHouse() {
        return createHouse(createMember("Atul"));
    }

    private static House createHouse(HouseMember admin) {
        return new House(
                "Queens House",
                new BigDecimal("2400"),
                SettlementMode.CENTRALIZED,
                admin,
                RentPaymentMode.ADMIN);
    }

    private static HouseMember createMember(String name) {
        return new HouseMember(
                name,
                name.toLowerCase() + "@example.com",
                "1234567890",
                "2003-09-16"
        );
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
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