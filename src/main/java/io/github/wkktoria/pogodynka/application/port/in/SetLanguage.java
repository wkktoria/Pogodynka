package io.github.wkktoria.pogodynka.application.port.in;

import io.github.wkktoria.pogodynka.domain.Language;

public interface SetLanguage {
    void execute(Language language);
}
