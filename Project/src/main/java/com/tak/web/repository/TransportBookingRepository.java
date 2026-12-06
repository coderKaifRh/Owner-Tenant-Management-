package com.tak.web.repository;

import com.tak.web.model.TransportBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransportBookingRepository extends JpaRepository<TransportBooking, Integer> {
    List<TransportBooking> findByUserIdOrderByCreatedAtDesc(Integer userId);
    List<TransportBooking> findAllByOrderByCreatedAtDesc();
    List<TransportBooking> findByStatusOrderByCreatedAtDesc(String status);
    Optional<TransportBooking> findByIdAndUserId(Integer id, Integer userId);
}
