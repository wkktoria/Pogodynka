package io.github.wkktoria.pogodynka.infrastructure.i18n;

import io.github.wkktoria.pogodynka.application.port.out.Translator;
import io.github.wkktoria.pogodynka.domain.Language;

import java.util.Locale;
import java.util.ResourceBundle;

public class ResourceBundleTranslator implements Translator {
    private static final String BUNDLE_NAME = "pogodynka.resource";

    private Locale locale;
    private ResourceBundle resourceBundle;

    public ResourceBundleTranslator() {
        setLanguage(Language.ENGLISH);
    }

    @Override
    public String translate(final String key) {
        return resourceBundle.getString(key);
    }

    @Override
    public void setLanguage(final Language language) {
        locale = toLocale(language);
        resourceBundle = ResourceBundle.getBundle(BUNDLE_NAME, locale);
    }

    @Override
    public Locale getLocale() {
        return locale;
    }

    private static Locale toLocale(final Language language) {
        return switch (language) {
            case ENGLISH -> Locale.ENGLISH;
            case POLISH -> Locale.of("pl", "PL");
            case RUSSIAN -> Locale.of("ru", "RU");
        };
    }
}
