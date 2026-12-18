# Smart Meal Planner & Grocery List Generator

5-Software Design project, option 1. A JavaFX app with three tabs:

* **Recipes**: add, view, edit and remove recipes (title, description, kcal per serving, ingredients, tags).
  Every ingredient is its own row: amount (whole number), unit (dropdown: g, ml, piece) and name.
* **Week plan**: 7 days x 4 meals (Breakfast, Lunch, Dinner, Snack). Pick a recipe per meal, clear it with ✕,
  undo/redo every change. The bottom row shows the total kcal per day.
* **Groceries**: generated automatically from the week plan. Equal ingredients are summed
  (2 x `100 g pasta` = `200 g pasta`). Tick items as bought and add extra items by hand.

## Run

* IntelliJ: open the root `pom.xml` as a project (Java 21) and run `be.uantwerpen.sd.project.Launcher`.
* Terminal (in this folder): `mvnw.cmd -pl project javafx:run` (Windows) or `./mvnw -pl project javafx:run`.
* Tests: `mvnw.cmd test`

## Design patterns

| Pattern | Classes | Why here |
|---|---|---|
| MVC | `MainView` (View), `PlannerController` (Controller), `MealPlannerDB` (Model) | The View only draws and forwards clicks; the Controller validates input before the model is changed; the Model notifies the View with `PropertyChangeSupport`. |
| Singleton (thread-safe) | `MealPlannerDB` | One central data store. `volatile` + double-checked locking in `getInstance()`. |
| Observer | `WeekPlan` (subject), `PlanObserver`, `GroceryList` (observer) | The grocery list recalculates itself on every plan change. Separate from the MVC observer: model to model. |
| Builder | `RecipeBuilder` → `Recipe` | A recipe has many parts; the builder fills them step by step and validates everything in `build()`. |
| Command (extra) | `Command`, `SetMealCommand`, `CommandHistory` | Every change to the plan is an object that can be undone and redone. |

## Tests

| Test class | Kind | What it covers |
|---|---|---|
| `GroceryListUTest` | unit, **100 % coverage**, mocks | summing, sorting, separate units, shrinking, bought ticks, extra items |
| `RecipeBuilderUTest` | unit | complete recipe, invalid input, unmodifiable result |
| `CommandHistoryUTest` | unit, mocks | run / undo / redo, order, empty history, redo cleared, clear |
| `SetMealCommandUTest` | unit, mocks | execute and undo on the receiver |
| `PlannerControllerUTest` | unit, mocks | validation: invalid input never reaches the model; planning goes through a command |
| `PlannerControllerITest` | integration | real controller + singleton + commands + observer working together |

Mocks are made with Mockito (already in the root `pom.xml`).

## UML

All diagrams are in `Diagrams/project.xml` (Visual Paradigm): full class diagram, one mini class diagram per
pattern, use case diagram and a sequence diagram ("plan a recipe") with opt/loop fragments and return messages.

## Project structure

```
project/src/main/java/be/uantwerpen/sd/project
  Launcher, ViewApp        start the app, connect M, V and C
  model/                   Ingredient, Recipe, RecipeBuilder, WeekPlan, PlanObserver, GroceryItem, GroceryList, MealPlannerDB
  command/                 Command, SetMealCommand, CommandHistory
  controller/              PlannerController
  view/                    MainView, IngredientRow (+ style.css in resources)
project/src/test/java/...  one test class per tested class
```

## Credits and AI

Generative AI (Claude, Anthropic) was used; see the AI usage document for when, why and where.
Structure based on our own labs 3-5 (MVC with `PropertyChangeSupport`, observer, builder).
