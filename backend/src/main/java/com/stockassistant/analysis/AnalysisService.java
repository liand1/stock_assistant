package com.stockassistant.analysis;

import org.springframework.stereotype.Service;

@Service
public class AnalysisService {
    public AnalysisSignal analyze(StockSnapshot s) {
        double score = clamp(50 + 25 * s.momentum() + 20 * (s.quality() - .5) + 15 * (s.value() - .5) - 25 * s.risk());
        String action = score >= 70 ? "WATCH_BUY" : score <= 35 ? "WATCH_SELL" : "HOLD";
        String confidence = Math.abs(score - 50) >= 25 ? "MEDIUM" : "LOW";
        return new AnalysisSignal(s.symbol().toUpperCase(), round(score), action, confidence,
                "多因子示例评分：动量、质量、估值与风险；上线前必须用无未来函数的数据回测并计入交易成本。", "仅供研究和决策辅助，不构成投资建议或收益保证。");
    }

    private double clamp(double v) {
        return Math.max(0, Math.min(100, v));
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
