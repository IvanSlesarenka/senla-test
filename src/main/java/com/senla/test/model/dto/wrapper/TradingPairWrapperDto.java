package com.senla.test.model.dto.wrapper;

import com.senla.test.model.dto.response.TradingPairResponseDto;

public record TradingPairWrapperDto(

        TradingPairResponseDto tradingPairResponseDto,

        Boolean isNew
) {
}
