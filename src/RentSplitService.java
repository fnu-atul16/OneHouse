import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class RentSplitService {

        private void validateRentInputs(List<String> memberIds, BigDecimal rentAmount){
            if(memberIds == null || memberIds.isEmpty()){
                throw new IllegalArgumentException("memberIds cannot be empty");
            }
            if(rentAmount == null){
                throw new IllegalArgumentException("houseTotalRent cannot be null");
            }
            if(rentAmount.compareTo(BigDecimal.ZERO) <= 0){
                throw new IllegalArgumentException("houseTotalRent cannot be negative or zero");
            }
            if(rentAmount.stripTrailingZeros().scale()>2){
                throw new IllegalArgumentException("maximum 2 decimal places allowed");
            }

            HashSet<String> memberIdSet = new HashSet<>(memberIds);
            if(memberIdSet.size() != memberIds.size()){
                throw new IllegalArgumentException("Duplicate memberIds not allowed");
            }
            for(String memberId : memberIds){
                if(memberId ==  null || memberId.isBlank()){
                    throw new IllegalArgumentException("memberId cannot be empty or null");
                }
            }

        }

    public List<RentSplit> splitEqually(List<String> memberIds, BigDecimal houseTotalRent){

        validateRentInputs(memberIds, houseTotalRent);



        BigDecimal baseRentShare = houseTotalRent.divide(BigDecimal.valueOf(memberIds.size()), 2, RoundingMode.DOWN);
        BigDecimal remainingRent = houseTotalRent.subtract(baseRentShare.multiply(BigDecimal.valueOf(memberIds.size())));
        int remainingCent = remainingRent.movePointRight(2).intValueExact();

        ArrayList<RentSplit> rentSplits = new ArrayList<>();

        for(int i = 0; i < memberIds.size(); i++){

            BigDecimal currentRentShare = baseRentShare;
            if(i<remainingCent){
                currentRentShare = currentRentShare.add(new BigDecimal("0.01"));
            }

            rentSplits.add(new RentSplit(memberIds.get(i), currentRentShare));
        }

    return rentSplits;

    }

    public List<RentSplit> splitCustom(List<String> memberIds, BigDecimal houseTotalRent, Map<String, BigDecimal> customRents){


    validateRentInputs(memberIds, houseTotalRent);

        if(customRents == null || customRents.isEmpty()){
            throw new IllegalArgumentException("customRents cannot be empty");
        }

        HashSet<String> memberIdSet = new HashSet<>(memberIds);

        if(!customRents.keySet().equals(memberIdSet)){
            throw new IllegalArgumentException("Custom rent member IDs must match house member IDs");
        }

        BigDecimal totalAssignedRent = BigDecimal.ZERO;

        ArrayList<RentSplit> rentSplits = new ArrayList<>();

        for(String memberId : memberIds){
            BigDecimal customRentAmount = customRents.get(memberId);

            if(customRentAmount  == null || customRentAmount.compareTo(BigDecimal.ZERO) < 0){
                throw new IllegalArgumentException("customRents cannot be negative or null");
            }

            if(customRentAmount.stripTrailingZeros().scale()>2){
                throw new IllegalArgumentException("maximum 2 decimal places allowed");
            }

            rentSplits.add(new RentSplit(memberId, customRentAmount));

           totalAssignedRent =  totalAssignedRent.add(customRentAmount);

        }
        if(totalAssignedRent.compareTo(houseTotalRent)!=0){
            throw new IllegalArgumentException("customRents must equal houseTotalRent");
        }


        return rentSplits;


    }
}
