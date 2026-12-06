package com.tak.web.service;

import com.tak.web.model.Flat;
import com.tak.web.model.FlatImage;
import com.tak.web.model.User;
import com.tak.web.repository.FlatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FlatService {

    private final FlatRepository flatRepository;
    private final FileStorageService fileStorageService;

    @Autowired
    public FlatService(FlatRepository flatRepository, FileStorageService fileStorageService) {
        this.flatRepository = flatRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Flat saveFlat(Flat flat) {
        return flatRepository.save(flat);
    }

    @Transactional(readOnly = true)
    public List<Flat> getFlatsByOwner(Integer ownerId) {
        return flatRepository.findByOwnerId(ownerId);
    }

    @Transactional(readOnly = true)
    public Page<Flat> getFlatsByOwner(Integer ownerId, Pageable pageable) {
        return hydratePage(flatRepository.findFlatIdsByOwnerId(ownerId, pageable), pageable);
    }

    @Transactional(readOnly = true)
    public List<Flat> searchFlats(String location, Double maxRent, Integer minSize) {
        return flatRepository.searchFlats(location, maxRent, minSize);
    }

    @Transactional(readOnly = true)
    public Page<Flat> searchFlats(String location, Double maxRent, Integer minSize, Pageable pageable) {
        return hydratePage(flatRepository.searchFlatIds(location, maxRent, minSize, pageable), pageable);
    }

    @Transactional(readOnly = true)
    public List<Flat> getAllFlatsWithDetails() {
        return flatRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public Page<Flat> getAllFlats(Pageable pageable) {
        return hydratePage(flatRepository.findAllFlatIds(pageable), pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Flat> getFlatById(Integer id) {
        return flatRepository.findDetailedByFlatId(id);
    }

    private Page<Flat> hydratePage(Page<Integer> idPage, Pageable pageable) {
        if (idPage == null || idPage.isEmpty()) {
            return Page.empty(pageable);
        }
        List<Integer> orderedIds = idPage.getContent();
        Map<Integer, Flat> byId = flatRepository.findWithImagesAndOwnerByFlatIdIn(orderedIds).stream()
                .collect(Collectors.toMap(Flat::getFlatId, Function.identity(), (a, b) -> a));
        List<Flat> orderedFlats = orderedIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
        return new PageImpl<>(orderedFlats, pageable, idPage.getTotalElements());
    }

    private Flat requireScopedFlat(Integer flatId, Integer userId, boolean isAdmin) {
        if (isAdmin) {
            return flatRepository.findById(flatId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
        }
        if (userId == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        return flatRepository.findByFlatIdAndOwnerId(flatId, userId)
                .orElseThrow(() -> flatRepository.existsById(flatId)
                        ? new AccessDeniedException("Unauthorized: You do not own this property.")
                        : new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
    }

    @Transactional
    public Flat createListingForOwner(String title,
                                      String location,
                                      Double rent,
                                      Integer size,
                                      Integer bedroom,
                                      Integer washroom,
                                      String currency,
                                      String areaUnit,
                                      String description,
                                      MultipartFile[] photos,
                                      User user) throws IOException {
        if (user == null || (!user.isOwner() && !user.isAdmin())) {
            throw new AccessDeniedException("Owner or Admin role required to list properties.");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Property location cannot be blank.");
        }
        if (rent == null || rent <= 0) {
            throw new IllegalArgumentException("Monthly rent must be greater than zero.");
        }
        if (size == null || size <= 0) {
            throw new IllegalArgumentException("Floor area size must be greater than zero.");
        }
        if (bedroom == null || bedroom < 0 || washroom == null || washroom < 0) {
            throw new IllegalArgumentException("Bedrooms and washrooms count cannot be negative.");
        }

        Flat flat = new Flat(user.getUserId(), title, location.trim(), rent, size, bedroom, washroom, currency, areaUnit, description);
        flat.setApprovalStatus(user.isAdmin() ? "APPROVED" : "PENDING_APPROVAL");

        if (photos != null && photos.length > 0) {
            for (MultipartFile photo : photos) {
                if (photo != null && !photo.isEmpty()) {
                    String imagePath = fileStorageService.storeFile(photo);
                    if (imagePath != null) {
                        flat.addImage(imagePath);
                    }
                }
            }
        }

        return flatRepository.save(flat);
    }

    @Transactional
    public Flat toggleStatusForUser(Integer flatId, User user) {
        if (user == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        Flat flat = requireScopedFlat(flatId, user.getUserId(), user.isAdmin());
        String newStatus = "Available".equalsIgnoreCase(flat.getStatus()) ? "Rented" : "Available";
        flat.setStatus(newStatus);
        return flatRepository.save(flat);
    }

    @Transactional
    public void updateStatus(Integer flatId, String status) {
        flatRepository.findById(flatId).ifPresent(flat -> {
            flat.setStatus(status);
            flatRepository.save(flat);
        });
    }

    @Transactional
    public Flat approveFlat(Integer flatId) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
        flat.setApprovalStatus("APPROVED");
        return flatRepository.save(flat);
    }

    @Transactional
    public Flat rejectFlat(Integer flatId, String reason) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
        flat.setApprovalStatus("REJECTED");
        flat.setRejectionReason(reason);
        return flatRepository.save(flat);
    }

    @Transactional
    public Flat toggleFeatured(Integer flatId) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Property not found"));
        flat.setFeatured(!Boolean.TRUE.equals(flat.getFeatured()));
        return flatRepository.save(flat);
    }

    @Transactional
    public boolean deleteFlat(Integer flatId, Integer userId, boolean isAdmin) {
        Flat flat = requireScopedFlat(flatId, userId, isAdmin);
        List<String> imagePaths = flat.getImages() == null
                ? List.of()
                : flat.getImages().stream().map(FlatImage::getImagePath).toList();

        if (isAdmin) {
            flatRepository.delete(flat);
        } else {
            long deleted = flatRepository.deleteByFlatIdAndOwnerId(flatId, userId);
            if (deleted == 0) {
                throw new AccessDeniedException("Unauthorized: You do not own this property.");
            }
        }
        // Flush DB constraints (ON DELETE RESTRICT) before removing files on disk
        flatRepository.flush();

        for (String imagePath : imagePaths) {
            fileStorageService.deleteFile(imagePath);
        }
        return true;
    }
}
