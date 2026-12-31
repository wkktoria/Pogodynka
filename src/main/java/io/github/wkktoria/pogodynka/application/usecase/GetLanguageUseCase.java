package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.GetLanguage;
import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.domain.Language;

public class GetLanguageUseCase implements GetLanguage {
    private final PreferencesStore preferencesStore;

    public GetLanguageUseCase(final PreferencesStore preferencesStore) {
        this.preferencesStore = preferencesStore;
    }

    @Override
    public Language execute() {
        return preferencesStore.getLanguage();
    }
}
