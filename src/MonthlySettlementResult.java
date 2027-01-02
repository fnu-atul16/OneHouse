
import java.time.YearMonth;
import java.util.List;

public class MonthlySettlementResult {

    private final String houseId;
    private final YearMonth yearMonth;
    private final SettlementMode settlementMode;
    private final List<MonthlyBill> monthlyBills;
    private final List<Settlement> settlements;
    private final List<RentPayment> rentPayments;

    public MonthlySettlementResult(
            String houseId,
            YearMonth yearMonth,
            SettlementMode settlementMode,
            List<MonthlyBill> monthlyBills,
            List<Settlement> settlements,
            List<RentPayment> rentPayments) {

        // Basic validations

        if (houseId == null || houseId.isBlank()) {
            throw new IllegalArgumentException(
                    "House ID cannot be null or blank");
        }

        if (yearMonth == null) {
            throw new IllegalArgumentException(
                    "Billing month cannot be null");
        }

        if (settlementMode == null) {
            throw new IllegalArgumentException(
                    "Settlement mode cannot be null");
        }

        if (monthlyBills == null || monthlyBills.isEmpty()) {
            throw new IllegalArgumentException(
                    "Monthly bills cannot be null or empty");
        }

        if (settlements == null) {
            throw new IllegalArgumentException(
                    "Settlements cannot be null");
        }

        if (rentPayments == null) {
            throw new IllegalArgumentException(
                    "Rent payments cannot be null");
        }

        // Business rule validation

        if (settlementMode == SettlementMode.CENTRALIZED
                && !rentPayments.isEmpty()) {

            throw new IllegalArgumentException(
                    "Rent payments must be empty in centralized mode");
        }

        // Monthly bill validation

        for (MonthlyBill monthlyBill : monthlyBills) {

            if (monthlyBill == null) {
                throw new IllegalArgumentException(
                        "Monthly bill cannot be null");
            }

            if (!yearMonth.equals(monthlyBill.getBillingMonth())) {
                throw new IllegalArgumentException(
                        "Monthly bill does not match the billing month");
            }
        }

        // Settlement validation

        for (Settlement settlement : settlements) {

            if (settlement == null) {
                throw new IllegalArgumentException(
                        "Settlement cannot be null");
            }
        }

        // Rent payment validation

        for (RentPayment rentPayment : rentPayments) {

            if (rentPayment == null) {
                throw new IllegalArgumentException(
                        "Rent payment cannot be null");
            }
        }

        // Assign fields with defensive copying

        this.houseId = houseId;
        this.yearMonth = yearMonth;
        this.settlementMode = settlementMode;
        this.monthlyBills = List.copyOf(monthlyBills);
        this.settlements = List.copyOf(settlements);
        this.rentPayments = List.copyOf(rentPayments);
    }

    // Getters

    public String getHouseId() {
        return houseId;
    }

    public YearMonth getYearMonth() {
        return yearMonth;
    }

    public SettlementMode getSettlementMode() {
        return settlementMode;
    }

    public List<MonthlyBill> getMonthlyBills() {
        return monthlyBills;
    }

    public List<Settlement> getSettlements() {
        return settlements;
    }

    public List<RentPayment> getRentPayments() {
        return rentPayments;
    }
}
