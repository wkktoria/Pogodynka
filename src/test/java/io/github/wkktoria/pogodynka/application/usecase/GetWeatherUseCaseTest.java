package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.out.WeatherProvider;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetWeatherUseCaseTest {
    @Test
    void returnsWeatherFromProvider() throws Exception {
        final Location location = new Location("Warsaw");
        final Weather weather = new Weather(location, "icon", 20.0, 50, 3.0, 1000);
        final WeatherProvider provider = requested -> {
            assertSame(location, requested);
            return weather;
        };

        assertSame(weather, new GetWeatherUseCase(provider).execute(location));
    }

    @Test
    void propagatesProviderException() {
        final WeatherProvider provider = location -> {
            throw new InvalidLocationException();
        };

        assertThrows(InvalidLocationException.class,
                () -> new GetWeatherUseCase(provider).execute(new Location("Nowhere")));
    }
}
