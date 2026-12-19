import java.util.Scanner;

/**
 * Runs demo methods for the five parts of this assignment.
 */
public class Main {
    static void main() {
        try {
            demoOne();

            gap();

            demoTwo();

            gap();

            demoThree();

            gap();

            demoFour();

            gap();

            demoFive();
        } catch (TooManyPlansException e) {
            System.out.println("    -| WARNING! Could not add the new phone plan because the family has already filled all of its " + e.getMaxPlans() + " plan slots!");
        }

    }

    private static void gap() {
        System.out.println();
        System.out.println();
    }

    private static void demoOne() {
        System.out.println("Demo Part 1:");

        // AI: values suggested by Claude
        PhonePlan planA = new UnlimitedSurfPlan("0888123456", "Elina", 25, 120, 2048, 5000);
        PhonePlan planB = new UnlimitedVoicePlan("0888123456", "Maria", 30, 0, 0, 10000);
        PhonePlan planC = new LitePlan("0899765432", "Ivana", 20, 300, 500, 200, 3000);

        System.out.println("\n-| Plans");

        System.out.println("    -| Plan A: " + planA);
        System.out.println("    -| Plan B: " + planB);
        System.out.println("    -| Plan C: " + planC);

        System.out.println("\n-| Equality Checks");

        System.out.println("    -| Plan A equals Plan B (expecting true): " + planA.equals(planB)); // must be true, since the plans share a phone number and this makes them equal
        System.out.println("    -| Plan A equals Plan C (expecting false): " + planA.equals(planC)); // must be false, since the plans have different phone numbers

        System.out.println("\n-| Changing Values");

        planB.setMonthlyFee(50);
        System.out.println("    -| Increased Plan B's monthly fee to 50 EUR");

        System.out.println("    -| Plan B, with increased fee: " + planB);

        System.out.println("\n-| Passing Invalid Values");

        try {
            System.out.println("    -| Creating Plan D, with a phone number of \"0568974135\"...");

            // must produce an IllegalArgumentException, as the phone number does not start with "08"
            PhonePlan planD = new UnlimitedTotalPlan("0568974135", "Misho", 98, 78, 25, 1000000);
        } catch (IllegalArgumentException e) {
            System.out.println("    -| WARNING! " + e.getMessage());
        }

        System.out.println("    ------------------");

        try {
            System.out.println("    -| Creating Plan D, with MB used of -69...");

            // must produce an IllegalArgumentException, as the MB used are a negative number
            PhonePlan planD = new UnlimitedTotalPlan("0868974135", "Misho", 98, 78, -69, 1000000);
        } catch (IllegalArgumentException e) {
            System.out.println("    -| WARNING! " + e.getMessage());
        }

        System.out.println("    ------------------");

        try {
            System.out.println("    -| Creating Plan D, with valid values...");

            // values are fine now, so this passes without exceptions
            PhonePlan planD = new UnlimitedTotalPlan("0868974135", "Misho", 98, 78, 69, 1000000);
            System.out.println("    -| Plan D: " + planD);

            System.out.println("    -| Setting Plan D's monthly fee to 0...");
            planD.setMonthlyFee(0); // this produces an IllegalArgumentException - the monthly fee must be greater than zero
        } catch (IllegalArgumentException e) {
            System.out.println("    -| WARNING! " + e.getMessage());
        }
    }

    private static void demoTwo() {
        System.out.println("Demo Part 2:");

        // AI: values suggested by Claude
        PhonePlan[] plans = {
                new LitePlan("0888111111", "Elina", 10, 150, 1500, 100, 1000), // over both limits
                new UnlimitedVoicePlan("0888222222", "Maria", 20, 500, 1500, 1000), // over the MB limit
                new UnlimitedSurfPlan("0888333333", "Ivana", 20, 80, 9000, 100), // under the minutes limit
                new UnlimitedTotalPlan("0888444444", "Georgi", 40, 900, 6000, 5000) // over fair use MB => throttled
        };

        System.out.println("\n-| Plans (one of every kind)");
        for (PhonePlan plan : plans) {
            System.out.println("    -| " + plan);
        }

        System.out.println("\n-| Bills (each kind calculates its extra charge differently)");
        for (PhonePlan plan : plans) {
            // bill = fee + overage charges (if any)
            System.out.printf("    -| %s: Fee %.2f + Extra %.2f = %.2f EUR%n", plan.getPhoneNumber(), plan.getMonthlyFee(), plan.extraUsageCharge(), plan.getMonthlyBill());
        }

        System.out.println("\n-| Equality Checks");

        // AI: values suggested by Claude
        PhonePlan sameNumber = new UnlimitedTotalPlan("0888111111", "Elina", 40, 0, 0, 5000);
        System.out.println("    -| Lite 0888111111 equals UnlimitedTotal 0888111111 (expecting true): " + plans[0].equals(sameNumber));
    }

