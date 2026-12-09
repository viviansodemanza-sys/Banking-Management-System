package com.BankingApp.BankingManagementSystem.models;

import java.math.BigDecimal;

public class SavingsAccount extends Account {

    private BigDecimal interestRate;

    public SavingsAccount(String accountType, BigDecimal balance, BigDecimal interestRate) {
        super(accountType, balance);
        this.interestRate = interestRate;
    }

    public BigDecimal getInterestRate() {
        return this.interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

}
