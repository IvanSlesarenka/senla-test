package com.senla.test.controller;

import com.senla.test.client.BinanceClient;
import com.senla.test.exception.NotFoundException;
import com.senla.test.model.dto.response.BinanceResponseDto;
import com.senla.test.model.entity.Trend;
import com.senla.test.repository.TradingPairRepository;
import com.senla.test.service.binance.BinanceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class TradingPairIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TradingPairRepository tradingPairRepository;

    @Autowired
    private BinanceService binanceService;

    @MockitoBean
    private BinanceClient binanceClient;

    static final PostgreSQLContainer<?> postgres;

    private static final String URI = "/api/v1/trading_pairs";
    private static final String SYMBOL = "BNBUSDT";

    @Test
    void getTradingPairBySymbol_shouldAddAndReturnTradingPair() throws Exception {
        mockBinanceClient(BigDecimal.valueOf(2.5));

        mockMvc.perform(get(URI +"/{symbol}", SYMBOL)
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value(SYMBOL))
                .andExpect(jsonPath("$.price").value(BigDecimal.valueOf(2.5)));
    }

    @Test
    void getTradingPairBySymbol_shouldReturnTradingPair() throws Exception {
        addTradingPair();

        mockMvc.perform(get(URI +"/{symbol}", SYMBOL)
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value(SYMBOL))
                .andExpect(jsonPath("$.price").value(BigDecimal.valueOf(2.5)));
    }

    @Test
    void getTradingPairBySymbol_shouldThrowNotFound() throws Exception {
        mockBinanceClient(BigDecimal.valueOf(2.5));

        mockMvc.perform(get(URI + "/{symbol}", "NOTVALID")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAveragePrice_shouldReturnAveragePrice() throws Exception {
        addTradingPair();
        forceUpdateTradingPairs();

        mockMvc.perform(get(URI + "/average_price")
                        .param("symbol", SYMBOL)
                        .param("from", Instant.now().minusSeconds(60).toString())
                        .param("to", Instant.now().plusSeconds(60).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averagePrice").value(BigDecimal.valueOf(2.65)));
    }

    @Test
    void getAveragePrice_shouldThrowNotFoundException() throws Exception {
        addTradingPair();

        mockMvc.perform(get(URI + "/average_price")
                        .param("symbol", "NOTVALID")
                        .param("from", Instant.now().minusSeconds(60).toString())
                        .param("to", Instant.now().plusSeconds(60).toString()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllTradingPairs_shouldReturnPageWithTradingPairs() throws Exception {
        addTradingPair();

        mockMvc.perform(get(URI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].symbol").value(SYMBOL))
                .andExpect(jsonPath("$.content[0].price").value(BigDecimal.valueOf(2.5)))
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    void getTrend_shouldReturnTrend() throws Exception {
        addTradingPair();
        forceUpdateTradingPairs();

        mockMvc.perform(get(URI + "/trend")
                        .param("symbol", SYMBOL)
                        .param("from", Instant.now().minusSeconds(60).toString())
                        .param("to", Instant.now().plusSeconds(60).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trend").value(Trend.UPWARD.toString()));
    }

    @Test
    void getTrend_shouldThrowDataException() throws Exception{
        addTradingPair();

        mockMvc.perform(get(URI + "/trend")
                        .param("symbol", SYMBOL)
                        .param("from", Instant.now().minusSeconds(60).toString())
                        .param("to", Instant.now().plusSeconds(60).toString()))
                .andExpect(status().isConflict());
    }

    static {
        postgres = new PostgreSQLContainer<>("postgres:16")
                .withDatabaseName("senla-test")
                .withUsername("postgres")
                .withPassword("postgres");
        postgres.start();
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @AfterEach
    void cleanDatabase() {
        tradingPairRepository.deleteAll();
    }

    private BinanceResponseDto mockBinanceClient(BigDecimal price) {
        BinanceResponseDto binanceResponseDto = new BinanceResponseDto(
                null,
                price,
                null
                );
        doAnswer(invocation -> {
            String symbol = invocation.getArgument(0);

            if (SYMBOL.equals(symbol)) {
                return binanceResponseDto;
            }
            throw new NotFoundException("Symbol not found");
        }).when(binanceClient).getTradingPair(anyString());
        return binanceResponseDto;
    }

    private void addTradingPair() throws Exception{
        mockBinanceClient(BigDecimal.valueOf(2.5));
        mockMvc.perform(get(URI +"/{symbol}", SYMBOL)
                .contentType(APPLICATION_JSON));
    }

    private void forceUpdateTradingPairs() throws Exception {
        mockBinanceClient(BigDecimal.valueOf(2.8));
        binanceService.updateTradingPairs();
    }
}
