package com.uniminuto.finanzasclarasfront.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.uniminuto.finanzasclarasfront.R;
import com.uniminuto.finanzasclarasfront.classes.AccountManager;
import com.uniminuto.finanzasclarasfront.classes.Money;
import com.uniminuto.finanzasclarasfront.model.accounts.Account;

import java.util.ArrayList;
import java.util.List;

/**
 * HU-03 Gestionar cuentas: como usuario, quiero crear, editar y desactivar
 * mis cuentas, para ver el saldo de cada una.
 */
public class AccountsActivity extends AppCompatActivity {

    /** Orden de los tipos en el desplegable */
    private static final String[] TYPES = {Account.TYPE_CASH, Account.TYPE_BANK, Account.TYPE_CARD};

    private AccountManager accountManager;
    private AccountAdapter adapter;
    private TextView emptyView, tvAvailable, tvDebt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_accounts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.accountsRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        initObjects();
        initListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recalcular saldos por si se registraron movimientos
        loadAccounts();
    }

    private void initObjects() {
        accountManager = new AccountManager(this);
        emptyView = findViewById(R.id.accountEmpty);
        tvAvailable = findViewById(R.id.tvAccountsAvailable);
        tvDebt = findViewById(R.id.tvAccountsDebt);
        adapter = new AccountAdapter(new ArrayList<>());
        ((ListView) findViewById(R.id.accountListView)).setAdapter(adapter);
    }

    private void initListeners() {
        findViewById(R.id.btnBackAccounts).setOnClickListener(v -> finish());
        findViewById(R.id.btnNewAccount).setOnClickListener(v -> showAccountDialog(null));
        ((ListView) findViewById(R.id.accountListView)).setOnItemClickListener(
                (parent, view, position, id) -> showOptions(adapter.getItem(position)));
    }

    private void loadAccounts() {
        List<Account> accounts = accountManager.listWithBalance();
        adapter.clear();
        adapter.addAll(accounts);
        emptyView.setVisibility(accounts.isEmpty() ? View.VISIBLE : View.GONE);

        // Resumen: solo cuentas activas
        long available = 0, debt = 0;
        for (Account a : accounts) {
            if (!a.isActive()) continue;
            if (a.isCard()) debt += a.getBalance();
            else available += a.getBalance();
        }
        tvAvailable.setText(Money.format(available));
        tvDebt.setText(getString(R.string.accounts_card_debt) + ": " + Money.format(debt));
    }

    /** Menú al tocar una cuenta: Editar · Desactivar/Activar · Eliminar */
    private void showOptions(Account account) {
        if (account == null) return;
        String toggle = getString(account.isActive() ? R.string.accounts_deactivate : R.string.accounts_activate);
        String[] options = {getString(R.string.common_edit), toggle, getString(R.string.common_delete)};

        new MaterialAlertDialogBuilder(this)
                .setTitle(account.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showAccountDialog(account);
                    else if (which == 1) toggleActive(account);
                    else confirmDelete(account);
                })
                .show();
    }

    private void toggleActive(Account account) {
        boolean newState = !account.isActive();
        if (accountManager.setActive(account, newState)) {
            toast(getString(newState ? R.string.accounts_activated : R.string.accounts_deactivated));
            loadAccounts();
        }
    }

    private void confirmDelete(Account account) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.accounts_delete_title)
                .setMessage(getString(R.string.accounts_delete_message, account.getName()))
                .setNegativeButton(R.string.common_cancel, null)
                .setPositiveButton(R.string.common_delete, (d, w) -> {
                    String error = accountManager.delete(account);
                    if (error != null) {
                        // Tiene movimientos: se explica y se ofrece desactivar
                        new MaterialAlertDialogBuilder(this)
                                .setMessage(error)
                                .setNegativeButton(R.string.common_cancel, null)
                                .setPositiveButton(R.string.accounts_deactivate, (d2, w2) -> {
                                    if (account.isActive()) toggleActive(account);
                                })
                                .show();
                        return;
                    }
                    toast(getString(R.string.accounts_deleted));
                    loadAccounts();
                })
                .show();
    }

    /** Diálogo para crear (account == null) o editar una cuenta */
    private void showAccountDialog(Account account) {
        boolean isEdit = account != null;
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_account, null, false);
        TextInputLayout nameLayout = form.findViewById(R.id.accountNameLayout);
        TextInputEditText nameInput = form.findViewById(R.id.accountNameInput);
        TextInputLayout typeLayout = form.findViewById(R.id.accountTypeLayout);
        MaterialAutoCompleteTextView typeDropdown = form.findViewById(R.id.accountTypeDropdown);
        TextView initialLabel = form.findViewById(R.id.accountInitialLabel);
        TextInputLayout initialLayout = form.findViewById(R.id.accountInitialLayout);
        TextInputEditText initialInput = form.findViewById(R.id.accountInitialInput);

        // Desplegable de tipos
        String[] typeNames = new String[TYPES.length];
        for (int i = 0; i < TYPES.length; i++) typeNames[i] = typeName(TYPES[i]);
        typeDropdown.setSimpleItems(typeNames);
        final String[] selectedType = {isEdit ? account.getType() : Account.TYPE_CASH};
        typeDropdown.setText(typeName(selectedType[0]), false);
        updateInitialLabel(initialLabel, selectedType[0]);
        typeDropdown.setOnItemClickListener((parent, view, position, id) -> {
            selectedType[0] = TYPES[position];
            typeLayout.setError(null);
            updateInitialLabel(initialLabel, selectedType[0]);
        });

        if (isEdit) {
            nameInput.setText(account.getName());
            if (account.getInitialBalance() > 0) {
                initialInput.setText(String.valueOf(account.getInitialBalance()));
            }
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? R.string.accounts_edit : R.string.accounts_new)
                .setView(form)
                .setNegativeButton(R.string.common_cancel, null)
                .setPositiveButton(R.string.common_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = text(nameInput);
            String initial = text(initialInput);
            String error = isEdit
                    ? accountManager.update(account, name, selectedType[0], initial)
                    : accountManager.create(name, selectedType[0], initial);
            if (error != null) {
                showFieldError(error, nameLayout, typeLayout, initialLayout);
                return;
            }
            toast(getString(isEdit ? R.string.accounts_updated : R.string.accounts_created));
            loadAccounts();
            dialog.dismiss();
        }));
        nameInput.addTextChangedListener(new SimpleTextWatcher(() -> nameLayout.setError(null)));
        initialInput.addTextChangedListener(new SimpleTextWatcher(() -> initialLayout.setError(null)));
        dialog.show();
    }

    private void showFieldError(String error, TextInputLayout name, TextInputLayout type, TextInputLayout initial) {
        if (error.contains("tipo")) type.setError(error);
        else if (error.contains("valor")) initial.setError(error);
        else name.setError(error);
    }

    private void updateInitialLabel(TextView label, String type) {
        label.setText(Account.TYPE_CARD.equals(type)
                ? R.string.accounts_initial_card_label : R.string.accounts_initial_label);
    }

    private String typeName(String type) {
        if (Account.TYPE_BANK.equals(type)) return getString(R.string.accounts_type_bank);
        if (Account.TYPE_CARD.equals(type)) return getString(R.string.accounts_type_card);
        return getString(R.string.accounts_type_cash);
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /** Adaptador de la lista: nombre, tipo, estado y saldo de cada cuenta */
    private class AccountAdapter extends ArrayAdapter<Account> {

        AccountAdapter(List<Account> items) {
            super(AccountsActivity.this, R.layout.item_account, items);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            View row = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_account, parent, false);
            Account a = getItem(position);
            if (a == null) return row;

            TextView name = row.findViewById(R.id.accountName);
            TextView type = row.findViewById(R.id.accountType);
            TextView balanceLabel = row.findViewById(R.id.accountBalanceLabel);
            TextView balance = row.findViewById(R.id.accountBalance);

            name.setText(a.getName());
            String typeText = typeName(a.getType());
            if (!a.isActive()) typeText += " · " + getString(R.string.accounts_inactive);
            type.setText(typeText);
            balanceLabel.setText(a.isCard() ? R.string.accounts_debt : R.string.accounts_balance);
            balance.setText(Money.format(a.getBalance()));

            int color = ContextCompat.getColor(getContext(),
                    (a.isCard() ? a.getBalance() > 0 : a.getBalance() < 0) ? R.color.fc_error : R.color.fc_primary_dark);
            balance.setTextColor(color);
            row.setAlpha(a.isActive() ? 1f : 0.5f);
            row.findViewById(R.id.accountMore).setContentDescription(
                    getString(R.string.accounts_options, a.getName()));
            return row;
        }
    }
}
