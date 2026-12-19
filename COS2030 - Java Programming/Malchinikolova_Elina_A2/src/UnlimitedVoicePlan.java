/**
 * A class which describes a plan with unlimited minutes and limited MB.
 * Any MB usage above the plan's allowance gets added to the fee as overage charge.
 * Minutes usage is uncapped and not taxed additionally.
 * The plan supports up to 1 eSIM profile.
 */
public class UnlimitedVoicePlan extends PhonePlan implements EsimCapable {
    private static final int MAX_ESIM_PROFILES = 1;

    private final int includedMb;

    public UnlimitedVoicePlan(String phoneNumber, String ownerName, double monthlyFee, int minutesUsed, int mbUsed, int includedMb) {
        super(phoneNumber, ownerName, monthlyFee, minutesUsed, mbUsed);

        this.includedMb = validatePositivity(includedMb, "Included MB");
    }

    public int getIncludedMb() {
        return this.includedMb;
    }

    @Override
    public double extraUsageCharge() {
        return mbOverageCharge(includedMb);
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
        return super.toString() + String.format(" || Included in the plan: unlimited minutes; %d MB", includedMb);
    }
}
