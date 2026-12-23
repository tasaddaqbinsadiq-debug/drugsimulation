package ui;

import javax.swing.*;
import files.InputFile;

public class InputRow {
    String key;
    private JTextField field;
    private JComboBox<String> box;

    public InputRow(JPanel form, String name, String key) {
        this.key = key;
        JLabel label = new JLabel(name);
        label.setToolTipText(key);
        form.add(label);
        String[] options = InputFile.options(key);

        if (options == null) {
            field = new JTextField(10);
            form.add(field);
        } else {
            box = new JComboBox<String>(options);
            form.add(box);
        }
    }

    public void setValue(String value) {
        if (field != null) {
            field.setText(value);
        } else {
            box.setSelectedItem(value);
        }
    }

    public String getValue() {
        if (field != null) {
            return field.getText();
        } else {
            return box.getSelectedItem().toString();
        }
    }
}
