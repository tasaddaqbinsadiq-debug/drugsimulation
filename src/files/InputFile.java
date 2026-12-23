package files;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class InputFile {
    public static final String[] keys = {
        "medicine", "model", "route", "dose", "interval", "doses", "infusion",
        "followUp", "loading", "target", "loadAmount",
        "clearance", "volume", "k12", "k21", "F", "ka", "low", "high",
        "effect", "E0", "Emax", "EC50", "gamma", "slope", "delayed", "ke0",
        "mode", "weight", "patients", "meanWeight", "sdWeight", "omegaCL", "omegaV", "seed",
        "method", "step", "tolerance", "minStep", "maxStep"
    };
    private String[] values = new String[keys.length];

    public void add(String key, String value) {
        int i = Arrays.asList(keys).indexOf(key);

        if (i < 0) {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }

        if (values[i] != null) {
            throw new IllegalArgumentException("Duplicate setting: " + key);
        }

        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing " + key);
        }

        values[i] = value.trim();
    }

    public String get(String key) {
        int i = Arrays.asList(keys).indexOf(key);

        if (i < 0 || values[i] == null) {
            throw new IllegalArgumentException("Missing setting: " + key);
        }

        return values[i];
    }

    public static InputFile read(File file) throws IOException {
        InputFile data = new InputFile();

        try (LineNumberReader reader = new LineNumberReader(new FileReader(file, StandardCharsets.UTF_8))) {
            while (true) {
                String line = reader.readLine();

                if (line == null) {
                    break;
                }
                if (reader.getLineNumber() == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] pair = line.split("=", 2);

                if (pair.length != 2) {
                    throw new IllegalArgumentException("Line " + reader.getLineNumber() + " needs key=value.");
                }

                data.add(pair[0].trim(), pair[1]);
            }
        }

        return data;
    }

    public String toString() {
        StringBuilder text = new StringBuilder();

        for (String key : keys) {
            text.append(key);
            text.append("=");
            text.append(get(key));
            text.append("\n");
        }

        return text.toString();
    }

    public void save(File file) throws IOException {
        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            writer.write(toString());
        }
    }

    public double number(String key) {
        try {
            double value = Double.parseDouble(get(key));

            if (!Double.isFinite(value)) {
                throw new NumberFormatException();
            }

            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(key + " needs a finite number.");
        }
    }

    public int integer(String key) {
        try {
            return Integer.parseInt(get(key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(key + " needs a whole number.");
        }
    }

    public double positive(String key) {
        double value = number(key);

        if (value <= 0) {
            throw new IllegalArgumentException(key + " must exceed 0.");
        }

        return value;
    }

    public double nonNegative(String key) {
        double value = number(key);

        if (value < 0) {
            throw new IllegalArgumentException(key + " cannot be negative.");
        }

        return value;
    }

    public static String[] options(String key) {
        if (key.equals("model")) {
            return new String[]{"One", "Two", "OralTwo"};
        }

        if (key.equals("route")) {
            return new String[]{"Bolus", "Infusion", "Oral"};
        }

        if (key.equals("loading")) {
            return new String[]{"None", "Manual", "Target"};
        }

        if (key.equals("effect")) {
            return new String[]{"Hill", "Linear"};
        }

        if (key.equals("delayed")) {
            return new String[]{"No", "Yes"};
        }

        if (key.equals("mode")) {
            return new String[]{"Single", "Population"};
        }

        if (key.equals("method")) {
            return new String[]{"Euler", "RK4", "RK45"};
        }

        return null;
    }

    public String choice(String key) {
        String value = get(key);
        String[] choices = options(key);

        if (Arrays.asList(choices).contains(value)) {
            return value;
        }

        throw new IllegalArgumentException(key + " must be one of " + String.join(", ", choices));
    }
}
