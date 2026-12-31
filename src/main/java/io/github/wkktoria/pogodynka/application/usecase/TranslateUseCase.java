package io.github.wkktoria.pogodynka.application.usecase;

import io.github.wkktoria.pogodynka.application.port.in.TextCase;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.application.port.out.Translator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.MissingResourceException;

public class TranslateUseCase implements Translate {
    private static final Logger LOGGER = LoggerFactory.getLogger(TranslateUseCase.class);
    private final Translator translator;

    public TranslateUseCase(final Translator translator) {
        this.translator = translator;
    }

    @Override
    public String execute(final String key) {
        try {
            return translator.translate(key);
        } catch (MissingResourceException e) {
            LOGGER.error("Cannot get resource: {}", key);
            return null;
        }
    }

    @Override
    public String execute(final String key, final TextCase textCase) {
        final String text = execute(key);
        return text == null ? null : textCase.apply(text);
    }

    @Override
    public Locale getLocale() {
        return translator.getLocale();
    }
}
