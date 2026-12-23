package ui;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import files.*;
import model.Settings;
import simulation.*;

public class SimulatorPanel extends JPanel implements ActionListener, Runnable {
    private static final long serialVersionUID = 1L;
    private InputPanel inputs = new InputPanel();
    private Graph plasma = new Graph(false);
    private Graph effect = new Graph(true);
    private JTabbedPane results = new JTabbedPane();
    private JTextArea metrics;
    private JTextArea methods;
    private JTextArea search;
    private JComboBox<String> patients = new JComboBox<String>();
    private JButton open = new JButton("Open input");
    private JButton save = new JButton("Save input");
    private JButton run = new JButton("Run simulation");
    private JButton export = new JButton("Export results");
    private JLabel status = new JLabel("Open an input file.");
    private JLabel title = new JLabel("No results yet");
    private JLabel values = new JLabel(" ");
    private Study study;
    private RunStudy task;

    public SimulatorPanel() {
        setLayout(new BorderLayout(15, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel name = new JLabel("The Hospital");
        name.setFont(new Font("SansSerif", Font.BOLD, 22));
        name.setForeground(new Color(12, 82, 101));
        header.add(name);

        for (JButton button : new JButton[]{open, save, run, export}) {
            button.addActionListener(this);
            header.add(button);
        }

        run.setFont(run.getFont().deriveFont(Font.BOLD));
        export.setEnabled(false);
        add(header, BorderLayout.NORTH);
        add(inputs, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout(0, 8));
        add(right, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        header.add(patients);
        patients.addActionListener(this);
        right.add(title, BorderLayout.NORTH);

        JPanel graphs = new JPanel(new GridLayout(2, 1, 0, 4));
        graphs.add(plasma);
        graphs.add(effect);
        results.addTab("Graphs", graphs);
        metrics = textTab("Measures");
        methods = textTab("Methods");
        search = textTab("Dose search");
        right.add(results, BorderLayout.CENTER);
        right.add(values, BorderLayout.SOUTH);
    }

    private JTextArea textTab(String name) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setMargin(new Insets(12, 12, 12, 12));
        results.addTab(name, new JScrollPane(area));

        return area;
    }

    public void load(File file) throws IOException {
        inputs.display(new Settings(InputFile.read(file)));
        status.setText("Loaded " + file.getName() + ". Click Run simulation.");
    }

    public void runSimulation() {
        task = new RunStudy(inputs.read(), this);
        busy(true);
        task.start();
    }

    public void run() {
        busy(false);

        if (task.problem != null) {
            error(task.problem);
            return;
        }

        study = task.completed;
        Settings s = study.settings;
        title.setText(s.medicine + "   |   " + s.route + "   |   " + s.dose + " mg every "
                + s.interval + " h   |   " + s.method);

        String[] names = new String[s.count()];

        for (int i = 0; i < names.length; i++) {
            names[i] = "Patient " + (i + 1);
        }

        patients.setModel(new DefaultComboBoxModel<String>(names));
        showText(search, study.search + "\nLoading unchanged. Graphs use your dose.");
        showPatient(0);
        results.setSelectedIndex(0);
        export.setEnabled(true);
        status.setText("Run complete. Rerun after edits.");
    }

    private void showPatient(int index) {
        if (index < 0) {
            return;
        }

        for (Graph graph : new Graph[]{plasma, effect}) {
            graph.showData(study, index);
        }

        Metrics m = study.results.get(index);
        values.setText(String.format("Peak %s mg/L    |    AUC %s mg.h/L    |    Inside window %s%%",
                Report.number(m.peak), Report.number(m.auc), Report.number(m.percent(m.inside))));
        showText(metrics, Report.patient(study, index) + "\n" + Report.overall(study));
        showText(methods, study.compare(index));
    }

    private void showText(JTextArea area, String text) {
        area.setText(text);
        area.setCaretPosition(0);
    }

    private void chooseFile(JButton action) throws IOException {
        boolean folder = action == export;
        String path;

        if (folder) {
            path = ".";
        } else {
            path = "inputs";
        }

        JFileChooser dialog = new JFileChooser(new File(path));

        if (folder) {
            dialog.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        }

        if (action == save) {
            dialog.setSelectedFile(new File("settings.txt"));
        }

        if (dialog.showDialog(this, action.getText()) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = dialog.getSelectedFile();

        if (action == open) {
            load(file);
        }

        if (action == save) {
            if (file.exists()) {
                String question = "Replace " + file.getName() + "?";
                int answer = JOptionPane.showConfirmDialog(this, question, "Save input",
                        JOptionPane.YES_NO_OPTION);

                if (answer != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            inputs.read().input.save(file);
            status.setText("Saved " + file.getAbsolutePath());
        }

        if (folder) {
            File dir = new File(file, "Results");
            int n = 2;

            while (dir.exists()) {
                dir = new File(file, "Results_" + n);
                n++;
            }

            if (!dir.mkdir()) {
                throw new IOException("Cannot create " + dir);
            }

            exportTo(dir);
            status.setText("Saved to " + dir.getAbsolutePath());
        }
    }

    public void exportTo(File folder) throws IOException {
        int index = patients.getSelectedIndex();
        new Export(study).save(folder, index, methods.getText());
        plasma.save(new File(folder, "concentration.png"));
        effect.save(new File(folder, "effect.png"));
    }

    private void busy(boolean running) {
        for (Component control : new Component[]{run, open, save, patients}) {
            control.setEnabled(!running);
        }

        export.setEnabled(!running && study != null);

        if (running) {
            status.setText("Running...");
        }
    }

    private void error(Exception e) {
        status.setText("Action failed. Results unchanged.");
        JOptionPane.showMessageDialog(this, e.getMessage(), "The Hospital", JOptionPane.ERROR_MESSAGE);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            Object source = e.getSource();

            if (source == run) {
                runSimulation();
            } else if (source == patients) {
                showPatient(patients.getSelectedIndex());
            } else {
                chooseFile((JButton)source);
            }
        } catch (Exception ex) {
            error(ex);
        }
    }
}
