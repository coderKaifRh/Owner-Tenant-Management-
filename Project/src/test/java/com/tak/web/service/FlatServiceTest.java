package com.tak.web.service;

import com.tak.web.model.Flat;
import com.tak.web.model.User;
import com.tak.web.repository.FlatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FlatServiceTest {

    @TempDir
    Path tempDir;

    private FlatRepository flatRepository;
    private FileStorageService fileStorageService;
    private FlatService flatService;

    private User owner;
    private User otherOwner;
    private User admin;

    @BeforeEach
    void setUp() {
        flatRepository = mock(FlatRepository.class);
        fileStorageService = new FileStorageService(tempDir.toString());
        flatService = new FlatService(flatRepository, fileStorageService);

        owner = new User("owner1", "hash", "Owner");
        owner.setUserId(10);

        otherOwner = new User("owner2", "hash", "Owner");
        otherOwner.setUserId(20);

        admin = new User("admin", "hash", "Admin");
        admin.setUserId(1);
    }

    @Test
    void toggleStatusForUser_rejectsNonOwner() {
        when(flatRepository.findByFlatIdAndOwnerId(100, 20)).thenReturn(Optional.empty());
        when(flatRepository.existsById(100)).thenReturn(true);

        assertThrows(AccessDeniedException.class, () -> flatService.toggleStatusForUser(100, otherOwner));
        verify(flatRepository, never()).save(any());
        verify(flatRepository, never()).findById(any());
    }

    @Test
    void toggleStatusForUser_throwsNotFoundWhenMissing() {
        when(flatRepository.findByFlatIdAndOwnerId(999, 10)).thenReturn(Optional.empty());
        when(flatRepository.existsById(999)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> flatService.toggleStatusForUser(999, owner));
    }

    @Test
    void toggleStatusForUser_allowsOwnerAndAdmin() {
        Flat flat = new Flat(10, "New York", 2500.0, 1000, 2, 2);
        flat.setFlatId(100);
        flat.setStatus("Available");

        when(flatRepository.findByFlatIdAndOwnerId(100, 10)).thenReturn(Optional.of(flat));
        when(flatRepository.findById(100)).thenReturn(Optional.of(flat));
        when(flatRepository.save(any(Flat.class))).thenAnswer(inv -> inv.getArgument(0));

        Flat toggled = flatService.toggleStatusForUser(100, owner);
        assertEquals("Rented", toggled.getStatus());

        Flat toggledByAdmin = flatService.toggleStatusForUser(100, admin);
        assertEquals("Available", toggledByAdmin.getStatus());
    }

    @Test
    void deleteFlat_rejectsNonOwner() {
        when(flatRepository.findByFlatIdAndOwnerId(55, 20)).thenReturn(Optional.empty());
        when(flatRepository.existsById(55)).thenReturn(true);

        assertThrows(AccessDeniedException.class, () -> flatService.deleteFlat(55, 20, false));
        verify(flatRepository, never()).deleteByFlatIdAndOwnerId(any(), any());
        verify(flatRepository, never()).delete(any());
    }

    @Test
    void deleteFlat_usesScopedRepositoryDeleteForOwner() {
        Flat flat = new Flat(10, "London", 3000.0, 1100, 2, 2);
        flat.setFlatId(55);
        when(flatRepository.findByFlatIdAndOwnerId(55, 10)).thenReturn(Optional.of(flat));
        when(flatRepository.deleteByFlatIdAndOwnerId(55, 10)).thenReturn(1L);

        assertTrue(flatService.deleteFlat(55, 10, false));
        verify(flatRepository).deleteByFlatIdAndOwnerId(55, 10);
        verify(flatRepository).flush();
    }

    @Test
    void searchFlats_paginatedHydratesWithEntityGraphPreservingOrder() {
        Pageable pageable = PageRequest.of(0, 2);
        Flat f1 = new Flat(10, "Austin", 2200.0, 950, 2, 2);
        f1.setFlatId(11);
        Flat f2 = new Flat(10, "Austin", 1800.0, 850, 1, 1);
        f2.setFlatId(7);

        when(flatRepository.searchFlatIds("Austin", 3000.0, 800, pageable))
                .thenReturn(new PageImpl<>(List.of(7, 11), pageable, 5));
        // Unordered return from IN-clause hydrated graph query; service must restore ID order [7, 11]
        when(flatRepository.findWithImagesAndOwnerByFlatIdIn(List.of(7, 11)))
                .thenReturn(List.of(f1, f2));

        Page<Flat> result = flatService.searchFlats("Austin", 3000.0, 800, pageable);
        assertEquals(5, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals(7, result.getContent().get(0).getFlatId());
        assertEquals(11, result.getContent().get(1).getFlatId());
    }

    @Test
    void createListingForOwner_validatesAndSetsPendingStatus() throws IOException {
        when(flatRepository.save(any(Flat.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(IllegalArgumentException.class, () ->
                flatService.createListingForOwner("Loft", "NY", -100.0, 800, 1, 1, "USD", "sqft", "", null, owner));

        Flat saved = flatService.createListingForOwner("Skyline Suite", "New York", 3500.0, 1200, 2, 2, "USD", "sqft", "Desc", null, owner);
        assertEquals("PENDING_APPROVAL", saved.getApprovalStatus());
        assertEquals(10, saved.getOwnerId());
    }
}
