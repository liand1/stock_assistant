package com.stockassistant.analysis;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
class AnalysisServiceTest {
	private final AnalysisService service = new AnalysisService();
	@Test
	void flagsStrongRiskAdjustedCandidateForResearch() {
		var result = service.analyze(new StockSnapshot("aapl", .9, .9, .8, .1));
		assertThat(result.action()).isEqualTo("WATCH_BUY");
		assertThat(result.symbol()).isEqualTo("AAPL");
	}
	@Test
	void neverExceedsScoreBounds() {
		assertThat(service.analyze(new StockSnapshot("x", -1, 0, 0, 1)).score()).isBetween(0.0, 100.0);
	}
}
