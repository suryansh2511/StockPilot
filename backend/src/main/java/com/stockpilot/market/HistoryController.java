package com.stockpilot.market;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HistoryController {
    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/api/stocks/{ticker}/history")
    public StockHistory history(
            @PathVariable String ticker,
            @RequestParam(defaultValue = "6M") String range) {
        return historyService.history(ticker, range);
    }
}
