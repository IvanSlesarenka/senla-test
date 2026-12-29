package com.senla.test.service.binance;

import com.senla.test.client.BinanceClient;
import com.senla.test.model.entity.TradingPair;
import com.senla.test.repository.TradingPairRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BinanceService {

    private final TradingPairRepository tradingPairRepository;

    private final BinanceClient binanceClient;

    @Transactional
    public TradingPair addTradingPair(String symbol) {
        log.debug("Adding a new trade pair for: {}", symbol);
        return tradingPairRepository.save(TradingPair.builder()
                .symbol(symbol)
                .price(binanceClient.getTradingPair(symbol).price())
                .fetchedAt(LocalDateTime.now())
                .build());
    }

    @Transactional
    @Scheduled(fixedRateString = "${binance-poll.interval}")
    public void updateTradingPairs() {
        List<String> symbols = tradingPairRepository.findDistinctSymbols();
        List<TradingPair> tradingPairs= symbols.stream()
                .map(s -> TradingPair.builder()
                        .symbol(s)
                        .price(binanceClient.getTradingPair(s).price())
                        .fetchedAt(LocalDateTime.now())
                        .build()
                )
                .toList();
        tradingPairRepository.saveAll(tradingPairs);
        log.debug("Updated price for: {}", symbols);
    }
}
