package io.github.wkktoria.pogodynka.infrastructure.ui.swing;

import io.github.wkktoria.pogodynka.application.port.in.TextCase;
import io.github.wkktoria.pogodynka.application.port.in.Translate;
import io.github.wkktoria.pogodynka.domain.Language;
import io.github.wkktoria.pogodynka.domain.Location;
import org.apache.commons.text.WordUtils;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

class Toolbar extends JToolBar {
    private final Translate translate;
    private final Consumer<Language> languageSetter;
    private final Predicate<Location> defaultLocationSetter;
    private final Function<String, Boolean> reportGenerator;

    private final JButton configureDefaultLocationButton = new JButton();
    private final JButton generateReportButton = new JButton();
    private final JComboBox<String> languagesList;

    Toolbar(final Translate translate,
            final Consumer<Language> languageSetter,
            final Predicate<Location> defaultLocationSetter,
            final Function<String, Boolean> reportGenerator) {
        this.translate = translate;
        this.languageSetter = languageSetter;
        this.defaultLocationSetter = defaultLocationSetter;
        this.reportGenerator = reportGenerator;

        setLayout(new BorderLayout());

        setFloatable(false);
        setRollover(true);

        languagesList = getLanguagesList();

        configureDefaultLocationButton.addActionListener(e -> configureDefaultLocation());
        generateReportButton.addActionListener(e -> generateReport());

        add(configureDefaultLocationButton, BorderLayout.WEST);
        add(languagesList, BorderLayout.EAST);
        add(generateReportButton, BorderLayout.CENTER);
    }

    private JComboBox<String> getLanguagesList() {
        final JComboBox<String> comboBox = new JComboBox<>(getLanguages());
        comboBox.addActionListener(e -> {
            final Language language = switch (comboBox.getSelectedIndex()) {
                case 1 -> Language.ENGLISH;
                case 2 -> Language.POLISH;
                case 3 -> Language.RUSSIAN;
                default -> null;
            };

            if (language == null) {
                return;
            }

            languageSetter.accept(language);
            comboBox.setModel(new DefaultComboBoxModel<>(getLanguages()));
        });
        return comboBox;
    }

    void updateLabels() {
        configureDefaultLocationButton.setText(
                translate.execute("configureDefaultLocation", TextCase.CAPITALIZED_CASE)
        );
        generateReportButton.setText(
                translate.execute("generateReport", TextCase.CAPITALIZED_CASE)
        );
    }

    private String[] getLanguages() {
        return translate.execute("availableLanguages").split(",");
    }

    private void generateReport() {
        final JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(
                translate.execute("chooseReportFilename", TextCase.CAPITALIZED_CASE)
        );
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));

        final int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();

        if (!selectedFile.getName().toLowerCase().endsWith(".pdf")) {
            selectedFile = new File(selectedFile.getParentFile(), selectedFile.getName() + ".pdf");
        }

        if (reportGenerator.apply(selectedFile.getAbsolutePath())) {
            JOptionPane.showMessageDialog(null,
                    translate.execute("reportWasSuccessfullyGenerated", TextCase.SENTENCE_CASE) + ".",
                    translate.execute("reportGenerated", TextCase.CAPITALIZED_CASE),
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null,
                    translate.execute("couldNotGenerateReport", TextCase.SENTENCE_CASE) + ".",
                    translate.execute("reportGenerationFailed", TextCase.CAPITALIZED_CASE),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configureDefaultLocation() {
        final String input = JOptionPane.showInputDialog(null,
                translate.execute("defaultLocation", TextCase.CAPITALIZED_CASE) + ": ",
                translate.execute("configureDefaultLocation", TextCase.CAPITALIZED_CASE),
                JOptionPane.QUESTION_MESSAGE);

        if (input == null || input.isEmpty()) {
            return;
        }

        final String location = WordUtils.capitalizeFully(input);
        final boolean success;
        try {
            success = defaultLocationSetter.test(new Location(location));
        } catch (IllegalArgumentException e) {
            showDefaultLocationError(location);
            return;
        }

        if (success) {
            JOptionPane.showMessageDialog(null,
                    translate.execute("defaultLocationSetSuccessfullyTo", TextCase.SENTENCE_CASE)
                            + " " + location + ".",
                    translate.execute("defaultLocationSetUp", TextCase.CAPITALIZED_CASE),
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            showDefaultLocationError(location);
        }
    }

    private void showDefaultLocationError(final String location) {
        JOptionPane.showMessageDialog(null,
                translate.execute("couldNotSetDefaultLocationTo", TextCase.SENTENCE_CASE)
                        + " " + location + ".",
                translate.execute("invalidLocation", TextCase.CAPITALIZED_CASE),
                JOptionPane.ERROR_MESSAGE);
    }
}
