
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RentPaymentService {

    private void validateInput(
            House house, List<RentSplit> rentSplits) {

        if (house == null) {
            throw new IllegalArgumentException(
                    "House cannot be null");
        }

        if (house.getSettlementMode() != SettlementMode.PEER_TO_PEER) {
            throw new IllegalArgumentException(
                    "Separate rent payments are only supported in peer-to-peer mode");
        }

        if (rentSplits == null || rentSplits.isEmpty()) {
            throw new IllegalArgumentException(
                    "Rent splits cannot be null or empty");
        }

        if (house.getRentPaymentMode() == null) {
            throw new IllegalArgumentException(
                    "Rent payment mode cannot be null");
        }

        Set<String> memberIds = new HashSet<>();

        BigDecimal totalRent = BigDecimal.ZERO;

        for (RentSplit rentSplit : rentSplits) {

            if (rentSplit == null) {
                throw new IllegalArgumentException(
                        "Rent split cannot be null");
            }

            String memberId = rentSplit.getMemberId();

            if (!memberIds.add(memberId)) {
                throw new IllegalArgumentException(
                        "Duplicate member ID found");
            }

            // Verify that the member belongs to this house
            house.findMember(memberId);

            totalRent = totalRent.add(rentSplit.getRentAmount());
        }

        if (memberIds.size() != house.getMemberCount()) {
            throw new IllegalArgumentException(
                    "Rent splits must include all house members");
        }

        if (totalRent.compareTo(house.getMonthlyRent()) != 0) {
            throw new IllegalArgumentException(
                    "Total rent splits must equal the house monthly rent");
        }
    }

    public List<RentPayment> generateRentPayments(
            House house, List<RentSplit> rentSplits) {

        validateInput(house, rentSplits);

        List<RentPayment> rentPayments = new ArrayList<>();

        RentPaymentMode rentPaymentMode = house.getRentPaymentMode();
        String adminId = house.getAdminId();

        for (RentSplit rentSplit : rentSplits) {

            String memberId = rentSplit.getMemberId();
            BigDecimal amount = rentSplit.getRentAmount();

            // Skip members with zero rent share
            if (amount.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            if (rentPaymentMode == RentPaymentMode.ADMIN) {

                // Admin does not pay himself
                if (memberId.equals(adminId)) {
                    continue;
                }

                rentPayments.add(new RentPayment(
                        memberId,
                        adminId,
                        amount,
                        RentPaymentMode.ADMIN
                ));

            } else if (rentPaymentMode == RentPaymentMode.LANDLORD) {

                rentPayments.add(new RentPayment(
                        memberId,
                        null,
                        amount,
                        RentPaymentMode.LANDLORD
                ));
            }
        }

        return rentPayments;
    }



}
