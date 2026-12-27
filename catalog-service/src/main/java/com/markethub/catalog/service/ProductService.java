package com.markethub.catalog.service;

import com.markethub.catalog.domain.Product;
import com.markethub.catalog.dto.ProductRequest;
import com.markethub.catalog.dto.ProductResponse;
import com.markethub.catalog.exception.NotFoundException;
import com.markethub.catalog.messaging.EventPublisher;
import com.markethub.catalog.messaging.ProductPublishedPayload;
import com.markethub.catalog.repository.ProductRepository;
import com.markethub.catalog.repository.VendorRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository products;
    private final VendorRepository vendors;
    private final EventPublisher events;

    public ProductService(ProductRepository products, VendorRepository vendors, EventPublisher events) {
        this.products = products;
        this.vendors = vendors;
        this.events = events;
    }

    /** Enregistre le produit puis publie ProductPublished (après commit). */
    @Transactional
    public ProductResponse publish(ProductRequest req) {
        if (!vendors.existsById(req.vendorId())) {
            throw new NotFoundException("Vendeur introuvable : " + req.vendorId());
        }
        Product p = products.save(new Product(req.vendorId(), req.name(), req.description(), req.price()));
        events.publish("ProductPublished", "product.published",
                new ProductPublishedPayload(p.getId(), p.getVendorId(), p.getName(), p.getPrice(), req.initialStock()));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return products.findById(id).map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Produit introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> search(String q, int page, int size) {
        PageRequest pr = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        var result = (q == null || q.isBlank())
                ? products.findAll(pr)
                : products.findByNameStartingWith(q.trim(), pr);
        return result.getContent().stream().map(this::toResponse).toList();
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getVendorId(), p.getName(), p.getDescription(), p.getPrice());
    }
}
