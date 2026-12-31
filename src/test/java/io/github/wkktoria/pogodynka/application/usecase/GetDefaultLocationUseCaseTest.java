package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GetDefaultLocationUseCaseTest {
    @Test
    void returnsStoreLocation() {
        final PreferencesStore store = new PreferencesStore() {
            @Override
            public Location getDefaultLocation() {
                return new Location("Krakow");
            }

            @Override
            public void setDefaultLocation(final Location location) {
            }

            @Override
            public Language getLanguage() {
                return Language.ENGLISH;
            }

            @Override
            public void setLanguage(final Language language) {
            }
        };

        assertEquals(new Location("Krakow"), new GetDefaultLocationUseCase(store).execute());
    }
}
