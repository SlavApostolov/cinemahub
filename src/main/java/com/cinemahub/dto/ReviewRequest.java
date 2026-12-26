package com.cinemahub.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull Long customerId,
        @NotNull @Min(1) @Max(5) Integer stars,
        @Size(max = 2000) String text) {
}