    private static FamilyAccount createSampleFamily() throws TooManyPlansException {
        // AI: values suggested by Claude
        FamilyAccount family = new FamilyAccount("Todorovi");

        // AI: values suggested by Claude
        family.add(new LitePlan("0888111111", "Elina", 10, 150, 1500, 100, 1000));
        family.add(new UnlimitedVoicePlan("0888222222", "Maria", 20, 500, 1500, 1000));
        family.add(new UnlimitedSurfPlan("0888333333", "Ivana", 20, 80, 9000, 100));
        family.add(new UnlimitedTotalPlan("0888444444", "Georgi", 40, 900, 6000, 5000));

        return family;
    }

    private static void printFamily(FamilyAccount family) {
        System.out.println("\n-| Family Account");
        System.out.println("    -| " + family);

        System.out.println("    ------------------");

        for (PhonePlan plan : family.getPlans()) {
            System.out.println("    -| " + plan);
        }
    }

    private static void demoThree() throws TooManyPlansException {
        System.out.println("Demo Part 3:");

        FamilyAccount family = createSampleFamily();

        printFamily(family);

        System.out.println("\n-| Adding a Duplicate Phone Number");
        try {
            // AI: values suggested by Claude
            family.add(new LitePlan("0888111111", "Petar", 15, 0, 0, 100, 1000));
        } catch (IllegalArgumentException e) {
            System.out.println("    -| WARNING! " + e.getMessage());
        }

        System.out.println("\n-| Totals");
        System.out.printf("    -| Total monthly bill (expecting 105.00): %.2f EUR%n", family.totalMonthlyBill());
        System.out.println("    -| Most expensive plan (expecting Georgi's plan): " + family.mostExpensivePlan());

        System.out.println("\n-| Testing getPlans() (expecting the method to return a copy)");

        PhonePlan[] copy = family.getPlans();
        copy[0] = null; // changes only the copy

        System.out.println("    -| First plan in the account is still: " + family.getPlans()[0]);

        // This has been moved to demoFive(), to showcase the new TooManyLinesException
        // System.out.println("\n-| Adding a 6th Plan");
        //
        // // AI: values suggested by Claude
        //        family.add(new UnlimitedTotalPlan("0888555555", "Ivan", 40, 0, 0, 5000)); // This is the fifth plan so no problems adding it
        //
        // try {
        //    // AI: values suggested by Claude
        //    family.add(new LitePlan("0888666666", "Nikol", 10, 0, 0, 100, 1000)); // This is the sixth plan so it gets rejected
        // } catch (IllegalStateException e) {
        //     System.out.println("    -| ILLEGAL STATE EXCEPTION! " + e.getMessage());
        // }
    }

    private static void printEsimReport(EsimCapable[] items) {
        int totalEsimProfiles = 0;

        // accepts both plans and devices, as long as they support eSIM profiles
        for (EsimCapable item : items) {
            System.out.println("    -| " + item.esimSummary());
            totalEsimProfiles += item.maxEsimProfiles();
        }

        System.out.println("    ------------------");
        System.out.println("    -| Total eSIM profiles: " + totalEsimProfiles);
    }

    private static void demoFour() throws TooManyPlansException {
        System.out.println("Demo Part 4:");

        FamilyAccount family = createSampleFamily();

        printFamily(family);

        System.out.println("\n-| eSIM-Capable Plans in the Family");
        printEsimReport(family.esimCapablePlans());

        Smartphone[] smartphones = {new Smartphone("iPhone 18 Pro Max", 2), new Smartphone("Xiaomi Redmi 12T", 1)};
        System.out.println("\n-| Smartphones");

        for (Smartphone smartphone : smartphones) {
            System.out.println("    -| " + smartphone);
        }

        System.out.println("\n-| Smartphones' eSIM Capabilities:");
        printEsimReport(smartphones);
    }

    private static void readMinutesUsed(PhonePlan plan, Scanner scanner) {
        while (true) {
            System.out.print("    -| Enter the minutes " + plan.getOwnerName() + " used this month: ");
            String line = scanner.nextLine();

            try {
                int minutesUsed = Integer.parseInt(line.trim());

                plan.setMinutesUsed(minutesUsed);
                return; // break out of the loop and the method, a valid monthly minute usage was acquired
            } catch (NumberFormatException e) {
                System.out.println("    -| WARNING! \"" + line + "\" is not a whole number! Please try again.");
            } catch (IllegalArgumentException e) {
                System.out.println("    -| WARNING! " + e.getMessage() + " Please try again.");
            }
        }
    }

