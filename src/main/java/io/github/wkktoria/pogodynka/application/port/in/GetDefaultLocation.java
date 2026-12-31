package io.github.wkktoria.pogodynka.application.port.in;

import io.github.wkktoria.pogodynka.domain.Location;

public interface GetDefaultLocation {
    Location execute();
}
