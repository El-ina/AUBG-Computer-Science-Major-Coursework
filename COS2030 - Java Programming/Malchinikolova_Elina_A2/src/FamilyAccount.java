import java.util.Arrays;

/**
 * A class which contains the phone plans for one family.
 * A family can have up to 5 phone plans and trying to add a 6th one will result in an exception being thrown.
 * The class refuses to add a phone number which is already in the family.
 * The class has a method for calculating the family's total monthly bill, as well as for identifying the most expensive plan.
 */
public class FamilyAccount {
    private static final int MAX_PLANS = 5; // the max amount of phone plans a family can have
    private final String familyName;

    private final PhonePlan[] plans = new PhonePlan[MAX_PLANS]; // the array of all phone plans the family has
    private int planCount; // how many plans the family actually has

    public FamilyAccount(String familyName) {
        if (familyName == null || familyName.isBlank()) {
            throw new IllegalArgumentException("Family name must contain at least one character! Got \"" + familyName + "\" instead.");
        }

        this.familyName = familyName;
    }

    public int getPlanCount() {
        return this.planCount;
    }

    private boolean contains(PhonePlan plan) {
        for (PhonePlan p : plans) {
            if (p == null) continue;

            if (p.equals(plan)) {
                return true;
            }
        }

        return false;
    }

    public void add(PhonePlan plan) throws TooManyPlansException {
        if (plan == null) {
            throw new IllegalArgumentException("Cannot add a null phone plan to the family plans!");
        }

        if (contains(plan)) {
            throw new IllegalArgumentException("Cannot add the phone number \"" + plan.getPhoneNumber() + "\" to the family plans again! This number already exists in the family!");
        }

        if (planCount == MAX_PLANS) {
            throw new TooManyPlansException(MAX_PLANS);
        }

        plans[planCount] = plan;
        planCount++;
    }

    public double totalMonthlyBill() {
        double totalMonthlyBill = 0;

        for (PhonePlan p : plans) {
            if (p == null) continue;

            totalMonthlyBill += p.getMonthlyBill(); // getMonthlyBill() calls the abstract method extraUsageCharge()
        }

        return totalMonthlyBill;
    }

    public PhonePlan mostExpensivePlan() {
        double maxBill = -1;
        int maxBillIndex = -1;

        if (planCount == 0) {
            return null; // there is no most expensive plan if the family has no plans
        }

        for (int i = 0; i < planCount; i++) {
            double monthlyBill = plans[i].getMonthlyBill();

            if (monthlyBill > maxBill) {
                maxBill = monthlyBill;
                maxBillIndex = i;
            }
        }

        return plans[maxBillIndex];
    }

    public PhonePlan[] getPlans() {
        return Arrays.copyOf(plans, planCount); // returns an array of just the phone plans, without the null values at the end of the array (if there are such ones)
    }

    public EsimCapable[] esimCapablePlans(){
        EsimCapable[] result = new EsimCapable[planCount];
        int index = 0;

        for(PhonePlan plan : plans){
            if(plan instanceof EsimCapable capablePlan){
                result[index] = capablePlan;
                index++;
            }
        }

        return Arrays.copyOf(result, index); // returns an array with no null elements
    }

    @Override
    public String toString() {
        // AI: format suggested by Claude
        return String.format("Family %s | Plans: %d/%d | Total Bill: %.2f EUR", familyName, planCount, MAX_PLANS, totalMonthlyBill());
    }
}
