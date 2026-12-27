package com.markethub.catalog.controller;

import com.markethub.catalog.dto.VendorRequest;
import com.markethub.catalog.dto.VendorResponse;
import com.markethub.catalog.service.VendorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {
    private final VendorService service;

    public VendorController(VendorService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VendorResponse create(@Valid @RequestBody VendorRequest req) {
        return service.create(req);
    }

    @GetMapping
    public List<VendorResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public VendorResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
