package io.github.wkktoria.pogodynka.application.port.out;

import io.github.wkktoria.pogodynka.domain.Language;

import java.util.Locale;

public interface Translator {
    String translate(String key);

    void setLanguage(Language language);

    Locale getLocale();
}
