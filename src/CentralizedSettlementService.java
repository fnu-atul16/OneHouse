import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;


public class CentralizedSettlementService {

    private void validateInput(String adminId, List<MonthlyBill> monthlyBills) {
        if (monthlyBills == null || monthlyBills.isEmpty()) {
            throw new IllegalArgumentException("Monthly bills cannot be null or empty");
        }
        if (adminId == null || adminId.isBlank()) {
            throw new IllegalArgumentException("Admin Id cannot be null or blank");
        }


        HashSet<String> memberIds = new HashSet<>();
        boolean adminFound = false;
        YearMonth billingMonth = null;

        for (MonthlyBill monthlyBill : monthlyBills) {
            if (monthlyBill == null) {
                throw new IllegalArgumentException("Monthly bill cannot be null");
            }

            if (monthlyBill.getMemberId().equals(adminId)) {
                adminFound = true;
            }


            boolean result = memberIds.add(monthlyBill.getMemberId());
            if (!result) {
                throw new IllegalArgumentException("Duplicate member id found");
            }

            if (billingMonth == null) {
                billingMonth = monthlyBill.getBillingMonth();
            } else if (!billingMonth.equals(monthlyBill.getBillingMonth())) {
                throw new IllegalArgumentException("Billing months do not match");
            }

        }

        if (!adminFound) {
            throw new IllegalArgumentException("Admin Id not found");
        }


    }

    public List<Settlement> calculateSettlements(String adminId, List<MonthlyBill> monthlyBills) {

        validateInput(adminId, monthlyBills);

        List<Settlement> settlements = new ArrayList<>();

        for (MonthlyBill monthlyBill : monthlyBills) {
            BigDecimal payableAmount = monthlyBill.getFinalPayableAmount();
            String memberId = monthlyBill.getMemberId();

            if (!memberId.equals(adminId)) {
                if (payableAmount.compareTo(BigDecimal.ZERO) > 0) {
                    settlements.add(new Settlement(memberId, adminId, payableAmount));
                } else if (payableAmount.compareTo(BigDecimal.ZERO) < 0) {
                    settlements.add(new Settlement(adminId, memberId, payableAmount.negate()));
                }

            }


        }
        return settlements;
    }
}
