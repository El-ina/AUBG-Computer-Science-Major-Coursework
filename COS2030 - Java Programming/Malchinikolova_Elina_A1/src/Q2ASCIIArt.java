import java.util.Scanner;

/**
 * Elina Malchinikolova
 *
 * What the program is:
 * ASCII Art - a program which offers a few methods for creating simple ASCII art elements
 * (lines, columns, forward- and backward-leaning diagonals, spaces, new lines).
 * It offers the following commands for drawing:
 * - Lines:
 *    -> line <character> <length>               (draws a line)
 *    -> nline <character> <length>              (draws a line and goes to the next row)
 * - Columns:
 *    -> column <character> <length>             (draws a column)
 *    -> ncolumn <character> <length>            (draws a column and goes to the next row)
 * - Diagonals:
 *    -> fDiagonal <character> <length>          (draws a forward-leaning diagonal - /)
 *    -> nfDiagonal <character> <length>         (draws a forward-leaning diagonal - /, and goes to the next row)
 *    -> bDiagonal <character> <length>          (draws a backward-leaning diagonal - \)
 *    -> nbDiagonal <character> <length>         (draws a backward-leaning diagonal - \, and goes to the next row)
 * - Spaces:
 *    -> spaces <numberOfSpaces>                 (inserts the given amount of spaces)
 *    -> space                                   (inserts one space)
 * - New Lines:
 *    -> nls <numberOfNewLines>                  (inserts the given amount of new line characters)
 *    -> nl                                      (inserts one new line character)
 * (the text above is a direct copy of the instructions provided to the user when running the program)
 * Besides the drawing commands which directly alter the ASCII art, the program provides a preview command
 * for the "painting", and an option to "sign" it. When a user "signs" their ASCII art, they end the program.
 * The program is case-insensitive and tolerant to many whitespaces when it comes to accepting the commands.
 * It also refuses to execute commands with invalid number of arguments or an invalid length argument
 * (negative or zero length).
 *
 * How to run the program:
 * Enter commands one after another by following the syntax shown in the help message.
 * To stop the execution of the program, write "sign" and your name. You can enter your name with spaces, the program
 * will extract it all and use it in your art's signature.
 *
 * Output:
 * - "preview" command is entered -> the ASCII art is displayed; the program continues
 * - "sign <name>" command is entered -> the ASCII art and the signature are displayed; the program ends
 */

public class Q2ASCIIArt {
    static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StringBuilder art = new StringBuilder(); // This will get populated with the entire ASCII art the user generates

        printGreeting();
        printInputInstructions();

