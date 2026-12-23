package model;

public class DrugModel {
    public static final int GUT = 0;
    public static final int CENTRAL = 1;
    public static final int TISSUE = 2;
    public static final int SITE = 3;
    private Settings s;
    private Patient p;

    public DrugModel(Settings settings, Patient patient) {
        s = settings;
        p = patient;
    }

    public double[] rates(double[] x, double input) {
        double[] rate = new double[4];
        double absorbed = 0;

        if (s.model.equals("OralTwo")) {
            rate[GUT] = -s.ka * x[GUT];
            absorbed = s.f * s.ka * x[GUT];
        }

        if (!s.model.equals("One")) {
            rate[TISSUE] = s.k12 * x[CENTRAL] - s.k21 * x[TISSUE];
        }

        if (s.delayed) {
            rate[SITE] = s.ke0 * (x[CENTRAL] / p.volume - x[SITE]);
        }

        rate[CENTRAL] = input + absorbed - p.kel * x[CENTRAL] - rate[TISSUE];

        return rate;
    }

    public double effect(double concentration) {
        if (s.effect.equals("Linear")) {
            return s.e0 + s.slope * concentration;
        }

        if (concentration == 0) {
            return s.e0;
        }

        return s.e0 + s.eMax / (1 + Math.pow(s.ec50 / concentration, s.gamma));
    }
}
