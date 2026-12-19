import java.util.Arrays;
import java.util.Scanner;

/**
 * Elina Malchinikolova
 *
 * What the program is:
 * Pig Latin Translator - a program which lets the user translate English into Pig Latin and back.
 * Pig Latin is a playful “secret language” that kids in English-speaking countries use.
 * In Pig Latin, you scramble words with a simple rule so they sound like gibberish to anyone who doesn’t know the rule:
 * - If the word starts with a consonant:
 *    1. You identify all consonants located before the first vowel. These move to the end of the Pig Latin word.
 *    2. The first vowel and the characters after it (regardless of whether they are vowels or consonants) move to the beginning of the Pig Latin word.
 *       - If a word has only consonants and no vowels, it gets treated like a word starting with a vowel (see the relevant rule below).
 *    3. The suffix "ay" is attached to the end of the Pig Latin word.
 *    For example, the whole process with the word "string" is: string -> str-ing -> ingstr + ay -> ingstray.
 *    Disclaimer: For easier identification of the word parts in a Pig Latin word, when encoding English into Pig Latin, the program puts a hyphen (-)
 *    between the first part of the translated word (the first vowel + the letters after it) and the second part of the translated word
 *    (the initial consonants + the "ay" suffix). Using that logic, "string" will be translated to "ing-stray". This is important because, when decoding,
 *    the program will expect this style of Pig Latin (with a singular hyphen between the first and second part of the Pig Latin string)!
 * - If the word starts with a vowel (or starts with a consonant but has no vowels in it):
 *    In Pig Latin, the word stays the same. An "ay" suffix is just added to its end.
 *    For example, apple -> appleay and rhythm -> rhythmay.
 *    Again, for easier identification of what was added to the string during the Pig Latin translation, as well as for consistency,
 *    the program puts a hyphen (-) between the first part of the translated word (the original English word) and the second part of the
 *    translated word (the "ay" suffix).
 *    Using that logic, "apple" will be translated to "apple-ay" and "rhythm" - to "rhythm-ay". This is important because, when decoding,
 *    the program will expect this style of Pig Latin (with a singular hyphen between the first and second part of the Pig Latin string)!
 *
 *
 * The program offers the following commands:
 * -> encode <englishSentence>      (we will try our best to translate your sentence to Pig Latin, for the Pig's convenience)
 *    -| BEWARE that the Pig is not that proficient in human languages!
 *    -| This is why we will REFUSE to translate any text that contains non-letter characters (digits, punctuation, etc.)!
 *    -| We have convinced him to accept both uppercase and lowercase letters though!
 *
 * -> decode <pigLatinSentence>     (the Pig will try its best to understand your sentence and give it back to you in English)
 *    -| BEWARE that the Pig is not that proficient in human languages! He needs help translating Pig Latin into English!
 *    -| This is why every word in your input should be hyphenated, to signify where the split is!
 *    -| If you do not include exactly one hyphen within the word, or include any other non-letter characters, the Pig will be very distressed!
 *    -| We have convinced the Pig to accept both uppercase and lowercase letters though!
 *
 * -> exit                          (this will end the program and your talking session with the Pig)
 * (the text above is a direct copy of the instructions provided to the user when running the program)
 *
 * The program is case-insensitive and tolerant to many whitespaces when it comes to accepting the commands.
 * In English sentences meant to be translated to Pig Latin, it will not accept any non-letter character (numbers, symbols, etc).
 * In Pig Latin sentences meant to be translated to English, the only character tolerated is a singular hyphen (-).
 * Pig Latin words must be formatted according to the rules mentioned above.
 * For example, "apple-a" may have only one hyphen, but it is not a valid Pig Latin word because it does not have the "ay" suffix!
 * In the same fashion, "appleay" is also not deemed valid Pig Latin by this program, because it does not include the mandatory hyphen between the two parts of the string!
 * When the input is invalid - the sentence is not in the correct format (both for English and for Pig Latin sentences), or there is no sentence provided at all,
 * the program outputs a relevant message and prompts the user to enter a command again.
 *
 * How to run the program:
 * Enter a valid encode or decode command.
 * To stop the execution of the program, write "exit".
 *
 * Output:
 * - a correct "encode" command is entered -> the English sentence is translated to Pig Latin and the translation is printed
 * - a correct "decode" command is entered -> the Pig Latin sentence is translated to English and the translation is printed
 */

