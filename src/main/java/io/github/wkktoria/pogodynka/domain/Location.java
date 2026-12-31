package io.github.wkktoria.pogodynka.domain;

public record Location(String value) {
    public Location {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Location must not be blank");
        }
        value = value.trim();
    }
}
