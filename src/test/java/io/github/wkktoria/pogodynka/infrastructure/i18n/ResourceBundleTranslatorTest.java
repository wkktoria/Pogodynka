package io.github.wkktoria.pogodynka.infrastructure.i18n;

import io.github.wkktoria.pogodynka.domain.Language;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResourceBundleTranslatorTest {
    @Test
    void switchesLanguageAndLocale() {
        final var translator = new ResourceBundleTranslator();

        assertEquals("temperature", translator.translate("temperature"));

        translator.setLanguage(Language.POLISH);
        assertEquals("temperatura", translator.translate("temperature"));
        assertEquals(Locale.of("pl", "PL"), translator.getLocale());

        translator.setLanguage(Language.RUSSIAN);
        assertEquals("температура", translator.translate("temperature"));
        assertEquals(Locale.of("ru", "RU"), translator.getLocale());
    }
}
