package io.github.wkktoria.pogodynka.application.port.out;

import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;

public interface WeatherProvider {
    Weather getWeather(Location location)
            throws ApiProblemException, InvalidLocationException, InvalidApiKeyException;
}