        boolean finished = false;
        while(!finished){
            // Sanitize user input by clearing out spaces on the sides and splitting by as many spaces as inputted
            String[] tokens = scanner.nextLine().strip().split("\\s+");
            finished = runCommand(tokens, art);
        }
    }

    /**
     * Prints a warm greeting for the user.
     */
    static void printGreeting(){
        System.out.println("Welcome to the world of ASCII art!");
        System.out.println(); // Visual separator
    }

    /**
     * Prints the instructions for the user (which command maps to what action).
     */
    static void printInputInstructions(){
        System.out.println("Please enter one of the following commands:");

        System.out.println("  Lines:");
        System.out.printf("   -> %-40s%s%n", "line <character> <length>", "(draws a line)");
        System.out.printf("   -> %-40s%s%n", "nline <character> <length>", "(draws a line and goes to the next row)");

        System.out.println("  Columns:");
        System.out.printf("   -> %-40s%s%n", "column <character> <length>", "(draws a column)");
        System.out.printf("   -> %-40s%s%n", "ncolumn <character> <length>", "(draws a column and goes to the next row)");

        System.out.println("  Diagonals:");
        System.out.printf("   -> %-40s%s%n", "fDiagonal <character> <length>", "(draws a forward-leaning diagonal - /)");
        System.out.printf("   -> %-40s%s%n", "nfDiagonal <character> <length>", "(draws a forward-leaning diagonal - /, and goes to the next row)");
        System.out.printf("   -> %-40s%s%n", "bDiagonal <character> <length>", "(draws a backward-leaning diagonal - \\)");
        System.out.printf("   -> %-40s%s%n", "nbDiagonal <character> <length>", "(draws a backward-leaning diagonal - \\, and goes to the next row)");

        System.out.println("  Spaces:");
        System.out.printf("   -> %-40s%s%n", "spaces <numberOfSpaces>", "(inserts the given amount of spaces)");
        System.out.printf("   -> %-40s%s%n", "space", "(inserts one space)");

        System.out.println("  New Lines:");
        System.out.printf("   -> %-40s%s%n", "nls <numberOfNewLines>", "(inserts the given amount of new line characters)");
        System.out.printf("   -> %-40s%s%n", "nl", "(inserts one new line character)");

        System.out.println();
        System.out.println("To preview your art, just write \"preview\"");
        System.out.println("To finalize your artistic process and end the program, write \"sign <yourName>\" (e.g., \"sign Vincent\")");

        System.out.println();
        System.out.print("Your command: ");
    }

    /**
     * A manager which runs the command the user entered, modifies the ASCII art StringBuilder,
     * and prints out a response message.
     *
     * @param tokens the whole command passed as an array
     * @param art the StringBuilder which contains the accumulated ASCII art
     * @return true if the user signed the art and the program should end, false otherwise
     */
    static boolean runCommand(String[] tokens, StringBuilder art){
        String command = tokens[0].toLowerCase(); // extract the action from the command array

        switch (command) {
            case "line", "nline", "column", "ncolumn", "fdiagonal", "nfdiagonal", "bdiagonal", "nbdiagonal" -> {
                boolean success = runThreeArgumentsCommand(command, tokens, art);
                if(success) printSuccessMessage();

                return false; // Although the command executed successfully, the program should not end yet (no sign command received)
            }

            case "spaces", "nls" -> {
                boolean success = runTwoArgumentsCommand(command, tokens, art);
                if(success) printSuccessMessage();

                return false; // Although the command executed successfully, the program should not end yet (no sign command received)
            }

            case "space", "nl", "preview" -> {
                boolean success = runOneArgumentCommand(command, tokens, art);
                if(success) printSuccessMessage();

                return false; // Although the command executed successfully, the program should not end yet (no sign command received)
            }

            case "sign" -> {
                boolean success = sign(tokens, art);

                return success; // The program can end only if the sign command was executed successfully
            }

            default -> {
                printErrorMessage();
                return false; // The program should not end on an invalid command
            }
        }
    }

    /**
     * Executes a command with three arguments (an action, a character, and a length of the figure drawn).
     * Such a command is "line - 8".
     *
     * @param command the first element of the command (the action, like "line")
     * @param tokens the whole command, passed down as an array
     * @param art the StringBuilder which contains the ASCII art
     * @return true if the command executed successfully, false otherwise
     */
    static boolean runThreeArgumentsCommand(String command, String[] tokens, StringBuilder art){
        if(tokens.length == 3){
            char character = tokens[1].charAt(0);
            int length = Integer.parseInt(tokens[2]);

            if (isValidLength(length)) {
                // using the command identifier, run the appropriate method to generate the figure added to the ASCII art
                String stroke = switch (command) {
                    case "line" -> line(character, length, false);
                    case "nline" -> line(character, length);
                    case "column" -> column(character, length, false);
                    case "ncolumn" -> column(character, length);
                    case "fdiagonal" -> forwardDiagonal(character, length, false);
                    case "nfdiagonal" -> forwardDiagonal(character, length);
                    case "bdiagonal" -> backwardDiagonal(character, length, false);
                    case "nbdiagonal" -> backwardDiagonal(character, length);
                    default -> null;  // will not be reached; put here to satisfy the switch requirement of covering all possibilities
                };

                art.append(stroke);
                return true;
            } else {
                printErrorMessage();
            }
        }

        else{
            printErrorMessage();
        }

        return false;
    }

    /**
     * Executes a command with two arguments (an action and a length).
     * Such a command is "nls 8".
     *
     * @param command the first element of the command (the action, like "nls")
     * @param tokens the whole command, passed down as an array
     * @param art the StringBuilder which contains the ASCII art
     * @return true if the command executed successfully, false otherwise
     */
    static boolean runTwoArgumentsCommand(String command, String[] tokens, StringBuilder art){
        if(tokens.length == 2){
            int length = Integer.parseInt(tokens[1]);

            if (isValidLength(length)) {
                // using the command identifier, run the appropriate method to generate the figure added to the ASCII art
                String stroke = switch (command) {
                    case "spaces" -> space(length);
                    case "nls" -> newLine(length);
                    default -> null; // will not be reached; put here to satisfy the switch requirement of covering all possibilities
                };

                art.append(stroke);
                return true;
            } else {
                printErrorMessage();
            }
        }

        else{
            printErrorMessage();
        }

        return false;
    }

    /**
     * Executes a command with one argument - the command itself.
     * Such a command is "space".
     *
     * @param command the first, and in this case the only, element of the command (the action, like "space")
     * @param tokens the whole command, passed down as an array
     * @param art the StringBuilder which contains the ASCII art
     * @return true if the command executed successfully, false otherwise
     */
    static boolean runOneArgumentCommand(String command, String[] tokens, StringBuilder art){
        if(tokens.length == 1){
            // using the command identifier, run the appropriate command
            switch (command) {
                case "space" -> art.append(space());
                case "nl" -> art.append(newLine());
                case "preview" -> preview(art);

                // this switch does not have a "default" branch because it does not assign any value to a variable, so
                // such exhaustiveness is no longer required.
            }

            return true;
        }

        else {
            printErrorMessage();
            return false;
        }
    }

    /**
     * "Signs" the ASCII art (prints the painting and the user's name below it).
     *
     * @param tokens the whole command, passed down as an array
     * @param art the StringBuilder which contains the ASCII art
     * @return true if the command executed successfully, false otherwise
     */
    static boolean sign(String[] tokens, StringBuilder art){
        if (tokens.length < 2) {
            printErrorMessage();
            return false;
        }

        else{
            StringBuilder name = new StringBuilder();
            for(int i = 1; i < tokens.length; i++){
                name.append(tokens[i]).append(" ");
            }

            preview(art);
            printArtistSignature(name.toString());

            return true;
        }
    }

    /**
     * Validates the length parameter for commands.
     *
     * @param length the length of a line/column/diagonal/space/newline input to the ASCII art
     * @return true if length is a positive number, false otherwise
     */
    static boolean isValidLength(int length){
        return length > 0;
    }

    /**
     * Prints an error message for invalid command.
     */
    static void printErrorMessage(){
        System.out.println("Invalid command! Try again!");
        printInputInstructions();
    }

    /**
     * Prints a success message for a valid command.
     */
    static void printSuccessMessage(){
        System.out.println("Done! Time for another command!");
        printInputInstructions();
    }

    /**
     * Prints out the current state of the ASCII art.
     *
     * @param art the StringBuilder containing the ASCII art created so far
     */
    static void preview(StringBuilder art){
        System.out.println(art);
    }

    /**
     * Creates a string containing a line of characters.
     *
     * @param buildingChar the non-newline character by whose repetition the line is created
     * @param length how many times buildingChar will be repeated
     * @param endsWithNewLine indicates whether the returned string (the line) ends with the new line character
     * @return a string containing a "line" - a repeated sequence of characters,
     * which either ends or does not end with a new line
     */
    static String line(char buildingChar, int length, boolean endsWithNewLine){
        StringBuilder sb = new StringBuilder();

        for(int i = 1; i <= length; i++){
            sb.append(buildingChar);
        }

        if(endsWithNewLine){
            sb.append('\n');
        }

        return sb.toString();
    }

    /**
     * Creates a string containing a column of characters.
     *
     * @param buildingChar the non-newline character by whose repetition the column is created
     * @param length how many times buildingChar will be repeated
     * @param endsWithNewLine indicates whether the returned string (the column) ends with the new line character
     * @return a string containing a "column" - a repeated sequence of character and new line couples,
     * which either ends or does not end with a new line
     */
    static String column(char buildingChar, int length, boolean endsWithNewLine){
        StringBuilder sb = new StringBuilder();

        // The loop runs length - 1 times to avoid always adding a new line at the end
        for(int i = 1; i < length; i++){
            sb.append(buildingChar).append('\n');
        }

        // Done to append the last character, which the loop misses as it runs with one iteration less than the length
        sb.append(buildingChar);

        if(endsWithNewLine){
            sb.append('\n');
        }

        return sb.toString();
    }

    /**
     * Creates a string containing a forward-leaning diagonal.
     *
     * @param buildingChar the non-newline, non-space character by whose repetition the diagonal is created
     * @param length how many times buildingChar will be repeated
     * @param endsWithNewLine indicates whether the returned string (the diagonal) ends with the new line character
     * @return a string containing a forward-leaning diagonal (looks like /) - the building character,
     * padded by a decreasing amount of spaces on the left
     */
    static String forwardDiagonal(char buildingChar, int length, boolean endsWithNewLine){
        StringBuilder sb = new StringBuilder();

        // The loop runs length - 1 times to avoid always adding a new line at the end
        for(int i = 1; i < length; i++){
            sb.repeat(" ", length - i).append(buildingChar).append('\n');
        }

        // Done to append the last character, which the loop misses as it runs with one iteration less than the length
        sb.append(buildingChar);

        if(endsWithNewLine){
            sb.append('\n');
        }

        return sb.toString();
    }

    /**
     * Creates a string containing a backward-leaning diagonal.
     *
     * @param buildingChar the non-newline, non-space character by whose repetition the diagonal is created
     * @param length how many times buildingChar will be repeated
     * @param endsWithNewLine indicates whether the returned string (the diagonal) ends with the new line character
     * @return a string containing a backward-leaning diagonal (looks like \) - the building character,
     * padded by an increasing amount of spaces on the left
     */
    static String backwardDiagonal(char buildingChar, int length, boolean endsWithNewLine){
        StringBuilder sb = new StringBuilder();

        // The loop runs length - 1 times to avoid always adding a new line at the end
        for(int i = 1; i < length; i++){
            sb.repeat(" ", i - 1).append(buildingChar).append('\n');
        }

        // Done to append the last character, which the loop misses as it runs with one iteration less than the length
        sb.repeat(" ", length - 1).append(buildingChar);

        if(endsWithNewLine){
            sb.append('\n');
        }

        return sb.toString();
    }

    /**
     * Creates a string containing the given amount of spaces.
     *
     * @param spaces the amount of spaces to be added to the returned string
     * @return a string with spaces amount of spaces
     */
    static String space(int spaces){
        return " ".repeat(spaces);
    }

    /**
     * Creates a string containing the given amount of new line characters.
     *
     * @param newLines the amount of new line characters to be added to the returned string
     * @return a string with newLines amount of new line characters
     */
    static String newLine(int newLines){
        return "\n".repeat(newLines);
    }

    /**
     * Prints an artist signature using the given name.
     *
     * @param name the artist's name
     */
    static void printArtistSignature(String name){
        // The space in the "and their artsy Java compiler!" is omitted because the name always contains a trailing space
        // (the name is formed from multiple couples of the type nameStr + " ")
        System.out.println("Proudly created by " + name + "and their artsy Java compiler!");
    }


    // Overloads (really just the original methods, but with default values)

    /**
     * An overload of the line method, which creates a line that always ends with a newline character.
     *
     * @param buildingChar the non-newline character by whose repetition the line is created
     * @param length how many times buildingChar will be repeated
     * @return a string containing a line that always ends with a newline character
     */
    static String line(char buildingChar, int length){
        return line(buildingChar, length, true);
    }

    /**
     * An overload of the column method, which creates a column that always ends with a newline character.
     *
     * @param buildingChar the non-newline character by whose repetition the column is created
     * @param length how many times buildingChar will be repeated
     * @return a string containing a column that always ends with a newline character
     */
    static String column(char buildingChar, int length){
        return column(buildingChar, length, true);
    }

    /**
     * An overload of the forwardDiagonal method, which creates a forward-leaning diagonal that
     * always ends with a newline character.
     *
     * @param buildingChar the non-newline, non-space character by whose repetition the forward-leaning diagonal is created
     * @param length how many times buildingChar will be repeated
     * @return a string containing a forward-leaning diagonal (/) which always ends with a newline character
     */
    static String forwardDiagonal(char buildingChar, int length){
        return forwardDiagonal(buildingChar, length, true);
    }

    /**
     * An overload of the backwardDiagonal method, which creates a backward-leaning diagonal that
     * always ends with a newline character.
     *
     * @param buildingChar the non-newline, non-space character by whose repetition the backward-leaning diagonal is created
     * @param length how many times buildingChar will be repeated
     * @return a string containing a backward-leaning diagonal (\) which always ends with a newline character
     */
    static String backwardDiagonal(char buildingChar, int length){
        return backwardDiagonal(buildingChar, length, true);
    }

    /**
     * An overload of the space method, which creates a string containing just one space.
     *
     * @return a string containing a single space character
     */
    static String space(){
        return space(1);
    }

    /**
     * An overload of the newLine method, which creates a string containing just one new line character.
     *
     * @return a string containing a single new line character
     */
    static String newLine(){
        return newLine(1);
    }
}

/*
Sample run:
    Input (without the helper messages):
        line - 8
        nl
        nbdiagonal \ 6
        nfdiagonal / 6
        line - 8
        sign Elina M.

    Output:
        --------
        \
         \
          \
           \
            \
             \
             /
            /
           /
          /
         /
        /
        --------
        Proudly created by Elina M. and their artsy Java compiler!
*/