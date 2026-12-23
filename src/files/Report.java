package files;

import model.*;
import simulation.*;

public class Report {

    public static String number(double n) {
        if (!Double.isFinite(n)) {
            return "Not available";
        }

        boolean scientific = n != 0 && (Math.abs(n) < 0.0001 || Math.abs(n) >= 100000);

        if (scientific) {
            return String.format("%.4g", n);
        }

        return String.format("%.4f", n);
    }

    private static String window(double below, double inside, double above, double hours) {
        return time("Below", below, hours) + time("Inside", inside, hours) + time("Above", above, hours);
    }

    private static String time(String name, double hours, double duration) {
        return String.format("%-14s %10.3f h    %7.2f%%%n", name, hours, hours * 100 / duration);
    }

    public static String patient(Study study, int i) {
        Metrics m = study.results.get(i);
        Patient p = m.patient;
        String half = number(m.halfLife) + " h";

        if (!m.halfLifeNote.isEmpty()) {
            half = "Not available - " + m.halfLifeNote;
        }

        return "PATIENT " + (i + 1) + "\n\n"
            + "Weight                " + number(p.weight) + " kg\n"
            + "Clearance             " + number(p.clearance) + " L/h\n"
            + "Central volume        " + number(p.volume) + " L\n"
            + "First dose            " + number(m.firstDose) + " mg\n\n"
            + "Peak concentration    " + number(m.peak) + " mg/L\n"
            + "Time to peak          " + number(m.peakTime) + " h\n"
            + "AUC                   " + number(m.auc) + " mg.h/L\n"
            + "Terminal half-life    " + half + "\n"
            + "Accumulation ratio    " + number(m.ratio) + "\n"
            + "Average steady state  " + number(m.steady) + " mg/L\n\n"
            + window(m.below, m.inside, m.above, m.duration);
    }

    public static String overall(Study study) {
        Settings s = study.settings;
        String note = "No one exceeded the limit.";

        if (study.aboveCount > 0) {
            note = study.aboveCount + " of " + s.count() + " above the limit.";
        }

        if (study.meanInside == 0) {
            note += "\nNo time in range.";
        }

        return "RUN AVERAGES   |   Patients: " + s.count() + "   |   Seed: " + s.seed + "\n\n"
            + "Mean peak             " + number(study.meanPeak) + " mg/L\n"
            + "Mean AUC              " + number(study.meanAuc) + " mg.h/L\n\n"
            + window(study.meanBelow, study.meanInside, study.meanAbove, s.endTime())
            + "\n" + note + "\nFor coursework only.\n";
    }
}
