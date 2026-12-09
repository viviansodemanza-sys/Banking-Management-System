package com.BankingApp.BankingManagementSystem.dtos;

import java.math.BigDecimal;

public class TransactionRequest {
    private String reference;
    private String type;
    private BigDecimal amount;
    private String description;
    private int accountId;

    public TransactionRequest(){}

    public TransactionRequest(String reference,
                              String type,
                              BigDecimal amount,
                              String description,
                              int accountId) {
        this.reference = reference;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.accountId = accountId;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }
}
