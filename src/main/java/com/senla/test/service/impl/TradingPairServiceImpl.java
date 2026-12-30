package com.senla.test.service.impl;

import com.senla.test.exception.DataException;
import com.senla.test.exception.NotFoundException;
import com.senla.test.mapper.TradingPairMapper;
import com.senla.test.model.dto.request.TradingPairRequestDto;
import com.senla.test.model.dto.response.AveragePriceResponseDto;
import com.senla.test.model.dto.response.TradingPairResponseDto;
import com.senla.test.model.dto.wrapper.TradingPairWrapperDto;
import com.senla.test.model.dto.response.TrendResponseDto;
import com.senla.test.model.entity.TradingPair;
import com.senla.test.model.entity.Trend;
import com.senla.test.repository.TradingPairRepository;
import com.senla.test.service.TradingPairService;
import com.senla.test.service.binance.BinanceService;
import com.senla.test.specification.TradingPairSpecification;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class TradingPairServiceImpl implements TradingPairService {

    private final TradingPairRepository tradingPairRepository;
    private final TradingPairMapper tradingPairMapper;

    private final BinanceService binanceService;

    public TradingPairWrapperDto getTradingPairBySymbol(String symbol) {
        return tradingPairRepository.findFirstBySymbolOrderByFetchedAtDesc(symbol)
                .map(tradingPair -> new TradingPairWrapperDto(
                        tradingPairMapper.toDto(tradingPair),
                        false
                ))
                .orElseGet(()-> new TradingPairWrapperDto(
                        tradingPairMapper.toDto(binanceService.addTradingPair(symbol)),
                        true
                ));
    }

    public AveragePriceResponseDto getAveragePrice(TradingPairRequestDto tradingPairRequestDto) {
        List<TradingPair> tradingPairs = tradingPairRepository.findBySymbolAndFetchedAtGreaterThanEqualAndFetchedAtLessThan(
                tradingPairRequestDto.symbol(),
                tradingPairRequestDto.from(),
                tradingPairRequestDto.to());
        if(tradingPairs.isEmpty()) {
            throw new NotFoundException("Trading pair not found");
        }
        return new AveragePriceResponseDto(tradingPairs.stream()
                .map(TradingPair::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(tradingPairs.size()), 8, RoundingMode.HALF_UP));
    }

    public Page<TradingPairResponseDto> getAllTradingPairs(String symbol,
                                                           Instant from,
                                                           Instant to,
                                                           int page,
                                                           int size) {
        Pageable pageable = PageRequest.of(page, size);

        Specification<TradingPair> specification = Specification
                .where(TradingPairSpecification.hasSymbol(symbol))
                .and(TradingPairSpecification.fetchedAfter(from))
                .and(TradingPairSpecification.fetchedBefore(to));

        return tradingPairRepository.findAll(specification, pageable)
                .map(tradingPairMapper :: toDto);
    }

    public TrendResponseDto getTrend (TradingPairRequestDto tradingPairRequestDto) {
        List<BigDecimal> prices = tradingPairRepository.findBySymbolAndFetchedAtGreaterThanEqualAndFetchedAtLessThan(
                        tradingPairRequestDto.symbol(),
                        tradingPairRequestDto.from(),
                        tradingPairRequestDto.to()).stream()
                .sorted(Comparator.comparing(TradingPair::getFetchedAt))
                .map(TradingPair::getPrice)
                .toList();
        if(prices.size() < 2) {
            throw new DataException("Insufficient data to determine a trend");
        }
        SimpleRegression simpleRegression = new SimpleRegression();
        IntStream.range(0, prices.size())
                .forEach(i -> simpleRegression.addData(i, prices.get(i).doubleValue()));

        double averagePrice = prices.stream()
                .mapToDouble(BigDecimal::doubleValue)
                .average()
                .orElseThrow();

        return new TrendResponseDto(
                tradingPairRequestDto.symbol(),
                tradingPairRequestDto.from(),
                tradingPairRequestDto.to(),
                simpleRegression.getSlope() / averagePrice >= 0.001 ? Trend.UPWARD.toString() :
                simpleRegression.getSlope() / averagePrice <= -0.001 ? Trend.DOWNWARD.toString() :
                Trend.FLAT.toString());
    }
}
