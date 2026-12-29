package com.senla.test.service;

import com.senla.test.model.dto.response.BinanceResponseDto;
import com.senla.test.model.entity.TradingPair;
import com.senla.test.service.binance.BinanceService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class BinanceServiceTest extends UnitTestProperties {

    @InjectMocks
    private BinanceService binanceService;

    @Test
    void addTradingPair_ShouldReturnAndSaveTradingPair() {
        TradingPair tradingPair = testTradingPair();
        BinanceResponseDto binanceResponseDto = new BinanceResponseDto(
                null,
                BigDecimal.valueOf(2.5),
                null
        );

        when(binanceClient.getTradingPair(SYMBOL))
                .thenReturn(binanceResponseDto);
        when(tradingPairRepository.save(any(TradingPair.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TradingPair result = binanceService.addTradingPair(SYMBOL);
        assertEquals(SYMBOL, result.getSymbol());
        assertEquals(BigDecimal.valueOf(2.5), result.getPrice());
        assertNotNull(result.getFetchedAt());
        verify(tradingPairRepository).save(any(TradingPair.class));
    }

    @Test
    void updateTradingPairs_shouldGetAndSaveAllTradingPairs() {
        TradingPair tradingPair = testTradingPair();
        List<String> symbols = List.of(SYMBOL);
        BinanceResponseDto binanceResponseDto = new BinanceResponseDto(
                null,
                BigDecimal.valueOf(2.5),
                null
        );

        when(binanceClient.getTradingPair(SYMBOL))
                .thenReturn(binanceResponseDto);
        when(tradingPairRepository.findDistinctSymbols())
                .thenReturn(List.of(SYMBOL));

        binanceService.updateTradingPairs();
        ArgumentCaptor<List<TradingPair>> captor = ArgumentCaptor.forClass(List.class);
        verify(tradingPairRepository).saveAll(captor.capture());
        verify(binanceClient, times(1)).getTradingPair(anyString());

        List<TradingPair> saved = captor.getValue();
        assertEquals(1, saved.size());
        assertEquals(symbols, saved.stream().map(TradingPair::getSymbol).toList());
        assertTrue(saved.stream().allMatch(pair -> pair.getPrice().compareTo(BigDecimal.valueOf(2.5)) == 0));
        assertTrue(saved.stream().allMatch(pair -> pair.getFetchedAt() != null));
    }
}
