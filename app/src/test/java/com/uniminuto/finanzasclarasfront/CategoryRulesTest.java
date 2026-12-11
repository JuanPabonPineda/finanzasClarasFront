package com.uniminuto.finanzasclarasfront;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.uniminuto.finanzasclarasfront.classes.CategoryManager;
import com.uniminuto.finanzasclarasfront.model.categories.Category;

import org.junit.Test;

/** Pruebas de las reglas de HU-04 Gestionar categorías */
public class CategoryRulesTest {

    @Test
    public void validName() {
        assertNull(CategoryManager.validateName("Mercado"));
    }

    @Test
    public void emptyNameIsRejected() {
        assertNotNull(CategoryManager.validateName(""));
        assertNotNull(CategoryManager.validateName("    "));
        assertNotNull(CategoryManager.validateName(null));
    }

    @Test
    public void nameLengthLimits() {
        assertNotNull(CategoryManager.validateName("A"));
        assertNull(CategoryManager.validateName("Ab"));
        assertNull(CategoryManager.validateName("123456789012345678901234567890"));
        assertNotNull(CategoryManager.validateName("1234567890123456789012345678901"));
    }

    @Test
    public void nameIsNormalized() {
        assertEquals("Comida rápida", CategoryManager.normalize("  Comida    rápida "));
    }

    @Test
    public void onlyIncomeAndExpenseTypes() {
        assertEquals(true, CategoryManager.isValidType(Category.TYPE_EXPENSE));
        assertEquals(true, CategoryManager.isValidType(Category.TYPE_INCOME));
        assertEquals(false, CategoryManager.isValidType("OTRO"));
    }

    @Test
    public void categoryInUseCannotBeDeleted() {
        assertNull(CategoryManager.deleteError(0));
        assertNotNull(CategoryManager.deleteError(1));
        assertNotNull(CategoryManager.deleteError(5));
    }
}
