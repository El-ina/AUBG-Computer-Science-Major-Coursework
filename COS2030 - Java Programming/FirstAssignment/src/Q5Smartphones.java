import java.util.Random;
import java.util.Scanner;

/**
 * Smartphone class - models the fields and the behaviour of Smartphone objects.
 *
 * Static Fields (all private):
 *    - Constants:
 *       - RANDOM - a Random object used for in-class logic (the drop method)
 *       - DEFAULT_MODEL - the default phone model to be used when the user did not provide one
 *       - DEFAULT_BATTERY_LEVEL - the default battery level to be used when the user did not provide one
 *       - DEFAULT_BATTERY_USAGE_PER_MINUTE - defines how many % of battery the phone loses for each minute of use
 *       - MAX_MINUTES_OF_USE - a calculated field which shows for how many minutes the phone can be used at once (so as not to overflow the Byte limit of the battery)
 *       - DEFAULT_BATTERY_CHARGE_PER_MINUTE - defines how many % of battery the phone gains for each minute of charge
 *       - MAX_MINUTES_OF_CHARGING - a calculated field which shows for how many minutes the phone can be charged (so as not to overflow the Byte limit of the battery)
 *    - Variables:
 *       - phonesCreated - keeps track of the number of Smartphone objects created
 *
 * Object Fields (all private; can be modified only through relevant method calls):
 *    - owner - stores who the owner is
 *    - model - stores what the model of the Smartphone is
 *    - battery - stores the battery percentage
 *    - screenCracked - stores whether the screen is cracked
 *
 * Constructors:
 *    - One requiring owner, model, and battery
 *    - One requiring just owner and model, and filling in battery
 *    - One requiring just owner, and filling in model and battery
 *
 * Non-Constructor Methods:
 *    - Static Methods:
 *       - private sanitizeInput; used to clear up user input before assigning it to a field
 *       - public getPhonesCreated; a getter for the relevant static variable field
 *    - Getters and Setters:
 *       - public getOwner / private setOwner - a getter and a setter for the owner field
 *       - public getModel / private setModel - a getter and a setter for the model field
 *       - public getBattery / private setBattery - a getter and a setter for the battery field
 *       - public isScreenCracked / private setScreenCracked - a getter and a setter for the screenCracked field
 *    - Behavior-Defining Methods:
 *       - public updateOwner - updates the owner of the phone with the new one provided
 *       - private drainBattery - deducts the battery percentage by the given amount
 *       - public use - lets the user "use" the Smartphone object for a certain amount of minutes and deducts from the battery
 *       - public charge - lets the user "charge" the Smartphone object for a certain amount of minutes and adds to the battery
 *       - public drop - lets the user "drop" the Smartphone object and randomly decides whether to crack the Smartphone object's screen or not
 *       - public replaceScreen - lets the user "replace" the screen of the Smartphone object by setting screenCracked to false
 *    - Overridden toString() - returns formatted data for the Smartphone object
 */
class Smartphone {
    // A Random object used only by the drop() method to get a randomized boolean value
    // Individual phones do not need this object, which is why it is declared as static
    private static final Random RANDOM = new Random();

    // These are the default phone specs to be used when one of the non-exhaustive constructors is used
    // An individual phone does not need these values, they are only needed at class level when creating a new phone
    private static final String DEFAULT_MODEL = "iPhone 12";
    private static final byte DEFAULT_BATTERY_LEVEL = 50;

    // Every phone loses half a percent of its battery charge when used for one minute
    // This value does not need to be copied across every instance individually, which is why it is static
    private static final double DEFAULT_BATTERY_USAGE_PER_MINUTE = 0.5;

    // To keep the battery usage number within byte range, any phone can be used for at most, with the current configuration,
    // 254 minutes in one use session (254 * 0.5 = 127 and -254 * 0.5 = -127 - exactly within byte's boundaries)
    // The value is automatically recalculated if the default battery usage per minute constant is changed
    // This value does not need to be copied across every instance individually, which is why it is static
    private static final int MAX_MINUTES_OF_USE = (int) Math.floor(Byte.MAX_VALUE / DEFAULT_BATTERY_USAGE_PER_MINUTE);

