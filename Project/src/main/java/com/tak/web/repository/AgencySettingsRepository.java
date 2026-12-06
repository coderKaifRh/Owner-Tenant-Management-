package com.tak.web.repository;

import com.tak.web.model.AgencySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgencySettingsRepository extends JpaRepository<AgencySettings, Integer> {
}
