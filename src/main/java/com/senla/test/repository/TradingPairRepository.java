package com.senla.test.repository;

import com.senla.test.model.entity.TradingPair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TradingPairRepository extends JpaRepository<TradingPair, Long>, JpaSpecificationExecutor<TradingPair> {

    Optional<TradingPair> findFirstBySymbolOrderByFetchedAtDesc(String symbol);

    List<TradingPair> findBySymbolAndFetchedAtGreaterThanEqualAndFetchedAtLessThan(String symbol,
                                                                                   LocalDateTime from,
                                                                                   LocalDateTime to);

    @Query("SELECT DISTINCT tp.symbol FROM TradingPair tp")
    List<String> findDistinctSymbols();
}
