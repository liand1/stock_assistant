package com.stockassistant.market;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.*;

@Component
@ConditionalOnProperty(name = "market-data.provider", havingValue = "licensed-http")
public class LicensedHttpMarketDataProvider implements MarketDataProvider {
    private final RestClient client;
    private final ObjectMapper mapper;

    public LicensedHttpMarketDataProvider(@Value("${market-data.endpoint}") String endpoint,
                                          @Value("${market-data.api-key}") String key, ObjectMapper mapper) {
        if (endpoint.isBlank() || key.isBlank())
            throw new IllegalStateException("真实行情模式必须配置 MARKET_DATA_ENDPOINT 和 MARKET_DATA_API_KEY");
        this.mapper = mapper;
        this.client = RestClient.builder().baseUrl(endpoint).defaultHeader("Authorization", "Bearer " + key).build();
    }

    public List<MarketQuote> fetchAll() {
        var json = client.get().retrieve().body(String.class);
        try {
            return mapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new IllegalStateException("授权行情响应格式不符合 MarketQuote 契约", e);
        }
    }

    public String name() {
        return "LICENSED_HTTP";
    }

    public boolean suppliesRealData() {
        return true;
    }
}
