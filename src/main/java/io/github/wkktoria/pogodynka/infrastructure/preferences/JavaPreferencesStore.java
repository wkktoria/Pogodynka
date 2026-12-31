package io.github.wkktoria.pogodynka.infrastructure.preferences;

import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;

import java.util.prefs.Preferences;

public class JavaPreferencesStore implements PreferencesStore {
    // Keep the legacy node name so existing user preferences survive the migration.
    private static final String NODE_NAME = "io.github.wkktoria.pogodynka.service.PreferencesService";
    private static final String LOCATION_KEY = "location";
    private static final String DEFAULT_LOCATION = "Warsaw";
    private static final String LANGUAGE_KEY = "language";
    private static final Language DEFAULT_LANGUAGE = Language.ENGLISH;

    private final Preferences preferences;

    public JavaPreferencesStore() {
        this(Preferences.userRoot().node(NODE_NAME));
    }

    JavaPreferencesStore(final Preferences preferences) {
        this.preferences = preferences;
    }

    @Override
    public Location getDefaultLocation() {
        return new Location(preferences.get(LOCATION_KEY, DEFAULT_LOCATION));
    }

    @Override
    public void setDefaultLocation(final Location location) {
        preferences.put(LOCATION_KEY, location.value());
    }

    @Override
    public Language getLanguage() {
        final String stored = preferences.get(LANGUAGE_KEY, DEFAULT_LANGUAGE.name());
        try {
            return Language.valueOf(stored);
        } catch (IllegalArgumentException e) {
            return DEFAULT_LANGUAGE;
        }
    }

    @Override
    public void setLanguage(final Language language) {
        preferences.put(LANGUAGE_KEY, language.name());
    }
}
