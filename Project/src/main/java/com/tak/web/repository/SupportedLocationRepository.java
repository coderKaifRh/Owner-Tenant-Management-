package com.tak.web.repository;

import com.tak.web.model.SupportedLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupportedLocationRepository extends JpaRepository<SupportedLocation, Integer> {
    List<SupportedLocation> findByActiveTrueOrderByCityNameAsc();
    List<SupportedLocation> findByCountryAndActiveTrueOrderByCityNameAsc(String country);
    Optional<SupportedLocation> findByCityNameIgnoreCase(String cityName);
}
