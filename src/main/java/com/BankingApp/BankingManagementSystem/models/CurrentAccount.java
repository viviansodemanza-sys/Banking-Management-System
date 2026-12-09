package com.BankingApp.BankingManagementSystem.models;

import java.math.BigDecimal;

public class CurrentAccount extends Account {
    private BigDecimal overdraftLimit;

    public CurrentAccount(String accountType, BigDecimal balance, BigDecimal overdraftLimit) {
        super(accountType, balance);
        this.overdraftLimit = overdraftLimit;
    }

    public BigDecimal getOverdraftLimit() {
        return this.overdraftLimit;
    }

    public void setOverdraftLimit(BigDecimal overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }

}
