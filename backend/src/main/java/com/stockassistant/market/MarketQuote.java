package com.stockassistant.market;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
@Entity
@Table(name = "market_quote", uniqueConstraints = @UniqueConstraint(name = "uk_market_quote", columnNames = {"symbol",
		"trade_date"}))
public class MarketQuote {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String symbol;
	private String name;
	private String exchange;
	@Column(name = "trade_date")
	private LocalDate tradeDate;
	@Column(name = "open_price")
	private BigDecimal openPrice;
	@Column(name = "high_price")
	private BigDecimal highPrice;
	@Column(name = "low_price")
	private BigDecimal lowPrice;
	@Column(name = "close_price")
	private BigDecimal closePrice;
	@Column(name = "previous_close")
	private BigDecimal previousClose;
	private long volume;
	private BigDecimal turnover;
	@Column(name = "captured_at")
	private OffsetDateTime capturedAt;
	private String source;
	@Column(name = "real_time")
	private boolean realTime;
	protected MarketQuote() {
	}
	public MarketQuote(String symbol, String name, String exchange, LocalDate tradeDate, BigDecimal openPrice,
			BigDecimal highPrice, BigDecimal lowPrice, BigDecimal closePrice, BigDecimal previousClose, long volume,
			BigDecimal turnover, OffsetDateTime capturedAt, String source, boolean realTime) {
		this.symbol = symbol;
		this.name = name;
		this.exchange = exchange;
		this.tradeDate = tradeDate;
		this.openPrice = openPrice;
		this.highPrice = highPrice;
		this.lowPrice = lowPrice;
		this.closePrice = closePrice;
		this.previousClose = previousClose;
		this.volume = volume;
		this.turnover = turnover;
		this.capturedAt = capturedAt;
		this.source = source;
		this.realTime = realTime;
	}
	public String getSymbol() {
		return symbol;
	}
	public String getName() {
		return name;
	}
	public String getExchange() {
		return exchange;
	}
	public LocalDate getTradeDate() {
		return tradeDate;
	}
	public BigDecimal getOpenPrice() {
		return openPrice;
	}
	public BigDecimal getHighPrice() {
		return highPrice;
	}
	public BigDecimal getLowPrice() {
		return lowPrice;
	}
	public BigDecimal getClosePrice() {
		return closePrice;
	}
	public BigDecimal getPreviousClose() {
		return previousClose;
	}
	public long getVolume() {
		return volume;
	}
	public BigDecimal getTurnover() {
		return turnover;
	}
	public OffsetDateTime getCapturedAt() {
		return capturedAt;
	}
	public String getSource() {
		return source;
	}
	public boolean isRealTime() {
		return realTime;
	}
	public void updateFrom(MarketQuote q) {
		name = q.name;
		exchange = q.exchange;
		openPrice = q.openPrice;
		highPrice = q.highPrice;
		lowPrice = q.lowPrice;
		closePrice = q.closePrice;
		previousClose = q.previousClose;
		volume = q.volume;
		turnover = q.turnover;
		capturedAt = q.capturedAt;
		source = q.source;
		realTime = q.realTime;
	}
}
