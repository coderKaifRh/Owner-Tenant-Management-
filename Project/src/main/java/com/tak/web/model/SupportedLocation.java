package com.tak.web.model;

import jakarta.persistence.*;

@Entity
@Table(name = "supported_locations")
public class SupportedLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "city_name", nullable = false)
    private String cityName;

    @Column(name = "state_or_region")
    private String stateOrRegion;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    public SupportedLocation() {}

    public SupportedLocation(String cityName, String stateOrRegion, String country) {
        this.cityName = cityName;
        this.stateOrRegion = stateOrRegion;
        this.country = country;
        this.active = true;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getStateOrRegion() { return stateOrRegion; }
    public void setStateOrRegion(String stateOrRegion) { this.stateOrRegion = stateOrRegion; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public String getDisplayName() {
        if (stateOrRegion != null && !stateOrRegion.isBlank()) {
            return cityName + ", " + stateOrRegion;
        }
        return cityName;
    }
}
