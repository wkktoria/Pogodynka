package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GetLanguageUseCaseTest {
    @Test
    void returnsStoreLanguage() {
        final PreferencesStore store = new PreferencesStore() {
            @Override
            public Location getDefaultLocation() {
                return new Location("Warsaw");
            }

            @Override
            public void setDefaultLocation(final Location location) {
            }

            @Override
            public Language getLanguage() {
                return Language.RUSSIAN;
            }

            @Override
            public void setLanguage(final Language language) {
            }
        };

        assertEquals(Language.RUSSIAN, new GetLanguageUseCase(store).execute());
    }
}
