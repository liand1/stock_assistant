package com.stockassistant.market;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Component
@ConditionalOnProperty(name = "market-data.provider", havingValue = "demo", matchIfMissing = true)
public class DemoMarketDataProvider implements MarketDataProvider {
    public List<MarketQuote> fetchAll() {
        var now = OffsetDateTime.now(ZoneId.of("Asia/Shanghai"));
        return List.of(q("600519", "贵州茅台", "SSE", 1488, 1506, 1475, 1499, 1482, 2411834, 3599920012d, now),
                q("000001", "平安银行", "SZSE", 11.2, 11.46, 11.08, 11.39, 11.18, 78210121, 882313456d, now),
                q("300750", "宁德时代", "SZSE", 268, 276.5, 265.1, 273.8, 267.2, 18821043, 5100213312d, now));
    }

    private MarketQuote q(String s, String n, String e, double o, double h, double l, double c, double p, long v,
                          double t, OffsetDateTime now) {
        return new MarketQuote(s, n, e, now.toLocalDate(), bd(o), bd(h), bd(l), bd(c), bd(p), v, bd(t), now, "DEMO",
                false);
    }

    private BigDecimal bd(double x) {
        return BigDecimal.valueOf(x);
    }

    public String name() {
        return "DEMO";
    }

    public boolean suppliesRealData() {
        return false;
    }
}
