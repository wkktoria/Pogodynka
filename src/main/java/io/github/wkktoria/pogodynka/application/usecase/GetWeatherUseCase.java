package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.GetWeather;
import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;

public class GetWeatherUseCase implements GetWeather {
    private final WeatherProvider weatherProvider;

    public GetWeatherUseCase(final WeatherProvider weatherProvider) {
        this.weatherProvider = weatherProvider;
    }

    @Override
    public Weather execute(final Location location)
            throws ApiProblemException, InvalidLocationException, InvalidApiKeyException {
        return weatherProvider.getWeather(location);
    }
}
