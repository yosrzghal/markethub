package com.markethub.inventory.repository;

import com.markethub.inventory.domain.Reservation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long>{
    boolean existsByOrderId(Long orderId);
    Optional<Reservation> findByOrderId(Long orderId);
}
