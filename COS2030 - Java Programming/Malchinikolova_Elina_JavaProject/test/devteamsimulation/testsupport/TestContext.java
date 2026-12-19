package devteamsimulation.testsupport;

import devteamsimulation.model.people.Team;
import devteamsimulation.model.common.WorkContext;
import devteamsimulation.model.common.WorkDay;

import java.util.Random;

public class TestContext implements WorkContext {
    private final Team team;
    private final Random random;
    private final WorkDay day;

    public TestContext(Team team, Random random) {
        this.team = team;
        this.random = random;
        this.day = new WorkDay();
    }

    @Override
    public Random getRandom() {
        return random;
    }

    @Override
    public Team getTeam() {
        return team;
    }

    @Override
    public WorkDay getCurrentDay() {
        return day;
    }
}