package com.senla.test.model.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record TradingPairResponseDto(

        String symbol,

        BigDecimal price,

        Instant fetchedAt
) {
}
