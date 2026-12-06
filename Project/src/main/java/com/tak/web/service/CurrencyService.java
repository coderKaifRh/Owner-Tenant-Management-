package com.tak.web.service;

import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class CurrencyService {

    private static final Map<String, String> SYMBOLS = Map.of(
            "USD", "$",
            "EUR", "€",
            "GBP", "£",
            "AED", "AED ",
            "BDT", "৳",
            "CAD", "CA$",
            "AUD", "A$",
            "INR", "₹",
            "SGD", "S$"
    );

    public String getSymbol(String currencyCode) {
        if (currencyCode == null) return "$";
        return SYMBOLS.getOrDefault(currencyCode.toUpperCase(), "$");
    }

    public String format(Double amount, String currencyCode) {
        if (amount == null) return getSymbol(currencyCode) + "0.00";
        DecimalFormat df = new DecimalFormat("#,##0.00");
        return getSymbol(currencyCode) + df.format(amount);
    }

    public List<String> getSupportedCurrencies() {
        return Arrays.asList("USD", "EUR", "GBP", "AED", "BDT", "CAD", "AUD", "INR", "SGD");
    }
}
