package io.github.wkktoria.pogodynka.infrastructure.weather;

import com.sun.net.httpserver.HttpServer;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import io.github.wkktoria.pogodynka.domain.exception.MissingApiKeyException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenWeatherClientTest {
    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void mapsSuccessfulResponseToDomainWeather() throws Exception {
        final String json = """
                {
                  "name": "Warsaw",
                  "weather": [{"icon": "01d"}],
                  "main": {"feels_like": 12.5, "humidity": 70, "pressure": 1012},
                  "wind": {"speed": 4.2}
                }
                """;
        final AtomicReference<String> query = new AtomicReference<>();
        final String baseUrl = startServer(200, json, query);
        final var client = new OpenWeatherClient("secret-key", baseUrl);

        final Weather weather = client.getWeather(new Location("Warsaw"));

        assertEquals(new Location("Warsaw"), weather.location());
        assertEquals("https://openweathermap.org/img/wn/01d.png", weather.imageSource());
        assertEquals(12.5, weather.temperature());
        assertEquals(70, weather.humidity());
        assertEquals(4.2, weather.windSpeed());
        assertEquals(1012, weather.pressure());
        assertTrue(query.get().contains("q=Warsaw"));
        assertTrue(query.get().contains("appid=secret-key"));
        assertTrue(query.get().contains("units=metric"));
    }

    @Test
    void throwsInvalidLocationOnNotFound() throws Exception {
        final var client = new OpenWeatherClient("key", startServer(404, "{\"message\":\"city not found\"}", null));

        assertThrows(InvalidLocationException.class, () -> client.getWeather(new Location("Nowhere")));
    }

    @Test
    void throwsInvalidApiKeyOnUnauthorized() throws Exception {
        final var client = new OpenWeatherClient("bad-key", startServer(401, "{\"message\":\"Invalid API key\"}", null));

        assertThrows(InvalidApiKeyException.class, () -> client.getWeather(new Location("Warsaw")));
    }

    @Test
    void throwsApiProblemOnServerError() throws Exception {
        final var client = new OpenWeatherClient("key", startServer(500, "{}", null));

        assertThrows(ApiProblemException.class, () -> client.getWeather(new Location("Warsaw")));
    }

    @Test
    void throwsMissingApiKeyWhenKeyIsBlank() {
        assertThrows(MissingApiKeyException.class, () -> new OpenWeatherClient("  ", "http://localhost"));
    }

    @Test
    void throwsApiProblemOnMalformedJson() throws Exception {
        final var client = new OpenWeatherClient("key", startServer(200, "not json", null));

        assertThrows(ApiProblemException.class, () -> client.getWeather(new Location("Warsaw")));
    }

    @Test
    void usesCurrentKeyFromSupplier() throws Exception {
        final String json = """
                {
                  "name": "Warsaw",
                  "weather": [{"icon": "01d"}],
                  "main": {"feels_like": 12.5, "humidity": 70, "pressure": 1012},
                  "wind": {"speed": 4.2}
                }
                """;
        final AtomicReference<String> query = new AtomicReference<>();
        final String baseUrl = startServer(200, json, query);
        final String[] key = {"first-key"};
        final var client = new OpenWeatherClient(() -> key[0], baseUrl);

        client.getWeather(new Location("Warsaw"));
        assertTrue(query.get().contains("appid=first-key"));

        key[0] = "second-key";
        client.getWeather(new Location("Warsaw"));
        assertTrue(query.get().contains("appid=second-key"));
    }

    @Test
    void throwsApiProblemOnIncompleteResponse() throws Exception {
        final var client = new OpenWeatherClient("key", startServer(200, "{\"name\":\"Warsaw\"}", null));

        assertThrows(ApiProblemException.class, () -> client.getWeather(new Location("Warsaw")));
    }

    private String startServer(final int status, final String body, final AtomicReference<String> query)
            throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/weather", exchange -> {
            if (query != null) {
                query.set(exchange.getRequestURI().getRawQuery());
            }
            final byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return "http://localhost:" + server.getAddress().getPort() + "/weather";
    }
}
