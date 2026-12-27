package com.markethub.inventory.controller;

import com.markethub.inventory.dto.RestockRequest;
import com.markethub.inventory.dto.StockResponse;
import com.markethub.inventory.service.StockService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stocks")
public class StockController {
    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @GetMapping
    public List<StockResponse> list() {
        return service.list();
    }

    @GetMapping("/{productId}")
    public StockResponse get(@PathVariable Long productId) {
        return service.get(productId);
    }

    /** Réapprovisionnement : ajoute la quantité au stock existant. */
    @PostMapping("/{productId}/restock")
    public StockResponse restock(@PathVariable Long productId, @Valid @RequestBody RestockRequest req) {
        return service.restock(productId, req.quantity());
    }
}
