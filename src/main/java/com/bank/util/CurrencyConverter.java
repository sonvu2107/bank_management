package com.bank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.bank.model.Currency;

public class CurrencyConverter {
    
    /**
     * Convert amount from one currency to another
     * @param amount Amount to convert
     * @param fromCurrency Source currency
     * @param toCurrency Target currency
     * @return Converted amount in target currency
     */
    public static BigDecimal convert(BigDecimal amount, Currency fromCurrency, Currency toCurrency) {
        if (fromCurrency == toCurrency) {
            return amount;
        }
        
        // Convert to VND first, then to target currency
        BigDecimal amountInVND = convertToVND(amount, fromCurrency);
        return convertFromVND(amountInVND, toCurrency);
    }
    
    /**
     * Convert any currency to VND
     */
    public static BigDecimal convertToVND(BigDecimal amount, Currency currency) {
        if (currency == Currency.VND) {
            return amount;
        }
        return amount.multiply(BigDecimal.valueOf(currency.getExchangeRateToVND()))
                     .setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Convert from VND to target currency
     */
    public static BigDecimal convertFromVND(BigDecimal amountInVND, Currency toCurrency) {
        if (toCurrency == Currency.VND) {
            return amountInVND;
        }
        return amountInVND.divide(BigDecimal.valueOf(toCurrency.getExchangeRateToVND()), 2, RoundingMode.HALF_UP);
    }
    
    /**
     * Get exchange rate from one currency to another
     */
    public static BigDecimal getExchangeRate(Currency fromCurrency, Currency toCurrency) {
        if (fromCurrency == toCurrency) {
            return BigDecimal.ONE;
        }
        // Rate = (toCurrency.rate / fromCurrency.rate)
        return BigDecimal.valueOf(toCurrency.getExchangeRateToVND())
                         .divide(BigDecimal.valueOf(fromCurrency.getExchangeRateToVND()), 4, RoundingMode.HALF_UP);
    }
    
    /**
     * Format currency amount with currency symbol
     */
    public static String format(BigDecimal amount, Currency currency) {
        String symbol = getCurrencySymbol(currency);
        return symbol + " " + amount.setScale(2, RoundingMode.HALF_UP).toString();
    }
    
    private static String getCurrencySymbol(Currency currency) {
        switch (currency) {
            case VND:
                return "₫";
            case USD:
                return "$";
            case EUR:
                return "€";
            default:
                return "";
        }
    }
}

