package io.github.wkktoria.pogodynka.infrastructure.report;

import com.sun.net.httpserver.HttpServer;
import io.github.wkktoria.pogodynka.application.port.out.ReportWriter;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenPdfReportWriterTest {
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII="
    );

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void writesPdfFile(@TempDir final Path tempDir) throws Exception {
        final String imageUrl = startImageServer();
        final Weather weather = new Weather(new Location("Warsaw"), imageUrl, 20.0, 50, 3.0, 1000);
        final Map<String, String> labels = new HashMap<>();
        labels.put(ReportWriter.LABEL_TITLE, "WEATHER REPORT");
        labels.put(ReportWriter.LABEL_LOCATION, "Location");
        labels.put(ReportWriter.LABEL_TEMPERATURE, "Temperature");
        labels.put(ReportWriter.LABEL_HUMIDITY, "Humidity");
        labels.put(ReportWriter.LABEL_WIND_SPEED, "Wind Speed");
        labels.put(ReportWriter.LABEL_PRESSURE, "Pressure");
        final Path file = tempDir.resolve("report.pdf");

        new OpenPdfReportWriter().write(file.toString(), weather, labels, Locale.ENGLISH);

        assertTrue(Files.exists(file));
        assertTrue(Files.size(file) > 0);
    }

    @Test
    void throwsWhenFileCannotBeWritten(@TempDir final Path tempDir) {
        final Weather weather = new Weather(new Location("Warsaw"), "http://localhost/icon.png", 20.0, 50, 3.0, 1000);

        assertThrows(ReportGenerationProblemException.class,
                () -> new OpenPdfReportWriter().write(
                        tempDir.resolve("missing/report.pdf").toString(), weather, Map.of(), Locale.ENGLISH));
    }

    private String startImageServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/icon.png", exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "image/png");
            exchange.sendResponseHeaders(200, PNG.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(PNG);
            }
        });
        server.start();
        return "http://localhost:" + server.getAddress().getPort() + "/icon.png";
    }
}
