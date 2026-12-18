package be.uantwerpen.sd.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Full unit test of GroceryList (every method and every if branch).
 * WeekPlan and Recipe are MOCKED: we only test GroceryList itself.
 */
class GroceryListUTest {
    private GroceryList list;
    private WeekPlan plan;
    private Recipe pasta;

    @BeforeEach
    void setUp() {
        list = new GroceryList();
        plan = mock(WeekPlan.class);
        pasta = mock(Recipe.class);
        when(pasta.getIngredients()).thenReturn(List.of(new Ingredient("pasta", 100, "g"), new Ingredient("onion", 1, "piece")));
    }

    /** The list as text, e.g. ["1 piece onion", "100 g pasta"]. */
    private List<String> lines() {
        return list.items().stream().map(GroceryItem::toString).toList();
    }

    /** Pretend the plan now contains these recipes and tell the list. */
    private void planned(Recipe... recipes) {
        when(plan.plannedRecipes()).thenReturn(List.of(recipes));
        list.onPlanChanged(plan);
    }

    @Test
    void emptyPlanGivesEmptyList() {
        planned();
        assertTrue(list.items().isEmpty());
    }

    @Test
    void sameRecipeTwiceIsSummedAndSorted() {
        planned(pasta, pasta);
        assertEquals(List.of("2 piece onion", "200 g pasta"), lines());   // alphabetical
    }

    @Test
    void sameNameWithDifferentUnitStaysSeparate() {
        Recipe mix = mock(Recipe.class);
        when(mix.getIngredients()).thenReturn(List.of(new Ingredient("milk", 1000, "ml"), new Ingredient("milk", 50, "g")));
        planned(mix);
        assertEquals(List.of("50 g milk", "1000 ml milk"), lines());
    }

    @Test
    void removingAMealShrinksTheList() {
        planned(pasta, pasta);
        planned(pasta);
        assertEquals(List.of("1 piece onion", "100 g pasta"), lines());
        planned();
        assertTrue(list.items().isEmpty());
    }

    @Test
    void boughtTickSurvivesRecalculation() {
        planned(pasta);
        list.items().get(1).toggleBought();              // tick "pasta"
        planned(pasta, pasta);                           // list is recalculated
        assertFalse(list.items().get(0).isBought());     // onion: never ticked
        assertTrue(list.items().get(1).isBought());      // pasta: still ticked
    }

    @Test
    void extrasAreKeptAndShownLast() {
        list.addExtra(" Dish Soap ", 1, "piece");
        planned(pasta);
        assertEquals(List.of("1 piece onion", "100 g pasta", "1 piece dish soap  (extra)"), lines());
    }

    @Test
    void askingThePlanIsAllItDoes() {
        planned(pasta);
        verify(plan).plannedRecipes();                   // GroceryList only reads the plan
        verifyNoMoreInteractions(plan);
    }
}
