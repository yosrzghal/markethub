package com.markethub.inventory.dto;

import jakarta.validation.constraints.Positive;

public record RestockRequest(@Positive int quantity) {
}
