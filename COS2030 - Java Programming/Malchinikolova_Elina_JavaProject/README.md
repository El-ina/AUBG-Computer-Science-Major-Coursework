# Scrum Team Simulation

---

## 1. What It Is
A simulation of a software development team which works under the Scrum methodology. The team works in two-week-long sprints (10 working days per sprint).

Every team has:
- **Manager** (one per team) - monitors the team's workload, reassigns Tasks when somebody is overloaded, does end-of-sprint performance evaluations, and plans the next sprint.
- **Developers** (multiple per team) - write and review the code for the outstanding Tasks in the sprint.
- **QAs** (multiple per team) - prepare test plans for the outstanding Tasks in the sprint and test those Tasks which are completed by the Developers.

Some basic simulation rules:
- Whether a Developer reviewer or a QA rejects code for a Task is decided at random. However, less senior Developers are more likely to have their work returned for fixes.
- At the end of each sprint, the Manager evaluates every team member's performance. As a result, every team member's performance level changes (either increases or decreases).
- If a team member's performance drops below the minimum for their seniority level, they get laid off and replaced by a new member.
- A new member is on trial for two sprints. After that, they get a permanent seniority level based on their performance during the trial period.

The simulation aims to show how a Scrum team's output and workload change from sprint to sprint.

## 2. How to Open and Run It
1. Open the `Malchinikolova_Elina_JavaProject` folder in IntelliJ IDEA.
2. Make sure the project uses JDK 25.
3. Run `src/devteamsimulation/Main.java`
4. Type in your commands. If you do not remember the commands (or have lost this README), type in `help`. The first command should always be the `setup` command!

## 3. Commands
| Command | Example | What it does |
|---|---|---|
| `setup <small\|medium\|large> <seed>` | `setup medium 42` | Creates a team and backlog of the chosen size; the seed makes every run repeatable |
| `run <days>` | `run 5` | Runs 1 to 100 working days; sprint reviews happen automatically at the end of each sprint |
| `sprint` | `sprint` | Runs the simulartion to the end of the current sprint; the sprint review happens automatically |
| `show <board\|team>` | `show board` | Shows the Kanban board or the team table |
| `inspect <id>` | `inspect DEV2`, `inspect T6` | Shows the details of a team member or a Task |
| `addTask <title> <storyPoints>` | `addTask Add Homepage 5` | Adds a Task to the backlog; story points must be 1, 2, 3, 5, 8 or 13 |
| `report <sprint\|ranking\|quality>` | `report sprint` | Shows the sprint results, the performance ranking, or each Developer's quality statistics |
| `help` | `help` | Lists all available commands in the simulation |
| `quit` | `quit` | Ends the program |

If you type in an invalid command or argument, don't worry! A friendly message will be printed out and the simulation will ask for your input again.

