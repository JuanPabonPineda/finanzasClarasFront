package com.uniminuto.finanzasclarasfront;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.uniminuto.finanzasclarasfront.classes.AccountManager;
import com.uniminuto.finanzasclarasfront.classes.Money;
import com.uniminuto.finanzasclarasfront.model.accounts.Account;

import org.junit.Test;

/** Pruebas de las reglas de HU-03 Gestionar cuentas */
public class AccountRulesTest {

    @Test
    public void validAccount() {
        assertNull(AccountManager.validate("Nequi", Account.TYPE_BANK, "150000"));
        assertNull(AccountManager.validate("Billetera", Account.TYPE_CASH, ""));
    }

    @Test
    public void nameIsRequiredAndHasLimits() {
        assertNotNull(AccountManager.validate("", Account.TYPE_CASH, "0"));
        assertNotNull(AccountManager.validate("   ", Account.TYPE_CASH, "0"));
        assertNotNull(AccountManager.validate("A", Account.TYPE_CASH, "0"));
        assertNotNull(AccountManager.validate("1234567890123456789012345678901", Account.TYPE_CASH, "0"));
    }

    @Test
    public void typeMustBeValid() {
        assertNotNull(AccountManager.validate("Nequi", "OTRO", "0"));
        assertNotNull(AccountManager.validate("Nequi", null, "0"));
    }

    @Test
    public void initialValueMustBeANumber() {
        assertNotNull(AccountManager.validate("Nequi", Account.TYPE_BANK, "abc"));
        assertEquals(0, AccountManager.parseInitial(""));
        assertEquals(150000, AccountManager.parseInitial("150.000"));
    }

    @Test
    public void balanceOfCashOrBankAccount() {
        // 100.000 inicial + 50.000 ingresos - 30.000 gastos
        assertEquals(120000, AccountManager.balance(Account.TYPE_BANK, 100000, 50000, 30000));
        assertEquals(-10000, AccountManager.balance(Account.TYPE_CASH, 0, 0, 10000));
    }

    @Test
    public void debtOfCreditCard() {
        // Deuda 200.000 + 80.000 en compras - 100.000 pagados
        assertEquals(180000, AccountManager.balance(Account.TYPE_CARD, 200000, 100000, 80000));
    }

    @Test
    public void nameIsNormalized() {
        assertEquals("Cuenta ahorros", AccountManager.normalize("  Cuenta    ahorros "));
    }

    @Test
    public void moneyFormat() {
        assertEquals("$ 4.200.000", Money.format(4200000));
        assertEquals("-$ 50.000", Money.format(-50000));
    }
}