    // Every phone's battery level increases by 0.7% for one minute of charging
    // This value does not need to be copied across every instance individually, which is why it is static
    private static final double DEFAULT_BATTERY_CHARGE_PER_MINUTE = 0.7;

    // To keep the battery charging number within byte range, any phone can be charged for at most, with the current configuration,
    // 181 minutes in one charging session (181 * 0.7 is apprx. 127 and -181 * 0.7 is apprx. -127 - exactly within byte's boundaries)
    // The value is automatically recalculated if the default battery charging per minute constant is changed
    // This value does not need to be copied across every instance individually, which is why it is static
    private static final int MAX_MINUTES_OF_CHARGING = (int) Math.floor(Byte.MAX_VALUE / DEFAULT_BATTERY_CHARGE_PER_MINUTE);

    // A counter which keeps track of the number of objects created for this class
    // It needs to belong to the class in order to count the number of phone objects created
    private static int phonesCreated = 0;

    private String owner;
    private String model;
    private byte battery; // a battery level is always between 0 and 100, so byte is suitable
    private boolean screenCracked;

    /**
     * A constructor for Smartphone objects. Creates a Smartphone with the given owner, model, and battery level.
     * This is the main constructor.
     *
     * @param owner a String representing the name of the Smartphone's owner
     * @param model a String representing the model of the Smartphone
     * @param battery a Byte representing the battery level of the Smartphone
     */
    public Smartphone(String owner, String model, byte battery){
        setOwner(owner);
        setModel(model);
        setBattery(battery);
        setScreenCracked(false); // a new phone does not have a cracked screen... yet

        phonesCreated++;
    }

    /**
     * A constructor for Smartphone objects. Creates a Smartphone with the given owner and model.
     * The battery level is set to DEFAULT_BATTERY_LEVEL by calling the three-parameter constructor with this(...).
     *
     * @param owner a String representing the name of the Smartphone's owner
     * @param model a String representing the model of the Smartphone
     */
    public Smartphone(String owner, String model){
        this(owner, model, DEFAULT_BATTERY_LEVEL);
    }

    /**
     * A constructor for Smartphone objects. Creates a Smartphone with only the owner given.
     * The model is set to DEFAULT_MODEL and the battery level to DEFAULT_BATTERY_LEVEL by calling
     * the three-parameter constructor with this(...).
     *
     * @param owner a String representing the name of the Smartphone's owner
     */
    public Smartphone(String owner){
        this(owner, DEFAULT_MODEL, DEFAULT_BATTERY_LEVEL);
    }

    /**
     * A utility method used for sanitizing the input used in the setters.
     * It removes redundant whitespaces in the input.
     *
     * @param input the user input to be sanitized
     * @return sanitized input with cleared up unnecessary whitespaces
     */
    private static String sanitizeInput(String input){
        String[] splitInput = input.strip().split("\\s+");
        StringBuilder sanitizedInput = new StringBuilder();

        for(String token : splitInput){
            sanitizedInput.append(token).append(" ");
        }

        return sanitizedInput.toString().strip();
    }

    /**
     * A getter for the phonesCreated static field.
     *
     * @return the value of the phonesCreated field
     */
    public static int getPhonesCreated(){
        return phonesCreated;
    }

    /**
     * A getter for the owner field of the current Smartphone object.
     *
     * @return the value of the current Smartphone object's owner field
     */
    public String getOwner(){
        return this.owner;
    }

    /**
     * A setter for the owner field of the current Smartphone object.
     * The input is sanitized before it is assigned.
     * If the input is blank, the method sets the owner field to "Unknown User" and prints a warning message.
     *
     * @param owner the value to be given to the current Smartphone object's owner field
     */
    private void setOwner(String owner){
        owner = sanitizeInput(owner);

        if(!owner.isBlank()){
            this.owner = owner;
        }

        else{
            this.owner = "Unknown User";
            System.out.println("WARN: The owner's name must include at least one character! Owner currently set to \"Unknown User\".");
            System.out.println("      Luckily, you can continue using the phone as it is and you can change its owner at any time!");
            System.out.println(); // visual padding, in case there are more errors
        }
    }

