package io.github.wkktoria.pogodynka.infrastructure.ui.swing;

import io.github.wkktoria.pogodynka.application.port.in.GenerateReport;
import io.github.wkktoria.pogodynka.application.port.in.GetWeather;
import io.github.wkktoria.pogodynka.application.port.in.SetDefaultLocation;
import io.github.wkktoria.pogodynka.application.port.in.SetLanguage;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ApiProblemException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidApiKeyException;
import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class MainFrame extends JFrame {
    private static final Logger LOGGER = LoggerFactory.getLogger(MainFrame.class);

    private final Translate translate;
    private final GetWeather getWeather;
    private final SetDefaultLocation setDefaultLocation;
    private final SetLanguage setLanguage;
    private final GenerateReport generateReport;
    private final Consumer<String> apiKeySetter;
    private final Toolbar toolbar;
    private final MainPanel mainPanel;
    private final JMenu settingsMenu = new JMenu();
    private final JMenuItem configureApiKeyItem = new JMenuItem();

    private Weather currentWeather;

    public MainFrame(final String title,
                     final Translate translate,
                     final GetWeather getWeather,
                     final SetDefaultLocation setDefaultLocation,
                     final SetLanguage setLanguage,
                     final GenerateReport generateReport,
                     final Consumer<String> apiKeySetter,
                     final Weather initialWeather) {
        this.translate = translate;
        this.getWeather = getWeather;
        this.setDefaultLocation = setDefaultLocation;
        this.setLanguage = setLanguage;
        this.generateReport = generateReport;
        this.apiKeySetter = apiKeySetter;

        settingsMenu.add(configureApiKeyItem);
        configureApiKeyItem.addActionListener(e -> configureApiKey());
        final JMenuBar menuBar = new JMenuBar();
        menuBar.add(settingsMenu);
        setJMenuBar(menuBar);

        toolbar = new Toolbar(translate, this::changeLanguage, this::storeDefaultLocation, this::createReport);
        final LocationPanel locationPanel = new LocationPanel();
        final InfoPanel infoPanel = new InfoPanel(translate);
        final InputPanel inputPanel = new InputPanel(translate, this::searchWeather);
        mainPanel = new MainPanel(locationPanel, infoPanel, inputPanel);

        setTitle(title);
        setSize(new Dimension(560, 280));
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(toolbar, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        updateWeather(initialWeather);
        updateLanguage();
    }

    public void showFrame() {
        updateLanguage();
        setVisible(true);
    }

    private Weather searchWeather(final String rawLocation) {
        if (rawLocation == null || rawLocation.isBlank()) {
            return null;
        }

        final Location location;
        try {
            location = new Location(rawLocation);
        } catch (IllegalArgumentException e) {
            return null;
        }

        try {
            final Weather weather = getWeather.execute(location);
            updateWeather(weather);
            return weather;
        } catch (ApiProblemException | InvalidLocationException | InvalidApiKeyException e) {
            LOGGER.error(e.getLocalizedMessage());
            return null;
        }
    }

    private boolean storeDefaultLocation(final Location location) {
        try {
            setDefaultLocation.execute(location);
            return true;
        } catch (ApiProblemException | InvalidLocationException | InvalidApiKeyException e) {
            LOGGER.error("Cannot set location to: {}", location.value());
            return false;
        }
    }

    private void changeLanguage(final Language language) {
        setLanguage.execute(language);
        LOGGER.info("Language set to: {}", language);
        updateLanguage();
    }

    private boolean createReport(final String filePath) {
        if (currentWeather == null) {
            return false;
        }

        try {
            generateReport.execute(filePath, currentWeather.location());
            return true;
        } catch (ApiProblemException | InvalidLocationException | InvalidApiKeyException
                 | ReportGenerationProblemException e) {
            LOGGER.error(e.getLocalizedMessage());
            return false;
        }
    }

    private void configureApiKey() {
        final String apiKey = ApiKeyPrompt.ask(this, translate);
        if (apiKey == null) {
            return;
        }

        apiKeySetter.accept(apiKey);
        JOptionPane.showMessageDialog(this,
                translate.execute("apiKeySetSuccessfully"),
                translate.execute("configureApiKey"),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateWeather(final Weather weather) {
        currentWeather = weather;
        mainPanel.getLocationPanel().updateWeather(weather);
        mainPanel.getInfoPanel().updateWeather(weather);
    }

    private void updateLanguage() {
        settingsMenu.setText(translate.execute("settings"));
        configureApiKeyItem.setText(translate.execute("configureApiKey"));
        toolbar.updateLabels();
        mainPanel.getInfoPanel().updateLabels();
        mainPanel.getInputPanel().updateLabels();
    }
}
