import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class House {

    private  final String houseId;
    private String houseName;
    private BigDecimal monthlyRent;
    private HashMap<String,HouseMember> membersList;
    private SettlementMode settlementMode;
    private RentPaymentMode rentPaymentMode;
    private String adminId;

    // constructor
    public House(String houseName, BigDecimal monthlyRent, SettlementMode settlementMode, HouseMember admin, RentPaymentMode rentPaymentMode) {
        this.houseId = UUID.randomUUID().toString();
        this.houseName = houseName;
        setMonthlyRent(monthlyRent);
        this.membersList = new HashMap<>();
        setSettlementMode(settlementMode);
        setRentPaymentMode(rentPaymentMode);

        if(admin == null){
            throw new IllegalArgumentException("Admin ID cannot be null");
        }
        addMember(admin);
        this.adminId = admin.getMemberId();

    }

    //getters
    public String getHouseId(){return houseId;}
    public  String getHouseName(){return houseName;}
    public BigDecimal getMonthlyRent(){return monthlyRent;}
    public SettlementMode getSettlementMode(){return settlementMode;}
    public String getAdminId(){return adminId;}
    public RentPaymentMode getRentPaymentMode(){return rentPaymentMode;}

    //setters
    public void setHouseName(String houseName){this.houseName = houseName;}
    public void setSettlementMode(SettlementMode settlementMode){
        if(settlementMode == null){
            throw new IllegalArgumentException("settlementMode cannot be null");
        }

        this.settlementMode = settlementMode;
        if(settlementMode==SettlementMode.CENTRALIZED){
        setRentPaymentMode(RentPaymentMode.ADMIN);
        }
    }

    public void setRentPaymentMode(RentPaymentMode rentPaymentMode){
        if(rentPaymentMode == null){
            throw new IllegalArgumentException("rentPaymentMode cannot be null");
        }
        if(settlementMode==(SettlementMode.CENTRALIZED) && rentPaymentMode ==(RentPaymentMode.LANDLORD)){
            throw new IllegalArgumentException(" CENTRALIZED settlement mode cannot choose rent payment mode LANDLORD");
        }
        this.rentPaymentMode = rentPaymentMode;

    }


    // setMonthlyRent sets the rent
    public void setMonthlyRent(BigDecimal monthlyRent)
    {

        if(monthlyRent==null||monthlyRent.compareTo(BigDecimal.ZERO) <=0){
            System.out.println("Not valid");
            throw new IllegalArgumentException("Not valid amount");
        }

            this.monthlyRent = monthlyRent;

    }


    //add members to house

    public void addMember(HouseMember member){

        if(member!=null) {

            if(membersList.containsKey(member.getMemberId())){
                throw new IllegalArgumentException("Already exist");
            } else{
                membersList.put(member.getMemberId(),member);
            }


        }
        else{
            throw new IllegalArgumentException("Not valid");
        }



    }
    // get number of members n house
    public int getMemberCount(){
        return membersList.size();
    }

    // remove members from house

    public void removeMember(HouseMember member){
        if(member!=null){
            if(member.getMemberId().equals(adminId)){
                throw new IllegalArgumentException("Cant remove admin");
            }
            if(membersList.containsKey(member.getMemberId())){
                membersList.remove(member.getMemberId());
            }
            else {
                throw new IllegalArgumentException("Not found");
            }
        }
        else {
            throw new IllegalArgumentException("Not valid");
        }
    }

    public HouseMember findMember(String memberId){
        if(memberId!=null && (!memberId.isBlank())){
            if(membersList.containsKey(memberId)){
                return membersList.get(memberId);
            }
            else{
                throw new IllegalArgumentException("Not found");
            }
        }
        else{
            throw new IllegalArgumentException("not valid");
        }
    }
    public List<String> getMemberIds() {
        return List.copyOf(membersList.keySet());
    }

    public void transferAdmin(String memberId){
        if(memberId==null || (memberId.isBlank())){
            throw new IllegalArgumentException("Member id cant be null or blank");
        }

        if(memberId.equals(adminId)){
            throw new IllegalArgumentException("member id and admin id should be different");
        }

        if(!membersList.containsKey(memberId)){
            throw new IllegalArgumentException("Not found");
        }

        adminId = memberId;
    }













}
