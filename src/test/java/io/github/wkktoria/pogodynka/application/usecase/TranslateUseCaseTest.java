package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.TextCase;
import io.github.wkktoria.pogodynka.application.port.out.Translator;
import io.github.wkktoria.pogodynka.domain.Language;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.MissingResourceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TranslateUseCaseTest {
    @Test
    void appliesRequestedTextCase() {
        final var useCase = new TranslateUseCase(new FixedTranslator("wind speed"));

        assertEquals("WIND SPEED", useCase.execute("windSpeed", TextCase.UPPER_CASE));
        assertEquals("Wind Speed", useCase.execute("windSpeed", TextCase.CAPITALIZED_CASE));
        assertEquals("Wind speed", useCase.execute("windSpeed", TextCase.SENTENCE_CASE));
    }

    @Test
    void returnsNullForMissingKey() {
        final Translator translator = new Translator() {
            @Override
            public String translate(final String key) {
                throw new MissingResourceException("missing", "bundle", key);
            }

            @Override
            public void setLanguage(final Language language) {
            }

            @Override
            public Locale getLocale() {
                return Locale.ENGLISH;
            }
        };
        final var useCase = new TranslateUseCase(translator);

        assertNull(useCase.execute("missing"));
        assertNull(useCase.execute("missing", TextCase.UPPER_CASE));
    }

    private record FixedTranslator(String value) implements Translator {
        @Override
        public String translate(final String key) {
            return value;
        }

        @Override
        public void setLanguage(final Language language) {
        }

        @Override
        public Locale getLocale() {
            return Locale.ENGLISH;
        }
    }
}
