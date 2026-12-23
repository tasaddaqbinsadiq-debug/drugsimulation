package simulation;

import java.util.ArrayList;
import java.util.Random;
import model.*;

public class Study {
    public Settings settings;
    public ArrayList<Metrics> results = new ArrayList<Metrics>();
    public double meanInside;
    public double meanAbove;
    public double meanBelow;
    public double meanPeak;
    public double meanAuc;
    public int aboveCount;
    public String search;
    private static final int MAX_SAMPLES = 1000000;

    private double minimumSamples(String method) {
        double step = settings.step;

        if (method.equals("RK45")) {
            step = settings.maxStep;
        }

        return Math.max(settings.doses, settings.endTime() / step);
    }

    public Study(Settings s) {
        settings = s;

        if (minimumSamples(s.method) * s.count() > MAX_SAMPLES) {
            throw new IllegalArgumentException("Over 1,000,000 samples. Try a shorter run.");
        }

        Random random = new Random(s.seed);
        int left = MAX_SAMPLES;

        for (int i = 0; i < s.count(); i++) {
            Patient p = new Patient(s, random);
            Metrics m = simulate(p, s.method, s.dose, left);
            left -= m.samples.size();
            results.add(m);
            meanInside += m.inside / s.count();
            meanAbove += m.above / s.count();
            meanBelow += m.below / s.count();
            meanPeak += m.peak / s.count();
            meanAuc += m.auc / s.count();

            if (m.above > 0) {
                aboveCount++;
            }
        }

        search = doseSearch();
    }

    private Metrics simulate(Patient p, String method, double dose, int limit) {
        if (minimumSamples(method) > limit) {
            throw new IllegalArgumentException("Sample limit exceeded. Increase the step or shorten the run.");
        }

        Simulation simulation = new Simulation(settings, p, method, limit);

        return new Metrics(settings, p, simulation.run(dose), dose);
    }

    private String doseSearch() {
        Settings s = settings;

        if (s.doses == 1 && !s.loading.equals("None")) {
            return "Loading dose only. No comparison.\n";
        }

        double best = 0;
        double bestTime = -1;
        double leastAbove = 0;
        String text = "Regular dose (mg)    Inside (%)    Above (%)\n";

        for (int i = 2; i <= 6; i++) {
            double dose = s.dose * (i / 4.0);
            double inside = 0;
            double above = 0;

            try {
                for (Metrics original : results) {
                    Metrics m = original;

                    if (i != 4) {
                        m = simulate(original.patient, s.method, dose, MAX_SAMPLES);
                    }

                    inside += m.inside / s.count();
                    above += m.above / s.count();
                }
            } catch (IllegalArgumentException e) {
                text += dose + " mg skipped: " + e.getMessage() + "\n";
                continue;
            }

            text += String.format("%-20.6g %9.2f %12.2f%n", dose,
                    100 * inside / s.endTime(), 100 * above / s.endTime());

            if (inside > bestTime || (inside == bestTime && above < leastAbove)) {
                best = dose;
                bestTime = inside;
                leastAbove = above;
            }
        }

        return text + "\nDose with most time in range: " + best + " mg.\n"
                + "Ties: less time above, then lower dose.\n";
    }

    public String compare(int index) {
        Settings s = settings;
        Patient p = results.get(index).patient;
        Reference exact = new Reference(s, p);
        double end = exact.concentration(s.endTime());
        String text = "Patient " + (index + 1) + "   |   Final C (analytical): "
                + String.format("%.8g mg/L%n%n", end);
        text += "Method  Samples      Cmax       AUC      Final C    End error   Peak error\n";

        for (String method : files.InputFile.options("method")) {
            try {
                Metrics m = results.get(index);

                if (!method.equals(s.method)) {
                    m = simulate(p, method, s.dose, MAX_SAMPLES);
                }

                ArrayList<Sample> list = m.samples;
                double last = list.get(list.size() - 1).concentration;
                double difference = Math.abs(last - end);
                double peakError = Math.abs(m.peak - exact.concentration(m.peakTime));
                text += String.format("%-6s %8d %9.4f %9.3f %12.6g %11.3g %12.3g%n",
                        method, list.size(), m.peak, m.auc, last, difference, peakError);
            } catch (IllegalArgumentException e) {
                text += method + ": " + e.getMessage() + "\n";
            }
        }

        return text + "\nAbsolute errors at finish and sampled peak (mg/L). AUC in mg.h/L.\n";
    }
}
