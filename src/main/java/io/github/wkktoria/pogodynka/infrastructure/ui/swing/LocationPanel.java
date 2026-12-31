package io.github.wkktoria.pogodynka.infrastructure.ui.swing;

import io.github.wkktoria.pogodynka.domain.Weather;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

class LocationPanel extends JPanel {
    private static final Logger LOGGER = LoggerFactory.getLogger(LocationPanel.class);

    private final JLabel locationImageLabel = new JLabel();
    private final JLabel locationLabel = new JLabel();

    LocationPanel() {
        add(locationImageLabel);
        add(locationLabel);
    }

    void updateWeather(final Weather weather) {
        locationLabel.setText(weather.location().value());
        setLocationImageLabel(weather.imageSource());
    }

    private void setLocationImageLabel(final String imageSource) {
        try {
            final Image image = ImageIO.read(new URI(imageSource).toURL());
            locationImageLabel.setIcon(new ImageIcon(image));
        } catch (IOException | URISyntaxException e) {
            LOGGER.error("Couldn't load image", e);
        }
    }
}
