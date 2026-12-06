package com.tak.web.config;

import com.tak.web.controller.AdminController;
import com.tak.web.controller.AuthController;
import com.tak.web.controller.OwnerController;
import com.tak.web.controller.TenantController;
import com.tak.web.model.AgencySettings;
import com.tak.web.model.User;
import com.tak.web.repository.LeaseAgreementRepository;
import com.tak.web.repository.MaintenanceTicketRepository;
import com.tak.web.repository.UserRepository;
import com.tak.web.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitWebConfig(classes = {SecurityConfig.class, SecurityAccessControlTest.TestWebConfig.class})
class SecurityAccessControlTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        reset(userRepository);
        when(userRepository.findByUsername(any())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void unauthenticatedRequests_redirectToLogin() throws Exception {
        for (String path : List.of("/admin/dashboard", "/owner/dashboard", "/tenant/search", "/lease/1", "/transport")) {
            mockMvc.perform(get(path))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void publicEntryPages_arePermitted() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/signup")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "tenant1", roles = "TENANT")
    void tenantRole_receives403OnAdminAndOwnerRoutes() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/admin/flat/1/approve").with(csrf()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/owner/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "owner1", roles = "OWNER")
    void ownerRole_receives403OnAdminAndTenantRoutes() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/tenant/search"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "tenant1", roles = "TENANT")
    void logout_requiresPostAndCsrf() throws Exception {
        mockMvc.perform(get("/logout"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/logout"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }

    @Test
    void signup_rejectsAdminRoleAndNeverPersistsPrivilegedUser() throws Exception {
        mockMvc.perform(post("/signup")
                        .with(csrf())
                        .param("username", "attacker")
                        .param("password", "StrongPass#2026")
                        .param("role", "Admin")
                        .param("phone", "+12025550199"))
                .andExpect(status().isOk())
                .andExpect(view().name("signup"))
                .andExpect(model().attributeExists("error"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_allowsTenantRoleAndRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/signup")
                        .with(csrf())
                        .param("username", "valid_tenant")
                        .param("password", "StrongPass#2026")
                        .param("role", "Tenant")
                        .param("phone", "+12025550142"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Configuration
    @EnableWebMvc
    static class TestWebConfig {

        @Bean
        ViewResolver viewResolver() {
            InternalResourceViewResolver resolver = new InternalResourceViewResolver();
            resolver.setPrefix("/templates/");
            resolver.setSuffix(".html");
            return resolver;
        }

        @Bean
        MessageSource messageSource() {
            ResourceBundleMessageSource source = new ResourceBundleMessageSource();
            source.setBasename("messages");
            source.setDefaultEncoding("UTF-8");
            return source;
        }

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        PhoneValidatorService phoneValidatorService() {
            return new PhoneValidatorService();
        }

        @Bean
        LoginAttemptService loginAttemptService() {
            return new LoginAttemptService();
        }

        @Bean
        UserService userService(UserRepository userRepository,
                                PhoneValidatorService phoneValidatorService,
                                PasswordEncoder passwordEncoder,
                                LoginAttemptService loginAttemptService) {
            return new UserService(userRepository, phoneValidatorService, passwordEncoder, loginAttemptService);
        }

        @Bean
        FlatService flatService() {
            FlatService mock = mock(FlatService.class);
            when(mock.getAllFlatsWithDetails()).thenReturn(List.of());
            when(mock.getAllFlats(any())).thenReturn(Page.empty());
            when(mock.getFlatsByOwner(any(), any())).thenReturn(Page.empty());
            when(mock.searchFlats(any(), any(), any(), any())).thenReturn(Page.empty());
            return mock;
        }

        @Bean
        AgencySettingsService agencySettingsService() {
            AgencySettingsService mock = mock(AgencySettingsService.class);
            when(mock.getSettings()).thenReturn(new AgencySettings());
            return mock;
        }

        @Bean
        CurrencyService currencyService() {
            return new CurrencyService();
        }

        @Bean
        MaintenanceTicketRepository maintenanceTicketRepository() {
            return mock(MaintenanceTicketRepository.class);
        }

        @Bean
        LeaseAgreementRepository leaseAgreementRepository() {
            return mock(LeaseAgreementRepository.class);
        }

        @Bean
        LocationService locationService() {
            return mock(LocationService.class);
        }

        @Bean
        TransportService transportService() {
            return mock(TransportService.class);
        }

        @Bean
        AuthController authController(UserService userService, MessageSource messageSource) {
            return new AuthController(userService, messageSource);
        }

        @Bean
        AdminController adminController(UserService userService,
                                        FlatService flatService,
                                        AgencySettingsService agencySettingsService,
                                        CurrencyService currencyService,
                                        MaintenanceTicketRepository maintenanceTicketRepository,
                                        LocationService locationService,
                                        TransportService transportService) {
            return new AdminController(userService, flatService, agencySettingsService, currencyService,
                    maintenanceTicketRepository, locationService, transportService);
        }

        @Bean
        OwnerController ownerController(FlatService flatService,
                                        CurrencyService currencyService,
                                        MaintenanceTicketRepository maintenanceTicketRepository,
                                        LocationService locationService,
                                        AgencySettingsService agencySettingsService,
                                        UserService userService) {
            return new OwnerController(flatService, currencyService, maintenanceTicketRepository,
                    locationService, agencySettingsService, userService);
        }

        @Bean
        TenantController tenantController(FlatService flatService,
                                          CurrencyService currencyService,
                                          MaintenanceTicketRepository maintenanceTicketRepository,
                                          LeaseAgreementRepository leaseAgreementRepository,
                                          LocationService locationService,
                                          AgencySettingsService agencySettingsService,
                                          UserService userService) {
            return new TenantController(flatService, currencyService, maintenanceTicketRepository,
                    leaseAgreementRepository, locationService, agencySettingsService, userService);
        }
    }
}
