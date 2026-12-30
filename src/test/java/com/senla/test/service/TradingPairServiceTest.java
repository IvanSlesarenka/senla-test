package com.senla.test.service;

import com.senla.test.exception.DataException;
import com.senla.test.exception.NotFoundException;
import com.senla.test.model.dto.request.TradingPairRequestDto;
import com.senla.test.model.dto.response.AveragePriceResponseDto;
import com.senla.test.model.dto.response.TradingPairResponseDto;
import com.senla.test.model.dto.response.TrendResponseDto;
import com.senla.test.model.dto.wrapper.TradingPairWrapperDto;
import com.senla.test.model.entity.TradingPair;
import com.senla.test.model.entity.Trend;
import com.senla.test.service.impl.TradingPairServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

public class TradingPairServiceTest extends UnitTestProperties {

    @InjectMocks
    private TradingPairServiceImpl tradingPairService;

    @Test
    void getTradingPairBySymbol_shouldGetTradingPair() {
        TradingPair tradingPair = testTradingPair();
        TradingPairResponseDto tradingPairResponseDto = Mockito.mock(TradingPairResponseDto.class);

        when(tradingPairRepository.findFirstBySymbolOrderByFetchedAtDesc(SYMBOL))
                .thenReturn(Optional.of(tradingPair));
        when(tradingPairMapper.toDto(tradingPair))
                .thenReturn(tradingPairResponseDto);

        assertEquals(
                new TradingPairWrapperDto(tradingPairResponseDto, false),
                tradingPairService.getTradingPairBySymbol(SYMBOL));
    }

    @Test
    void getTradingPairBySymbol_shouldAddNewTradingPair() {
        TradingPair tradingPair = testTradingPair();
        TradingPairResponseDto tradingPairResponseDto = Mockito.mock(TradingPairResponseDto.class);

        when(tradingPairRepository.findFirstBySymbolOrderByFetchedAtDesc(SYMBOL))
                .thenReturn(Optional.empty());
        when(binanceService.addTradingPair(SYMBOL))
                .thenReturn(tradingPair);
        when(tradingPairMapper.toDto(tradingPair))
                .thenReturn(tradingPairResponseDto);

        assertEquals(
                new TradingPairWrapperDto(tradingPairResponseDto, true),
                tradingPairService.getTradingPairBySymbol(SYMBOL)
        );
    }

    @Test
    void getTradingPairBySymbol_shouldThrowNotFoundException() {
        when(tradingPairRepository.findFirstBySymbolOrderByFetchedAtDesc(SYMBOL))
                .thenReturn(Optional.empty());
        when(binanceService.addTradingPair(SYMBOL))
                .thenThrow(NotFoundException.class);

        assertThrows(
                NotFoundException.class,
                () -> tradingPairService.getTradingPairBySymbol(SYMBOL)
        );
    }

    @Test
    void getAveragePrice_shouldReturnAveragePrice() {
        TradingPair tradingPair = testTradingPair();
        Instant from = Instant.now();
        Instant to = from.plusSeconds(600);
        TradingPairRequestDto tradingPairRequestDto = new TradingPairRequestDto(
                SYMBOL,
                from,
                to
        );

        when(tradingPairRepository.findBySymbolAndFetchedAtGreaterThanEqualAndFetchedAtLessThan(
                SYMBOL,
                from,
                to
        ))
                .thenReturn(List.of(tradingPair));

        assertEquals(
                new AveragePriceResponseDto(BigDecimal.valueOf(2.5).setScale(8)),
                tradingPairService.getAveragePrice(tradingPairRequestDto)
        );
    }

    @Test
    void getAveragePrice_shouldReturnNotFoundException() {
        TradingPair tradingPair = testTradingPair();
        Instant from = Instant.now();
        Instant to = from.plusSeconds(600);
        TradingPairRequestDto tradingPairRequestDto = new TradingPairRequestDto(
                "NOTVALID",
                from,
                to
        );

        when(tradingPairRepository.findBySymbolAndFetchedAtGreaterThanEqualAndFetchedAtLessThan(
                "NOTVALID",
                from,
                to
        ))
                .thenReturn(List.of());

        assertThrows(
                NotFoundException.class,
                () -> tradingPairService.getAveragePrice(tradingPairRequestDto)
        );
    }

    @Test
    void getAllTradingPairs_ShouldReturnPageOfTradingPairs() {
        TradingPair tradingPair = testTradingPair();
        TradingPairResponseDto tradingPairResponseDto = Mockito.mock(TradingPairResponseDto.class);
        Page<TradingPair> page = new PageImpl<>(
                List.of(tradingPair),
                PageRequest.of(0, 10),
                1
        );

        when(tradingPairRepository.findAll(
                any(Specification.class),
                any(Pageable.class)
        ))
                .thenReturn(page);
        when(tradingPairMapper.toDto(tradingPair))
                .thenReturn(tradingPairResponseDto);

        Page<TradingPairResponseDto> result = tradingPairService.getAllTradingPairs(
                null,
                null,
                null,
                0,
                10
        );

        assertEquals(tradingPairResponseDto, result.getContent().get(0));
        assertEquals(1, result.getTotalElements());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
    }

    @Test
    void getTrend_shouldReturnTrend() {
        TradingPair tradingPair = testTradingPair();
        TradingPair tradingPair1 = testTradingPair1();

        Instant from = Instant.now();
        Instant to = Instant.now();

        TradingPairRequestDto tradingPairRequestDto = new TradingPairRequestDto(
                SYMBOL,
                from,
                to
        );
        TrendResponseDto trendResponseDto = Mockito.mock(TrendResponseDto.class);

        when(tradingPairRepository.findBySymbolAndFetchedAtGreaterThanEqualAndFetchedAtLessThan(
                SYMBOL,
                from,
                to
        ))
                .thenReturn(List.of(tradingPair,tradingPair1));

        assertEquals(
                new TrendResponseDto(
                        SYMBOL,
                        from,
                        to,
                        Trend.UPWARD.toString()
                ),
                tradingPairService.getTrend(tradingPairRequestDto)
        );
    }

    @Test
    void getTrend_shouldThrowDataException() {
        TradingPair tradingPair = testTradingPair();

        Instant from = Instant.now();
        Instant to = Instant.now();

        TradingPairRequestDto tradingPairRequestDto = new TradingPairRequestDto(
                SYMBOL,
                from,
                to
        );
        TrendResponseDto trendResponseDto = Mockito.mock(TrendResponseDto.class);

        when(tradingPairRepository.findBySymbolAndFetchedAtGreaterThanEqualAndFetchedAtLessThan(
                SYMBOL,
                from,
                to
        ))
                .thenReturn(List.of(tradingPair));

        assertThrows(
                DataException.class,
                () -> tradingPairService.getTrend(tradingPairRequestDto)
        );
    }

}
