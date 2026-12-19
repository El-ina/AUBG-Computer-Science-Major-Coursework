import java.util.Scanner;

/**
 * Elina Malchinikolova
 *
 * What the program is:
 * Scroll Stopper - a program which reports statistics about the time the user spent scrolling in social media over a few days.
 * The largest period the program can report for is 7 days (a week).
 * It classifies days into the following 5 categories:
 * - Peak productivity days - less than 1 hour spent scrolling
 * - Relative productivity days (between 1 and 2 hours, upper border non-inclusive, spent scrolling)
 * - Average days (between 2 and 3 hours, upper border non-inclusive, spent scrolling)
 * - Distracted days (between 3 and 4 hours, upper border non-inclusive, spent scrolling)
 * - Severely distracted days (4+ hours spent scrolling)
 * It tracks how much of the time scrolling was spent on weekdays/weekends.
 * It identifies the day with most scrolling, the day with least scrolling, and the average amount of hours scrolling.
 *
 * How to run the program:
 * Enter the number of days you want to report for (7 days means the whole week, a number less than 7 means a
 * part of the week, starting from Monday). After that, enter the amount of hours spent scrolling for each day of the week.
 * The program validates the input before processing and will not accept invalid days/hours amounts.
 *
 * Output:
 * - a histogram showing the dispersion of days per category
 * - a histogram showing the amount of hours spent scrolling on weekdays and the weekend
 * - the day with the most hours of scrolling and the day with the least hours of scrolling
 * - the average time spent scrolling
 */

