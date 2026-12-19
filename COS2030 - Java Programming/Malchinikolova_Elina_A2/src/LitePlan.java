/**
 * A class which describes a plan with limited minutes and MB.
 * Any minutes/MB usage above the plan's allowance gets added to the fee as overage charge.
 */
public class LitePlan extends PhonePlan {
    private final int includedMinutes;
    private final int includedMb;

    public LitePlan(String phoneNumber, String ownerName, double monthlyFee, int minutesUsed, int mbUsed, int includedMinutes, int includedMb) {
        super(phoneNumber, ownerName, monthlyFee, minutesUsed, mbUsed);

        this.includedMinutes = validatePositivity(includedMinutes, "Included minutes");
        this.includedMb = validatePositivity(includedMb, "Included MB");
    }

    public int getIncludedMinutes() {
        return this.includedMinutes;
    }

    public int getIncludedMb() {
        return this.includedMb;
    }

    @Override
    public double extraUsageCharge() {
        return minutesOverageCharge(includedMinutes) + mbOverageCharge(includedMb);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" || Included in the plan: %d minutes; %d MB", includedMinutes, includedMb);
    }
}
