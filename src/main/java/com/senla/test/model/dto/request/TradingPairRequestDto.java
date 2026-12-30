package com.senla.test.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TradingPairRequestDto(

        @NotBlank
        @NotNull
        String symbol,

        @NotNull
        Instant from,

        @NotNull
        Instant  to
) {
}
