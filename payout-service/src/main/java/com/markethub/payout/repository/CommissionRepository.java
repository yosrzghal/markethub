package com.markethub.payout.repository;

import com.markethub.payout.domain.Commission;
import java.util.List;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface CommissionRepository extends JpaRepository<Commission, Long>{
    boolean existsByOrderId(Long orderId);
    List<Commission> findByVendorIdOrderById(Long vendorId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Commission> findByPayoutIdIsNull();

}
