# Java Assignment #2 - Phone Plans

## Scenario

**Phone Plans** - a program which describes the mobile plans of one family. The scenario from the assignment description has been modified
(look at the specifics of the design below).

---

## Design

- ### The Plans (Kinds):
    - **Lite** - limited minutes; limited MB; has fields for both the minutes and the MB included
    - **UnlimitedVoice** - unlimited minutes; limited MB; has a field for the MB included
    - **UnlimitedSurf** - limited minutes; unlimited MB; has a field for the minutes included
    - **UnlimitedTotal** - unlimited minutes; unlimited MB; has a field for fair use MB (if the user's mobile data usage
      exceeds this value, their internet speed is throttled)

- ### What Depends on the Plan (Kind):
  **The Monthly Bill** - Every plan has a base monthly fee. For plans that have limitations (on minutes, MB, or both),
  when the user's usage exceeds the limit, an additional (overage) fee is accumulated on top of the plan's base fee:
    - **Lite** charges an overage fee on both minutes and MB
    - **UnlimitedVoice** charges an overage fee on MB only (minutes are unlimited)
    - **UnlimitedSurf** charges an overage fee on minutes only (MB are unlimited)
  
    **UnlimitedTotal** does not charge overage fees (both minutes and MB are unlimited for this plan).

- ### Something Only Some Plans Can Do:
  **eSIM** - only the Unlimited plans (UnlimitedVoice, UnlimitedSurf, UnlimitedTotal) can be used with an eSIM. The
  program also includes a Smartphone class which supports eSIM (and is not a plan).

---

## Classes

- ### Plans:
    - `PhonePlan`:
        - An abstract class which all the phone plans inherit
        - Has fields for the owner's phone number and name, the plan's monthly fee, the minutes used up and the MB used
          up
        - Calculates the phone plan bill as the sum of the base and the overage fee
    - `LitePlan`, `UnlimitedVoicePlan`, `UnlimitedSurfPlan`, `UnlimitedTotalPlan`:
        - The subclasses (the different kinds of plans)
- ### Non-Plans:
    - `Smartphone`:
        - An eSIM-compatible smartphone
    - `FamilyAccount`:
        - Contains the phone plans of one family (up to 5 phone plans allowed)
        - Makes sure that there are no duplicate phone numbers in the family
        - Calculates the family's total phone bill
        - Lists the family members with eSIM-capable plans, together with their plan details
        - Identifies the most expensive plan in the family

## Interfaces

- `EsimCapable`:
    - Describes how many eSIM profiles an object (plan or smartphone) supports
    - Implemented by the three unlimited plans and the Smartphone class

## Custom Exceptions

- `TooManyPlansException`:
    - Thrown when there is an attempt to add a 6th plan to the family account
    - Has an extra field which stores the maximum number of plans in the family

## Main

- Demonstrates Parts 1-5 in order
- Has user input validation

---

## Explain Your Decision
- ### Part 1:
  - The `phoneNumber` field should never change because it uniquely identifies the plan. One plan is associated with one phone number and this phone number cannot change once the plan is created. The plan's fee and usage can be modified, but the phone number must stay the same - otherwise, we change the plan entirely and the object makes no sense, it is supposed to describe one plan only. 
  - Only the `phoneNumber` field decides whether two `PhonePlan` objects are equal. This is logical, as the phone number is the only piece of data which is unique to every plan. For example, we may have two plans, both to "Ivan Ivanov", both with the same fee and the same usage, but the first Ivan has a different phone number than the second Ivan, and this makes their plans different.
  
- ### Part 2:
  - Every `LitePlan` is a `PhonePlan`. Every `UnlimitedVoicePlan` is a `PhonePlan`. Every `UnlimitedSurfPlan` is a `PhonePlan`. Every `UnlimitedTotalPlan` is a `PhonePlan`. It is always true - all of my subclasses are types of phone plans, so inheritance makes sense in that scenario.
  - The `extraUsageCharge()` abstract method should remain abstract because, in this way, Java forces all non-abstract subclasses to implement it. This is desirable in my case because every type of plan calculates its overage fees differently - only the `UnlimitedTotalPlan` does not have such fees. If the method were just `return 0;` and non-abstract, I could have forgotten to implement the extra fee logic for the other classes, and I would have wrongly made all phone plans behave like `UnlimitedTotalPlan`. 

- ### Part 3:
  - Thanks to dynamic dispatch, the right methods are called for each object because each object is of a specific class. The type (`PhonePlan`) just picks the method signature, but which method body gets executed is determined at run-time, by the object's class (e.g., `LitePlan`).
  - Exactly because of dynamic dispatch, if a new kind of `PhonePlan` was added tomorrow, the code inside `FamilyAccount` would not need to change. The right methods for each subclass object are always called because the compiler decides that automatically.

- ### Part 4:
  - `EsimCapable` is an interface because not only plans can support eSIM - smartphones can too, and smartphones are not phone plans. This logic is implemented in the code too - `Smartphone` does not extend `PhonePlan`. To give smartphones eSIM capability., `EsimCapable` is an interface and not a method in the abstract `PhonePlan` class. Also, putting eSIM-related functionality in the `PhonePlan` class would make every plan eSIM-compatible. This is not desirable, as only Unlimited plans support eSIM (by design). The design is therefore yet another reason to create an `EsimCapable` interface.
  - In Part 3, `instanceof` was forbidden because it could be used as a workaround to implementing an abstract class (`PhonePlan`). In a series of `instanceof` checks, all types of plans could have been covered without the abstract class (however, this is poor code style and does not allow extendability, which is why Part 3 denied that approach). In Part 4, `instanceof` is used to make a distinction between objects that support eSIM and objects that do not. Making this distinction is needed for generating the eSIM summaries. It is not a way to avoid polymorphism as it can identify all types of eSIM-compatible plans, even if new ones were added tomorrow.