    /**
     * A getter for the model field of the current Smartphone object.
     *
     * @return the value of the current Smartphone object's model field
     */
    public String getModel(){
        return this.model;
    }

    /**
     * A setter for the model field of the current Smartphone object.
     * The input is sanitized before it is assigned.
     * If the input is blank, the method sets the model field to "Unknown Model" and prints a warning message.
     *
     * @param model the value to be given to the current Smartphone object's model field
     */
    private void setModel(String model){
        model = sanitizeInput(model);

        if(!model.isBlank()){
            this.model = model;
        }

        else{
            this.model = "Unknown Model";
            System.out.println("WARN: The smartphone's model must include at least one character! Model currently set to \"Unknown Model\".");
            System.out.println("      You cannot change this smartphone's model! You can continue using the phone as it is though.");
            System.out.println(); // visual padding, in case there are more errors
        }
    }

    /**
     * A getter for the battery field of the current Smartphone object.
     *
     * @return the value of the current Smartphone object's battery field
     */
    public byte getBattery(){
        return this.battery;
    }

    /**
     * A setter for the battery field of the current Smartphone object.
     * If the given battery percentage is outside the 0-100 range,
     * the method sets the battery field to 0 and prints a warning message.
     *
     * @param battery the value to be given to the current Smartphone object's battery field
     */
    private void setBattery(byte battery){
        if(battery < 0 || battery > 100){
            this.battery = 0;

            System.out.println("WARN: The smartphone's battery level must be between 0 and 100%! Battery level currently set to 0%.");
            System.out.println("      To raise it, just charge your phone!");
            System.out.println(); // visual padding, in case there are more errors
        }

        else{
            this.battery = battery;
        }
    }

    /**
     * A getter for the screenCracked field of the current Smartphone object.
     *
     * @return true if the current Smartphone object's screen is cracked, false otherwise
     */
    public boolean isScreenCracked(){
        return this.screenCracked;
    }

    /**
     * A setter for the screenCracked field of the current Smartphone object.
     *
     * @param screenCracked the value to be given to the current Smartphone object's screenCracked field
     */
    private void setScreenCracked(boolean screenCracked){
        this.screenCracked = screenCracked;
    }

    /**
     * Lets the user update the owner of the current Smartphone object.
     * The new name goes through the owner field's setter validation.
     *
     * @param newOwner a String containing the name of the new owner
     */
    public void updateOwner(String newOwner){
        setOwner(newOwner);
        System.out.println(this.owner + " now owns this " + this.model + "!");
    }

    /**
     * Deducts a certain amount from the battery's current level.
     *
     * @param batteryDrained the amount to be deducted from the current battery level
     */
    private void drainBattery(byte batteryDrained){
        this.battery -= batteryDrained;

        if(this.battery <= 0){
            this.battery = 0;
        }
    }

    /**
     * Lets the user "use" the Smartphone object for a certain amount of minutes, deducts from the object's battery, and
     * shows an appropriate confirmation message (the amount of time they have spent using their phone and the remaining battery level).
     * Notifies the user if they have inputted an invalid value
     * (too much time as per the MAX_MINUTES_OF_USE constant, or negative / zero time value).
     * Notifies the user if the Smartphone object runs out of battery.
     * Does not let the user use a phone with 0% battery.
     *
     * @param minutes an int showing the amount of minutes the Smartphone object is to be "used"
     */
    public void use(int minutes){
        if(this.battery == 0){
            System.out.println("Your smartphone's battery is dead already! To use your phone, please charge it!");
            return;
        }

        if(minutes <= 0){
            System.out.println("You cannot use your phone for a negative or zero amount of time!");
        }

        else if(minutes > MAX_MINUTES_OF_USE){
            System.out.println("Please, do something more productive! You cannot use your phone for more than " + MAX_MINUTES_OF_USE + " minutes in one go!");
        }

        else{
            byte batteryDrained = (byte) Math.round(minutes * DEFAULT_BATTERY_USAGE_PER_MINUTE);
            drainBattery(batteryDrained);

            if(this.battery == 0){
                System.out.println("WARN: Your smartphone's battery just died! Please charge it as soon as possible!");
            }

            else{
                double hours = (double) minutes / 60;
                System.out.printf("You used your phone for %d minutes (%.2f hours). ", minutes, hours);
                System.out.println("Your battery is currently at " + this.battery + "%!");
            }
        }
    }