    private static void demoFive() throws TooManyPlansException {
        System.out.println("Demo Part 5:");

        FamilyAccount family = createSampleFamily(); // the family has 4/5 plans, there is space for one more

        System.out.println("\n-| Adding a Fifth Plan (expecting successful insertion)");

        // AI: values suggested by Claude (firstly in Part 3)
        PhonePlan ivansPlan = new UnlimitedTotalPlan("0888555555", "Ivan", 40, 0, 0, 5000);

        family.add(ivansPlan);
        printFamily(family);

        System.out.println("\n-| Updating Ivan's Minutes Usage From User Input");

        Scanner scanner = new Scanner(System.in);

        try {
            readMinutesUsed(ivansPlan, scanner);
        } finally {
            scanner.close(); // close up the Scanner stream, it is no longer used
        }

        System.out.println("    ------------------");
        System.out.println("    -| Ivan's Updated Plan: " + ivansPlan);

        System.out.println("\n-| Adding a Sixth Plan (expecting failed insertion - the family is already full)");

        // AI: values suggested by Claude (firstly in Part 3)
        family.add(new LitePlan("0888666666", "Nikol", 10, 0, 0, 100, 1000)); // bang! TooManyPlansException

        System.out.println("    -| This line is never reached, trying to add a sixth plan to a five-plan family causes a TooManyPlansException");
    }
}

