package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.GenerateReport;
import io.github.wkktoria.pogodynka.application.port.in.TextCase;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.application.port.out.ReportWriter;
import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;

import java.util.HashMap;
import java.util.Map;

public class GenerateReportUseCase implements GenerateReport {
    private final WeatherProvider weatherProvider;
    private final Translate translate;
    private final ReportWriter reportWriter;

    public GenerateReportUseCase(final WeatherProvider weatherProvider,
                                 final Translate translate,
                                 final ReportWriter reportWriter) {
        this.weatherProvider = weatherProvider;
        this.translate = translate;
        this.reportWriter = reportWriter;
    }

    @Override
    public void execute(final String filePath, final Location location)
            throws ApiProblemException, InvalidLocationException, InvalidApiKeyException,
            ReportGenerationProblemException {
        final Weather weather = weatherProvider.getWeather(location);

        final Map<String, String> labels = new HashMap<>();
        labels.put(ReportWriter.LABEL_TITLE, translate.execute("weatherReport", TextCase.UPPER_CASE));
        labels.put(ReportWriter.LABEL_LOCATION, translate.execute("location", TextCase.CAPITALIZED_CASE));
        labels.put(ReportWriter.LABEL_TEMPERATURE, translate.execute("temperature", TextCase.CAPITALIZED_CASE));
        labels.put(ReportWriter.LABEL_HUMIDITY, translate.execute("humidity", TextCase.CAPITALIZED_CASE));
        labels.put(ReportWriter.LABEL_WIND_SPEED, translate.execute("windSpeed", TextCase.CAPITALIZED_CASE));
        labels.put(ReportWriter.LABEL_PRESSURE, translate.execute("pressure", TextCase.CAPITALIZED_CASE));

        reportWriter.write(filePath, weather, labels, translate.getLocale());
    }
}
