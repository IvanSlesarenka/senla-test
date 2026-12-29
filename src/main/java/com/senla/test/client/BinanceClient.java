package com.senla.test.client;

import com.senla.test.exception.BadRequestException;
import com.senla.test.exception.ForeignServiceException;
import com.senla.test.model.dto.response.BinanceResponseDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class BinanceClient {

    private final RestClient restClient;

    @CircuitBreaker(name = "binance", fallbackMethod = "getTradingPairFallback")
    public BinanceResponseDto getTradingPair(String symbol) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("symbol", symbol)
                        .build())
                .retrieve()
                .body(BinanceResponseDto.class);
    }

    private BinanceResponseDto getTradingPairFallback(String symbol, Throwable throwable) {
        if (throwable instanceof HttpClientErrorException.BadRequest) {
            throw new BadRequestException("Invalid symbol");
        }
        throw new ForeignServiceException("Cannot connect to Binance service");
    }
}
