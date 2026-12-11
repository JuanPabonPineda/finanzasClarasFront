package com.uniminuto.finanzasclarasfront.classes;

import android.content.Context;

import com.uniminuto.finanzasclarasfront.model.categories.Category;
import com.uniminuto.finanzasclarasfront.model.categories.CategoryDAO;

import java.util.List;

/** HU-04: reglas para crear, editar y eliminar categorías de ingresos y gastos */
public class CategoryManager {

    public static final int NAME_MIN = 2;
    public static final int NAME_MAX = 30;

    private final CategoryDAO categoryDAO;
    private final MovementsLink movementsLink;

    public CategoryManager(Context context) {
        this.categoryDAO = new CategoryDAO(context.getApplicationContext());
        this.movementsLink = new MovementsLink(context);
    }

    public List<Category> list(String type) {
        return categoryDAO.findByType(type);
    }

    /** Crea una categoría. Devuelve null si salió bien, o el mensaje de error */
    public String create(String name, String type) {
        String error = validateName(name);
        if (error != null) return error;
        if (!isValidType(type)) return "Tipo de categoría no válido";

        String clean = normalize(name);
        if (categoryDAO.existsName(type, clean, -1)) {
            return "Ya tiene una categoría llamada \"" + clean + "\"";
        }
        long id = categoryDAO.insert(new Category(clean, type));
        return (id == -1) ? "No se pudo guardar la categoría" : null;
    }

    /** Cambia el nombre. Devuelve null si salió bien, o el mensaje de error */
    public String rename(Category category, String newName) {
        String error = validateName(newName);
        if (error != null) return error;

        String clean = normalize(newName);
        if (categoryDAO.existsName(category.getType(), clean, category.getId())) {
            return "Ya tiene una categoría llamada \"" + clean + "\"";
        }
        if (!categoryDAO.updateName(category.getId(), clean)) {
            return "No se pudo actualizar la categoría";
        }
        // Los movimientos guardan el nombre de la categoría: se actualizan también
        movementsLink.renameCategory(category.getName(), clean, category.getType());
        return null;
    }

    /**
     * Elimina la categoría solo si ningún movimiento la usa.
     * Devuelve null si salió bien, o el mensaje de error.
     */
    public String delete(Category category) {
        int count = movementsLink.countByCategory(category.getName(), category.getType());
        String error = deleteError(count);
        if (error != null) return error;
        return categoryDAO.delete(category.getId()) ? null : "No se pudo eliminar la categoría";
    }

    // ---------- Reglas (estáticas para poder probarlas sin base de datos) ----------

    public static String validateName(String name) {
        String clean = normalize(name);
        if (clean.isEmpty()) {
            return "El nombre es obligatorio";
        }
        if (clean.length() < NAME_MIN || clean.length() > NAME_MAX) {
            return "El nombre debe tener entre " + NAME_MIN + " y " + NAME_MAX + " caracteres";
        }
        return null;
    }

    /** Mensaje cuando la categoría está en uso, o null si se puede eliminar */
    public static String deleteError(int movementCount) {
        if (movementCount <= 0) return null;
        return "No se puede eliminar: hay " + movementCount +
                (movementCount == 1 ? " movimiento" : " movimientos") +
                " con esta categoría. Puede cambiarle el nombre.";
    }

    /** Quita espacios sobrantes: "  Comida   rápida " -> "Comida rápida" */
    public static String normalize(String name) {
        return name == null ? "" : name.trim().replaceAll("\\s+", " ");
    }

    public static boolean isValidType(String type) {
        return Category.TYPE_INCOME.equals(type) || Category.TYPE_EXPENSE.equals(type);
    }
}
