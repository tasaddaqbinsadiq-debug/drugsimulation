package ui;

import javax.swing.SwingUtilities;
import model.Settings;
import simulation.Study;

public class RunStudy extends Thread {
    private Settings settings;
    private SimulatorPanel panel;
    Study completed;
    Exception problem;

    public RunStudy(Settings settings, SimulatorPanel panel) {
        this.settings = settings;
        this.panel = panel;
    }

    public void run() {
        try {
            completed = new Study(settings);
        } catch (Exception e) {
            problem = e;
        }

        SwingUtilities.invokeLater(panel);
    }
}
