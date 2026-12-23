package solver;

import model.*;

public class RK45 implements Solver {
    public double error;

    public double[] advance(DrugModel model, double[] x, double rate, double h) {
        int n = x.length;
        double[] temp = new double[n];

        double[] k1 = model.rates(x, rate);

        for (int i = 0; i < n; i++) {
            temp[i] = x[i] + h * k1[i] / 5;
        }

        double[] k2 = model.rates(temp, rate);

        for (int i = 0; i < n; i++) {
            temp[i] = x[i] + h * (3 * k1[i] + 9 * k2[i]) / 40;
        }

        double[] k3 = model.rates(temp, rate);

        for (int i = 0; i < n; i++) {
            temp[i] = x[i] + h * (44 * k1[i] / 45 - 56 * k2[i] / 15 + 32 * k3[i] / 9);
        }

        double[] k4 = model.rates(temp, rate);

        for (int i = 0; i < n; i++) {
            temp[i] = x[i] + h * (19372 * k1[i] / 6561 - 25360 * k2[i] / 2187
                    + 64448 * k3[i] / 6561 - 212 * k4[i] / 729);
        }

        double[] k5 = model.rates(temp, rate);

        for (int i = 0; i < n; i++) {
            temp[i] = x[i] + h * (9017 * k1[i] / 3168 - 355 * k2[i] / 33
                    + 46732 * k3[i] / 5247 + 49 * k4[i] / 176 - 5103 * k5[i] / 18656);
        }

        double[] k6 = model.rates(temp, rate);

        double[] fifth = new double[n];

        for (int i = 0; i < n; i++) {
            fifth[i] = x[i] + h * (35 * k1[i] / 384 + 500 * k3[i] / 1113
                    + 125 * k4[i] / 192 - 2187 * k5[i] / 6784 + 11 * k6[i] / 84);
        }

        double[] k7 = model.rates(fifth, rate);

        error = 0;

        for (int i = 0; i < n; i++) {
            double fourth = x[i] + h * (5179 * k1[i] / 57600 + 7571 * k3[i] / 16695
                    + 393 * k4[i] / 640 - 92097 * k5[i] / 339200
                    + 187 * k6[i] / 2100 + k7[i] / 40);
            double difference = Math.abs(fifth[i] - fourth);
            double relative = difference / Math.max(Math.abs(fifth[i]), 1e-9);
            error = Math.max(error, relative);
        }

        return fifth;
    }

    public double newStep(double h, Settings s) {
        if (!Double.isFinite(error)) {
            throw new IllegalArgumentException("Check rates or reduce maxStep.");
        }

        if (error > s.tolerance && h <= s.minStep) {
            throw new IllegalArgumentException("Reduce minStep or increase tolerance.");
        }

        double factor;

        if (error == 0) {
            factor = 5;
        } else {
            factor = 0.9 * Math.pow(s.tolerance / error, 0.2);
        }

        factor = Math.min(5, Math.max(0.2, factor));

        return Math.min(s.maxStep, Math.max(s.minStep, h * factor));
    }
}
