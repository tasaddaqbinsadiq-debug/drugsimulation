package model;

import files.InputFile;

public class Settings {
    public InputFile input;
    public String medicine;
    public String model;
    public String route;
    public String loading;
    public String effect;
    public String method;
    public double dose;
    public double interval;
    public double infusion;
    public double followUp;
    public double target;
    public double loadAmount;

    public double clearance;
    public double volume;
    public double k12;
    public double k21;
    public double f;
    public double ka;
    public double low;
    public double high;

    public double e0;
    public double eMax;
    public double ec50;
    public double gamma;
    public double slope;
    public double ke0;

    public double weight;
    public double meanWeight;
    public double sdWeight;
    public double omegaCL;
    public double omegaV;

    public double step;
    public double tolerance;
    public double minStep;
    public double maxStep;

    public int doses;
    public int patients;
    public int seed;

    public boolean delayed;
    public boolean population;

    public Settings(InputFile data) {
        input = data;
        medicine = data.get("medicine");
        model = data.choice("model");
        route = data.choice("route");
        dose = data.positive("dose");
        doses = data.integer("doses");
        interval = data.positive("interval");
        followUp = data.positive("followUp");
        infusion = data.nonNegative("infusion");
        loading = data.choice("loading");
        target = data.nonNegative("target");
        loadAmount = data.nonNegative("loadAmount");

        clearance = data.positive("clearance");
        volume = data.positive("volume");
        k12 = data.nonNegative("k12");
        k21 = data.nonNegative("k21");
        f = data.nonNegative("F");
        ka = data.nonNegative("ka");
        low = data.nonNegative("low");
        high = data.positive("high");

        effect = data.choice("effect");
        e0 = data.number("E0");
        eMax = data.nonNegative("Emax");
        ec50 = data.positive("EC50");
        gamma = data.positive("gamma");
        slope = data.number("slope");
        ke0 = data.nonNegative("ke0");
        delayed = data.choice("delayed").equals("Yes");

        population = data.choice("mode").equals("Population");
        weight = data.positive("weight");
        patients = data.integer("patients");
        meanWeight = data.positive("meanWeight");
        sdWeight = data.nonNegative("sdWeight");
        omegaCL = data.nonNegative("omegaCL");
        omegaV = data.nonNegative("omegaV");
        seed = data.integer("seed");

        method = data.choice("method");
        step = data.positive("step");
        tolerance = data.positive("tolerance");
        minStep = data.positive("minStep");
        maxStep = data.positive("maxStep");

        validate();
    }

    private void check(boolean valid, String message) {
        if (!valid) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validate() {
        boolean oral = route.equals("Oral");
        check(oral == model.equals("OralTwo"), "Oral needs OralTwo. IV needs One or Two.");
        check(doses > 0 && patients > 0, "Enter at least 1 dose and 1 patient.");
        check(f <= 1, "F must be between 0 and 1.");
        check(high > low, "Window high must exceed low.");
        check(minStep <= maxStep, "Min step exceeds max step.");

        if (oral) {
            check(ka > 0, "Oral needs ka above 0.");
        }

        if (delayed) {
            check(ke0 > 0, "Delay needs ke0 above 0.");
        }

        if (population) {
            check(meanWeight >= 40 && meanWeight <= 150, "Mean weight must be 40-150 kg.");
        }

        if (route.equals("Infusion")) {
            check(infusion > 0, "Infusion time must exceed 0.");
        }

        if (loading.equals("Manual")) {
            check(loadAmount > 0, "Manual load must exceed 0.");
        }

        if (loading.equals("Target")) {
            check(target > 0 && target >= low && target <= high, "Target must be positive and in range.");
            check(availability() > 0, "Oral loading needs F above 0.");
        }

        check(Double.isFinite(endTime()) && endTime() > lastEnd(), "Check interval, doses and follow-up.");
    }

    public int count() {
        if (population) {
            return patients;
        } else {
            return 1;
        }
    }

    public double lastStart() {
        return (doses - 1) * interval;
    }

    public double lastEnd() {
        if (route.equals("Infusion")) {
            return lastStart() + infusion;
        }

        return lastStart();
    }

    public double endTime() {
        return lastEnd() + followUp;
    }

    public double availability() {
        if (route.equals("Oral")) {
            return f;
        } else {
            return 1;
        }
    }

    public double firstDose(Patient p, double regular) {
        if (loading.equals("Manual")) {
            return loadAmount;
        }

        if (loading.equals("Target")) {
            return target * p.volume / availability();
        }

        return regular;
    }
}
