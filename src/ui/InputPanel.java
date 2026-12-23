package ui;

import java.awt.*;
import javax.swing.*;
import files.InputFile;
import model.Settings;

public class InputPanel extends JTabbedPane {
    private static final long serialVersionUID = 1L;
    private InputRow[] rows = new InputRow[InputFile.keys.length];
    private String[] labels = {
        "Medicine", "Model", "Route", "Regular dose (mg)", "Interval (h)", "Number of doses",
        "Infusion time (h)", "Follow-up (h)", "Loading dose", "Target (mg/L)", "Manual load (mg)",
        "Standard CL (L/h)", "Standard V (L)", "k12 (1/h)", "k21 (1/h)", "Bioavailability F",
        "Absorption ka (1/h)", "Window low (mg/L)", "Window high (mg/L)",
        "Response", "Baseline E0", "Maximum Emax", "EC50 (mg/L)", "Hill gamma", "Linear slope",
        "Delayed response", "ke0 (1/h)",
        "Mode", "Single weight (kg)", "Patients", "Mean weight (kg)", "Weight SD (kg)",
        "Omega CL", "Omega V", "Random seed",
        "Method", "Fixed step (h)", "RK45 tolerance", "Min step (h)", "Max step (h)"
    };

    public InputPanel() {
        setPreferredSize(new Dimension(362, 480));
        setFont(new Font("SansSerif", Font.PLAIN, 12));
        group("Dose", 0, 11, "Oral uses OralTwo. IV uses One or Two.");
        group("Drug", 11, 19, "CL and V are for 70 kg.");
        group("Effect", 19, 27, "Delay uses site concentration.");
        group("People", 27, 35, "Weight range: 40 to 150 kg.");
        group("Solver", 35, 40, "Euler and RK4 use fixed steps. RK45 adjusts.");
    }

    private void group(String name, int start, int end, String note) {
        JPanel form = new JPanel(new GridLayout(end - start, 2, 6, 7));
        form.setBorder(BorderFactory.createEmptyBorder(15, 12, 14, 12));

        for (int i = start; i < end; i++) {
            rows[i] = new InputRow(form, labels[i], InputFile.keys[i]);
        }

        form.setPreferredSize(new Dimension(320, 24 + (end - start) * 35));

        JPanel page = new JPanel(new BorderLayout());
        page.add(form, BorderLayout.NORTH);
        page.add(new JLabel("<html><body style='width:220px'>" + note + "</body></html>"), BorderLayout.SOUTH);
        addTab(name, new JScrollPane(page));
    }

    public void display(Settings s) {
        for (InputRow row : rows) {
            row.setValue(s.input.get(row.key));
        }
    }

    public Settings read() {
        InputFile data = new InputFile();

        for (InputRow row : rows) {
            data.add(row.key, row.getValue());
        }

        return new Settings(data);
    }
}
