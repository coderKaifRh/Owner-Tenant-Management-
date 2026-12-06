package com.tak.web.repository;

import com.tak.web.model.Flat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlatRepository extends JpaRepository<Flat, Integer> {

    @EntityGraph(attributePaths = {"images", "owner"})
    List<Flat> findByOwnerId(Integer ownerId);

    @EntityGraph(attributePaths = {"images", "owner"})
    Optional<Flat> findDetailedByFlatId(Integer flatId);

    @EntityGraph(attributePaths = {"images", "owner"})
    Optional<Flat> findByFlatIdAndOwnerId(Integer flatId, Integer ownerId);

    @Transactional
    long deleteByFlatIdAndOwnerId(Integer flatId, Integer ownerId);

    List<Flat> findByStatus(String status);
    List<Flat> findByApprovalStatus(String approvalStatus);
    Long countByApprovalStatus(String approvalStatus);

    @EntityGraph(attributePaths = {"images", "owner"})
    @Query("SELECT DISTINCT f FROM Flat f ORDER BY f.flatId DESC")
    List<Flat> findAllWithDetails();

    @EntityGraph(attributePaths = {"images", "owner"})
    @Query("SELECT DISTINCT f FROM Flat f WHERE f.status = 'Available' " +
           "AND (f.approvalStatus IS NULL OR f.approvalStatus = 'APPROVED') " +
           "AND (:location IS NULL OR :location = '' OR LOWER(f.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:maxRent IS NULL OR f.rent <= :maxRent) " +
           "AND (:minSize IS NULL OR f.size >= :minSize) " +
           "ORDER BY f.featured DESC, f.rent ASC, f.size DESC")
    List<Flat> searchFlats(@Param("location") String location,
                           @Param("maxRent") Double maxRent,
                           @Param("minSize") Integer minSize);

    @Query(value = "SELECT f.flatId FROM Flat f WHERE f.status = 'Available' " +
                   "AND (f.approvalStatus IS NULL OR f.approvalStatus = 'APPROVED') " +
                   "AND (:location IS NULL OR :location = '' OR LOWER(f.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
                   "AND (:maxRent IS NULL OR f.rent <= :maxRent) " +
                   "AND (:minSize IS NULL OR f.size >= :minSize) " +
                   "ORDER BY f.featured DESC, f.rent ASC, f.size DESC",
           countQuery = "SELECT COUNT(f.flatId) FROM Flat f WHERE f.status = 'Available' " +
                        "AND (f.approvalStatus IS NULL OR f.approvalStatus = 'APPROVED') " +
                        "AND (:location IS NULL OR :location = '' OR LOWER(f.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
                        "AND (:maxRent IS NULL OR f.rent <= :maxRent) " +
                        "AND (:minSize IS NULL OR f.size >= :minSize)")
    Page<Integer> searchFlatIds(@Param("location") String location,
                                @Param("maxRent") Double maxRent,
                                @Param("minSize") Integer minSize,
                                Pageable pageable);

    @Query(value = "SELECT f.flatId FROM Flat f WHERE f.ownerId = :ownerId ORDER BY f.flatId DESC",
           countQuery = "SELECT COUNT(f.flatId) FROM Flat f WHERE f.ownerId = :ownerId")
    Page<Integer> findFlatIdsByOwnerId(@Param("ownerId") Integer ownerId, Pageable pageable);

    @Query(value = "SELECT f.flatId FROM Flat f ORDER BY f.flatId DESC",
           countQuery = "SELECT COUNT(f.flatId) FROM Flat f")
    Page<Integer> findAllFlatIds(Pageable pageable);

    @EntityGraph(attributePaths = {"images", "owner"})
    @Query("SELECT DISTINCT f FROM Flat f WHERE f.flatId IN :ids")
    List<Flat> findWithImagesAndOwnerByFlatIdIn(@Param("ids") Collection<Integer> ids);
}
