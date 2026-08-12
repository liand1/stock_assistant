package com.stockassistant.market;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/market")
@CrossOrigin(origins = "http://localhost:5173")
public class MarketDataController {
    private final MarketDataService service;

    public MarketDataController(MarketDataService service) {
        this.service = service;
    }

    @GetMapping("/quotes")
    public Page<MarketDataService.QuoteView> quotes(@RequestParam(required = false) String keyword,
                                                    @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size,
                                                    @RequestParam(defaultValue = "turnover") String sort) {
        return service.list(keyword, page, size, sort);
    }

    @PostMapping("/refresh")
    public MarketDataService.RefreshResult refresh() {
        return service.refresh();
    }
}
