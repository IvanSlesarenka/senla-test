package com.senla.test.controller;

import com.senla.test.model.dto.request.TradingPairRequestDto;
import com.senla.test.model.dto.response.AveragePriceResponseDto;
import com.senla.test.model.dto.response.TradingPairResponseDto;
import com.senla.test.model.dto.wrapper.TradingPairWrapperDto;
import com.senla.test.model.dto.response.TrendResponseDto;
import com.senla.test.service.TradingPairService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("api/v1/trading_pairs")
@RequiredArgsConstructor
public class TradingPairController {

    private final TradingPairService tradingPairService;

    @GetMapping("/{symbol}")
    public ResponseEntity<TradingPairResponseDto> getTradingPair(@PathVariable String symbol) {
        TradingPairWrapperDto tradingPairWrapperDto = tradingPairService.getTradingPairBySymbol(symbol);

        return tradingPairWrapperDto.isNew()
                ? ResponseEntity.status(HttpStatus.CREATED).body(tradingPairWrapperDto.tradingPairResponseDto())
                : ResponseEntity.status(HttpStatus.OK).body(tradingPairWrapperDto.tradingPairResponseDto());
    }
    @GetMapping("/average_price")
    @ResponseStatus(HttpStatus.OK)
    public AveragePriceResponseDto getAveragePrice(@ModelAttribute @Valid TradingPairRequestDto tradingPairRequestDto) {
        return tradingPairService.getAveragePrice(tradingPairRequestDto);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<TradingPairResponseDto> getAllTradingPairs(
            @RequestParam(required = false) String symbol,

            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
            ) {
        return tradingPairService.getAllTradingPairs(symbol, from, to, page, size);
    }

    @GetMapping("/trend")
    @ResponseStatus(HttpStatus.OK)
    public TrendResponseDto getTrend(@ModelAttribute @Valid TradingPairRequestDto tradingPairRequestDto) {
        return tradingPairService.getTrend(tradingPairRequestDto);
    }
}