public class Q4PigLatin {
    static void main() {
        Scanner scanner = new Scanner(System.in);
        final char[] VOWELS = {'a', 'e', 'i', 'o', 'u'};

        // In different versions of Pig Latin, the suffix for the vowel-first case is "way", "yay", or other string which add a letter before "-ay"
        // The program keeps the suffixes in different constants for easier modifiability
        // "ay" is used here because suffixes such as "way" make some words impossible to decode correctly
        final String VOWEL_FIRST_SUFFIX = "ay";
        final String CONSONANT_FIRST_SUFFIX = "ay";

        System.out.println("Welcome to the Pig Latin Translator!");
        printHelperMessage();
        String[] input = scanner.nextLine().strip().split("\\s+"); // user input is sanitized (unnecessary whitespaces are removed)
        String command = input[0].toLowerCase();

        // for commands, the comparisons are case-insensitive
        while(!"exit".equals(command)){
            switch (command){
                case "encode" -> {
                    // The sentence is everything in the command besides the first word (which is the command itself)
                    String[] englishSentence = Arrays.copyOfRange(input, 1, input.length);

                    encode(englishSentence, VOWELS, VOWEL_FIRST_SUFFIX, CONSONANT_FIRST_SUFFIX);
                }

                case "decode" -> {
                    // The sentence is everything in the command besides the first word (which is the command itself)
                    String[] pigLatinSentence = Arrays.copyOfRange(input, 1, input.length);

                    decode(pigLatinSentence, VOWEL_FIRST_SUFFIX, CONSONANT_FIRST_SUFFIX);
                }

                // There is no "exit" case because that is handled in the loop condition

                default -> {
                    System.out.println("Sorry, we did not understand that, and we highly doubt the Pig will understand it better!");
                    System.out.println("Please, provide a valid command!");
                }
            }

            printHelperMessage();
            input = scanner.nextLine().strip().split("\\s+");
            command = input[0].toLowerCase();
        }
    }

    /**
     * Prints the instructions for the user (which command maps to what action).
     */
    static void printHelperMessage(){
        System.out.println();
        System.out.println("What do we do now?");

        System.out.printf("   -> %-30s%s%n", "encode <englishSentence>", "(we will try our best to translate your sentence to Pig Latin, for the Pig's convenience)");
        System.out.printf("      -| BEWARE that the Pig is not that proficient in human languages!%n");
        System.out.printf("      -| This is why we will REFUSE to translate any text that contains non-letter characters (digits, punctuation, etc.)!%n");
        System.out.printf("      -| We have convinced him to accept both uppercase and lowercase letters though!%n");

        System.out.println();
        System.out.printf("   -> %-30s%s%n", "decode <pigLatinSentence>", "(the Pig will try its best to understand your sentence and give it back to you in English)");
        System.out.printf("      -| BEWARE that the Pig is not that proficient in human languages! He needs help translating Pig Latin into English!%n");
        System.out.printf("      -| This is why every word in your input should be hyphenated, to signify where the split is!%n");
        System.out.printf("      -| If you do not include exactly one hyphen within the word, or include any other non-letter characters, the Pig will be very distressed!%n");
        System.out.printf("      -| We have convinced the Pig to accept both uppercase and lowercase letters though!%n");

        System.out.println();
        System.out.printf("   -> %-30s%s%n", "exit", "(this will end the program and your talking session with the Pig)");

        System.out.println();
        System.out.print("What is your command? ");
    }

    /**
     * Checks for an empty sentence.
     *
     * @param sentence an array of Strings (a sentence split by space(s))
     * @return true if the sentence is empty (the array has no elements) and false otherwise
     */
    static boolean sentenceIsEmpty(String[] sentence){
        return sentence.length == 0;
    }

    /**
     * Checks if an English word is eligible for Pig Latin translation.
     * A valid English word in that sense contains only letters and no other characters.
     *
     * @param word a String representing the word to be checked
     * @return true if the word is a valid English word and false otherwise
     */
    static boolean isValidEnglishWord(String word){
        boolean isValid = true;

        for(char c : word.toCharArray()){
            if(!Character.isLetter(c)){
                isValid = false;
                break;
            }
        }

        return isValid;
    }