    /**
     * Lets the user "charge" the Smartphone object for a certain amount of minutes, adds to the object's battery, and
     * shows an appropriate confirmation message (the new battery level).
     * Notifies the user if they have inputted a negative or zero time value, in which case the battery does not change.
     * Sets charging times above the MAX_MINUTES_OF_CHARGING constant to the constant's value.
     * Makes sure that the battery level never goes above 100%.
     *
     * @param minutes an int showing the amount of minutes the Smartphone object is to be "charged"
     */
    public void charge(int minutes){
        if(minutes <= 0){
            System.out.println("You cannot charge your phone for a negative or zero amount of time!");
        }

        else {
            if(minutes > MAX_MINUTES_OF_CHARGING){
                minutes = MAX_MINUTES_OF_CHARGING; // modern smartphones are smart enough to not let their battery fry itself if charged for longer
            }

            byte batteryGain = (byte) Math.round(minutes * DEFAULT_BATTERY_CHARGE_PER_MINUTE);
            int newBatteryLevel = this.battery + (int) batteryGain; // it may overflow the Byte limits, which is why the addition is done in an int

            if(newBatteryLevel > 100) this.battery = 100;
            else this.battery = (byte) newBatteryLevel; // at this point, the new battery level is sure to fit in a Byte

            System.out.println("Your battery charged to " + this.battery + "%!");
        }
    }

    /**
     * Lets the user "drop" the Smartphone object and randomly decides whether that fall leads to its screen getting cracked.
     * Then the method notifies the user about the outcome.
     */
    public void drop(){
        boolean hardFall = RANDOM.nextBoolean(); // if this is true, the screen shatters!

        if(hardFall && !isScreenCracked()){
            setScreenCracked(true);
            System.out.println("Damn, this was a hard drop!");
        }

        else if(hardFall && isScreenCracked()){
            System.out.println("Do you want to destroy your screen?! Please, treat your phone more carefully!");
        }

        else if(!hardFall && !isScreenCracked()){
            System.out.println("Your phone fell but it was not a big deal - your screen is fine! Just be more careful next time :)");
        }

        else if(!hardFall && isScreenCracked()){
            System.out.println("Your phone fell, but it was not that serious of a fall.");
        }

        if(isScreenCracked()){
            System.out.println("WARN: Your screen is cracked - you need to go get it replaced!");
            System.out.println();
        }
    }

    /**
     * If the current Smartphone object's screen is cracked, this method makes it not cracked. Otherwise, it changes nothing.
     * The method notifies the user about the change it has made.
     */
    public void replaceScreen(){
        if(isScreenCracked()){
            setScreenCracked(false);
            System.out.println("Congratulations! You have a brand new and uncracked screen! Enjoy!");
        }

        else{
            System.out.println("Your screen is fine, you don't need to replace it!");
        }

    }

    /**
     * A toString() override meant to display the current Smartphone object's fields in an understandable way.
     * @return a formatted String displaying the values of the fields of the current Smartphone object.
     */
    @Override
    public String toString(){
        return String.format("%-45s | Battery Level: %-3d%% | Screen Condition: %s", (this.owner + "'s " + this.model), this.battery, (this.screenCracked ? "Cracked!" : "Not Cracked"));
    }
}

