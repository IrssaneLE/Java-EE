package com.example.philosophes;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MasterClientTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final List<HttpServer> servers = new ArrayList<>();

    @AfterEach
    void tearDown() {
        for (HttpServer s : servers) {
            s.stop(0);
        }
        servers.clear();
    }

    private HttpServer demarrerWorkerMock() throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress(0), 0);
        s.createContext("/calculer", exchange -> {
            byte[] reqBytes = exchange.getRequestBody().readAllBytes();
            Tache tache = mapper.readValue(reqBytes, Tache.class);
            Resultat resultat = new Resultat(
                    tache.jobId(),
                    tache.taskId(),
                    Worker.calculerDegres(tache)
            );
            byte[] respBytes = mapper.writeValueAsBytes(resultat);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, respBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(respBytes);
            }
        });
        s.start();
        servers.add(s);
        return s;
    }

    @Test
    void deuxWorkersDonnentLeMemeResultatQueLeCalculLocal() throws Exception {
        HttpServer w1 = demarrerWorkerMock();
        HttpServer w2 = demarrerWorkerMock();

        List<Integer> noeuds = List.of(0, 1, 2, 3, 4, 5);
        List<Arete> aretes = List.of(
                new Arete(0, 1), new Arete(1, 2), new Arete(2, 3),
                new Arete(3, 4), new Arete(4, 5), new Arete(5, 0),
                new Arete(0, 3)
        );

        Map<Integer, Integer> attendu =
                Worker.calculerDegres(new Tache("ref", 0, noeuds, aretes));

        MasterClient master = new MasterClient(List.of(
                "http://localhost:" + w1.getAddress().getPort(),
                "http://localhost:" + w2.getAddress().getPort()
        ));

        assertEquals(attendu, master.calculerDegres("j1", noeuds, aretes));
    }

    @Test
    void unWorkerMortEstContourne() throws Exception {
        HttpServer wActif = demarrerWorkerMock();

        List<Integer> noeuds = List.of(0, 1, 2, 3);
        List<Arete> aretes = List.of(new Arete(0, 1), new Arete(2, 3), new Arete(1, 2));

        Map<Integer, Integer> attendu =
                Worker.calculerDegres(new Tache("ref", 0, noeuds, aretes));

        // 59999 : port non ouvert, suivi d'un worker mock actif
        MasterClient master = new MasterClient(List.of(
                "http://localhost:59999",
                "http://localhost:" + wActif.getAddress().getPort()
        ));

        assertEquals(attendu, master.calculerDegres("j2", noeuds, aretes));
    }
}