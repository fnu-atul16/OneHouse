import java.math.BigDecimal;
import java.time.YearMonth;


public class MonthlyBill {
    private final  String memberId;
    private final BigDecimal expenseShareAmount;
    private  final BigDecimal rentShareAmount;
    private final BigDecimal alreadyPaidAmount;
    private final YearMonth billingMonth;

    private void validateDecimalPrecision(BigDecimal amount){
        if(amount.stripTrailingZeros().scale() > 2){
            throw new IllegalArgumentException("more than two decimal places are not allowed");
        }
    }

    public MonthlyBill(String memberId, BigDecimal expenseShareAmount, BigDecimal rentShareAmount, BigDecimal alreadyPaidAmount, YearMonth billingMonth) {
        if(memberId == null || memberId.isBlank()){
            throw new IllegalArgumentException("memberId cannot be null or empty");
        }
        if(expenseShareAmount == null || expenseShareAmount.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("expenseShareAmount cannot be negative");
        }
        if(rentShareAmount == null || rentShareAmount.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("rentShareAmount cannot be negative");
        }
        if(alreadyPaidAmount == null || alreadyPaidAmount.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("alreadyPaidAmount cannot be negative");
        }
        if(billingMonth == null){
            throw new IllegalArgumentException("billingMonth cannot be null");
        }
        validateDecimalPrecision(expenseShareAmount);
        validateDecimalPrecision(rentShareAmount);
        validateDecimalPrecision(alreadyPaidAmount);


        this.memberId = memberId;
        this.expenseShareAmount = expenseShareAmount;
        this.rentShareAmount = rentShareAmount;
        this.alreadyPaidAmount = alreadyPaidAmount;
        this.billingMonth = billingMonth;

    }


    // getters

    public String getMemberId() {
        return memberId;
    }

    public BigDecimal getExpenseShareAmount() {
        return expenseShareAmount;
    }

    public BigDecimal getRentShareAmount() {
        return rentShareAmount;
    }

    public BigDecimal getAlreadyPaidAmount() {
        return alreadyPaidAmount;
    }

    public YearMonth getBillingMonth() {
        return billingMonth;
    }




    public BigDecimal getFinalPayableAmount(){
        return (rentShareAmount.add(expenseShareAmount)).subtract(alreadyPaidAmount);
    }

}
