import java.math.BigDecimal;

public class RentPayment {
    private final String memberId;
    private final String recipientId;
    private final BigDecimal amount;
    private final RentPaymentMode rentPaymentMode;


    public RentPayment(String memberId, String recipientId, BigDecimal amount, RentPaymentMode rentPaymentMode) {

        if(memberId == null || memberId.isBlank()){
            throw new IllegalArgumentException("Member id cannot be null or blank");
        }
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Amount must be positive and cannot be null");
        }
        if(amount.stripTrailingZeros().scale() > 2){
            throw new IllegalArgumentException("Amount cannot be more than 2 decimal place");
        }
        if(rentPaymentMode == null){
            throw new IllegalArgumentException("RentPayment mode cannot be null");
        }
        if(rentPaymentMode == RentPaymentMode.ADMIN && (recipientId==null || recipientId.isBlank())){
            throw new IllegalArgumentException("Recipient id cannot be null or blank");
        }
        if(rentPaymentMode == RentPaymentMode.LANDLORD && recipientId!=null && recipientId.isBlank()){
            throw new IllegalArgumentException("Recipient id cannot be blank");

        }
        if(rentPaymentMode == RentPaymentMode.ADMIN && recipientId.equals(memberId)){

            throw new IllegalArgumentException("recipient id cannot be the same as member id");

        }

        this.memberId = memberId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.rentPaymentMode = rentPaymentMode;

    }

    public String getMemberId() {
        return memberId;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public RentPaymentMode getRentPaymentMode() {
        return rentPaymentMode;
    }
}
