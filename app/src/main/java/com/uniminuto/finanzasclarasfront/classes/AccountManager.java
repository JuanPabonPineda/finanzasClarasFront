package com.uniminuto.finanzasclarasfront.classes;

import android.content.Context;

import com.uniminuto.finanzasclarasfront.model.accounts.Account;
import com.uniminuto.finanzasclarasfront.model.accounts.AccountDAO;

import java.util.List;

/** HU-03: reglas para crear, editar, desactivar y eliminar cuentas */
public class AccountManager {

    public static final int NAME_MIN = 2;
    public static final int NAME_MAX = 30;

    private final AccountDAO accountDAO;
    private final MovementsLink movementsLink;

    public AccountManager(Context context) {
        this.accountDAO = new AccountDAO(context.getApplicationContext());
        this.movementsLink = new MovementsLink(context);
    }

    /** Todas las cuentas con su saldo calculado a partir de los movimientos */
    public List<Account> listWithBalance() {
        List<Account> accounts = accountDAO.findAll();
        for (Account account : accounts) {
            long[] t = movementsLink.totalsByAccount(account.getName());
            account.setBalance(balance(account.getType(), account.getInitialBalance(), t[0], t[1]));
        }
        return accounts;
    }

    public List<Account> listActive() {
        return accountDAO.findActive();
    }

    /** Crea una cuenta. Devuelve null si salió bien, o el mensaje de error */
    public String create(String name, String type, String initialText) {
        String error = validate(name, type, initialText);
        if (error != null) return error;

        String clean = normalize(name);
        if (accountDAO.existsName(clean, -1)) {
            return "Ya tiene una cuenta llamada \"" + clean + "\"";
        }
        long id = accountDAO.insert(new Account(clean, type, parseInitial(initialText)));
        return (id == -1) ? "No se pudo guardar la cuenta" : null;
    }

    /** Edita nombre, tipo y saldo inicial. Devuelve null si salió bien, o el mensaje de error */
    public String update(Account account, String name, String type, String initialText) {
        String error = validate(name, type, initialText);
        if (error != null) return error;

        String clean = normalize(name);
        if (accountDAO.existsName(clean, account.getId())) {
            return "Ya tiene una cuenta llamada \"" + clean + "\"";
        }
        String oldName = account.getName();
        Account edited = new Account(clean, type, parseInitial(initialText));
        edited.setId(account.getId());
        if (!accountDAO.update(edited)) return "No se pudo actualizar la cuenta";

        // Los movimientos guardan el nombre de la cuenta: se actualizan también
        movementsLink.renameAccount(oldName, clean);
        return null;
    }

    public boolean setActive(Account account, boolean active) {
        return accountDAO.setActive(account.getId(), active);
    }

    /**
     * Elimina la cuenta solo si no tiene movimientos.
     * Devuelve null si salió bien, o el mensaje de error.
     */
    public String delete(Account account) {
        long count = movementsLink.totalsByAccount(account.getName())[2];
        if (count > 0) {
            return "No se puede eliminar: la cuenta tiene " + count +
                    (count == 1 ? " movimiento" : " movimientos") + ". Puede desactivarla.";
        }
        return accountDAO.delete(account.getId()) ? null : "No se pudo eliminar la cuenta";
    }

    // ---------- Reglas (estáticas para poder probarlas sin base de datos) ----------

    public static String validate(String name, String type, String initialText) {
        String clean = normalize(name);
        if (clean.isEmpty()) {
            return "El nombre es obligatorio";
        }
        if (clean.length() < NAME_MIN || clean.length() > NAME_MAX) {
            return "El nombre debe tener entre " + NAME_MIN + " y " + NAME_MAX + " caracteres";
        }
        if (!isValidType(type)) {
            return "Seleccione el tipo de cuenta";
        }
        long initial = parseInitial(initialText);
        if (initial < 0) {
            return "Ingrese un valor válido (solo números)";
        }
        if (initial > Money.MAX_AMOUNT) {
            return "El valor es demasiado alto";
        }
        return null;
    }

    /**
     * Saldo de la cuenta.
     * Efectivo y banco: saldo inicial + ingresos - gastos.
     * Tarjeta de crédito: deuda inicial + gastos - pagos (ingresos). Es lo que se debe.
     */
    public static long balance(String type, long initial, long income, long expenses) {
        if (Account.TYPE_CARD.equals(type)) {
            return initial + expenses - income;
        }
        return initial + income - expenses;
    }

    /** Campo vacío = 0 */
    public static long parseInitial(String text) {
        if (text == null || text.trim().isEmpty()) return 0;
        return Money.parse(text);
    }

    public static String normalize(String name) {
        return name == null ? "" : name.trim().replaceAll("\\s+", " ");
    }

    public static boolean isValidType(String type) {
        return Account.TYPE_CASH.equals(type) || Account.TYPE_BANK.equals(type)
                || Account.TYPE_CARD.equals(type);
    }
}
