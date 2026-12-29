package com.senla.test.model.dto.response;

import java.time.LocalDateTime;

public record TrendResponseDto(

        String symbol,

        LocalDateTime startDate,

        LocalDateTime endDate,

        String trend
) {
}
