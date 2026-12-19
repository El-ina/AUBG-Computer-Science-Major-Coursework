/**
 * A class which describes a plan with limited minutes and unlimited MB.
 * Any minutes usage above the plan's allowance gets added to the fee as overage charge.
 * MB usage is uncapped and not taxed additionally.
 * The plan supports up to 2 eSIM profiles.
 */
public class UnlimitedSurfPlan extends PhonePlan implements EsimCapable {
    private static final int MAX_ESIM_PROFILES = 2;

    private final int includedMinutes;

    public UnlimitedSurfPlan(String phoneNumber, String ownerName, double monthlyFee, int minutesUsed, int mbUsed, int includedMinutes) {
        super(phoneNumber, ownerName, monthlyFee, minutesUsed, mbUsed);

        this.includedMinutes = validatePositivity(includedMinutes, "Included minutes");
    }

    public int getIncludedMinutes() {
        return this.includedMinutes;
    }

    @Override
    public double extraUsageCharge() {
        return minutesOverageCharge(includedMinutes);
    }

    @Override
    public int maxEsimProfiles() {
        return MAX_ESIM_PROFILES;
    }

    @Override
    public String esimLabel() {
        return this.getPhoneNumber();
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" || Included in the plan: %d minutes; unlimited MB", includedMinutes);
    }
}
