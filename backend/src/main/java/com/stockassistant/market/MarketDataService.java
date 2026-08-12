package com.stockassistant.market;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
public class MarketDataService {
    private final MarketQuoteRepository repository;
    private final MarketDataProvider provider;
    private final ZoneId zone;

    public MarketDataService(MarketQuoteRepository repository, MarketDataProvider provider, @Value("${market-data.zone}") String zone) {
        this.repository = repository;
        this.provider = provider;
        this.zone = ZoneId.of(zone);
    }

    @Scheduled(cron = "${market-data.cron}", zone = "${market-data.zone}")
    @Transactional
    public void scheduledRefresh() {
        refresh();
    }

    @Transactional
    public RefreshResult refresh() {
        var quotes = provider.fetchAll();
        for (var q : quotes) {
            repository.findBySymbolAndTradeDate(q.getSymbol(), q.getTradeDate()).ifPresentOrElse(x -> x.updateFrom(q), () -> repository.save(q));
        }
        return new RefreshResult(quotes.size(), provider.name(), provider.suppliesRealData(), OffsetDateTime.now(zone));
    }

    public Page<QuoteView> list(String keyword, int page, int size, String sort) {
        var date = LocalDate.now(zone);
        var pageable = PageRequest.of(page, Math.min(size, 200), Sort.by(Sort.Direction.DESC, Set.of("turnover", "volume", "closePrice").contains(sort) ? sort : "turnover"));
        var data = keyword == null || keyword.isBlank() ? repository.findByTradeDate(date, pageable) : repository.findByTradeDateAndSymbolContainingIgnoreCaseOrTradeDateAndNameContainingIgnoreCase(date, keyword, date, keyword, pageable);
        return data.map(QuoteView::from);
    }

    public record RefreshResult(int count, String source, boolean realData, OffsetDateTime completedAt) {
    }

    public record QuoteView(String symbol, String name, String exchange, LocalDate tradeDate, java.math.BigDecimal open,
                            java.math.BigDecimal high, java.math.BigDecimal low, java.math.BigDecimal close,
                            java.math.BigDecimal changePercent, long volume, java.math.BigDecimal turnover,
                            OffsetDateTime capturedAt, String source, boolean realTime) {
        static QuoteView from(MarketQuote q) {
            var pc = q.getPreviousClose();
            var pct = pc.signum() == 0 ? java.math.BigDecimal.ZERO : q.getClosePrice().subtract(pc).multiply(java.math.BigDecimal.valueOf(100)).divide(pc, 2, java.math.RoundingMode.HALF_UP);
            return new QuoteView(q.getSymbol(), q.getName(), q.getExchange(), q.getTradeDate(), q.getOpenPrice(), q.getHighPrice(), q.getLowPrice(), q.getClosePrice(), pct, q.getVolume(), q.getTurnover(), q.getCapturedAt(), q.getSource(), q.isRealTime());
        }
    }
}
