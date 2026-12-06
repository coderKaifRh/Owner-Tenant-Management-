package com.tak.web.service;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import org.springframework.stereotype.Service;

@Service
public class PhoneValidatorService {

    private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();

    /**
     * Validates an international phone number (supports E.164 with international dial code, e.g. +1, +44, +880, etc.)
     */
    public boolean isValid(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }

        String cleaned = phone.trim();
        if (!cleaned.startsWith("+")) {
            cleaned = "+" + cleaned;
        }

        try {
            PhoneNumber number = phoneUtil.parse(cleaned, "");
            return phoneUtil.isValidNumber(number);
        } catch (NumberParseException e) {
            // Fallback regex for standard international format if parsing encounters unknown region
            return cleaned.matches("^\\+[1-9]\\d{6,14}$");
        }
    }

    public String formatE164(String phone) {
        if (phone == null) return null;
        String cleaned = phone.trim();
        if (!cleaned.startsWith("+")) {
            cleaned = "+" + cleaned;
        }
        try {
            PhoneNumber number = phoneUtil.parse(cleaned, "");
            return phoneUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.E164);
        } catch (Exception e) {
            return cleaned;
        }
    }
}
