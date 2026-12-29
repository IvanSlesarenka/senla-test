package com.senla.test.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record TradingPairRequestDto(

        @NotBlank
        @NotNull
        String symbol,

        @NotNull
        OffsetDateTime from,

        @NotNull
        OffsetDateTime  to
) {
}