public class Q1ScrollStopper {
    static void main() {
        final int DAYS_IN_WEEK = 7;
        Scanner scanner = new Scanner(System.in);

        System.out.print("How many days of this week, starting from Monday, do you want to report? ");
        int daysToReport = scanner.nextInt();

        // Invalid days value check (the week cannot contain less than 1 or more than 7 days)
        while (daysToReport < 1 || daysToReport > DAYS_IN_WEEK) {
            System.out.println("The week has " + DAYS_IN_WEEK + " days! Please, enter a number between 1 and " + DAYS_IN_WEEK + "!");
            System.out.print("How many days of this week do you want to report? ");
            daysToReport = scanner.nextInt();
        }

        System.out.println("How many hours did you spend scrolling on Instagram/TikTok each day? (decimals are allowed)");

        // Sum holders
        double weekdaysSum = 0;
        double weekendSum = 0;

        // Days categories counters, needed for the categories histogram
        int peakProductivityDays = 0;
        int relativeProductivityDays = 0;
        int averageDays = 0;
        int distractedDays = 0;
        int severelyDistractedDays = 0;

        // Min/max holders
        double maxHours = -1;
        double minHours = 25;
        String maxDay = "";
        String minDay = "";

        int currentDay = 1;

        while(currentDay <= daysToReport) {
            String dayOfWeekName = switch (currentDay){
                case 1 -> "Monday";
                case 2 -> "Tuesday";
                case 3 -> "Wednesday";
                case 4 -> "Thursday";
                case 5 -> "Friday";
                case 6 -> "Saturday";
                case 7 -> "Sunday";
                default -> "Some unreachable invalid day";
            };

            System.out.printf("   %-15s", dayOfWeekName);
            double currentHours = scanner.nextDouble();

            // Invalid hours value check (a day cannot have negative amount of hours, or more than 24 hours)
            while (currentHours < 0 || currentHours > 24){
                if(currentHours < 0){
                    System.out.println("Come on, you cannot have scrolled for a negative number of hours!");
                    System.out.println("Please, be honest and input a number greater than or equal to zero!");
                    System.out.printf("   %-15s", dayOfWeekName);
                    currentHours = scanner.nextDouble();
                }

                else{
                    System.out.println("Woah, you physically cannot have scrolled for that long! The day only has 24 hours!");
                    System.out.println("Please, be honest and input a realistic number of hours, less than or equal to 24!");
                    System.out.printf("   %-15s", dayOfWeekName);
                    currentHours = scanner.nextDouble();
                }
            }

            // Identify the day with most scrolling and its hours
            if (currentHours > maxHours) {
                maxHours = currentHours;
                maxDay = dayOfWeekName;
            }

            // Identify the day with least scrolling and its hours
            if (currentHours < minHours) {
                minHours = currentHours;
                minDay = dayOfWeekName;
            }

            // Spread the days into categories
            if(currentHours < 1) peakProductivityDays++;
            else if(currentHours < 2) relativeProductivityDays++;
            else if(currentHours < 3) averageDays++;
            else if(currentHours < 4) distractedDays++;
            else severelyDistractedDays++;

            // Spread the hours into weekdays/weekend sums
            if(currentDay <= 5) weekdaysSum += currentHours;
            else weekendSum += currentHours;

            currentDay++;
        }

        // These blank lines are just visual separators
        System.out.println();
        System.out.println();

        final int HISTOGRAM_DASHES_MULTIPLIER = 4; // needed to make the categories histogram bars more easily distinguishable

        // Title
        System.out.println("Your personal scrolling patterns:");
        System.out.println();

        // Days per category histogram print
        System.out.println("Days per category:");
        System.out.printf("   %-40s %s| %d day(s)%n", "Peak productivity (less than 1 h)", "-".repeat(peakProductivityDays * HISTOGRAM_DASHES_MULTIPLIER), peakProductivityDays);
        System.out.printf("   %-40s %s| %d day(s)%n", "Relative productivity (1-2 h)", "-".repeat(relativeProductivityDays * HISTOGRAM_DASHES_MULTIPLIER), relativeProductivityDays);
        System.out.printf("   %-40s %s| %d day(s)%n", "Average (2-3 h)", "-".repeat(averageDays * HISTOGRAM_DASHES_MULTIPLIER), averageDays);
        System.out.printf("   %-40s %s| %d day(s)%n", "Distracted (3-4 h)", "-".repeat(distractedDays * HISTOGRAM_DASHES_MULTIPLIER), distractedDays);
        System.out.printf("   %-40s %s| %d day(s)%n", "Severely distracted (4 h and above)", "-".repeat(severelyDistractedDays * HISTOGRAM_DASHES_MULTIPLIER), severelyDistractedDays);
        System.out.println();

        // Hours spent scrolling histogram print
        System.out.println("Hours spent scrolling:");
        System.out.printf("   %-40s %s| %.2f h%n", "Weekdays (Monday-Friday)", "-".repeat((int) Math.ceil(weekdaysSum)), weekdaysSum);
        // If the user reported hours only for weekdays, the program displays that no data was given for the weekends
        if(daysToReport <= 5) System.out.printf("   %-40s %s%n", "Weekend (Saturday-Sunday)", "NO DATA AVAILABLE");
        else System.out.printf("   %-40s %s| %.2f h%n", "Weekend (Saturday-Sunday)", "-".repeat((int) Math.ceil(weekendSum)), weekendSum);
        System.out.println();

        // Days with most and least scrolling print
        System.out.println("Record days:");
        System.out.printf("   %-20s %s - %.2f h%n", "Most scrolling:", maxDay, maxHours);
        System.out.printf("   %-20s %s - %.2f h%n", "Least scrolling:", minDay, minHours);
        System.out.println();

        // Average scrolling time print
        double average = (weekdaysSum + weekendSum) / daysToReport;
        System.out.printf("Average time spent scrolling: %.2f h%n", average);
    }
}

/*
Sample run:
    Input:
        How many days of this week, starting from Monday, do you want to report? 6
        How many hours did you spend scrolling on Instagram/TikTok each day? (decimals are allowed)
           Monday         0.68
           Tuesday        2
           Wednesday      3.5897544
           Thursday       3
           Friday         5
           Saturday       4


    Output:
        Your personal scrolling patterns:

        Days per category:
           Peak productivity (less than 1 h)        ----| 1 day(s)
           Relative productivity (1-2 h)            | 0 day(s)
           Average (2-3 h)                          ----| 1 day(s)
           Distracted (3-4 h)                       --------| 2 day(s)
           Severely distracted (4 h and above)      --------| 2 day(s)

        Hours spent scrolling:
           Weekdays (Monday-Friday)                 ---------------| 14.27 h
           Weekend (Saturday-Sunday)                ----| 4.00 h

        Record days:
           Most scrolling:      Friday - 5.00 h
           Least scrolling:     Monday - 0.68 h

        Average time spent scrolling: 3.04 h
*/