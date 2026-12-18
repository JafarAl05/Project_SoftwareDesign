# AI usage – 5-Software Design project (Smart Meal Planner)

Tool: Claude (Anthropic), used in one long conversation between 28 November and 18 December 2026.
Below are the questions we asked (quoted, originally in Dutch), why we asked them and what we did with the answer.

> **To complete before submitting:** add what *you* changed or decided yourselves, and remove or adjust anything
> that does not match how you worked. The course rules say AI may be used to deepen understanding and to help
> with debugging, and that you must fully understand everything you submit, so describe honestly how you used it.

| # | Date | Question to the AI (summary of the original prompt) | Why | What we did with it |
|---|---|---|---|---|
| 1 | 28-11 | "I want to start the Software Design project (option 1). Work out the project completely (code and UML in Visual Paradigm) and write an HTML that explains block by block how to tackle it, with the design patterns explained simply. Keep the code as short and readable as possible." | Getting started and understanding how the patterns fit this domain | Received a first version of the code, tests, UML (VP XML) and an explanation page. Read it block by block. |
| 2 | 28-11 | "Error: JavaFX runtime components are missing" | Debugging | Added a `Launcher` class that starts `ViewApp`. |
| 3 | 28-11 | "If possible avoid enums and records, and make the code even simpler." | Readability | Days, meals and units became plain `String` arrays; records became plain classes. |
| 4 | 28-11 | "Write the code in English (comments, recipes, GUI), because our professor speaks English." | Language | All code, GUI texts and UML translated. |
| 5 | 28-11 | "Instead of one text field for ingredients, use separate rows (amount, unit, ingredient) with the unit as a dropdown, keep amounts as integers, add calories per recipe and a total per day in the week plan, and make the GUI nicer." | New features | `IngredientRow`, `int` amounts, calories, `style.css`. |
| 6 | 28-11 | "Add an explanation of the code itself to the HTML: in which order to read it and how to interpret it." | Understanding the code | Read the walkthrough class by class. |
| 7 | 18-12 | "Where did we use Command in the previous labs?" | Understanding / preparing the defence | Learned the difference with the snapshot undo of lab 4b. |
| 8 | 18-12 | "Check everything (UML, code, …) against the Lab 7 slides and remove everything that is unnecessary." | Review before submitting | Removed unused methods, moved input validation to the controller, rewrote unit tests with Mockito (one test class per class), added constructors and multiplicities to the class diagrams, and added opt/loop fragments and return messages to the sequence diagram. |

## What we checked ourselves

* Ran all tests (`mvnw test`), started the app and tried every functional requirement.
* Imported `Diagrams/project.xml` in Visual Paradigm and checked every diagram. *(fill in / adjust)*
* Studied every class with the explanation page so we can explain each pattern during the defence.
