package io.github.wkktoria.pogodynka.application.port.out;

import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;

import java.util.Locale;
import java.util.Map;

public interface ReportWriter {
    void write(String filePath, Weather weather, Map<String, String> labels, Locale locale)
            throws ReportGenerationProblemException;
}
