package io.github.wkktoria.pogodynka.infrastructure.ui.swing;

import javax.swing.*;
import java.awt.*;

class MainPanel extends JPanel {
    private final LocationPanel locationPanel;
    private final InfoPanel infoPanel;
    private final InputPanel inputPanel;

    MainPanel(final LocationPanel locationPanel,
              final InfoPanel infoPanel,
              final InputPanel inputPanel) {
        this.locationPanel = locationPanel;
        this.infoPanel = infoPanel;
        this.inputPanel = inputPanel;

        setLayout(new BorderLayout());

        add(locationPanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
    }

    LocationPanel getLocationPanel() {
        return locationPanel;
    }

    InfoPanel getInfoPanel() {
        return infoPanel;
    }

    InputPanel getInputPanel() {
        return inputPanel;
    }
}
