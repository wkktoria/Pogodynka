package io.github.wkktoria.pogodynka.application.port.out;

import java.util.Optional;

public interface ApiKeyStore {
    Optional<String> getApiKey();

    void setApiKey(String apiKey);
}