/**
 * Elina Malchinikolova
 *
 * What the program is:
 * Smartphones Playground - a program which plays around with several Smartphone objects.
 * The program creates two Smartphone objects from user-inputted data. After that, it creates three more Smartphone objects from hardcoded data
 * (this is meant to showcase the different constructors).
 * When all of the objects are created, the program iterates through them and, for each object, conducts a series of "tests" - invocations of the
 * different methods of the objects.
 * The program prints all objects before and after testing is completed.
 *
 * How to run the program:
 * Enter the owner, model, and battery level of 2 smartphones, as prompted. The program is tolerant to many whitespaces when it comes to accepting the input.
 *    - Beware that since the battery level is a Byte, entering a value above 127 or below -128 would crash the program because of Byte overflow.
 *      Invalid/inappropriate values within the Byte range, as well as invalid Strings, are fully covered by the program itself, and appropriate warning messages are printed.
 * After you are ready with inputting these 6 values, the program automatically moves on with its execution and ends.
 *
 * Output:
 * - all the objects printed before testing
 * - after each method call, the relevant message defined in the method is printed
 * - all the objects printed after testing
 *  (refer to the model output stated in the last comment for the specific output shape)
 */
public class Q5Smartphones {
    static void main() {
        Scanner scanner = new Scanner(System.in);
        Smartphone[] smartphones = new Smartphone[5];

        for(int i = 0; i < 2; i++){
            String owner, model;
            byte battery;

            System.out.println("Enter Smartphone #" + (i + 1) + "'s Details:");

            System.out.print("   Owner: ");
            owner = scanner.nextLine();

            System.out.print("   Model: ");
            model = scanner.nextLine();

            System.out.print("   Battery: ");
            battery = scanner.nextByte();
            scanner.nextLine(); //swallow leftover new line

            Smartphone smartphone = new Smartphone(owner, model, battery);
            smartphones[i] = smartphone;
        }

        Smartphone s3 = new Smartphone("Jane Doe", "iPhone 11"); // test the two-parameter constructor
        smartphones[2] = s3;
        System.out.println("Smartphone 3 created from hardcoded input!");

        Smartphone s4 = new Smartphone("John Philips"); // test the one-parameter constructor
        smartphones[3] = s4;
        System.out.println("Smartphone 4 created from hardcoded input!");

        System.out.println();

        Smartphone s5 = new Smartphone("", "", (byte)101); // test the three parameter constructor with invalid values
        smartphones[4] = s5;
        System.out.println("Smartphone 5 created from hardcoded input!");

        System.out.println();
        System.out.println("Before Testing:");
        printSmartphones(smartphones);

        System.out.println();
        System.out.println("During Testing:");
        for (int i = 0; i < smartphones.length; i++) {
            Smartphone phone = smartphones[i];
            System.out.println("-> Smartphone #" + (i + 1) + " - " + phone.getOwner() + "'s " + phone.getModel() + " at " + phone.getBattery() + "% battery:");

            // different phones get tested in different ways
            switch (i) {
                // use the phone until it dies
                case 0 -> {
                    phone.use(120);
                    phone.use(200);
                    phone.use(30);
                    phone.charge(60);
                }

                // drop the phone repeatedly
                case 1 -> {
                    phone.drop();
                    phone.drop();
                    phone.drop();
                    phone.replaceScreen();
                    phone.use(45);
                }

                // charge the phone first, then use it moderately
                case 2 -> {
                    phone.charge(200);
                    phone.use(60);
                    phone.replaceScreen();
                }

                // test the invalid inputs
                case 3 -> {
                    phone.use(0);
                    phone.use(300);
                    phone.charge(-5);
                    phone.updateOwner("   John    Philips   Jr.   ");
                }

                // the dead phone case
                case 4 -> {
                    phone.use(30);
                    phone.charge(100);
                    phone.updateOwner("Lost & Found");
                    phone.use(90);
                    phone.drop();
                }
            }

            System.out.println();
        }

        System.out.println("After Testing:");
        printSmartphones(smartphones);
    }

    /**
     * A helper method which prints every Smartphone object in an array of Smartphone objects.
     *
     * @param smartphones an array of Smartphone objects
     */
    static void printSmartphones(Smartphone[] smartphones){
        System.out.println("Total smartphones: " + Smartphone.getPhonesCreated());
        for(Smartphone s : smartphones){
            System.out.println("   " + s);
        }
    }
}

