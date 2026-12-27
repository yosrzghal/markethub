package com.markethub.catalog.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(@NotNull Long vendorId,
                             @NotBlank @Size(max = 200) String name,
                             @Size(max = 1000) String description,
                             @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
                             @NotNull @PositiveOrZero Integer initialStock) {
}
