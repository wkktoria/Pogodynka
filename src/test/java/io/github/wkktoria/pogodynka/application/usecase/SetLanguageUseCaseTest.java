package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.application.port.out.Translator;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SetLanguageUseCaseTest {
    @Test
    void updatesStoreAndTranslator() {
        final var store = new FakeStore();
        final var translator = new FakeTranslator();
        final var useCase = new SetLanguageUseCase(store, translator);

        useCase.execute(Language.POLISH);

        assertEquals(Language.POLISH, store.language);
        assertEquals(Language.POLISH, translator.language);
    }

    private static final class FakeStore implements PreferencesStore {
        Language language;

        @Override
        public Location getDefaultLocation() {
            return new Location("Warsaw");
        }

        @Override
        public void setDefaultLocation(final Location location) {
        }

        @Override
        public Language getLanguage() {
            return language;
        }

        @Override
        public void setLanguage(final Language language) {
            this.language = language;
        }
    }

    private static final class FakeTranslator implements Translator {
        Language language;

        @Override
        public String translate(final String key) {
            return key;
        }

        @Override
        public void setLanguage(final Language language) {
            this.language = language;
        }

        @Override
        public Locale getLocale() {
            return Locale.ENGLISH;
        }
    }
}
