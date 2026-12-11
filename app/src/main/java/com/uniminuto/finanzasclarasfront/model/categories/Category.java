package com.uniminuto.finanzasclarasfront.model.categories;

import androidx.annotation.NonNull;

public class Category {

    public static final String TYPE_INCOME = "INGRESO";
    public static final String TYPE_EXPENSE = "GASTO";

    private long id;
    private String name;
    private String type;

    public Category() { }

    public Category(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isIncome() { return TYPE_INCOME.equals(type); }

    /** Se usa para mostrar la categoría en listas y desplegables */
    @NonNull
    @Override
    public String toString() { return name; }
}
