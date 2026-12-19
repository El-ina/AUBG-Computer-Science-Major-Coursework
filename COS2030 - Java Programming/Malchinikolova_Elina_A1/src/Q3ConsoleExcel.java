import java.util.Arrays;
import java.util.Scanner;

/**
 * Elina Malchinikolova
 *
 * What the program is:
 * Console Excel Simulator - a program which lets the user manage a small table indexed with Excel-like indexation
 * (e.g., A1 refers to first row, first column). The table can be up to 26 x 26 in size, and it can contain values
 * between -4 and 4, inclusive on both ends. The idea is that the table is meant for lightweight data, which is why its
 * rows, cols, and values all fit within a Byte.
 * The program offers the following commands for manipulating the data in the table:
 * -> print <statistic> <r/c>
 *    - statistic - sum / max / min
 *    - location - enter r or c (the statistic will be calculated on all [r]ows or all [c]olumns)
 * -> fill <cell_address> <value>
 *    - cell_address - e.g., A1 is row 1, column A
 *    - value - the value you want placed in that cell. Must be BETWEEN -4 AND 4 (inclusive on both ends). This is done to
 *    avoid overflowing of Byte when calculating totals (26 * 4 = 104; 104 < 127 and 26 * (-4) = -104; -104 > -128 => no overflow when summing)
 * -> clear <cell_address>
 *    - cell_address - e.g., A1 is row 1, column A. The value in that address will be REPLACED WITH 0!
 * -> exit
 * (the text above is a direct copy of the instructions provided to the user when running the program)
 *
 * The program is case-insensitive and tolerant to many whitespaces when it comes to accepting the commands.
 * The program will not create a table bigger than 26 x 26, and will prompt the user to input a dimension within the bounds.
 * It also refuses to execute commands with invalid number of arguments or incorrect Byte value parameter (not between -4 and 4)
 *
 * How to run the program:
 * The program first asks for the number of rows and columns in the table, then accepts commands one after another.
 * The accepted command syntax is shown in the help message.
 * To stop the execution of the program, write "exit".
 *
 * Output:
 * - a correct "print" command is entered -> the table is displayed, along with the requested statistics
 */

public class Q3ConsoleExcel {
    static void main() {
        Scanner scanner = new Scanner(System.in);
        byte rows, columns;

        System.out.print("How many rows are there (enter a number between 1 and 26)? ");
        rows = scanner.nextByte();

        while(rows <= 0 || rows > 26){
            System.out.print("Please, enter a row amount between 1 and 26: ");
            rows = scanner.nextByte();
        }

        System.out.print("How many columns are there (enter a number between 1 and 26)? ");
        columns = scanner.nextByte();

        while(columns <= 0 || columns > 26){
            System.out.print("Please, enter a column amount between 1 and 26: ");
            columns = scanner.nextByte();
        }

        scanner.nextLine(); // take care of the leftover newline after parsing the int for the columns

        char[] columnIndices = new char[26];
        for(byte i = 0; i < columns; i++){
            char initialChar = 'A';

            // we can use char arithmetic to populate the columnIndices array with consecutive uppercase English letters
            columnIndices[i] = (char)(initialChar + i);
        }

        byte[][] table = new byte[rows][columns];

        System.out.println();
        System.out.println("Your table has been created! Please enter one of the following commands to interact with it:");
        printHelperMessage();

        String[] tokens = scanner.nextLine().strip().split("\\s+"); // User input is sanitized (trailing/leading spaces are cleared out)
        while (!"exit".equalsIgnoreCase(tokens[0])){
            String command = tokens[0].toLowerCase();

            switch (command){
                case "print" -> {
                    if(tokens.length != 3){
                        System.out.println("Invalid argument count! Please enter a valid command!");
                        break;
                    }

                    String statistic = tokens[1];
                    char location = tokens[2].charAt(0);

                    print(table, columnIndices, statistic, location);
                }

                case "fill" -> {
                    if(tokens.length != 3){
                        System.out.println("Invalid argument count! Please enter a valid command!");
                        break;
                    }

                    String cellAddress = tokens[1];
                    byte value = Byte.parseByte(tokens[2]);

                    fill(table, columnIndices, cellAddress, value);
                }

                case "clear" -> {
                    if(tokens.length != 2){
                        System.out.println("Invalid argument count! Please enter a valid command!");
                        break;
                    }

                    String cellAddress = tokens[1];

                    clear(table, columnIndices, cellAddress);
                }

                // No exit command check - that one is directly in the loop condition

                default -> {
                    System.out.println("Please enter a valid command! The list of valid commands is:");
                }
            }

            printHelperMessage();
            tokens = scanner.nextLine().strip().split("\\s+");
        }
    }