- ### Part 5:
  - I made my custom `TooManyPlansException` checked because it is expected that a user may try to insert more plans than the family can actually contain. Therefore, methods which touch the family's plans array could and should be expected to throw a `TooManyPlansException`.
  - I chose not to catch the `IllegalArgumentException` which could be thrown when creating the `PhonePlan` objects in `createSampleFamily()`. This is the right choice because the values for these objects are hard-coded. If any of them ever causes an exception, this is a bug in the program and should be handled immediately, it is not just the user typing in an incorrect value.
---

## AI-use statement
- ### Part 1:
  - For the `PhonePlan` class, I asked Claude Opus 5.5 to give me a format for the phone number. It suggested that I use a 10-digit String which begins with "08". It also suggested that I use a regex pattern for validation. I implemented the field and the validation myself.
  - For the `PhonePlan` class, I asked Claude Opus 5.5 to give me a format for outputting the plan's details in the `.toString()` method. I gave it the fields of the class for reference. The model gave me this structure as an example: `0888123456 (Elina) | fee 25.00 EUR | 120 min, 2048 MB used`. I took it as inspiration and added `"%s (%s) | Fee: %.2f EUR | Minutes used up: %d | MB used up: %d"` format to the method myself.
  - For the `PhonePlan` class, I asked Claude Opus 5.5 to tell me how to get the hashCode for a String object. It told me to call `.hashCode()` on the String object directly. I then did that myself in the `hashCode()` method.
  - For the `demoOne()` method in `Main`, I asked Claude Opus 5.5 to give me example values for my demo. I asked it to give me three tuples of phone number starting with "08", name, monthly fee for a phone plan, minutes used, and MB used. It gave me: `("0888123456", "Elina", 25.0, 120, 2048)`, `("0888123456", "Maria", 30.0, 0, 0)`, `("0899765432", "Ivana", 20.0, 300, 500)`. I then went on and used this values for my test plan objects.
- ### Part 2:
  - For the `PhonePlan` class, I asked Claude Opus 5.5 to give me values for the overage rates (how much gets added to the monthly fee for every minute/MB used on top of the plan's allowance). It suggested that I use 0.10 EUR for every additional minute and 0.01 EUR for every additional MB. I then used this values in my code.
  - For the `demoTwo()` method in `Main`, I asked Claude Opus 5.5 to give me example values for my demo. I asked it to give me four tuples of the needed values for creating objects of the different `PhonePlan` subclasses. I gave it the constructors' signatures for reference. It gave me: `("0888111111", "Elina", 10, 150, 1500, 100, 1000)`, `("0888222222", "Maria", 20, 500, 1500, 1000)`, `("0888333333", "Ivana", 20, 80, 9000, 100)`, `("0888444444", "Georgi", 40, 900, 6000, 5000)`. I also asked it to give me one more tuple - for an `UnlimitedTotal` plan with the same phone number as one of the previous ones. It gave me `("0888111111", "Elina", 40, 0, 0, 5000)`. I then went on and used this values for my test plan objects.
- ### Part 3:
  - For the `FamilyAccount` class, I asked Claude Opus 5.5 to give me an example format of the String returned by the `.toString()` method. I gave it the class fields and method signatures for reference. It gave me the following format: `Family Todorovi | Plans: 4/5 | Total Bill: 105.00 EUR`. I then implemented that format into the `.toString()` method myself.
  - For the `demoThree()` method in `Main`, I asked Claude Opus 5.5 to give me an example family name. It gave me "Todorovi". I used this value to create an example family for the demo.
  - For the `demoThree()` method in `Main`, I asked Claude Opus 5.5 to give me values for five plans. I gave it the signatures of the constructors of all the subclasses for reference and asked it to give me the data as tuples. It gave me `LitePlan - ("0888111111", "Elina", 10, 150, 1500, 100, 1000)`, `UnlimitedVoicePlan - ("0888222222", "Maria", 20, 500, 1500, 1000)`, `UnlimitedSurfPlan - ("0888333333", "Ivana", 20, 80, 9000, 100)`, `UnlimitedTotalPlan - ("0888444444", "Georgi", 40, 900, 6000, 5000)`, `UnlimitedTotalPlan - ("0888555555", "Ivan", 40, 0, 0, 5000)`. I then went on and used these values when implementing the demo method.
  - For the `createSampleFamily()` method in `Main`, I asked Claude Opus 5.5 to give me two failing plans - one with the same number as a previously generated plan, and one that has valid values, but will be the sixth plan in the family (invalid because a family can hold up to 5 plans). It gave me `LitePlan - ("0888111111", "Petar", 15, 0, 0, 100, 1000)` for the plan with the duplicated phone number and `LitePlan - ("0888666666", "Nikol", 10, 0, 0, 100, 1000)` for the sixth plan.
- ### Part 4:
  - I asked Claude Opus 5.5 to give me values for how many eSIM profiles each plan supports. As per the class design, only the Unlimited plans have eSIM plans, and I told Claude to consider that. It suggested that the `UnlimitedVoicePlan` has 1 eSIM profile, the `UnlimitedSurfPlan` has 2 eSIM profiles, and the `UnlimitedTotalPlan` has 5 eSIM profiles. I took that suggestion and used these values in the implementation.
  - I asked Claude Opus 5.5 to give me a format for the string description of the `Smartphone` class. I gave it the class constructor for reference. It suggested that I use `Smartphone Pixel 9 | eSIM profiles: 2`. I then implemented this format into the class myself.
- ### Part 5:
  - I reused the example values of two of the plans Claude Opus 5.5 generated in Part 3. 