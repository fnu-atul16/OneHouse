import java.util.List;

public class SettlementManager {
    private final  SettlementService settlementService;
    private final CentralizedSettlementService  centralizedSettlementService;


    public SettlementManager(SettlementService settlementService, CentralizedSettlementService centralizedSettlementService) {
        if (settlementService == null || centralizedSettlementService == null){
            throw new IllegalArgumentException("settlementService and centralizedSettlementService cannot be null.");
        }
        this.settlementService = settlementService;

        this.centralizedSettlementService = centralizedSettlementService;




    }

    public List<Settlement> calculateSettlements(House house,List<MemberBalance> memberBalanceList,List<MonthlyBill> monthlyBillList){

        if(house == null){
            throw new IllegalArgumentException("house cannot be null.");
        }
        if(house.getSettlementMode() == SettlementMode.PEER_TO_PEER){
            return settlementService.calculateSettlement(memberBalanceList);

        }
        else if(house.getSettlementMode() == SettlementMode.CENTRALIZED){

            return centralizedSettlementService.calculateSettlements(house.getAdminId(), monthlyBillList);

        }
        else{
            throw new IllegalStateException("Invalid settlement mode");
        }
    }
}
