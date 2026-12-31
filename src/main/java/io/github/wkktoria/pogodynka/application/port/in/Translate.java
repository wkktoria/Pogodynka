package io.github.wkktoria.pogodynka.application.port.in;

import java.util.Locale;

public interface Translate {
    String execute(String key);

    String execute(String key, TextCase textCase);

    Locale getLocale();
}
