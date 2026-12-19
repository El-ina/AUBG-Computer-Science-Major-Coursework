package devteamsimulation.testsupport;

import java.util.Random;

public class FixedRandom extends Random {
    public static final double NEVER_RETURN = 0.99; // a value above every return chance (work is always approved)
    public static final double ALWAYS_RETURN = 0.0; // a value below every return chance (work is always returned)

    private final double value;

    public FixedRandom(double value) {
        this.value = value;
    }

    @Override
    public double nextDouble() {
        return value;
    }
}