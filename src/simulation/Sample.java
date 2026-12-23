package simulation;

import model.*;

public class Sample {
    public double time;
    public double gut;
    public double central;
    public double tissue;
    public double site;
    public double concentration;
    public double effect;
    public String status;
    public String event;

    public Sample(double time, double[] x, Patient p, Settings s, DrugModel model, String event) {
        this.time = time;
        this.event = event;
        gut = x[DrugModel.GUT];
        central = x[DrugModel.CENTRAL];
        tissue = x[DrugModel.TISSUE];
        site = x[DrugModel.SITE];
        concentration = central / p.volume;

        if (s.delayed) {
            effect = model.effect(site);
        } else {
            effect = model.effect(concentration);
        }

        if (!Double.isFinite(concentration) || !Double.isFinite(effect)) {
            throw new IllegalArgumentException("Check dose, volume and effect settings.");
        }

        if (concentration < s.low) {
            status = "Below";
        } else if (concentration > s.high) {
            status = "Above";
        } else {
            status = "Inside";
        }
    }
}
