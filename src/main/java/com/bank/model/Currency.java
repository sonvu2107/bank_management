package com.bank.model;

public enum Currency {
    VND("Vietnamese Dong", 1.0),
    USD("US Dollar", 24500.0),
    EUR("Euro", 26500.0);

    private final String name;
    private final double exchangeRateToVND; // Exchange rate to VND

    Currency(String name, double exchangeRateToVND) {
        this.name = name;
        this.exchangeRateToVND = exchangeRateToVND;
    }

    public String getName() {
        return name;
    }

    public double getExchangeRateToVND() {
        return exchangeRateToVND;
    }

    public static Currency fromString(String currency) {
        for (Currency c : Currency.values()) {
            if (c.name().equalsIgnoreCase(currency)) {
                return c;
            }
        }
        return VND; // Default to VND
    }
}

