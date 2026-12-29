package com.senla.test.specification;

import com.senla.test.model.entity.TradingPair;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class TradingPairSpecification {

    public static Specification<TradingPair> hasSymbol(String symbol) {
        return (root, query, criteriaBuilder) -> {
            if(symbol == null || symbol.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(
                    criteriaBuilder.upper(root.get("symbol")), symbol.toUpperCase()
            );
        };
    }

    public static Specification<TradingPair> fetchedAfter(LocalDateTime from) {
        return (root, query, criteriaBuilder) -> {
            if (from == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("fetchedAt"), from);
        };
    }

    public static Specification<TradingPair> fetchedBefore(LocalDateTime to) {
        return (root, query, criteriaBuilder) -> {
            if (to == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("fetchedAt"), to);
        };
    }
}