    /**
     * Checks if a character is a vowel.
     *
     * @param c the character to be checked
     * @param vowels an array containing all vowels
     * @return true if the character is a vowel, false otherwise
     */
    static boolean isVowel(char c, char[] vowels){
        boolean isVowel = false;

        for(char v : vowels){
            if(v == c){
                isVowel = true;
                break;
            }
        }

        return isVowel;
    }

    /**
     * Turns an English sentence into a Pig Latin sentence.
     * If the English sentence contains an invalid word, translation does not take place and the user is urged to input a new command.
     *
     * @param english a String array holding the words in the English sentence, split by space(s)
     * @param vowels a char array containing all vowels
     * @param vowelFirstSuffix the suffix to be added to Pig Latin words when the English original starts with a vowel
     * @param consonantFirstSuffix the suffix to be added to Pig Latin words when the English original starts with a consonant
     */
    static void encode(String[] english, char[] vowels, String vowelFirstSuffix, String consonantFirstSuffix){
        if(sentenceIsEmpty(english)){
            System.out.println("Woah! Why would you write an empty sentence? Please, provide a valid (and non-empty) sentence!");
            return;
        }

        StringBuilder pigLatinSentence = new StringBuilder();

        for(String w : english) {
            if (!isValidEnglishWord(w)) {
                System.out.println("Please, include only letters in your message! You do not want to distress the Pig!");
                return;
            }

            StringBuilder pigLatinWord = new StringBuilder();

            char firstChar = Character.toLowerCase(w.charAt(0));
            boolean startsWithVowel = isVowel(firstChar, vowels); // the comparison is case-insensitive

            if (startsWithVowel) {
                // word -> word-ay
                pigLatinWord.append(w);
                pigLatinWord.append("-").append(vowelFirstSuffix);
            }

            else {
                // word -> <letters from the first vowel afterward>-<consonants before the first vowel>ay
                StringBuilder consonantsBeforeFirstVowel = new StringBuilder();
                StringBuilder lettersAfterFirstVowel = new StringBuilder();

                int firstVowelIndex = -1;

                for (int i = 0; i < w.length(); i++) {
                    char c = w.charAt(i);

                    if (isVowel(Character.toLowerCase(c), vowels)) {
                        firstVowelIndex = i;
                        break;
                    }

                    consonantsBeforeFirstVowel.append(c);
                }

                // If the word has no vowels at all, the word is treated as if it starts with a vowel: word -> word-ay
                if (firstVowelIndex == -1) {
                    pigLatinWord.append(w).append("-").append(vowelFirstSuffix);
                    pigLatinSentence.append(pigLatinWord).append(" ");

                    continue; // move on to the next word in the sentence
                }

                for (int i = firstVowelIndex; i < w.length(); i++) {
                    lettersAfterFirstVowel.append(w.charAt(i));
                }

                pigLatinWord.append(lettersAfterFirstVowel).append("-").append(consonantsBeforeFirstVowel).append(consonantFirstSuffix);
            }

            pigLatinSentence.append(pigLatinWord).append(" ");
        }

        String pigLatinSentenceFormatted = pigLatinSentence.toString().strip();
        System.out.println("The translation is ready! Your Pig-friendly sentence is: " + pigLatinSentenceFormatted);
    }

