package files;

import java.io.*;
import simulation.*;

public class Export {
    private Study study;

    public Export(Study study) {
        this.study = study;
    }

    private void tables(File folder) throws IOException {
        try (PrintWriter series = new PrintWriter(new File(folder, "time_series.csv"));
             PrintWriter stats = new PrintWriter(new File(folder, "patient_metrics.csv"))) {
            series.println("Patient,Time_h,Event,Gut_mg,Central_mg,Tissue_mg,Plasma_mg_L,Site_mg_L,Effect,Window");
            stats.println("Patient,Weight_kg,CL_L_h,V_L,FirstDose_mg,Cmax_mg_L,Tmax_h,AUC_mg_h_L,"
                    + "HalfLife_h,HalfLifeNote,Accumulation,Steady_mg_L,Below_h,Inside_h,Above_h,"
                    + "Below_pct,Inside_pct,Above_pct");
            int id = 1;

            for (Metrics m : study.results) {
                for (Sample a : m.samples) {
                    String site;

                    if (study.settings.delayed) {
                        site = String.valueOf(a.site);
                    } else {
                        site = "";
                    }

                    series.println(id + "," + a.time + "," + a.event + "," + a.gut + "," + a.central + ","
                            + a.tissue + "," + a.concentration + "," + site + "," + a.effect + "," + a.status);
                }

                String half;

                if (m.halfLifeNote.isEmpty()) {
                    half = String.valueOf(m.halfLife);
                } else {
                    half = "Not available";
                }

                String ratio;

                if (Double.isFinite(m.ratio)) {
                    ratio = String.valueOf(m.ratio);
                } else {
                    ratio = "Not available";
                }

                stats.println(id + "," + m.patient.weight + "," + m.patient.clearance + "," + m.patient.volume
                        + "," + m.firstDose + "," + m.peak + "," + m.peakTime + "," + m.auc + "," + half
                        + "," + m.halfLifeNote + "," + ratio + "," + m.steady + "," + m.below + "," + m.inside
                        + "," + m.above + "," + m.percent(m.below)
                        + "," + m.percent(m.inside) + "," + m.percent(m.above));
                id++;
            }

            if (series.checkError() || stats.checkError()) {
                throw new IOException("Could not write CSV files.");
            }
        }
    }

    public void save(File folder, int index, String comparison) throws IOException {
        study.settings.input.save(new File(folder, "settings.txt"));
        tables(folder);

        try (FileWriter out = new FileWriter(new File(folder, "summary.txt"))) {
            out.write(String.join(System.lineSeparator(), "The Hospital\n", Report.overall(study),
                    "DOSE SEARCH\n", study.search, "Selected patient\n",
                    Report.patient(study, index), comparison, "INPUT SETTINGS\n",
                    study.settings.input.toString()));
        }
    }
}
