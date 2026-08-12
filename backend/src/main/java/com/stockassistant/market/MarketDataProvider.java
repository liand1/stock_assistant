package com.stockassistant.market;

import java.util.List;

public interface MarketDataProvider {
    List<MarketQuote> fetchAll();

    String name();

    boolean suppliesRealData();
}