## 4. Example Session (seed: 196)
```
Scrum team simulation. Enter "help" to see all supported commands.
> help
Command                                Example                  What it does
setup <small|medium|large> <seed>      setup medium 42          creates a team and backlog
run <days>                             run 5                    simulates that many working days
sprint                                 sprint                   simulates till the end of the sprint
show <board|team>                      show board               shows the board or the team
inspect <id>                           inspect DEV2             details of a member or Task
addTask <title> <storyPoints>          addTask Add Homepage 5   adds a Task to the backlog
help                                   help                     shows this list
report <sprint|ranking|quality>        report sprint            shows a statistics report
quit                                   quit                     ends the program

> setup large 196
Set up a large team with seed 196. Sprint 1 is planned.
> run 13
Ran 13 day(s). Next day: Sprint 2, Day 4.
> show board
To Do             In Development    In Code Review    In QA Testing     Done              
------------------------------------------------------------------------------------------
                                                      T6 8SP DEV2       T2 8SP DEV1       
                                                      T7 8SP DEV3                         

0 Tasks, 0 SP     0 Tasks, 0 SP     0 Tasks, 0 SP     2 Tasks, 16 SP    1 Tasks, 8 SP     
Bottleneck: In QA Testing

> run 21
Ran 21 day(s). Next day: Sprint 4, Day 5.
> show board
To Do             In Development    In Code Review    In QA Testing     Done              
------------------------------------------------------------------------------------------
                  T16 3SP DEV4      T12 8SP DEV5      T8 13SP DEV1      T13 5SP DEV6      
                                                      T9 13SP DEV2                        
                                                      T10 5SP DEV3                        
                                                      T15 2SP DEV4                        

0 Tasks, 0 SP     1 Tasks, 3 SP     1 Tasks, 8 SP     4 Tasks, 33 SP    1 Tasks, 5 SP     
Bottleneck: In QA Testing

> show team
ID     Name               Role       Level    Load/Cap   Perf
MGR1   Petya Angelova     Manager    -               -      -
DEV1   Boris Marinov      Developer  Senior      13/16   0.74
DEV2   Lora Hristova      Developer  Senior      13/16   0.78
DEV3   Kalin Popov        Developer  Mid          5/12   0.79
DEV4   Radina Vasileva    Developer  Mid          5/12   0.87
DEV5   Emil Kostov        Developer  Junior        8/8   0.82
DEV6   Silvia Pavlova     Developer  Junior        5/8   0.82
QA1    Viktor Yordanov    QA         Senior      21/21   0.69
QA2    Desislava Ilieva   QA         Mid         13/16   0.73
QA3    Martin Atanasov    QA         Mid         15/16   0.80

> inspect DEV2
ID:              DEV2
Name:            Lora Hristova
Role:            Developer
Level:           Senior
Workload:        13 / 16 SP
Work left:       0.0 SP
Performance:     0.78
Tasks:
  T9    Payment integration     13 SP  In QA Testing

> report ranking
Rank  ID     Name               Role         Perf
  1.  DEV4   Radina Vasileva    Developer    0.87
  2.  DEV5   Emil Kostov        Developer    0.82
  3.  DEV6   Silvia Pavlova     Developer    0.82
  4.  QA3    Martin Atanasov    QA           0.80
  5.  DEV3   Kalin Popov        Developer    0.79
  6.  DEV2   Lora Hristova      Developer    0.78
  7.  DEV1   Boris Marinov      Developer    0.74
  8.  QA2    Desislava Ilieva   QA           0.73
  9.  QA1    Viktor Yordanov    QA           0.69

> inspect T9
ID:              T9
Title:           Payment integration
Story points:    13
Status:          In QA Testing
Developer:       DEV2 Lora Hristova
QA:              QA2 Desislava Ilieva
Reviewer:        -
Dev work left:   0.0 SP
Plan work left:  0.0 SP
Testing left:    0.5 SP

> invaliddd
Error: Unknown command "invaliddd". Type "help" for the list of supported commands.
> help
Command                                Example                  What it does
setup <small|medium|large> <seed>      setup medium 42          creates a team and backlog
run <days>                             run 5                    simulates that many working days
sprint                                 sprint                   simulates till the end of the sprint
show <board|team>                      show board               shows the board or the team
inspect <id>                           inspect DEV2             details of a member or Task
addTask <title> <storyPoints>          addTask Add Homepage 5   adds a Task to the backlog
help                                   help                     shows this list
report <sprint|ranking|quality>        report sprint            shows a statistics report
quit                                   quit                     ends the program

> report sprint
Sprint   Committed  Completed  Success  Layoffs / hires
1            40 SP      16 SP      40%  -
2            24 SP      24 SP     100%  -
3            52 SP       8 SP      15%  -

> sprint
Sprint finished: 33 of 49 SP completed (67%). Next: Sprint 5, Day 1.
> report sprint
Sprint   Committed  Completed  Success  Layoffs / hires
1            40 SP      16 SP      40%  -
2            24 SP      24 SP     100%  -
3            52 SP       8 SP      15%  -
4            49 SP      33 SP      67%  -

> quit
Goodbye!
```

## 5. How to Run the Tests

This simulation has 60 JUnit5 tests in 9 test classes. To run them, right-click the `test` folder and choose `Run 'All Tests'`.

## 6. Video Demonstration

***BEWARE**: If the video appears pixelated initially, please change the quality from the Google Drive player settings (the cog wheel in the bottom right-hand corner of the control strip)*

Google Drive Link: https://drive.google.com/file/d/1WbZKbKgdMlLQM33zoqartPzJIX1S9jdo/view?usp=drive_link

