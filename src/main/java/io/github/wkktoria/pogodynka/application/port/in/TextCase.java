package io.github.wkktoria.pogodynka.application.port.in;

import org.apache.commons.text.WordUtils;

public enum TextCase {
    SENTENCE_CASE {
        @Override
        public String apply(String text) {
            return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
        }
    },
    LOWER_CASE {
        @Override
        public String apply(String text) {
            return text.toLowerCase();
        }
    },
    UPPER_CASE {
        @Override
        public String apply(String text) {
            return text.toUpperCase();
        }
    },
    CAPITALIZED_CASE {
        @Override
        public String apply(String text) {
            return WordUtils.capitalizeFully(text);
        }
    };

    public abstract String apply(String text);
}
