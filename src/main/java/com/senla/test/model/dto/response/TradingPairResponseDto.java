package com.senla.test.model.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TradingPairResponseDto(

        String symbol,

        BigDecimal price,

        LocalDateTime fetchedAt
) {
}
