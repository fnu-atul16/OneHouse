import java.math.BigDecimal;

public class RentSplit {
    private final String memberId;
    private final BigDecimal rentAmount;


    public RentSplit(String memberId, BigDecimal rentAmount) {

        if(memberId == null || memberId.isBlank()){
            throw new IllegalArgumentException("memberId cannot be null or empty");
        }
        if(rentAmount == null || rentAmount.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("rentAmount cannot be null or negative");
        }
        if(rentAmount.stripTrailingZeros().scale() > 2){
            throw new IllegalArgumentException("Rent amount cannot have more than two decimal places.");
        }
        this.memberId = memberId;
        this.rentAmount = rentAmount;
    }


    //getters

    public String getMemberId(){return memberId;}
    public BigDecimal getRentAmount(){return rentAmount;}




}
