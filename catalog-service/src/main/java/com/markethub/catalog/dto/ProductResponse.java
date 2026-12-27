package com.markethub.catalog.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, Long vendorId, String name, String description, BigDecimal price) {
}
