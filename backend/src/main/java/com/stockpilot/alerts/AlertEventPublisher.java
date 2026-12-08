package com.stockpilot.alerts;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class AlertEventPublisher {
    private final List<SseEmitter> subscribers = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        subscribers.add(emitter);
        emitter.onCompletion(() -> subscribers.remove(emitter));
        emitter.onTimeout(() -> subscribers.remove(emitter));
        emitter.onError(error -> subscribers.remove(emitter));
        try {
            emitter.send(SseEmitter.event().name("connected").data("StockPilot alerts connected"));
        } catch (IOException exception) {
            subscribers.remove(emitter);
            emitter.completeWithError(exception);
        }
        return emitter;
    }

    public void publish(AlertResponse alert) {
        for (SseEmitter emitter : subscribers) {
            try {
                emitter.send(SseEmitter.event().name("alert").data(alert));
            } catch (IOException exception) {
                subscribers.remove(emitter);
                emitter.completeWithError(exception);
            }
        }
    }
}
