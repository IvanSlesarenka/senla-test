package com.senla.test.mapper;

import com.senla.test.model.dto.response.TradingPairResponseDto;
import com.senla.test.model.entity.TradingPair;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TradingPairMapper {

    TradingPairResponseDto toDto(TradingPair tradingPair);
}