/*
    Demo Part 1:

    -| Plans
        -| Plan A: 0888123456 | Elina    | Fee:  25.00 EUR | Minutes used up:   120 | MB used up:   2048 | Total Bill:   25.00 EUR || Included in the plan: 5000 minutes; unlimited MB
        -| Plan B: 0888123456 | Maria    | Fee:  30.00 EUR | Minutes used up:     0 | MB used up:      0 | Total Bill:   30.00 EUR || Included in the plan: unlimited minutes; 10000 MB
        -| Plan C: 0899765432 | Ivana    | Fee:  20.00 EUR | Minutes used up:   300 | MB used up:    500 | Total Bill:   30.00 EUR || Included in the plan: 200 minutes; 3000 MB

    -| Equality Checks
        -| Plan A equals Plan B (expecting true): true
        -| Plan A equals Plan C (expecting false): false

    -| Changing Values
        -| Increased Plan B's monthly fee to 50 EUR
        -| Plan B, with increased fee: 0888123456 | Maria    | Fee:  50.00 EUR | Minutes used up:     0 | MB used up:      0 | Total Bill:   50.00 EUR || Included in the plan: unlimited minutes; 10000 MB

    -| Passing Invalid Values
        -| Creating Plan D, with a phone number of "0568974135"...
        -| WARNING! Phone number must be 10 digits long and start with "08"! Got 0568974135 instead.
        ------------------
        -| Creating Plan D, with MB used of -69...
        -| WARNING! MB used must be greater than or equal to zero! Got -69 instead.
        ------------------
        -| Creating Plan D, with valid values...
        -| Plan D: 0868974135 | Misho    | Fee:  98.00 EUR | Minutes used up:    78 | MB used up:     69 | Total Bill:   98.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 1000000
        -| Setting Plan D's monthly fee to 0...
        -| WARNING! Monthly fee must be greater than zero! Got 0.0 instead.


    Demo Part 2:

    -| Plans (one of every kind)
        -| 0888111111 | Elina    | Fee:  10.00 EUR | Minutes used up:   150 | MB used up:   1500 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; 1000 MB
        -| 0888222222 | Maria    | Fee:  20.00 EUR | Minutes used up:   500 | MB used up:   1500 | Total Bill:   25.00 EUR || Included in the plan: unlimited minutes; 1000 MB
        -| 0888333333 | Ivana    | Fee:  20.00 EUR | Minutes used up:    80 | MB used up:   9000 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; unlimited MB
        -| 0888444444 | Georgi   | Fee:  40.00 EUR | Minutes used up:   900 | MB used up:   6000 | Total Bill:   40.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 5000 (speed throttled for too much usage)

    -| Bills (each kind calculates its extra charge differently)
        -| 0888111111: Fee 10.00 + Extra 10.00 = 20.00 EUR
        -| 0888222222: Fee 20.00 + Extra 5.00 = 25.00 EUR
        -| 0888333333: Fee 20.00 + Extra 0.00 = 20.00 EUR
        -| 0888444444: Fee 40.00 + Extra 0.00 = 40.00 EUR

    -| Equality Checks
        -| Lite 0888111111 equals UnlimitedTotal 0888111111 (expecting true): true


    Demo Part 3:

    -| Family Account
        -| Family Todorovi | Plans: 4/5 | Total Bill: 105.00 EUR
        ------------------
        -| 0888111111 | Elina    | Fee:  10.00 EUR | Minutes used up:   150 | MB used up:   1500 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; 1000 MB
        -| 0888222222 | Maria    | Fee:  20.00 EUR | Minutes used up:   500 | MB used up:   1500 | Total Bill:   25.00 EUR || Included in the plan: unlimited minutes; 1000 MB
        -| 0888333333 | Ivana    | Fee:  20.00 EUR | Minutes used up:    80 | MB used up:   9000 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; unlimited MB
        -| 0888444444 | Georgi   | Fee:  40.00 EUR | Minutes used up:   900 | MB used up:   6000 | Total Bill:   40.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 5000 (speed throttled for too much usage)

    -| Adding a Duplicate Phone Number
        -| WARNING! Cannot add the phone number "0888111111" to the family plans again! This number already exists in the family!

    -| Totals
        -| Total monthly bill (expecting 105.00): 105.00 EUR
        -| Most expensive plan (expecting Georgi's plan): 0888444444 | Georgi   | Fee:  40.00 EUR | Minutes used up:   900 | MB used up:   6000 | Total Bill:   40.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 5000 (speed throttled for too much usage)

    -| Testing getPlans() (expecting the method to return a copy)
        -| First plan in the account is still: 0888111111 | Elina    | Fee:  10.00 EUR | Minutes used up:   150 | MB used up:   1500 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; 1000 MB


    Demo Part 4:

    -| Family Account
        -| Family Todorovi | Plans: 4/5 | Total Bill: 105.00 EUR
        ------------------
        -| 0888111111 | Elina    | Fee:  10.00 EUR | Minutes used up:   150 | MB used up:   1500 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; 1000 MB
        -| 0888222222 | Maria    | Fee:  20.00 EUR | Minutes used up:   500 | MB used up:   1500 | Total Bill:   25.00 EUR || Included in the plan: unlimited minutes; 1000 MB
        -| 0888333333 | Ivana    | Fee:  20.00 EUR | Minutes used up:    80 | MB used up:   9000 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; unlimited MB
        -| 0888444444 | Georgi   | Fee:  40.00 EUR | Minutes used up:   900 | MB used up:   6000 | Total Bill:   40.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 5000 (speed throttled for too much usage)

    -| eSIM-Capable Plans in the Family
        -| 0888222222 supports up to 1 eSIM profile(s)
        -| 0888333333 supports up to 2 eSIM profile(s)
        -| 0888444444 supports up to 5 eSIM profile(s)
        ------------------
        -| Total eSIM profiles: 8

    -| Smartphones
        -| Smartphone iPhone 18 Pro Max | eSIM profiles: 2
        -| Smartphone Xiaomi Redmi 12T | eSIM profiles: 1

    -| Smartphones' eSIM Capabilities:
        -| iPhone 18 Pro Max supports up to 2 eSIM profile(s)
        -| Xiaomi Redmi 12T supports up to 1 eSIM profile(s)
        ------------------
        -| Total eSIM profiles: 3


    Demo Part 5:

    -| Adding a Fifth Plan (expecting successful insertion)

    -| Family Account
        -| Family Todorovi | Plans: 5/5 | Total Bill: 145.00 EUR
        ------------------
        -| 0888111111 | Elina    | Fee:  10.00 EUR | Minutes used up:   150 | MB used up:   1500 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; 1000 MB
        -| 0888222222 | Maria    | Fee:  20.00 EUR | Minutes used up:   500 | MB used up:   1500 | Total Bill:   25.00 EUR || Included in the plan: unlimited minutes; 1000 MB
        -| 0888333333 | Ivana    | Fee:  20.00 EUR | Minutes used up:    80 | MB used up:   9000 | Total Bill:   20.00 EUR || Included in the plan: 100 minutes; unlimited MB
        -| 0888444444 | Georgi   | Fee:  40.00 EUR | Minutes used up:   900 | MB used up:   6000 | Total Bill:   40.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 5000 (speed throttled for too much usage)
        -| 0888555555 | Ivan     | Fee:  40.00 EUR | Minutes used up:     0 | MB used up:      0 | Total Bill:   40.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 5000

    -| Updating Ivan's Minutes Usage From User Input
        -| Enter the minutes Ivan used this month: dahuis
        -| WARNING! "dahuis" is not a whole number! Please try again.
        -| Enter the minutes Ivan used this month: -932
        -| WARNING! Minutes used must be greater than or equal to zero! Got -932 instead. Please try again.
        -| Enter the minutes Ivan used this month: 120
        ------------------
        -| Ivan's Updated Plan: 0888555555 | Ivan     | Fee:  40.00 EUR | Minutes used up:   120 | MB used up:      0 | Total Bill:   40.00 EUR || Included in the plan: unlimited minutes; unlimited MB | Fair use MB: 5000

    -| Adding a Sixth Plan (expecting failed insertion - the family is already full)
        -| WARNING! Could not add the new phone plan because the family has already filled all of its 5 plan slots!
 */