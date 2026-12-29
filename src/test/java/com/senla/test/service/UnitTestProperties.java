package com.senla.test.service;

import com.senla.test.client.BinanceClient;
import com.senla.test.mapper.TradingPairMapper;
import com.senla.test.model.entity.TradingPair;
import com.senla.test.repository.TradingPairRepository;
import com.senla.test.service.binance.BinanceService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
public abstract class UnitTestProperties {

    @Mock
    protected TradingPairRepository tradingPairRepository;

    @Mock
    protected TradingPairMapper tradingPairMapper;

    @Mock
    protected BinanceService binanceService;

    @Mock
    protected BinanceClient binanceClient;

    protected static final String SYMBOL = "BNBUSDT";

    protected TradingPair testTradingPair() {
        return TradingPair.builder()
                .id(1L)
                .symbol(SYMBOL)
                .price(BigDecimal.valueOf(2.5))
                .fetchedAt(LocalDateTime.now())
                .build();
    }

    protected TradingPair testTradingPair1() {
        return TradingPair.builder()
                .id(2L)
                .symbol(SYMBOL)
                .price(BigDecimal.valueOf(2.8))
                .fetchedAt(LocalDateTime.now())
                .build();
    }
}
