package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.command.CommandHistory;
import be.uantwerpen.sd.project.command.SetMealCommand;
import be.uantwerpen.sd.project.model.MealPlannerDB;
import be.uantwerpen.sd.project.model.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/** Unit test of PlannerController. Model and history are MOCKS: we check validation and delegation. */
class PlannerControllerUTest {
    private MealPlannerDB db;
    private CommandHistory history;
    private PlannerController controller;

    @BeforeEach
    void setUp() {
        db = mock(MealPlannerDB.class);
        history = mock(CommandHistory.class);
        controller = new PlannerController(db, history);
    }

    @Test
    void validRecipeIsBuiltAndAdded() {
        controller.addRecipe("Pasta", "tasty", "550", new String[][]{{"100", "g", "pasta"}, {"", "g", ""}}, "quick, vegetarian");
        verify(db).addRecipe(argThat(r -> r.getTitle().equals("Pasta") && r.getCalories() == 550
                && r.getIngredients().size() == 1 && r.getTags().size() == 2));   // empty row skipped
    }

    @Test
    void invalidRecipeNeverReachesTheModel() {
        String[][] pasta = {{"100", "g", "pasta"}};
        assertThrows(IllegalArgumentException.class, () -> controller.addRecipe("", "", "", pasta, ""));           // no title
        assertThrows(IllegalArgumentException.class, () -> controller.addRecipe("X", "", "many", pasta, ""));      // calories not a number
        assertThrows(IllegalArgumentException.class, () -> controller.addRecipe("X", "", "", new String[][]{{"1.5", "g", "pasta"}}, ""));
        assertThrows(IllegalArgumentException.class, () -> controller.addRecipe("X", "", "", new String[][]{{"", "g", ""}}, ""));  // no ingredients
        verifyNoInteractions(db);
    }

    @Test
    void editKeepsTheIdAndClearsTheHistory() {
        Recipe old = mock(Recipe.class);
        when(old.getId()).thenReturn("id-1");
        controller.editRecipe(old, "Pasta XL", "", "800", new String[][]{{"300", "g", "pasta"}}, "");
        verify(db).updateRecipe(argThat(r -> r.getId().equals("id-1") && r.getTitle().equals("Pasta XL")));
        verify(history).clear();
    }

    @Test
    void removeClearsTheHistory() {
        Recipe r = mock(Recipe.class);
        controller.removeRecipe(r);
        verify(db).removeRecipe(r);
        verify(history).clear();
    }

    @Test
    void planningGoesThroughACommand() {
        controller.assignMeal("Monday", "Dinner", mock(Recipe.class));
        controller.clearMeal("Monday", "Dinner");
        verify(history, times(2)).run(any(SetMealCommand.class));
        controller.undo();
        controller.redo();
        verify(history).undo();
        verify(history).redo();
    }

    @Test
    void extraItemsAreValidated() {
        controller.addExtra("bread", " 2 ", "piece");
        verify(db).addExtra("bread", 2, "piece");
        assertThrows(IllegalArgumentException.class, () -> controller.addExtra(" ", "1", "piece"));
        assertThrows(IllegalArgumentException.class, () -> controller.addExtra("milk", "0", "ml"));
        assertThrows(IllegalArgumentException.class, () -> controller.addExtra("milk", "lots", "ml"));
        verifyNoMoreInteractions(db);
    }
}