    /**
     * Checks if a Pig Latin word is eligible for translation into English.
     * A valid Pig Latin word always ends with the consonant-first case suffix
     * (even if the vowel-first case suffix is different, in all major variants of Pig Latin it adds a letter
     * to the beginning of the consonant-first case suffix, so the word will always end with the characters
     * from the consonant-first case suffix). Also, a valid Pig Latin word always contains exactly one hyphen located
     * somewhere after the first character of the word and before the suffix (the word cannot start or end with a hyphen).
     *
     * @param pigLatinWord a String containing the Pig Latin word to be checked
     * @param consonantSuffix the suffix used in the Pig Latin translation when the original English word starts with a consonant
     * @return true if the Pig Latin word is valid, false otherwise
     */
    static boolean isValidPigLatinWord(String pigLatinWord, String consonantSuffix){
        boolean isValid = true;
        boolean oneHyphen = false;

        for(int i = 0; i < pigLatinWord.length(); i++){
            char character = pigLatinWord.charAt(i);

            if(character == '-'){
                // The hyphen cannot be at the very beginning or in the last two characters of the word
                // The last two characters in Pig Latin are always "ay"!
                if(i == 0 || i >= pigLatinWord.length() - consonantSuffix.length()){
                    isValid = false;
                    break;
                }

                // There cannot be multiple hyphens in one word
                if(oneHyphen){
                    isValid = false;
                    break;
                }

                oneHyphen = true;
            }

            // There cannot be any non-letter / non-hyphen characters in Pig Latin
            else if(!Character.isLetter(character)){
                isValid = false;
            }
        }

        // A valid Pig Latin word should have exactly one hyphen
        if (!oneHyphen) isValid = false;

        // For the word to be valid, it should end with "ay", but case does not matter
        if (!pigLatinWord.toLowerCase().endsWith(consonantSuffix)) {
            isValid = false;
        }

        return isValid;
    }

    /**
     * Turns a Pig Latin sentence into an English sentence.
     * If the Pig Latin sentence contains an invalid word, translation does not take place and the user is urged to input a new command.
     *
     * @param pigLatin a String array holding the words in the Pig Latin sentence, split by space(s)
     * @param vowelFirstSuffix the suffix added to Pig Latin words when the English original starts with a vowel
     * @param consonantFirstSuffix the suffix added to Pig Latin words when the English original starts with a consonant
     */
    static void decode(String[] pigLatin, String vowelFirstSuffix, String consonantFirstSuffix){
        if(sentenceIsEmpty(pigLatin)){
            System.out.println("Do not make it too easy for the Pig now! Please, provide a valid non-empty Pig Latin sentence for him!");
            return;
        }

        StringBuilder englishSentence = new StringBuilder();

        for(String w : pigLatin) {
            if (!isValidPigLatinWord(w, consonantFirstSuffix)) {
                System.out.println("Pig: OINK! This is not Pig Latin, I cannot understand it!");
                return;
            }

            StringBuilder englishWord = new StringBuilder();

            String[] splittedPigLatinWord = w.split("-");

            String beginning = splittedPigLatinWord[0];
            String end = splittedPigLatinWord[1];

            // English words that originally started with a vowel were just appended the "ay" suffix
            // To recover the English word, we can just ignore the suffix
            if (end.equalsIgnoreCase(vowelFirstSuffix)) {
                englishWord.append(beginning);
            }

            // English words that originally started with consonants had their beginning consonants moved to the end,
            // their initial vowel and everything after it put in the beginning, and an "ay" suffix appended
            else {
                // The initial consonants are everything in the end of the string, besides the "ay" suffix
                String initialConsonants = end.substring(0, end.length() - consonantFirstSuffix.length());
                englishWord.append(initialConsonants).append(beginning); // ing-stray -> string
            }

            englishSentence.append(englishWord).append(" ");
        }

        String englishSentenceFormatted = englishSentence.toString().strip();
        System.out.println("Pig: I got it! Here is your sentence: " + englishSentenceFormatted);
    }
}

/*
Sample run:
    Input (without the helper messages):
        encode The Quick Brown Fox Jumps Over the Lazy Dog
        decode e-Thay uick-Qay own-Bray ox-Fay umps-Jay Over-ay e-thay azy-Lay og-Day
        decode hello
        encode Heyyy!
        encode
        decode
        exit

    Output (just the prints, without the helper messages):
        The translation is ready! Your Pig-friendly sentence is: e-Thay uick-Qay own-Bray ox-Fay umps-Jay Over-ay e-thay azy-Lay og-Day
        Pig: I got it! Here is your sentence: The Quick Brown Fox Jumps Over the Lazy Dog
        Pig: OINK! This is not Pig Latin, I cannot understand it!
        Please, include only letters in your message! You do not want to distress the Pig!
        Woah! Why would you write an empty sentence? Please, provide a valid (and non-empty) sentence!
        Do not make it too easy for the Pig now! Please, provide a valid non-empty Pig Latin sentence for him!
*/