/*
Sample run:
    Input:
        Enter Smartphone #1's Details:
           Owner: Elina Malchinikolova
           Model: iPhone 18 Pro Max
           Battery: 92
        Enter Smartphone #2's Details:
           Owner: Maria Petkova
           Model: iPhone 11
           Battery: 89

    Output (beware that since Random is used, the outputs relating to the .drop() tests may vary):
        Smartphone 3 created from hardcoded input!
        Smartphone 4 created from hardcoded input!

        WARN: The owner's name must include at least one character! Owner currently set to "Unknown User".
              Luckily, you can continue using the phone as it is and you can change its owner at any time!

        WARN: The smartphone's model must include at least one character! Model currently set to "Unknown Model".
              You cannot change this smartphone's model! You can continue using the phone as it is though.

        WARN: The smartphone's battery level must be between 0 and 100%! Battery level currently set to 0%.
              To raise it, just charge your phone!

        Smartphone 5 created from hardcoded input!

        Before Testing:
        Total smartphones: 5
           Elina Malchinikolova's iPhone 18 Pro Max      | Battery Level: 92 % | Screen Condition: Not Cracked
           Maria Petkova's iPhone 11                     | Battery Level: 89 % | Screen Condition: Not Cracked
           Jane Doe's iPhone 11                          | Battery Level: 50 % | Screen Condition: Not Cracked
           John Philips's iPhone 12                      | Battery Level: 50 % | Screen Condition: Not Cracked
           Unknown User's Unknown Model                  | Battery Level: 0  % | Screen Condition: Not Cracked

        During Testing:
        -> Smartphone #1 - Elina Malchinikolova's iPhone 18 Pro Max at 92% battery:
        You used your phone for 120 minutes (2.00 hours). Your battery is currently at 32%!
        WARN: Your smartphone's battery just died! Please charge it as soon as possible!
        Your smartphone's battery is dead already! To use your phone, please charge it!
        Your battery charged to 42%!

        -> Smartphone #2 - Maria Petkova's iPhone 11 at 89% battery:
        Damn, this was a hard drop!
        WARN: Your screen is cracked - you need to go get it replaced!

        Your phone fell, but it was not that serious of a fall.
        WARN: Your screen is cracked - you need to go get it replaced!

        Your phone fell, but it was not that serious of a fall.
        WARN: Your screen is cracked - you need to go get it replaced!

        Congratulations! You have a brand new and uncracked screen! Enjoy!
        You used your phone for 45 minutes (0.75 hours). Your battery is currently at 66%!

        -> Smartphone #3 - Jane Doe's iPhone 11 at 50% battery:
        Your battery charged to 100%!
        You used your phone for 60 minutes (1.00 hours). Your battery is currently at 70%!
        Your screen is fine, you don't need to replace it!

        -> Smartphone #4 - John Philips's iPhone 12 at 50% battery:
        You cannot use your phone for a negative or zero amount of time!
        Please, do something more productive! You cannot use your phone for more than 254 minutes in one go!
        You cannot charge your phone for a negative or zero amount of time!
        John Philips Jr. now owns this iPhone 12!

        -> Smartphone #5 - Unknown User's Unknown Model at 0% battery:
        Your smartphone's battery is dead already! To use your phone, please charge it!
        Your battery charged to 70%!
        Lost & Found now owns this Unknown Model!
        You used your phone for 90 minutes (1.50 hours). Your battery is currently at 25%!
        Damn, this was a hard drop!
        WARN: Your screen is cracked - you need to go get it replaced!


        After Testing:
        Total smartphones: 5
           Elina Malchinikolova's iPhone 18 Pro Max      | Battery Level: 42 % | Screen Condition: Not Cracked
           Maria Petkova's iPhone 11                     | Battery Level: 66 % | Screen Condition: Not Cracked
           Jane Doe's iPhone 11                          | Battery Level: 70 % | Screen Condition: Not Cracked
           John Philips Jr.'s iPhone 12                  | Battery Level: 50 % | Screen Condition: Not Cracked
           Lost & Found's Unknown Model                  | Battery Level: 25 % | Screen Condition: Cracked!
*/