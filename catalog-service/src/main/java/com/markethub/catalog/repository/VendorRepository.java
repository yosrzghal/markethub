package com.markethub.catalog.repository;

import com.markethub.catalog.domain.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Long>{
    boolean existsByNameIgnoreCase(String name);
}
