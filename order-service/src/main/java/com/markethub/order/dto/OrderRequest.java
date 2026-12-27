package com.markethub.order.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OrderRequest(@NotBlank @Size(max = 80) String customerId,
                           @NotEmpty @Valid List<Line> lines){
    public record Line(@NotNull Long productId, @Positive int quantity) { }

}
