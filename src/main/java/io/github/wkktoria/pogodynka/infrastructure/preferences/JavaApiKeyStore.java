package io.github.wkktoria.pogodynka.infrastructure.preferences;

import io.github.wkktoria.pogodynka.application.port.out.ApiKeyStore;

import java.util.Optional;
import java.util.prefs.Preferences;

public class JavaApiKeyStore implements ApiKeyStore {
    private static final String API_KEY = "apiKey";

    private final Preferences preferences;

    public JavaApiKeyStore() {
        this(Preferences.userRoot().node(JavaPreferencesStore.NODE_NAME));
    }

    JavaApiKeyStore(final Preferences preferences) {
        this.preferences = preferences;
    }

    @Override
    public Optional<String> getApiKey() {
        final String apiKey = preferences.get(API_KEY, null);
        return apiKey == null || apiKey.isBlank() ? Optional.empty() : Optional.of(apiKey);
    }

    @Override
    public void setApiKey(final String apiKey) {
        preferences.put(API_KEY, apiKey);
    }
}
