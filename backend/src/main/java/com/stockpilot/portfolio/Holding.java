package com.stockpilot.portfolio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "holding")
public class Holding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 10)
    private String ticker;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, precision = 16, scale = 6)
    private BigDecimal shares;
    @Column(name = "buy_price", nullable = false, precision = 14, scale = 4)
    private BigDecimal buyPrice;
    @Column(name = "highest_price", nullable = false, precision = 14, scale = 4)
    private BigDecimal highestPrice;
    @Column(name = "hard_stop_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal hardStopPercent;
    @Column(name = "trailing_stop_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal trailingStopPercent;
    @Column(name = "take_profit_percent", precision = 5, scale = 2)
    private BigDecimal takeProfitPercent;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Holding() {}

    public Holding(String ticker, String name, BigDecimal shares, BigDecimal buyPrice,
                   BigDecimal hardStopPercent, BigDecimal trailingStopPercent, BigDecimal takeProfitPercent) {
        this.ticker = ticker;
        this.name = name;
        this.shares = shares;
        this.buyPrice = buyPrice;
        this.highestPrice = buyPrice;
        this.hardStopPercent = hardStopPercent;
        this.trailingStopPercent = trailingStopPercent;
        this.takeProfitPercent = takeProfitPercent;
        this.createdAt = Instant.now();
    }

    public void updateHighestPrice(BigDecimal price) {
        if (price.compareTo(highestPrice) > 0) highestPrice = price;
    }

    public Long getId() { return id; }
    public String getTicker() { return ticker; }
    public String getName() { return name; }
    public BigDecimal getShares() { return shares; }
    public BigDecimal getBuyPrice() { return buyPrice; }
    public BigDecimal getHighestPrice() { return highestPrice; }
    public BigDecimal getHardStopPercent() { return hardStopPercent; }
    public BigDecimal getTrailingStopPercent() { return trailingStopPercent; }
    public BigDecimal getTakeProfitPercent() { return takeProfitPercent; }
}