    /**
     * Prints instructions for the user (what is the list of valid commands within the program).
     */
    static void printHelperMessage(){
        System.out.println("   -> print <statistic> <r/c>");
        System.out.println("      - statistic - sum / max / min");
        System.out.println("      - location - enter r or c (the statistic will be calculated on all [r]ows or all [c]olumns)");

        System.out.println("   -> fill <cell_address> <value>");
        System.out.println("      - cell_address - e.g., A1 is row 1, column A");
        System.out.println("      - value - the value you want placed in that cell. Must be BETWEEN -4 AND 4 (inclusive on both ends)");

        System.out.println("   -> clear <cell_address>");
        System.out.println("      - cell_address - e.g., A1 is row 1, column A. The value in that address will be REPLACED WITH 0!");

        System.out.println("   -> exit");

        System.out.println();
        System.out.print("Enter a command: ");
    }

    /**
     * Prints the table's formatted header, which showcases the column indices.
     *
     * @param columns an array of table column letters (indices)
     */
    static void printColsHeader(char[] columns){
        int charsCounter = 0;

        System.out.print("     "); // visual padding; the row numbers will be displayed in this space below
        for (char c : columns) {
            // columns always contains 26 characters, but the program only considers the non-empty ones - these that actually represent a column index
            if (Character.isLetter(c)) {
                System.out.printf("%4c", c);
                charsCounter++;
            }
        }

        System.out.println();
        System.out.println("     " + "_".repeat(charsCounter * 4)); // again, includes visual padding to be used up by row numbers displaying
    }

    /**
     * Prints the formatted table, along with the requested statistic.
     *
     * @param table a 2-dimensional array, containing at most 26 rows and 26 columns, and filled with Byte values between -4 and 4 (inclusive)
     * @param columns an array of table column letters (indices)
     * @param statistic a string indicating a statistic to be calculated (either sum, min, or max)
     * @param locator a char indicating whether the statistic will be calculated for [r]ows or [c]olumns
     */
    static void print(byte[][] table, char[] columns, String statistic, char locator) {
        final String[] VALID_STATISTICS = new String[] { "sum", "min", "max" };
        boolean isValidStatistic = false;

        for(String stat : VALID_STATISTICS){
            if(stat.equals(statistic.toLowerCase())){
                isValidStatistic = true;
                break;
            }
        }

        if(!isValidStatistic){
            System.out.println("Invalid syntax! Please enter a new command!");
            return;
        }

        switch (Character.toLowerCase(locator)) {
            case 'r' -> {
                printColsHeader(columns);

                for (byte r = 0; r < table.length; r++) {
                    System.out.printf("%-4s|", r + 1);

                    byte sum = 0;
                    byte max = Byte.MIN_VALUE;
                    byte min = Byte.MAX_VALUE;

                    for (byte val : table[r]) {
                        System.out.printf("%4d", val);

                        sum += val;

                        if (val < min) min = val;
                        if (val > max) max = val;
                    }

                    System.out.print(" -> ");
                    switch (statistic.toLowerCase()) {
                        case "sum" -> {
                            System.out.println("Sum: " + sum);
                        }

                        case "min" -> {
                            System.out.println("Min: " + min);
                        }

                        case "max" -> {
                            System.out.println("Max: " + max);
                        }

                        // No default branch as the statistic field validity is checked already
                    }
                }
            }

            case 'c' -> {
                printColsHeader(columns);

                byte cols = (byte) table[0].length;

                // The next three arrays contain the relevant statistics for each column
                // (e.g., sums[0] contains the sum of the first column)
                byte[] sums = new byte[cols];

                byte[] maxes = new byte[cols];
                Arrays.fill(maxes, Byte.MIN_VALUE);

                byte[] mins = new byte[cols];
                Arrays.fill(mins, Byte.MAX_VALUE);

                for (byte r = 0; r < table.length; r++) {
                    System.out.printf("%-4s|", r + 1);

                    for (byte c = 0; c < cols; c++) {
                        byte val = table[r][c];
                        System.out.printf("%4d", val);

                        sums[c] += val;

                        if (val < mins[c]) mins[c] = val;
                        if (val > maxes[c]) maxes[c] = val;
                    }

                    System.out.println();
                }

                switch (statistic.toLowerCase()) {
                    case "sum" -> {
                        System.out.print("Sum |");
                        for (byte sum : sums) {
                            System.out.printf("%4d", sum);
                        }
                        System.out.println();
                    }

                    case "min" -> {
                        System.out.print("Min |");
                        for (byte min : mins) {
                            System.out.printf("%4d", min);
                        }
                        System.out.println();
                    }

                    case "max" -> {
                        System.out.print("Max |");
                        for (byte max : maxes) {
                            System.out.printf("%4d", max);
                        }
                        System.out.println();
                    }

                    // No default branch as the statistic field validity is checked already
                }
            }

            default -> {
                System.out.println("Invalid syntax! Please enter a new command!");
                return;
            }
        }

        System.out.println();
        System.out.println("All stats generated! Enter a new command!");
    }

