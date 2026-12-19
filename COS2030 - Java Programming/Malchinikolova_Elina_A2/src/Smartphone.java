/**
 * A class which describes an eSIM-compatible smartphone.
 */
public class Smartphone implements EsimCapable {
    private final String model;
    private final int esimProfiles;

    public Smartphone(String model, int esimProfiles) {
        this.model = validateModel(model);
        this.esimProfiles = validateEsimProfiles(esimProfiles);
    }

    private static String validateModel(String model) {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("The smartphone model must contain at least one character! Got \"" + model + "\" instead.");
        }

        return model;
    }

    private static int validateEsimProfiles(int esimProfiles) {
        // this is an eSIM-compatible phone, it will always support at least 1 eSIM
        if (esimProfiles <= 0) {
            throw new IllegalArgumentException("The smartphone must support at least one eSIM profile! Got " + esimProfiles + " instead.");
        }

        return esimProfiles;
    }

    public String getModel() {
        return this.model;
    }

    @Override
    public int maxEsimProfiles() {
        return this.esimProfiles;
    }

    @Override
    public String esimLabel() {
        return this.model;
    }

    @Override
    public String toString() {
        return String.format("Smartphone %s | eSIM profiles: %d", model, esimProfiles);
    }
}