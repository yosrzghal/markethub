package com.markethub.catalog.controller;

import com.markethub.catalog.dto.ProductRequest;
import com.markethub.catalog.dto.ProductResponse;
import com.markethub.catalog.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    /** Publie un produit : 201, et l'événement ProductPublished part vers RabbitMQ. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse publish(@Valid @RequestBody ProductRequest req) {
        return service.publish(req);
    }

    /** Recherche par préfixe du nom, paginée : GET /api/products?q=casque&page=0&size=20 */
    @GetMapping
    public List<ProductResponse> search(@RequestParam(required = false) String q,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return service.search(q, page, size);
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