    /**
     * Puts the provided value at the provided index in the table.
     *
     * @param table a 2-dimensional array, containing at most 26 rows and 26 columns, and filled with Byte values between -4 and 4 (inclusive)
     * @param columns an array of table column letters (indices)
     * @param cellAddress a String containing an Excel-like cell address (e.g., A1, which would map to row 1, column 1)
     * @param value a Byte which indicates the value to be put in the given index
     */
    static void fill(byte[][] table, char[] columns, String cellAddress, byte value){
        cellAddress = cellAddress.toUpperCase(); // the columns array is filled with uppercase indices, so the cellAddress must match it

        char colChar = cellAddress.charAt(0);
        byte col = -1;
        for(byte i = 0; i < columns.length; i++){
            if(columns[i] == colChar){
                col = i;
                break;
            }
        }

        // The columns array is filled with as many chars as there are columns, so if a match has not been found,
        // this means that the column index is invalid
        if(col == -1){
            System.out.println("Column index out of bounds! Enter a new command!");
            return;
        }

        // Everything besides the column index is considered to be the row number
        StringBuilder sb = new StringBuilder();
        for(byte i = 1; i < cellAddress.length(); i++){
            sb.append(cellAddress.charAt(i));
        }
        byte row = Byte.parseByte(sb.toString());

        if(row < 1 || row > table.length){
            System.out.println("Row index out of bounds! Enter a new command!");
            return;
        }

        if(value < -4 || value > 4){
            System.out.println("Invalid value! Please use a value between -4 and 4 inclusive!");
            return;
        }

        table[row - 1][col] = value;
        System.out.println("Your value change was successful! Enter a new command!");
    }

    /**
     * Sets the value at the provided index in the table to zero.
     *
     * @param table a 2-dimensional array, containing at most 26 rows and 26 columns, and filled with Byte values between -4 and 4 (inclusive)
     * @param columns an array of table column letters (indices)
     * @param cellAddress a String containing an Excel-like cell address (e.g., A1, which would map to row 1, column 1)
     */
    static void clear(byte[][] table, char[] columns, String cellAddress){
        fill(table, columns, cellAddress, (byte) 0);
    }
}

/*
Sample run:
    Input (without the helper messages):
        3
        3
        fill A1 2
        fill B2 3
        fill A3 4
        fill C3 -1
        print sum r
        print max c
        clear B2
        print sum c
        exit

    Output (without the input helper messages):
        Your table has been created! Please enter one of the following commands to interact with it:
        (input helper message)
        Your value change was successful! Enter a new command!
        (input helper message)
        Your value change was successful! Enter a new command!
        (input helper message)
        Your value change was successful! Enter a new command!
        (input helper message)
        Your value change was successful! Enter a new command!
        (input helper message)

                A   B   C
             ____________
        1   |   2   0   0 -> Sum: 2
        2   |   0   3   0 -> Sum: 3
        3   |   4   0  -1 -> Sum: 3

        All stats generated! Enter a new command!

                A   B   C
             ____________
        1   |   2   0   0
        2   |   0   3   0
        3   |   4   0  -1
        Max |   4   3   0

        All stats generated! Enter a new command!

        Your value change was successful! Enter a new command!
        (input helper message)

                A   B   C
             ____________
        1   |   2   0   0
        2   |   0   0   0
        3   |   4   0  -1
        Sum |   6   0  -1

        All stats generated! Enter a new command!
*/