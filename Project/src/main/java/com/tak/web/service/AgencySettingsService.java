package com.tak.web.service;

import com.tak.web.model.AgencySettings;
import com.tak.web.repository.AgencySettingsRepository;
import org.springframework.stereotype.Service;

@Service
public class AgencySettingsService {

    private final AgencySettingsRepository settingsRepository;

    public AgencySettingsService(AgencySettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    public AgencySettings getSettings() {
        return settingsRepository.findAll().stream().findFirst().orElseGet(() -> {
            AgencySettings defaults = new AgencySettings();
            return settingsRepository.save(defaults);
        });
    }

    public AgencySettings save(AgencySettings settings) {
        return settingsRepository.save(settings);
    }

    public AgencySettings updateSettings(String name, String country, Double commission, String currency, String symbol, String areaUnit, String email) {
        AgencySettings settings = getSettings();
        if (name != null && !name.isBlank()) settings.setAgencyName(name);
        if (country != null && !country.isBlank()) settings.setCountry(country);
        if (commission != null) settings.setCommissionPercentage(commission);
        if (currency != null && !currency.isBlank()) settings.setDefaultCurrency(currency);
        if (symbol != null && !symbol.isBlank()) settings.setCurrencySymbol(symbol);
        if (areaUnit != null && !areaUnit.isBlank()) settings.setAreaUnit(areaUnit);
        if (email != null && !email.isBlank()) settings.setSupportEmail(email);
        return settingsRepository.save(settings);
    }

    public AgencySettings updateTransportRates(Double baseSmall, Double baseMedium, Double baseLarge, Double workerRate, Double perKmRate, Double commission) {
        AgencySettings settings = getSettings();
        if (baseSmall != null) settings.setTransportBaseSmall(baseSmall);
        if (baseMedium != null) settings.setTransportBaseMedium(baseMedium);
        if (baseLarge != null) settings.setTransportBaseLarge(baseLarge);
        if (workerRate != null) settings.setTransportWorkerRate(workerRate);
        if (perKmRate != null) settings.setTransportPerKmRate(perKmRate);
        if (commission != null) settings.setTransportCommissionPercentage(commission);
        return settingsRepository.save(settings);
    }
}
