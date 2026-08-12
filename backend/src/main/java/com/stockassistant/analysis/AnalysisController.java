package com.stockassistant.analysis;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analysis")
@CrossOrigin(origins = "http://localhost:5173")
public class AnalysisController {
    private final AnalysisService service;

    public AnalysisController(AnalysisService service) {
        this.service = service;
    }

    @PostMapping
    public AnalysisSignal analyze(@Valid @RequestBody StockSnapshot snapshot) {
        return service.analyze(snapshot);
    }
}
