package com.senla.test.model.dto.response;

import java.time.Instant;

public record TrendResponseDto(

        String symbol,

        Instant startDate,

        Instant endDate,

        String trend
) {
}
