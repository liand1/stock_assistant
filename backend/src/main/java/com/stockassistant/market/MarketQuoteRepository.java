package com.stockassistant.market;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;
public interface MarketQuoteRepository extends JpaRepository<MarketQuote, Long> {
	Optional<MarketQuote> findBySymbolAndTradeDate(String symbol, LocalDate date);
	Page<MarketQuote> findByTradeDateAndSymbolContainingIgnoreCaseOrTradeDateAndNameContainingIgnoreCase(LocalDate d1,
			String symbol, LocalDate d2, String name, Pageable pageable);
	Page<MarketQuote> findByTradeDate(LocalDate date, Pageable pageable);
}
