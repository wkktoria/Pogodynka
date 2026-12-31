package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.GetDefaultLocation;
import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.domain.Location;

public class GetDefaultLocationUseCase implements GetDefaultLocation {
    private final PreferencesStore preferencesStore;

    public GetDefaultLocationUseCase(final PreferencesStore preferencesStore) {
        this.preferencesStore = preferencesStore;
    }

    @Override
    public Location execute() {
        return preferencesStore.getDefaultLocation();
    }
}
