package io.github.wkktoria.pogodynka.infrastructure.ui.swing;

import io.github.wkktoria.pogodynka.application.port.in.TextCase;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.domain.Weather;

import javax.swing.*;
import java.awt.*;

class InfoPanel extends JPanel {
    private final Translate translate;

    private final JLabel temperatureLabel = new JLabel();
    private final JLabel humidityLabel = new JLabel();
    private final JLabel windSpeedLabel = new JLabel();
    private final JLabel pressureLabel = new JLabel();

    private Weather weather;

    InfoPanel(final Translate translate) {
        this.translate = translate;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        temperatureLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        humidityLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        windSpeedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        pressureLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(temperatureLabel);
        add(humidityLabel);
        add(windSpeedLabel);
        add(pressureLabel);
    }

    void updateWeather(final Weather weather) {
        this.weather = weather;
        updateLabels();
    }

    void updateLabels() {
        if (weather == null) {
            return;
        }

        temperatureLabel.setText(
                translate.execute("temperature", TextCase.CAPITALIZED_CASE)
                        + ": " + weather.temperature() + "°C"
        );
        humidityLabel.setText(
                translate.execute("humidity", TextCase.CAPITALIZED_CASE)
                        + ": " + weather.humidity() + "%"
        );
        windSpeedLabel.setText(
                translate.execute("windSpeed", TextCase.CAPITALIZED_CASE)
                        + ": " + weather.windSpeed() + " m/s"
        );
        pressureLabel.setText(
                translate.execute("pressure", TextCase.CAPITALIZED_CASE)
                        + ": " + weather.pressure() + " hPa"
        );
    }
}
