package io.github.wkktoria.pogodynka.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocationTest {
    @Test
    void trimsValue() {
        assertEquals("Warsaw", new Location("  Warsaw  ").value());
    }

    @Test
    void rejectsBlankValue() {
        assertThrows(IllegalArgumentException.class, () -> new Location("   "));
        assertThrows(IllegalArgumentException.class, () -> new Location(null));
    }
}
