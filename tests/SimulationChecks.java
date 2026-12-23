import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import files.InputFile;
import model.Settings;
import simulation.Metrics;
import simulation.Reference;
import simulation.Study;

public class SimulationChecks {
    private static Settings example(String name) throws IOException {
        File file = new File("inputs", name + ".txt");
        return new Settings(InputFile.read(file));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void close(String label, double actual, double expected, double tolerance) {
        check(Math.abs(actual - expected) <= tolerance,
                label + " expected " + expected + " but got " + actual);
    }

    private static void checkBolus() throws IOException {
        Settings settings = example("bolus");
        Metrics result = new Study(settings).results.get(0);
        double expectedPeak = 4 * (1 + Math.exp(-0.8) + Math.exp(-1.6) + Math.exp(-2.4));

        close("First concentration", result.samples.get(0).concentration, 4, 1e-10);
        close("First effect", result.samples.get(0).effect, 64, 1e-10);
        close("Peak", result.peak, expectedPeak, 1e-7);
        close("Time to peak", result.peakTime, 24, 1e-9);
        close("Half-life", result.halfLife, Math.log(2) / 0.1, 1e-6);
        close("AUC", result.auc, 153.6803, 0.0001);
        close("Time in range", result.inside, 32.957, 0.001);
        close("Steady average", result.steady, 5, 1e-10);
    }

    private static void checkSolvers() throws IOException {
        for (String method : InputFile.options("method")) {
            Settings settings = example("bolus");
            settings.method = method;
            Metrics result = new Study(settings).results.get(0);
            Reference reference = new Reference(settings, result.patient);
            double expected = reference.concentration(settings.endTime());
            double last = result.samples.get(result.samples.size() - 1).concentration;
            double tolerance = method.equals("Euler") ? 0.01 : 1e-7;

            close(method, last, expected, tolerance);
        }
    }

    private static void checkInfusion() throws IOException {
        Settings settings = example("infusion");
        Metrics result = new Study(settings).results.get(0);

        close("First infusion", result.firstDose, 200, 1e-9);
        close("Last infusion end", settings.lastEnd(), 26, 1e-9);
        close("End of follow-up", settings.endTime(), 50, 1e-9);
        close("Infusion peak", result.peak, 5.0352, 0.0001);
    }

    private static void checkPopulation() throws IOException {
        Study first = new Study(example("oral"));
        Study second = new Study(example("oral"));
        check(first.results.size() == 25, "Expected 25 virtual patients");

        for (int i = 0; i < first.results.size(); i++) {
            Metrics a = first.results.get(i);
            Metrics b = second.results.get(i);

            close("Patient weight", a.patient.weight, b.patient.weight, 0);
            close("Repeated AUC", a.auc, b.auc, 0);
            close("Window duration", a.inside + a.above + a.below, a.duration, 1e-7);
        }
    }

    private static void checkSettingsFile() throws IOException {
        File file = File.createTempFile("hospital", ".txt");

        try {
            String text = example("bolus").input.toString().replace("Example A", "Café");
            Files.writeString(file.toPath(), "\uFEFF" + text);
            Settings settings = new Settings(InputFile.read(file));

            check(settings.medicine.equals("Café"), "UTF-8 medicine name");
            settings.input.save(file);
            check(Files.readString(file.toPath()).equals(text), "Settings round trip");
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }

    private static void checkComparisonLimit() throws IOException {
        Settings settings = example("bolus");
        settings.method = "RK45";
        settings.step = 0.000001;
        Study study = new Study(settings);
        String methods = study.compare(0);

        check(methods.contains("Euler: Sample limit exceeded"), "Skip oversized Euler run");
        check(methods.contains("RK4: Sample limit exceeded"), "Skip oversized RK4 run");
        check(methods.contains("RK45 ") && !methods.contains("RK45:"), "Keep RK45 result");
    }

    private static void expectInvalid(String field, String value) throws IOException {
        InputFile source = InputFile.read(new File("inputs/bolus.txt"));
        InputFile edited = new InputFile();

        try {
            for (String key : InputFile.keys) {
                if (!field.equals(key)) {
                    edited.add(key, source.get(key));
                } else if (value != null) {
                    edited.add(key, value);
                }
            }
            new Settings(edited);
        } catch (IllegalArgumentException expected) {
            return;
        }

        throw new AssertionError("Invalid setting accepted for " + field);
    }

    public static void main(String[] args) throws IOException {
        checkBolus();
        checkSolvers();
        checkInfusion();
        checkPopulation();
        checkSettingsFile();
        checkComparisonLimit();

        expectInvalid("E0", null);
        expectInvalid("clearance", "");
        expectInvalid("weight", "0");
        expectInvalid("F", "1.1");
        expectInvalid("step", "0");
        expectInvalid("minStep", "1");
        expectInvalid("low", "6");
        expectInvalid("seed", "abc");
        expectInvalid("route", "Oral");
        expectInvalid("doses", "-1");
        expectInvalid("dose", "NaN");

        System.out.println("All simulation checks passed.");
    }
}
