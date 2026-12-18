package be.uantwerpen.sd.project.command;

import be.uantwerpen.sd.project.model.MealPlannerDB;
import be.uantwerpen.sd.project.model.Recipe;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

/** Unit test of SetMealCommand. The database (receiver) and recipes are MOCKS. */
class SetMealCommandUTest {
    private final MealPlannerDB db = mock(MealPlannerDB.class);
    private final Recipe oldMeal = mock(Recipe.class);
    private final Recipe newMeal = mock(Recipe.class);

    @Test
    void executeSetsTheNewMealAndUndoPutsTheOldOneBack() {
        when(db.getMeal("Monday", "Dinner")).thenReturn(oldMeal);
        SetMealCommand command = new SetMealCommand(db, "Monday", "Dinner", newMeal);

        command.execute();
        verify(db).setMeal("Monday", "Dinner", newMeal);

        command.undo();
        verify(db).setMeal("Monday", "Dinner", oldMeal);
    }

    @Test
    void undoOfAFirstMealEmptiesTheSlot() {
        SetMealCommand command = new SetMealCommand(db, "Friday", "Lunch", newMeal);   // slot was empty (null)
        command.execute();
        command.undo();
        verify(db).setMeal("Friday", "Lunch", null);
    }
}
