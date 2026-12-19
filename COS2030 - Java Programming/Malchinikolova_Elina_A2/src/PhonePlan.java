/**
 * An abstract class which describes the mobile phone plan of one family member.
 * A plan has a phone number, an owner's name, a monthly fee, minutes usage for this month, and mobile data MB usage for this month.
 * The phone number identifies the plan and never changes after the plan's creation.
 * The class provides constants for the minute overage rate and the MB overage rate, as well as methods for calculating the respective overage charges.
 * However, every type of mobile plan (i.e., every subclass) calculates the extra charge with its own logic.
 */
public abstract class PhonePlan {
    // AI: overage rate values suggested by Claude
    private static final double MINUTE_OVERAGE_RATE = 0.10; // 10 cents are added to the fee for every additional minute used
    private static final double MB_OVERAGE_RATE = 0.01; // 1 cent is added to the fee for every additional MB used

    private final String phoneNumber; // a unique identifier for the plan; does not change after the plan is created, so there is no setter method for it
    private String ownerName;

    private double monthlyFee;

    private int minutesUsed;
    private int mbUsed;

    public PhonePlan(String phoneNumber, String ownerName, double monthlyFee, int minutesUsed, int mbUsed) {
        this.phoneNumber = validatePhoneNumber(phoneNumber);
        this.ownerName = validateOwnerName(ownerName);
        this.monthlyFee = validateMonthlyFee(monthlyFee);
        this.minutesUsed = validateMinutesUsed(minutesUsed);
        this.mbUsed = validateMbUsed(mbUsed);
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }


    public String getOwnerName() {
        return this.ownerName;
    }

    public void setOwnerName(String newOwnerName) {
        this.ownerName = validateOwnerName(newOwnerName);
    }


    public double getMonthlyFee() {
        return this.monthlyFee;
    }

    public void setMonthlyFee(double newMonthlyFee) {
        this.monthlyFee = validateMonthlyFee(newMonthlyFee);
    }


    public int getMinutesUsed() {
        return this.minutesUsed;
    }

    public void setMinutesUsed(int newMinutesUsed) {
        this.minutesUsed = validateMinutesUsed(newMinutesUsed);
    }


    public int getMbUsed() {
        return this.mbUsed;
    }

    public void setMbUsed(int newMbUsed) {
        this.mbUsed = validateMbUsed(newMbUsed);
    }


    private static String validatePhoneNumber(String phoneNumber) {
        // AI: The phone number format and the idea for validating it with regex were suggested by Claude. I did the implementation myself
        // phone number must be a 10-digit String which contains only digits and starts with "08"
        if (phoneNumber == null || !phoneNumber.matches("08\\d{8}")) {
            throw new IllegalArgumentException("Phone number must be 10 digits long and start with \"08\"! Got " + phoneNumber + " instead.");
        }

        return phoneNumber;
    }

    private static String validateOwnerName(String ownerName) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("Owner name must contain at least one character! Got \"" + ownerName + "\" instead.");
        }

        return ownerName;
    }

    private static double validateMonthlyFee(double monthlyFee) {
        if (monthlyFee <= 0) {
            throw new IllegalArgumentException("Monthly fee must be greater than zero! Got " + monthlyFee + " instead.");
        }

        return monthlyFee;
    }

    private static int validateMinutesUsed(int minutesUsed) {
        if (minutesUsed < 0) {
            throw new IllegalArgumentException("Minutes used must be greater than or equal to zero! Got " + minutesUsed + " instead.");
        }

        return minutesUsed;
    }

    private static int validateMbUsed(int mbUsed) {
        if (mbUsed < 0) {
            throw new IllegalArgumentException("MB used must be greater than or equal to zero! Got " + mbUsed + " instead.");
        }

        return mbUsed;
    }

    protected static int validatePositivity(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero! Got " + value + " instead.");
        }

        return value;
    }

    protected double minutesOverageCharge(int includedMinutes) {
        if (includedMinutes > this.minutesUsed) {
            return 0; // if the minutes usage has not gone over the limit of the plan, there is no overage fee
        }

        return (this.minutesUsed - includedMinutes) * MINUTE_OVERAGE_RATE;
    }

    protected double mbOverageCharge(int includedMb) {
        if (includedMb > this.mbUsed) {
            return 0; // if the MB usage has not gone over the limit of the plan, there is no overage fee
        }

        return (this.mbUsed - includedMb) * MB_OVERAGE_RATE;
    }

    public abstract double extraUsageCharge(); // every subclass uses its own logic for calculating the extra usage charges

    public double getMonthlyBill() {
        return this.getMonthlyFee() + this.extraUsageCharge();
    }

    @Override
    public String toString() {
        // AI: Format suggested by Claude. I changed the proposed format and implemented it myself
        return String.format("%s | %-8s | Fee: %6.2f EUR | Minutes used up: %5d | MB used up: %6d | Total Bill: %7.2f EUR", phoneNumber, ownerName, monthlyFee, minutesUsed, mbUsed, getMonthlyBill());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof PhonePlan other)) {
            return false;
        }

        return this.phoneNumber.equals(other.phoneNumber); // a phone number uniquely identifies a plan, so it is used in the .equals() method
    }

    @Override
    public int hashCode() {
        // AI: Claude pointed me to the .hashCode() method for the String object. I wrote it myself
        return this.phoneNumber.hashCode(); // a phone number uniquely identifies a plan, so it is used for generating the hash code
    }
}
