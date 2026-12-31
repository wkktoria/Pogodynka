package io.github.wkktoria.pogodynka.application.port.in;

import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;

public interface GetWeather {
    Weather execute(Location location) throws ApiProblemException, InvalidLocationException, InvalidApiKeyException;
}
