package com.tak.web.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agency_settings")
public class AgencySettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "agency_name")
    private String agencyName = "PropSphere Global";

    @Column(name = "country")
    private String country = "United States";

    @Column(name = "commission_percentage")
    private Double commissionPercentage = 5.0;

    @Column(name = "default_currency")
    private String defaultCurrency = "USD";

    @Column(name = "currency_symbol")
    private String currencySymbol = "$";

    @Column(name = "area_unit")
    private String areaUnit = "sqft"; // "sqft" or "sqm"

    @Column(name = "support_email")
    private String supportEmail = "support@propsphere.com";

    // Transport Service Configuration (Admin manageable)
    @Column(name = "transport_base_small")
    private Double transportBaseSmall = 50.0;

    @Column(name = "transport_base_medium")
    private Double transportBaseMedium = 100.0;

    @Column(name = "transport_base_large")
    private Double transportBaseLarge = 180.0;

    @Column(name = "transport_worker_rate")
    private Double transportWorkerRate = 25.0;

    @Column(name = "transport_per_km_rate")
    private Double transportPerKmRate = 2.0;

    @Column(name = "transport_commission_percentage")
    private Double transportCommissionPercentage = 10.0;

    public AgencySettings() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getAgencyName() { return agencyName; }
    public void setAgencyName(String agencyName) { this.agencyName = agencyName; }

    public String getCountry() { return country != null ? country : "United States"; }
    public void setCountry(String country) { this.country = country; }

    public Double getCommissionPercentage() { return commissionPercentage; }
    public void setCommissionPercentage(Double commissionPercentage) { this.commissionPercentage = commissionPercentage; }

    public String getDefaultCurrency() { return defaultCurrency; }
    public void setDefaultCurrency(String defaultCurrency) { this.defaultCurrency = defaultCurrency; }

    public String getCurrencySymbol() { return currencySymbol; }
    public void setCurrencySymbol(String currencySymbol) { this.currencySymbol = currencySymbol; }

    public String getAreaUnit() { return areaUnit != null ? areaUnit : "sqft"; }
    public void setAreaUnit(String areaUnit) { this.areaUnit = areaUnit; }

    public String getSupportEmail() { return supportEmail; }
    public void setSupportEmail(String supportEmail) { this.supportEmail = supportEmail; }

    public Double getTransportBaseSmall() { return transportBaseSmall != null ? transportBaseSmall : 50.0; }
    public void setTransportBaseSmall(Double transportBaseSmall) { this.transportBaseSmall = transportBaseSmall; }

    public Double getTransportBaseMedium() { return transportBaseMedium != null ? transportBaseMedium : 100.0; }
    public void setTransportBaseMedium(Double transportBaseMedium) { this.transportBaseMedium = transportBaseMedium; }

    public Double getTransportBaseLarge() { return transportBaseLarge != null ? transportBaseLarge : 180.0; }
    public void setTransportBaseLarge(Double transportBaseLarge) { this.transportBaseLarge = transportBaseLarge; }

    public Double getTransportWorkerRate() { return transportWorkerRate != null ? transportWorkerRate : 25.0; }
    public void setTransportWorkerRate(Double transportWorkerRate) { this.transportWorkerRate = transportWorkerRate; }

    public Double getTransportPerKmRate() { return transportPerKmRate != null ? transportPerKmRate : 2.0; }
    public void setTransportPerKmRate(Double transportPerKmRate) { this.transportPerKmRate = transportPerKmRate; }

    public Double getTransportCommissionPercentage() { return transportCommissionPercentage != null ? transportCommissionPercentage : 10.0; }
    public void setTransportCommissionPercentage(Double transportCommissionPercentage) { this.transportCommissionPercentage = transportCommissionPercentage; }

    public Double getBaseFareForTruck(String truckSize) {
        if ("Large".equalsIgnoreCase(truckSize)) return getTransportBaseLarge();
        if ("Medium".equalsIgnoreCase(truckSize)) return getTransportBaseMedium();
        return getTransportBaseSmall();
    }
}
