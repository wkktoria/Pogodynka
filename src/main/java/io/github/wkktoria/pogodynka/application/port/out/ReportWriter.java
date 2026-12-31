package io.github.wkktoria.pogodynka.application.port.out;

import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;

import java.util.Locale;
import java.util.Map;

public interface ReportWriter {
    String LABEL_TITLE = "title";
    String LABEL_LOCATION = "location";
    String LABEL_TEMPERATURE = "temperature";
    String LABEL_HUMIDITY = "humidity";
    String LABEL_WIND_SPEED = "windSpeed";
    String LABEL_PRESSURE = "pressure";

    void write(String filePath, Weather weather, Map<String, String> labels, Locale locale)
            throws ReportGenerationProblemException;
}
