package io.github.wkktoria.pogodynka.infrastructure.ui.swing;

import io.github.wkktoria.pogodynka.application.port.in.Translate;

import javax.swing.*;
import java.awt.*;

public final class ApiKeyPrompt {
    private ApiKeyPrompt() {
    }

    public static String ask(final Component parent, final Translate translate) {
        final String input = (String) JOptionPane.showInputDialog(
                parent,
                translate.execute("apiKeyPrompt"),
                translate.execute("apiKey"),
                JOptionPane.QUESTION_MESSAGE
        );

        if (input == null || input.isBlank()) {
            return null;
        }
        return input.trim();
    }
}
