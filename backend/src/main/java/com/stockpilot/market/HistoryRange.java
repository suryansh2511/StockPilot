package com.stockpilot.market;

public enum HistoryRange {
    W1(7), M1(30), M6(182), Y1(365), Y5(1825);

    private final int days;

    HistoryRange(int days) {
        this.days = days;
    }

    public int days() {
        return days;
    }

    public static HistoryRange fromApi(String value) {
        return switch (value.toUpperCase()) {
            case "1W" -> W1;
            case "1M" -> M1;
            case "6M" -> M6;
            case "1Y" -> Y1;
            case "5Y" -> Y5;
            default -> throw new IllegalArgumentException("Unsupported history range: " + value);
        };
    }

    public String apiValue() {
        return switch (this) {
            case W1 -> "1W";
            case M1 -> "1M";
            case M6 -> "6M";
            case Y1 -> "1Y";
            case Y5 -> "5Y";
        };
    }
}
