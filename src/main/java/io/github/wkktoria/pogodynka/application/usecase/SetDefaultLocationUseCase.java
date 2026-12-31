package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.SetDefaultLocation;
import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;

public class SetDefaultLocationUseCase implements SetDefaultLocation {
    private final WeatherProvider weatherProvider;
    private final PreferencesStore preferencesStore;

    public SetDefaultLocationUseCase(final WeatherProvider weatherProvider,
                                     final PreferencesStore preferencesStore) {
        this.weatherProvider = weatherProvider;
        this.preferencesStore = preferencesStore;
    }

    @Override
    public void execute(final Location location)
            throws ApiProblemException, InvalidLocationException, InvalidApiKeyException {
        weatherProvider.getWeather(location);
        preferencesStore.setDefaultLocation(location);
    }
}
