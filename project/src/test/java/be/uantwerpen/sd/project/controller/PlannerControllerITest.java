package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.command.CommandHistory;
import be.uantwerpen.sd.project.model.GroceryItem;
import be.uantwerpen.sd.project.model.MealPlannerDB;
import be.uantwerpen.sd.project.model.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Integration test: the REAL controller, singleton model, commands and observer working together (no mocks). */
class PlannerControllerITest {
    private MealPlannerDB db;
    private PlannerController controller;
    private final List<PropertyChangeEvent> events = new ArrayList<>();

    @BeforeEach
    void setUp() {
        db = MealPlannerDB.getInstance();
        db.reset();
        controller = new PlannerController(db, new CommandHistory());
        db.addPropertyChangeListener(events::add);   // plays the "View"
    }

    private List<String> groceries() {
        return db.getGroceries().stream().map(GroceryItem::toString).toList();
    }

    @Test
    void singletonIsAlwaysTheSameObject() {
        assertSame(db, MealPlannerDB.getInstance());
    }

    @Test
    void planTwiceSumsAndUndoRedoUpdatesTheList() {
        controller.addRecipe("Pasta", "", "550", new String[][]{{"100", "g", "pasta"}}, "quick");
        Recipe pasta = db.getRecipes().get(0);

        controller.assignMeal("Monday", "Dinner", pasta);
        controller.assignMeal("Thursday", "Dinner", pasta);
        assertEquals(List.of("200 g pasta"), groceries());
        assertEquals(550, db.caloriesOn("Monday"));

        controller.undo();
        assertEquals(List.of("100 g pasta"), groceries());
        controller.redo();
        assertEquals(List.of("200 g pasta"), groceries());

        controller.clearMeal("Monday", "Dinner");
        assertNull(db.getMeal("Monday", "Dinner"));
        assertEquals(0, db.caloriesOn("Monday"));
        assertTrue(events.stream().anyMatch(e -> e.getPropertyName().equals("plan")));   // the View was told
    }

    @Test
    void editingAndRemovingARecipeUpdatesPlanAndList() {
        controller.addRecipe("Pasta", "", "", new String[][]{{"100", "g", "pasta"}}, "");
        controller.assignMeal("Monday", "Dinner", db.getRecipes().get(0));

        controller.editRecipe(db.getRecipes().get(0), "Pasta XL", "", "800", new String[][]{{"300", "g", "pasta"}}, "");
        assertEquals("Pasta XL", db.getMeal("Monday", "Dinner").getTitle());
        assertEquals(List.of("300 g pasta"), groceries());

        controller.removeRecipe(db.getRecipes().get(0));
        assertTrue(db.getRecipes().isEmpty());
        assertNull(db.getMeal("Monday", "Dinner"));
        assertTrue(db.getGroceries().isEmpty());
    }

    @Test
    void groceryTicksAndExtrasThroughController() {
        controller.addExtra("bread", "1", "piece");
        controller.toggleBought(db.getGroceries().get(0));
        assertTrue(db.getGroceries().get(0).isBought());
        assertEquals(List.of("1 piece bread  (extra)"), groceries());
    }
}
