package com.smartparking.app.data.dto;

public class TopUpIn {
    private final double amount;

    public TopUpIn(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }
}
