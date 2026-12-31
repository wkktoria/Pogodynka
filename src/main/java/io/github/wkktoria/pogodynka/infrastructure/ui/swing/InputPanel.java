package io.github.wkktoria.pogodynka.infrastructure.ui.swing;

import io.github.wkktoria.pogodynka.application.port.in.TextCase;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.domain.Weather;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.function.Function;

class InputPanel extends JPanel {
    private final Translate translate;
    private final Function<String, Weather> weatherSearch;

    private final JTextField locationTextField = new JTextField();
    private final JButton searchButton = new JButton();

    InputPanel(final Translate translate, final Function<String, Weather> weatherSearch) {
        this.translate = translate;
        this.weatherSearch = weatherSearch;

        locationTextField.setColumns(20);
        locationTextField.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchWeather();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
            }
        });

        searchButton.addActionListener(e -> searchWeather());

        add(locationTextField);
        add(searchButton);
    }

    void updateLabels() {
        searchButton.setText(
                translate.execute("search", TextCase.CAPITALIZED_CASE)
        );
    }

    private void searchWeather() {
        final String location = locationTextField.getText();

        if (location.isEmpty()) {
            return;
        }

        final Weather weather = weatherSearch.apply(location);

        if (weather == null) {
            JOptionPane.showMessageDialog(null,
                    translate.execute("couldNotFindWeatherInformationFor", TextCase.SENTENCE_CASE)
                            + " " + location + ".",
                    translate.execute("invalidLocation", TextCase.CAPITALIZED_CASE),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        locationTextField.setText("");
    }
}
