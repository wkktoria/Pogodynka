package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.application.port.out.ReportWriter;
import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GenerateReportUseCaseTest {
    @Test
    void fetchesWeatherOnceAndWritesTranslatedReport() throws Exception {
        final Location warsaw = new Location("Warsaw");
        final Weather weather = new Weather(warsaw, "icon", 20.0, 50, 3.0, 1000);
        final int[] providerCalls = {0};
        final WeatherProvider provider = location -> {
            providerCalls[0]++;
            return weather;
        };
        final Translate translate = new FakeTranslate();
        final CapturingReportWriter writer = new CapturingReportWriter();
        final var useCase = new GenerateReportUseCase(provider, translate, writer);

        useCase.execute("/tmp/report.pdf", warsaw);

        assertEquals(1, providerCalls[0]);
        assertEquals("/tmp/report.pdf", writer.path);
        assertSame(weather, writer.weather);
        assertEquals(Locale.of("pl", "PL"), writer.locale);
        assertEquals("WEATHER REPORT", writer.labels.get(ReportWriter.LABEL_TITLE));
        assertEquals("Location", writer.labels.get(ReportWriter.LABEL_LOCATION));
        assertEquals("Wind Speed", writer.labels.get(ReportWriter.LABEL_WIND_SPEED));
    }

    @Test
    void propagatesWriterFailure() {
        final Location warsaw = new Location("Warsaw");
        final Weather weather = new Weather(warsaw, "icon", 20.0, 50, 3.0, 1000);
        final ReportWriter failingWriter = (filePath, w, labels, locale) -> {
            throw new ReportGenerationProblemException();
        };
        final var useCase = new GenerateReportUseCase(location -> weather, new FakeTranslate(), failingWriter);

        assertThrows(ReportGenerationProblemException.class,
                () -> useCase.execute("/tmp/report.pdf", warsaw));
    }

    private static final class FakeTranslate implements Translate {
        @Override
        public String execute(final String key) {
            return switch (key) {
                case "weatherReport" -> "weather report";
                case "windSpeed" -> "wind speed";
                default -> key;
            };
        }

        @Override
        public String execute(final String key, final io.github.wkktoria.pogodynka.application.port.in.TextCase textCase) {
            return textCase.apply(execute(key));
        }

        @Override
        public Locale getLocale() {
            return Locale.of("pl", "PL");
        }
    }

    private static final class CapturingReportWriter implements ReportWriter {
        String path;
        Weather weather;
        Map<String, String> labels;
        Locale locale;

        @Override
        public void write(final String filePath, final Weather weather, final Map<String, String> labels,
                          final Locale locale) {
            this.path = filePath;
            this.weather = weather;
            this.labels = labels;
            this.locale = locale;
        }
    }
}
