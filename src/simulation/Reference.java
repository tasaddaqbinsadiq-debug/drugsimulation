package simulation;

import model.*;

public class Reference {
    private Settings s;
    private Patient p;

    public Reference(Settings s, Patient p) {
        this.s = s;
        this.p = p;
    }

    private double response(double k, double t) {
        if (s.route.equals("Bolus")) {
            return Math.exp(-k * t);
        }

        if (s.route.equals("Infusion")) {
            double active = Math.min(t, s.infusion);
            double area;

            if (k == 0) {
                area = active;
            } else {
                area = -Math.expm1(-k * active) / k;
            }

            return Math.exp(-k * (t - active)) * area / s.infusion;
        }

        double difference = Math.abs(s.ka - k);
        double factor;

        if (difference == 0) {
            factor = t;
        } else {
            factor = -Math.expm1(-difference * t) / difference;
        }

        return s.f * s.ka * Math.exp(-Math.min(k, s.ka) * t) * factor;
    }

    private double singleDose(double t) {
        if (s.model.equals("One") || s.k12 == 0) {
            return response(p.kel, t);
        }

        if (s.k21 == 0) {
            return response(p.kel + s.k12, t);
        }

        double sum = p.kel + s.k12 + s.k21;
        double root = Math.sqrt(sum * sum - 4 * p.kel * s.k21);
        double fast = (sum + root) / 2;
        double slow = p.kel * s.k21 / fast;
        double fraction = (fast - s.k21) / (fast - slow);

        return fraction * response(fast, t) + (1 - fraction) * response(slow, t);
    }

    public double concentration(double time) {
        double total = 0;

        for (int i = 0; i < s.doses; i++) {
            double elapsed = time - i * s.interval;

            if (elapsed < 0) {
                break;
            }

            double amount;

            if (i == 0) {
                amount = s.firstDose(p, s.dose);
            } else {
                amount = s.dose;
            }

            total += amount * singleDose(elapsed);
        }

        return total / p.volume;
    }
}
