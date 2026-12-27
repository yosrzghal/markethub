package com.markethub.payout.repository;

import com.markethub.payout.domain.Payout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface PayoutRepository extends JpaRepository<Payout, Long>{
    boolean existsByVendorIdAndScheduledAtAfter(Long vendorId, Instant depuis);
}
