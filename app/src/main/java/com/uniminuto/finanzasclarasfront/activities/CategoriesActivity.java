package com.uniminuto.finanzasclarasfront.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.uniminuto.finanzasclarasfront.R;
import com.uniminuto.finanzasclarasfront.classes.CategoryManager;
import com.uniminuto.finanzasclarasfront.model.categories.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * HU-04 Gestionar categorías: como usuario, quiero crear y editar categorías
 * de ingresos y gastos, para clasificar mis movimientos a mi manera.
 * (El equipo pidió también poder eliminarlas.)
 */
public class CategoriesActivity extends AppCompatActivity {

    /** Extra opcional para abrir directamente en Gastos o Ingresos */
    public static final String EXTRA_TYPE = "extra_type";

    private CategoryManager categoryManager;
    private String currentType = Category.TYPE_EXPENSE;

    private MaterialButtonToggleGroup typeToggle;
    private TextView emptyView;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_categories);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.categoriesRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        initObjects();
        initListeners();
        loadCategories();
    }

    private void initObjects() {
        categoryManager = new CategoryManager(this);
        typeToggle = findViewById(R.id.categoryTypeToggle);
        emptyView = findViewById(R.id.categoryEmpty);
        adapter = new CategoryAdapter(new ArrayList<>());
        ((ListView) findViewById(R.id.categoryListView)).setAdapter(adapter);

        if (Category.TYPE_INCOME.equals(getIntent().getStringExtra(EXTRA_TYPE))) {
            currentType = Category.TYPE_INCOME;
            typeToggle.check(R.id.btnCategoryIncome);
        }
    }

    private void initListeners() {
        findViewById(R.id.btnBackCategories).setOnClickListener(v -> finish());

        typeToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            currentType = (checkedId == R.id.btnCategoryIncome)
                    ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
            loadCategories();
        });

        ((ListView) findViewById(R.id.categoryListView)).setOnItemClickListener(
                (parent, view, position, id) -> showOptions(adapter.getItem(position)));

        findViewById(R.id.btnNewCategory).setOnClickListener(v -> showCategoryDialog(null));
    }

    private void loadCategories() {
        List<Category> categories = categoryManager.list(currentType);
        adapter.clear();
        adapter.addAll(categories);
        emptyView.setVisibility(categories.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Menú al tocar una categoría: Editar · Eliminar */
    private void showOptions(Category category) {
        if (category == null) return;
        String[] options = {getString(R.string.common_edit), getString(R.string.common_delete)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(category.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showCategoryDialog(category);
                    else confirmDelete(category);
                })
                .show();
    }

    private void confirmDelete(Category category) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.categories_delete_title)
                .setMessage(getString(R.string.categories_delete_message, category.getName()))
                .setNegativeButton(R.string.common_cancel, null)
                .setPositiveButton(R.string.common_delete, (d, w) -> {
                    String error = categoryManager.delete(category);
                    if (error != null) {
                        // Está en uso por movimientos: se explica por qué no se borra
                        new MaterialAlertDialogBuilder(this)
                                .setMessage(error)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                        return;
                    }
                    toast(getString(R.string.categories_deleted));
                    loadCategories();
                })
                .show();
    }

    /**
     * Diálogo para crear (category == null) o editar una categoría.
     * El diálogo no se cierra si hay un error de validación.
     */
    private void showCategoryDialog(Category category) {
        boolean isEdit = category != null;
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_category, null, false);
        TextView typeLabel = form.findViewById(R.id.categoryDialogType);
        TextInputLayout nameLayout = form.findViewById(R.id.categoryNameLayout);
        TextInputEditText nameInput = form.findViewById(R.id.categoryNameInput);

        String type = isEdit ? category.getType() : currentType;
        typeLabel.setText(getString(R.string.categories_type_label) + ": " +
                getString(Category.TYPE_INCOME.equals(type) ? R.string.type_income : R.string.type_expense));
        if (isEdit) {
            nameInput.setText(category.getName());
            nameInput.setSelection(category.getName().length());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? R.string.categories_edit : R.string.categories_new)
                .setView(form)
                .setNegativeButton(R.string.common_cancel, null)
                .setPositiveButton(R.string.common_save, null)
                .create();

        Runnable save = () -> {
            String name = nameInput.getText() == null ? "" : nameInput.getText().toString();
            String error = isEdit
                    ? categoryManager.rename(category, name)
                    : categoryManager.create(name, type);
            if (error != null) {
                nameLayout.setError(error);
                return;
            }
            toast(getString(isEdit ? R.string.categories_updated : R.string.categories_created));
            loadCategories();
            dialog.dismiss();
        };

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> save.run());
            nameInput.requestFocus();
        });
        nameInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            save.run();
            return true;
        });
        nameInput.addTextChangedListener(new SimpleTextWatcher(() -> nameLayout.setError(null)));
        dialog.show();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /** Adaptador de la lista: nombre de la categoría + ícono de opciones */
    private class CategoryAdapter extends ArrayAdapter<Category> {

        CategoryAdapter(List<Category> items) {
            super(CategoriesActivity.this, R.layout.item_category, items);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            View row = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_category, parent, false);
            Category category = getItem(position);
            TextView name = row.findViewById(R.id.categoryName);
            name.setText(category != null ? category.getName() : "");
            row.findViewById(R.id.categoryMore).setContentDescription(
                    getString(R.string.categories_options, name.getText()));
            return row;
        }
    }
}
