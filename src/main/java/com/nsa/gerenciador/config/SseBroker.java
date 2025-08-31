package com.nsa.gerenciador.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class SseBroker {
    private static final Logger log = LoggerFactory.getLogger(SseBroker.class);
    private final CopyOnWriteArrayList<SseEmitter> clients = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        clients.add(emitter);

        emitter.onCompletion(() -> clients.remove(emitter));
        emitter.onTimeout(() -> {
            try { emitter.complete(); } catch (Exception ignored) {}
            clients.remove(emitter);
        });
        emitter.onError(e -> {
            log.debug("SSE erro no cliente, removendo: {}", e.toString());
            clients.remove(emitter);
        });

        try {
            emitter.send(SseEmitter.event()
                    .name("ping")
                    .reconnectTime(3000)
                    .data("connected"));
        } catch (IOException ignored) {}

        return emitter;
    }

    public void send(String eventName, Object data) {
        List<SseEmitter> toRemove = new ArrayList<>();
        for (SseEmitter emitter : clients) {
            try {
                emitter.send(
                        SseEmitter.event()
                                .name(eventName)
                                .data(data, MediaType.APPLICATION_JSON)
                );
            } catch (Exception ex) {

                toRemove.add(emitter);
                log.debug("Removendo emitter desconectado ({}): {}", eventName, ex.toString());
            }
        }
        // remove fora do loop
        clients.removeAll(toRemove);
        // tenta completar pra liberar recursos
        toRemove.forEach(e -> {
            try { e.complete(); } catch (Exception ignored) {}
        });
    }
}