package io.github.wkktoria.pogodynka.application.port.in;

import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;

public interface SetDefaultLocation {
    void execute(Location location) throws ApiProblemException, InvalidLocationException, InvalidApiKeyException;
}
