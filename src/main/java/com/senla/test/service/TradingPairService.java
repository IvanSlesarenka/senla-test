package com.senla.test.service;

import com.senla.test.model.dto.request.TradingPairRequestDto;
import com.senla.test.model.dto.response.AveragePriceResponseDto;
import com.senla.test.model.dto.response.TradingPairResponseDto;
import com.senla.test.model.dto.wrapper.TradingPairWrapperDto;
import com.senla.test.model.dto.response.TrendResponseDto;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

public interface TradingPairService {

    TradingPairWrapperDto getTradingPairBySymbol(String symbol);

    AveragePriceResponseDto getAveragePrice(TradingPairRequestDto tradingPairRequestDto);

    Page<TradingPairResponseDto> getAllTradingPairs(String symbol,
                                                    LocalDateTime from,
                                                    LocalDateTime to,
                                                    int page,
                                                    int size);

    TrendResponseDto getTrend (TradingPairRequestDto tradingPairRequestDto);
}
