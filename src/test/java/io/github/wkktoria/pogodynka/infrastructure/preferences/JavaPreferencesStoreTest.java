package io.github.wkktoria.pogodynka.infrastructure.preferences;

import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JavaPreferencesStoreTest {
    private Preferences preferences;
    private JavaPreferencesStore store;

    @BeforeEach
    void setUp() {
        preferences = Preferences.userRoot().node("pogodynka-test-" + UUID.randomUUID());
        store = new JavaPreferencesStore(preferences);
    }

    @AfterEach
    void tearDown() throws Exception {
        preferences.removeNode();
    }

    @Test
    void returnsDefaultsWhenNothingStored() {
        assertEquals(new Location("Warsaw"), store.getDefaultLocation());
        assertEquals(Language.ENGLISH, store.getLanguage());
    }

    @Test
    void persistsLocationAndLanguage() {
        store.setDefaultLocation(new Location("Krakow"));
        store.setLanguage(Language.RUSSIAN);

        assertEquals(new Location("Krakow"), store.getDefaultLocation());
        assertEquals(Language.RUSSIAN, store.getLanguage());
    }

    @Test
    void fallsBackToEnglishForUnknownStoredLanguage() {
        preferences.put("language", "UNKNOWN");

        assertEquals(Language.ENGLISH, store.getLanguage());
    }
}
