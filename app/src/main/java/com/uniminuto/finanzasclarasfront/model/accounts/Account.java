package com.uniminuto.finanzasclarasfront.model.accounts;

import androidx.annotation.NonNull;

public class Account {

    public static final String TYPE_CASH = "EFECTIVO";
    public static final String TYPE_BANK = "BANCO";
    public static final String TYPE_CARD = "TARJETA";

    private long id;
    private String name;
    private String type;
    /** Saldo inicial (efectivo/banco) o deuda inicial (tarjeta), en pesos */
    private long initialBalance;
    private boolean active = true;
    private long createdAt;

    /** Calculado con los movimientos; no se guarda en la tabla */
    private long balance;

    public Account() { }

    public Account(String name, String type, long initialBalance) {
        this.name = name;
        this.type = type;
        this.initialBalance = initialBalance;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public long getInitialBalance() { return initialBalance; }
    public void setInitialBalance(long initialBalance) { this.initialBalance = initialBalance; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getBalance() { return balance; }
    public void setBalance(long balance) { this.balance = balance; }

    public boolean isCard() { return TYPE_CARD.equals(type); }

    @NonNull
    @Override
    public String toString() { return name; }
}
