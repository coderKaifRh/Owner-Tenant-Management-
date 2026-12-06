package com.tak.web.service;

import com.tak.web.model.AgencySettings;
import com.tak.web.model.SupportedLocation;
import com.tak.web.repository.SupportedLocationRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationService {

    private final SupportedLocationRepository locationRepository;
    private final AgencySettingsService settingsService;

    public LocationService(SupportedLocationRepository locationRepository, AgencySettingsService settingsService) {
        this.locationRepository = locationRepository;
        this.settingsService = settingsService;
    }

    @PostConstruct
    public void initDefaultLocations() {
        if (locationRepository.count() == 0) {
            AgencySettings settings = settingsService.getSettings();
            initializeCountryPreset(settings.getCountry() != null ? settings.getCountry() : "United States");
        }
    }

    public List<SupportedLocation> getAllLocations() {
        return locationRepository.findAll();
    }

    public List<SupportedLocation> getActiveLocations() {
        return locationRepository.findByActiveTrueOrderByCityNameAsc();
    }

    public SupportedLocation addLocation(String cityName, String stateOrRegion, String country) {
        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException("City name cannot be blank!");
        }
        SupportedLocation loc = new SupportedLocation(cityName.trim(),
                stateOrRegion != null ? stateOrRegion.trim() : "",
                country != null ? country.trim() : "Global");
        return locationRepository.save(loc);
    }

    public void toggleLocationActive(Integer id) {
        locationRepository.findById(id).ifPresent(loc -> {
            loc.setActive(!loc.getActive());
            locationRepository.save(loc);
        });
    }

    public void deleteLocation(Integer id) {
        locationRepository.deleteById(id);
    }

    /**
     * Initializes a standard preset for any client's country:
     * sets currency, symbol, area unit, realistic transport fares, and major cities.
     */
    public void initializeCountryPreset(String country) {
        if (country == null || country.isBlank()) return;

        AgencySettings settings = settingsService.getSettings();
        settings.setCountry(country);

        List<SupportedLocation> cities = new ArrayList<>();

        switch (country.trim()) {
            case "United Arab Emirates":
                settings.setDefaultCurrency("AED");
                settings.setCurrencySymbol("AED");
                settings.setAreaUnit("sqft");
                settings.setTransportBaseSmall(200.0);
                settings.setTransportBaseMedium(400.0);
                settings.setTransportBaseLarge(750.0);
                settings.setTransportWorkerRate(100.0);
                settings.setTransportPerKmRate(5.0);
                cities.add(new SupportedLocation("Dubai", "Dubai Marina & Downtown", country));
                cities.add(new SupportedLocation("Abu Dhabi", "Al Reem & Corniche", country));
                cities.add(new SupportedLocation("Sharjah", "Al Majaz & Al Nahda", country));
                cities.add(new SupportedLocation("Ajman", "Downtown", country));
                cities.add(new SupportedLocation("Ras Al Khaimah", "Al Hamra", country));
                break;

            case "United Kingdom":
                settings.setDefaultCurrency("GBP");
                settings.setCurrencySymbol("£");
                settings.setAreaUnit("sqft");
                settings.setTransportBaseSmall(45.0);
                settings.setTransportBaseMedium(85.0);
                settings.setTransportBaseLarge(150.0);
                settings.setTransportWorkerRate(20.0);
                settings.setTransportPerKmRate(1.8);
                cities.add(new SupportedLocation("London", "Greater London", country));
                cities.add(new SupportedLocation("Manchester", "Greater Manchester", country));
                cities.add(new SupportedLocation("Birmingham", "West Midlands", country));
                cities.add(new SupportedLocation("Edinburgh", "Scotland", country));
                cities.add(new SupportedLocation("Glasgow", "Scotland", country));
                cities.add(new SupportedLocation("Leeds", "Yorkshire", country));
                cities.add(new SupportedLocation("Bristol", "South West", country));
                break;

            case "Canada":
                settings.setDefaultCurrency("CAD");
                settings.setCurrencySymbol("C$");
                settings.setAreaUnit("sqft");
                settings.setTransportBaseSmall(65.0);
                settings.setTransportBaseMedium(120.0);
                settings.setTransportBaseLarge(220.0);
                settings.setTransportWorkerRate(30.0);
                settings.setTransportPerKmRate(2.5);
                cities.add(new SupportedLocation("Toronto", "Ontario (GTA)", country));
                cities.add(new SupportedLocation("Vancouver", "British Columbia", country));
                cities.add(new SupportedLocation("Montreal", "Quebec", country));
                cities.add(new SupportedLocation("Calgary", "Alberta", country));
                cities.add(new SupportedLocation("Ottawa", "Ontario", country));
                break;

            case "Australia":
                settings.setDefaultCurrency("AUD");
                settings.setCurrencySymbol("A$");
                settings.setAreaUnit("sqm");
                settings.setTransportBaseSmall(70.0);
                settings.setTransportBaseMedium(130.0);
                settings.setTransportBaseLarge(240.0);
                settings.setTransportWorkerRate(35.0);
                settings.setTransportPerKmRate(2.8);
                cities.add(new SupportedLocation("Sydney", "NSW", country));
                cities.add(new SupportedLocation("Melbourne", "VIC", country));
                cities.add(new SupportedLocation("Brisbane", "QLD", country));
                cities.add(new SupportedLocation("Perth", "WA", country));
                cities.add(new SupportedLocation("Adelaide", "SA", country));
                break;

            case "Germany":
                settings.setDefaultCurrency("EUR");
                settings.setCurrencySymbol("€");
                settings.setAreaUnit("sqm");
                settings.setTransportBaseSmall(50.0);
                settings.setTransportBaseMedium(95.0);
                settings.setTransportBaseLarge(175.0);
                settings.setTransportWorkerRate(25.0);
                settings.setTransportPerKmRate(2.0);
                cities.add(new SupportedLocation("Berlin", "Berlin City", country));
                cities.add(new SupportedLocation("Munich", "Bavaria", country));
                cities.add(new SupportedLocation("Frankfurt", "Hesse", country));
                cities.add(new SupportedLocation("Hamburg", "Hamburg", country));
                cities.add(new SupportedLocation("Cologne", "North Rhine-Westphalia", country));
                break;

            case "Saudi Arabia":
                settings.setDefaultCurrency("SAR");
                settings.setCurrencySymbol("SAR");
                settings.setAreaUnit("sqm");
                settings.setTransportBaseSmall(200.0);
                settings.setTransportBaseMedium(400.0);
                settings.setTransportBaseLarge(750.0);
                settings.setTransportWorkerRate(100.0);
                settings.setTransportPerKmRate(5.0);
                cities.add(new SupportedLocation("Riyadh", "Central Province", country));
                cities.add(new SupportedLocation("Jeddah", "Makkah Province", country));
                cities.add(new SupportedLocation("Dammam", "Eastern Province", country));
                cities.add(new SupportedLocation("Khobar", "Eastern Province", country));
                break;

            case "Singapore":
                settings.setDefaultCurrency("SGD");
                settings.setCurrencySymbol("S$");
                settings.setAreaUnit("sqft");
                settings.setTransportBaseSmall(60.0);
                settings.setTransportBaseMedium(110.0);
                settings.setTransportBaseLarge(200.0);
                settings.setTransportWorkerRate(30.0);
                settings.setTransportPerKmRate(2.5);
                cities.add(new SupportedLocation("Central Area", "Downtown Core", country));
                cities.add(new SupportedLocation("Jurong East", "West Region", country));
                cities.add(new SupportedLocation("Woodlands", "North Region", country));
                cities.add(new SupportedLocation("Tampines", "East Region", country));
                break;

            case "India":
                settings.setDefaultCurrency("INR");
                settings.setCurrencySymbol("₹");
                settings.setAreaUnit("sqft");
                settings.setTransportBaseSmall(1500.0);
                settings.setTransportBaseMedium(2800.0);
                settings.setTransportBaseLarge(4500.0);
                settings.setTransportWorkerRate(600.0);
                settings.setTransportPerKmRate(30.0);
                cities.add(new SupportedLocation("Mumbai", "Maharashtra", country));
                cities.add(new SupportedLocation("Delhi NCR", "Delhi", country));
                cities.add(new SupportedLocation("Bengaluru", "Karnataka", country));
                cities.add(new SupportedLocation("Hyderabad", "Telangana", country));
                cities.add(new SupportedLocation("Chennai", "Tamil Nadu", country));
                cities.add(new SupportedLocation("Pune", "Maharashtra", country));
                break;

            case "Bangladesh":
                settings.setDefaultCurrency("BDT");
                settings.setCurrencySymbol("৳");
                settings.setAreaUnit("sqft");
                settings.setTransportBaseSmall(2000.0);
                settings.setTransportBaseMedium(3500.0);
                settings.setTransportBaseLarge(5000.0);
                settings.setTransportWorkerRate(800.0);
                settings.setTransportPerKmRate(50.0);
                cities.add(new SupportedLocation("Dhaka", "Gulshan & Dhanmondi", country));
                cities.add(new SupportedLocation("Chittagong", "Nasirabad & Agrabad", country));
                cities.add(new SupportedLocation("Sylhet", "Zindabazar & Shahjalal Upashahar", country));
                cities.add(new SupportedLocation("Rajshahi", "Shaheb Bazar", country));
                cities.add(new SupportedLocation("Khulna", "Sonadanga", country));
                break;

            case "United States":
            default:
                settings.setDefaultCurrency("USD");
                settings.setCurrencySymbol("$");
                settings.setAreaUnit("sqft");
                settings.setTransportBaseSmall(50.0);
                settings.setTransportBaseMedium(100.0);
                settings.setTransportBaseLarge(180.0);
                settings.setTransportWorkerRate(25.0);
                settings.setTransportPerKmRate(2.0);
                cities.add(new SupportedLocation("New York", "NY", "United States"));
                cities.add(new SupportedLocation("Los Angeles", "CA", "United States"));
                cities.add(new SupportedLocation("Chicago", "IL", "United States"));
                cities.add(new SupportedLocation("Houston", "TX", "United States"));
                cities.add(new SupportedLocation("Miami", "FL", "United States"));
                cities.add(new SupportedLocation("Seattle", "WA", "United States"));
                cities.add(new SupportedLocation("Austin", "TX", "United States"));
                cities.add(new SupportedLocation("San Francisco", "CA", "United States"));
                break;
        }

        settingsService.save(settings);

        // Replace or populate locations
        locationRepository.deleteAll();
        locationRepository.saveAll(cities);
    }
}
