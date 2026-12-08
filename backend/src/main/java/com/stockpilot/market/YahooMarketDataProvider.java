package com.stockpilot.market;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("yahoo")
public class YahooMarketDataProvider implements MarketDataProvider {
    private final RestClient restClient;

    public YahooMarketDataProvider(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://query1.finance.yahoo.com").build();
    }

    @Override
    @Cacheable(value = "history", key = "#ticker + ':' + #endDate + ':' + #calendarDays")
    public List<PricePoint> history(String ticker, LocalDate endDate, int calendarDays) {
        long periodStart = endDate.minusDays(calendarDays).atStartOfDay().toEpochSecond(ZoneOffset.UTC);
        long periodEnd = endDate.plusDays(1).atStartOfDay().toEpochSecond(ZoneOffset.UTC);
        RestClientException lastError = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                JsonNode payload = restClient.get()
                        .uri(uri -> uri.path("/v8/finance/chart/{ticker}")
                                .queryParam("period1", periodStart)
                                .queryParam("period2", periodEnd)
                                .queryParam("interval", "1d")
                                .build(ticker))
                        .retrieve()
                        .body(JsonNode.class);
                return parse(ticker, payload);
            } catch (HttpStatusCodeException exception) {
                if (!retryable(exception.getStatusCode()) || attempt == 2) {
                    throw new MarketDataException("Market data request failed with HTTP "
                            + exception.getStatusCode().value() + ".", exception);
                }
                lastError = exception;
            } catch (ResourceAccessException exception) {
                if (attempt == 2) throw new MarketDataException("Market data provider is temporarily unavailable.", exception);
                lastError = exception;
            } catch (RestClientException exception) {
                throw new MarketDataException("Market data response could not be read.", exception);
            }
            pause(attempt);
        }
        throw new MarketDataException("Market data provider is temporarily unavailable.", lastError);
    }

    private List<PricePoint> parse(String ticker, JsonNode payload) {
        JsonNode result = payload == null ? null : payload.at("/chart/result/0");
        if (result == null || result.isMissingNode()) {
            String reason = payload == null ? "empty response" : payload.at("/chart/error/description").asText("no price history returned");
            throw new MarketDataException("No market history for " + ticker + ": " + reason + ".");
        }
        JsonNode timestamps = result.path("timestamp");
        JsonNode closes = result.at("/indicators/quote/0/close");
        List<PricePoint> points = new ArrayList<>();
        for (int i = 0; i < timestamps.size() && i < closes.size(); i++) {
            if (timestamps.get(i).canConvertToLong() && closes.get(i).isNumber()) {
                LocalDate date = Instant.ofEpochSecond(timestamps.get(i).asLong()).atZone(ZoneOffset.UTC).toLocalDate();
                points.add(new PricePoint(date, closes.get(i).asDouble()));
            }
        }
        if (points.isEmpty()) throw new MarketDataException("No valid daily prices were returned for " + ticker + ".");
        return List.copyOf(points);
    }

    private boolean retryable(HttpStatusCode status) {
        return status.value() == 429 || status.is5xxServerError();
    }

    private void pause(int attempt) {
        try {
            Thread.sleep(250L << attempt);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new MarketDataException("Market data retry was interrupted.", exception);
        }
    }
}
