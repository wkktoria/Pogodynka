package io.github.wkktoria.pogodynka.domain;

public record Weather(
        Location location,
        String imageSource,
        Double temperature,
        Integer humidity,
        Double windSpeed,
        Integer pressure
) {
}
