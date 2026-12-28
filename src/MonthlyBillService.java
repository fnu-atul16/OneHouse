import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

public class MonthlyBillService {

    private Set<String> validateInput(List<String> memberIds,
                                      List<MemberBalance> memberBalances,
                                      List<RentSplit> rentSplits,
                                      YearMonth billingMonth) {

        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException("memberIds cannot be null or empty");
        }

        if (memberBalances == null || memberBalances.isEmpty()) {
            throw new IllegalArgumentException("memberBalances cannot be null or empty");
        }

        if (rentSplits == null || rentSplits.isEmpty()) {
            throw new IllegalArgumentException("rentSplits cannot be null or empty");
        }

        if (billingMonth == null) {
            throw new IllegalArgumentException("billingMonth cannot be null");
        }

        Set<String> memberIdSet = new HashSet<>();

        for (String memberId : memberIds) {

            if (memberId == null || memberId.isBlank()) {
                throw new IllegalArgumentException("memberId cannot be null or blank");
            }

            if (!memberIdSet.add(memberId)) {
                throw new IllegalArgumentException("Duplicate memberId: " + memberId);
            }
        }

        return memberIdSet;
    }

    public List<MonthlyBill> generateMonthlyBills(
            List<String> memberIds,
            List<MemberBalance> memberBalances,
            List<RentSplit> rentSplits,
            YearMonth billingMonth) {

        Set<String> memberIdSet = validateInput(
                memberIds, memberBalances, rentSplits, billingMonth);

        Map<String, MemberBalance> memberBalanceMap = new HashMap<>();
        Map<String, RentSplit> rentSplitMap = new HashMap<>();

        // Validate and map member balances
        for (MemberBalance memberBalance : memberBalances) {

            if (memberBalance == null) {
                throw new IllegalArgumentException("MemberBalance cannot be null");
            }

            String memberId = memberBalance.getMemberId();

            if (memberBalanceMap.containsKey(memberId)) {
                throw new IllegalArgumentException(
                        "Duplicate MemberBalance for member: " + memberId);
            }

            memberBalanceMap.put(memberId, memberBalance);
        }

        // Validate and map rent splits
        for (RentSplit rentSplit : rentSplits) {

            if (rentSplit == null) {
                throw new IllegalArgumentException("RentSplit cannot be null");
            }

            String memberId = rentSplit.getMemberId();

            if (rentSplitMap.containsKey(memberId)) {
                throw new IllegalArgumentException(
                        "Duplicate RentSplit for member: " + memberId);
            }

            rentSplitMap.put(memberId, rentSplit);
        }

        // Validate member consistency
        if (!memberBalanceMap.keySet().equals(memberIdSet)) {
            throw new IllegalArgumentException(
                    "MemberBalance contains missing or unknown members");
        }

        if (!rentSplitMap.keySet().equals(memberIdSet)) {
            throw new IllegalArgumentException(
                    "RentSplit contains missing or unknown members");
        }

        // Generate monthly bills
        List<MonthlyBill> monthlyBills = new ArrayList<>();

        for (String memberId : memberIds) {

            BigDecimal memberShareAmount =
                    memberBalanceMap.get(memberId).getTotalShare();

            BigDecimal memberAlreadyPaidAmount =
                    memberBalanceMap.get(memberId).getTotalPaid();

            BigDecimal memberRentAmount =
                    rentSplitMap.get(memberId).getRentAmount();

            monthlyBills.add(new MonthlyBill(
                    memberId,
                    memberShareAmount,
                    memberRentAmount,
                    memberAlreadyPaidAmount,
                    billingMonth
            ));
        }

        return monthlyBills;
    }
}