package com.markethub.catalog.service;

import com.markethub.catalog.domain.Vendor;
import com.markethub.catalog.dto.VendorRequest;
import com.markethub.catalog.dto.VendorResponse;
import com.markethub.catalog.exception.ConflictException;
import com.markethub.catalog.exception.NotFoundException;
import com.markethub.catalog.repository.VendorRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendorService {
    private final VendorRepository vendors;

    public VendorService(VendorRepository vendors) {
        this.vendors = vendors;
    }

    @Transactional
    public VendorResponse create(VendorRequest req) {
        if (vendors.existsByNameIgnoreCase(req.name())) {
            throw new ConflictException("Un vendeur nommé « " + req.name() + " » existe déjà");
        }
        return toResponse(vendors.save(new Vendor(req.name(), req.email())));
    }

    @Transactional(readOnly = true)
    public VendorResponse get(Long id) {
        return vendors.findById(id).map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Vendeur introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> list() {
        return vendors.findAll().stream().map(this::toResponse).toList();
    }

    private VendorResponse toResponse(Vendor v) {
        return new VendorResponse(v.getId(), v.getName(), v.getEmail());
    }
}
