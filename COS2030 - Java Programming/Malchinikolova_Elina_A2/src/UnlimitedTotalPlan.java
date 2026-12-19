/**
 * A class which describes a plan with unlimited minutes and MB.
 * The class has a field for the fair use MB.
 * If the user uses more mobile data than the fair use for their plan, they will get their speed reduced (throttled).
 * There are no extra charges for this plan - only the mobile data speed could be reduced to penalize excessive usage.
 * The plan supports up to 5 eSIM profiles.
 */
public class UnlimitedTotalPlan extends PhonePlan implements EsimCapable {
    private static final int MAX_ESIM_PROFILES = 5;

    private final int fairUseMb;

    public UnlimitedTotalPlan(String phoneNumber, String ownerName, double monthlyFee, int minutesUsed, int mbUsed, int fairUseMb) {
        super(phoneNumber, ownerName, monthlyFee, minutesUsed, mbUsed);

        this.fairUseMb = validatePositivity(fairUseMb, "Fair use MB");
    }

    public int getFairUseMb() {
        return this.fairUseMb;
    }

    public boolean isThrottled() {
        // if the user uses up more MB than the fair use MB, their internet speed gets throttled
        // no extra charges are incurred and the user may continue using mobile data - the speed is just lower
        return this.getMbUsed() > this.fairUseMb;
    }

    @Override
    public double extraUsageCharge() {
        return 0; // no overage charges for the unlimited total plan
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
        return super.toString() + String.format(" || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: %d %s", fairUseMb, (isThrottled() ? "(speed throttled for too much usage)" : ""));
    }
}
