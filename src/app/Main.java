package app;

import java.awt.Dimension;
import java.io.File;
import javax.swing.*;
import ui.SimulatorPanel;

public class Main implements Runnable {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Main());
    }

    public void run() {
        JFrame frame = new JFrame("The Hospital");
        SimulatorPanel panel = new SimulatorPanel();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(panel);
        frame.setMinimumSize(new Dimension(1010, 620));
        frame.setSize(1160, 730);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        try {
            panel.load(new File("inputs/bolus.txt"));
            panel.runSimulation();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, e.getMessage() + "\nSelect Open input.");
        }
    }
}
