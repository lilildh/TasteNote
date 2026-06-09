package com.tastenote.note;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ShopRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 64) String city,
        @Size(max = 64) String district,
        @Size(max = 255) String address,
        Integer averagePrice,
        BigDecimal rating
) {
}
