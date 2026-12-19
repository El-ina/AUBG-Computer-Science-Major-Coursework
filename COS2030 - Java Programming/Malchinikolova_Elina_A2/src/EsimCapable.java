/**
 * An interface which describes something that supports eSIM.
 * This "something" could be either a plan or a smartphone.
 * Every eSIM-capable device has a method which shows how many eSIM profiles are supported.
 * It also has a label and a method which creates a summary for the plan/device.
 */
public interface EsimCapable {
    int maxEsimProfiles(); // different plans offer different amounts of eSIM profiles

    String esimLabel(); // for plans, it is the phone number; for a smartphone, it is the model

    default String esimSummary() {
        return esimLabel() + " supports up to " + maxEsimProfiles() + " eSIM profile(s)";
    }

}
