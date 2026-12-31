package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.SetLanguage;
import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.application.port.out.Translator;
import io.github.wkktoria.pogodynka.domain.Language;

public class SetLanguageUseCase implements SetLanguage {
    private final PreferencesStore preferencesStore;
    private final Translator translator;

    public SetLanguageUseCase(final PreferencesStore preferencesStore, final Translator translator) {
        this.preferencesStore = preferencesStore;
        this.translator = translator;
    }

    @Override
    public void execute(final Language language) {
        preferencesStore.setLanguage(language);
        translator.setLanguage(language);
    }
}
