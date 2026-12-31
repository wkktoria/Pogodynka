package io.github.wkktoria.pogodynka.infrastructure.preferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JavaApiKeyStoreTest {
    private Preferences preferences;
    private JavaApiKeyStore store;

    @BeforeEach
    void setUp() {
        preferences = Preferences.userRoot().node("pogodynka-test-" + UUID.randomUUID());
        store = new JavaApiKeyStore(preferences);
    }

    @AfterEach
    void tearDown() throws Exception {
        preferences.removeNode();
    }

    @Test
    void returnsEmptyWhenNoKeyStored() {
        assertTrue(store.getApiKey().isEmpty());
    }

    @Test
    void persistsApiKey() {
        store.setApiKey("secret-key");

        assertEquals(Optional.of("secret-key"), store.getApiKey());
    }

    @Test
    void ignoresBlankStoredKey() {
        preferences.put("apiKey", "   ");

        assertTrue(store.getApiKey().isEmpty());
    }
}
