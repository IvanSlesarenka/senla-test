package com.senla.test.model.dto.response;

import java.math.BigDecimal;

public record BinanceResponseDto(

        Integer mins,

        BigDecimal price,

        Long closeTime
) {
}
