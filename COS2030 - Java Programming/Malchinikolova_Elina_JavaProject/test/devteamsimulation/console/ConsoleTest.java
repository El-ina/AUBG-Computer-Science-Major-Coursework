package devteamsimulation.console;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Console Tests")
class ConsoleTest {
    private Console console;

    @BeforeEach
    void setUp() {
        console = new Console();
    }

    private void setUpMediumTeam() throws CommandException {
        console.execute("setup medium 42");
    }

    @Test
    @DisplayName("An unknown command is rejected")
    void anUnknownCommandIsRejected() {
        assertThrows(CommandException.class, () -> console.execute("dance"));
    }

    @Test
    @DisplayName("Commands before setup are rejected")
    void commandsBeforeSetupAreRejected() {
        assertThrows(CommandException.class, () -> console.execute("run 3"));
        assertThrows(CommandException.class, () -> console.execute("show board"));
    }

    @Test
    @DisplayName("An unknown team size or a non-numeric seed is rejected")
    void anUnknownTeamSizeOrANonNumericSeedIsRejected() {
        assertThrows(CommandException.class, () -> console.execute("setup huge 42"));
        assertThrows(CommandException.class, () -> console.execute("setup medium abc"));
    }

    @Test
    @DisplayName("A valid setup and run succeed")
    void aValidSetupAndRunSucceed() throws CommandException {
        assertTrue(console.execute("SETUP Medium 42").contains("medium")); // commands are case-insensitive
        assertTrue(console.execute("run 3").contains("Ran 3"));
    }

    @Test
    @DisplayName("Days that are not a whole number between 1 and 100 are rejected")
    void daysOutsideTheRangeAreRejected() throws CommandException {
        setUpMediumTeam();

        assertThrows(CommandException.class, () -> console.execute("run abc"));
        assertThrows(CommandException.class, () -> console.execute("run 0"));
        assertThrows(CommandException.class, () -> console.execute("run 101"));
    }

    @Test
    @DisplayName("A wrong number of arguments is rejected")
    void aWrongNumberOfArgumentsIsRejected() throws CommandException {
        setUpMediumTeam();
        assertThrows(CommandException.class, () -> console.execute("run"));
        assertThrows(CommandException.class, () -> console.execute("sprint now"));
    }

    @Test
    @DisplayName("A malformed or unknown ID is rejected")
    void aMalformedOrUnknownIdIsRejected() throws CommandException {
        setUpMediumTeam();

        assertThrows(CommandException.class, () -> console.execute("inspect xyz"));
        assertThrows(CommandException.class, () -> console.execute("inspect DEV99"));
        assertThrows(CommandException.class, () -> console.execute("inspect T999"));
    }

    @Test
    @DisplayName("IDs are accepted in any letter case")
    void idsAreAcceptedInAnyLetterCase() throws CommandException {
        setUpMediumTeam();

        assertTrue(console.execute("inspect dev1").contains("DEV1"));
    }

    @Test
    @DisplayName("Invalid story points or titles for a new Task are rejected")
    void invalidStoryPointsOrTitlesAreRejected() throws CommandException {
        setUpMediumTeam();

        assertThrows(CommandException.class, () -> console.execute("addTask Login page 4")); // invalid story points (4 is not part of the Fibonacci sequence)
        assertThrows(CommandException.class, () -> console.execute("addTask ab 3")); // too short title (less than 3 characters)
        assertThrows(CommandException.class, () -> console.execute("addTask Login page five")); // invalid story points ("five" is not a number)
    }

    @Test
    @DisplayName("Unknown board, team or report options are rejected")
    void unknownOptionsAreRejected() throws CommandException {
        setUpMediumTeam();

        assertThrows(CommandException.class, () -> console.execute("show everything"));
        assertThrows(CommandException.class, () -> console.execute("report everything"));
    }
}