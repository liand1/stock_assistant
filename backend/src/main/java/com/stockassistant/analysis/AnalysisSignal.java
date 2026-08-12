package com.stockassistant.analysis;

public record AnalysisSignal(String symbol, double score, String action, String confidence, String rationale,
                             String disclaimer) {
}
