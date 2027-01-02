
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MonthlySettlementService {

    private final ExpenseSplitService expenseSplitService;
    private final BalanceService balanceService;
    private final RentSplitService rentSplitService;
    private final MonthlyBillService monthlyBillService;
    private final SettlementManager settlementManager;
    private final RentPaymentService rentPaymentService;

    public MonthlySettlementService(
            ExpenseSplitService expenseSplitService,
            BalanceService balanceService,
            RentSplitService rentSplitService,
            MonthlyBillService monthlyBillService,
            SettlementManager settlementManager,
            RentPaymentService rentPaymentService) {

        if (expenseSplitService == null
                || balanceService == null
                || rentSplitService == null
                || monthlyBillService == null
                || settlementManager == null
                || rentPaymentService == null) {

            throw new IllegalArgumentException(
                    "Service dependencies cannot be null");
        }

        this.expenseSplitService = expenseSplitService;
        this.balanceService = balanceService;
        this.rentSplitService = rentSplitService;
        this.monthlyBillService = monthlyBillService;
        this.settlementManager = settlementManager;
        this.rentPaymentService = rentPaymentService;
    }


    public MonthlySettlementResult generateMonthlySettlement(
            House house,
            List<Expense> expenses,
            YearMonth billingMonth,
            RentSplitType rentSplitType,
            Map<String, BigDecimal> customRents) {

        validateInput(
                house,
                expenses,
                billingMonth,
                rentSplitType,
                customRents
        );

        // Step 1: Retrieve house members

        List<String> memberIds = house.getMemberIds();


        // Step 2: Filter expenses by billing month

        List<Expense> monthlyExpenses = new ArrayList<>();

        for (Expense expense : expenses) {

            if (YearMonth.from(expense.getExpenseDate())
                    .equals(billingMonth)) {

                monthlyExpenses.add(expense);
            }
        }


        // Step 3: Split monthly expenses

        List<ExpenseSplit> expenseSplits = new ArrayList<>();

        for (Expense expense : monthlyExpenses) {

            List<ExpenseSplit> splits =
                    expenseSplitService.splitEqually(
                            expense, memberIds);

            expenseSplits.addAll(splits);
        }


        // Step 4: Calculate member balances

        List<MemberBalance> memberBalances =
                balanceService.calculateBalance(
                        monthlyExpenses,
                        expenseSplits,
                        memberIds
                );


        // Step 5: Calculate rent shares

        List<RentSplit> rentSplits;

        if (rentSplitType == RentSplitType.EQUAL) {

            rentSplits = rentSplitService.splitEqually(
                    memberIds,
                    house.getMonthlyRent()
            );

        } else if (rentSplitType == RentSplitType.CUSTOM) {

            rentSplits = rentSplitService.splitCustom(
                    memberIds,
                    house.getMonthlyRent(),
                    customRents
            );

        } else {

            throw new IllegalStateException(
                    "Unsupported rent split type");
        }


        // Step 6: Generate monthly bills

        List<MonthlyBill> monthlyBills =
                monthlyBillService.generateMonthlyBills(
                        memberIds,
                        memberBalances,
                        rentSplits,
                        billingMonth
                );


        // Step 7: Generate settlement instructions

        List<Settlement> settlements =
                settlementManager.calculateSettlements(
                        house,
                        memberBalances,
                        monthlyBills
                );


        // Step 8: Generate separate rent payments for P2P

        List<RentPayment> rentPayments = List.of();

        if (house.getSettlementMode()
                == SettlementMode.PEER_TO_PEER) {

            rentPayments =
                    rentPaymentService.generateRentPayments(
                            house,
                            rentSplits
                    );
        }


        // Step 9: Return complete monthly result

        return new MonthlySettlementResult(
                house.getHouseId(),
                billingMonth,
                house.getSettlementMode(),
                monthlyBills,
                settlements,
                rentPayments
        );
    }


    private void validateInput(
            House house,
            List<Expense> expenses,
            YearMonth billingMonth,
            RentSplitType rentSplitType,
            Map<String, BigDecimal> customRents) {

        if (house == null) {

            throw new IllegalArgumentException(
                    "House cannot be null");
        }

        if (expenses == null) {

            throw new IllegalArgumentException(
                    "Expenses cannot be null");
        }

        if (billingMonth == null) {

            throw new IllegalArgumentException(
                    "Billing month cannot be null");
        }

        if (rentSplitType == null) {

            throw new IllegalArgumentException(
                    "Rent split type cannot be null");
        }

        if (rentSplitType == RentSplitType.CUSTOM
                && (customRents == null || customRents.isEmpty())) {

            throw new IllegalArgumentException(
                    "Custom rents cannot be null or empty");
        }

        for (Expense expense : expenses) {

            if (expense == null) {

                throw new IllegalArgumentException(
                        "Expense cannot be null");
            }
        }
    }
}
