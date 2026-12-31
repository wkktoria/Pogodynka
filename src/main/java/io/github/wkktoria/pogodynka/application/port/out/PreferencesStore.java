package io.github.wkktoria.pogodynka.application.port.out;

import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;

public interface PreferencesStore {
    Location getDefaultLocation();

    void setDefaultLocation(Location location);

    Language getLanguage();

    void setLanguage(Language language);
}
