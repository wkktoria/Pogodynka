package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.out.PreferencesStore;
import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SetDefaultLocationUseCaseTest {
    private final FakePreferencesStore store = new FakePreferencesStore();
    private final Location warsaw = new Location("Warsaw");

    @Test
    void storesLocationWhenValid() throws Exception {
        final WeatherProvider provider = location -> weatherAt(location);
        final var useCase = new SetDefaultLocationUseCase(provider, store);

        useCase.execute(warsaw);

        assertEquals(warsaw, store.location);
    }

    @Test
    void doesNotStoreLocationWhenProviderRejectsIt() {
        final WeatherProvider provider = location -> {
            throw new InvalidLocationException();
        };
        final var useCase = new SetDefaultLocationUseCase(provider, store);

        assertThrows(InvalidLocationException.class, () -> useCase.execute(warsaw));
        assertNull(store.location);
    }

    private static Weather weatherAt(final Location location) {
        return new Weather(location, "icon", 20.0, 50, 3.0, 1000);
    }

    private static final class FakePreferencesStore implements PreferencesStore {
        Location location;
        Language language = Language.ENGLISH;

        @Override
        public Location getDefaultLocation() {
            return location;
        }

        @Override
        public void setDefaultLocation(final Location location) {
            this.location = location;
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
}
