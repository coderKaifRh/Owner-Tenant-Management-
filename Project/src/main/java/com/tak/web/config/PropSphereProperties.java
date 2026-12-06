package com.tak.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Externalized configuration properties for PropSphere bound from application.properties and environment variables.
 */
@Configuration
@ConfigurationProperties(prefix = "propsphere")
public class PropSphereProperties {

    private Admin admin = new Admin();
    private String defaultCountry = "United States";
    private String defaultCurrency = "USD";
    private boolean autoLaunchEnabled = true;

    public static class Admin {
        private String username = "admin";
        private String password = "";
        private String email = "admin@propsphere.com";
        private String phone = "+12025550199";

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public Admin getAdmin() { return admin; }
    public void setAdmin(Admin admin) { this.admin = admin; }

    public String getDefaultCountry() { return defaultCountry; }
    public void setDefaultCountry(String defaultCountry) { this.defaultCountry = defaultCountry; }

    public String getDefaultCurrency() { return defaultCurrency; }
    public void setDefaultCurrency(String defaultCurrency) { this.defaultCurrency = defaultCurrency; }

    public boolean isAutoLaunchEnabled() { return autoLaunchEnabled; }
    public void setAutoLaunchEnabled(boolean autoLaunchEnabled) { this.autoLaunchEnabled = autoLaunchEnabled; }
}
