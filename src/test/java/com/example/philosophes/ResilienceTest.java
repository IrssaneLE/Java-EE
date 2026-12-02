package com.example.philosophes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ResilienceTest {

    @Autowired
    private MasterClient client;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    private final List<HttpServer> servers = new ArrayList<>();

    @BeforeEach
    void resetCircuitBreaker() {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("peerService");
        cb.reset();
    }

    @AfterEach
    void tearDown() {
        for (HttpServer s : servers) {
            s.stop(0);
        }
        servers.clear();
    }

    private HttpServer demarrerServeurCalcul(int delaiMs, int codeHttp, String corpsJson)
            throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress(0), 0);
        s.createContext("/calculer", exchange -> {
            if (delaiMs > 0) {
                try {
                    Thread.sleep(delaiMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            byte[] bytes = corpsJson.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(codeHttp, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        s.start();
        servers.add(s);
        return s;
    }

    @Test
    void workerLentDeclencheTimeoutEtFallbackSansBloquer() throws Exception {
        // Délai supérieur au timeout HTTP de 2s configuré côté client
        HttpServer lent = demarrerServeurCalcul(
                3000,
                200,
                "{\"jobId\":\"j-lent\",\"taskId\":0,\"degres\":{\"0\":1}}"
        );
        String urlLent = "http://localhost:" + lent.getAddress().getPort();

        Tache tache = new Tache("j-lent", 0, List.of(0), List.of(new Arete(0, 1)));

        long debut = System.currentTimeMillis();
        Resultat res = client.appelerWorkerProtege(urlLent, tache);
        long duree = System.currentTimeMillis() - debut;

        assertNotNull(res);
        assertTrue(duree < 10_000, "L'appel ne doit pas bloquer indéfiniment (durée=" + duree + "ms)");
    }

    @Test
    void workerEnErreur500PasseParLeFallback() throws Exception {
        HttpServer enPanne = demarrerServeurCalcul(0, 500, "{\"error\":\"boom\"}");
        String urlPanne = "http://localhost:" + enPanne.getAddress().getPort();

        Tache tache = new Tache("j-500", 0, List.of(0), List.of(new Arete(0, 1)));

        Resultat res = client.appelerWorkerProtege(urlPanne, tache);

        assertNotNull(res);
        assertEquals("j-500", res.jobId());
        assertEquals(0, res.taskId());
        assertEquals(Map.of(), res.degres());
    }

    @Test
    void circuitBreakerPasseEnOpenApresPlusieursEchecs() throws Exception {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("peerService");
        Tache tache = new Tache("j-cb", 0, List.of(0), List.of());

        // sliding-window-size=5 et failure-rate-threshold=50 -> 5 appels ratés ouvrent le circuit
        for (int i = 0; i < 5; i++) {
            client.appelerWorkerProtege("http://localhost:59999", tache);
        }

        assertEquals(CircuitBreaker.State.OPEN, cb.getState());
    }
}