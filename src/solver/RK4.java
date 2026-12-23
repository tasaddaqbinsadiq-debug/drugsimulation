package solver;

import model.DrugModel;

public class RK4 implements Solver {

    private double[] add(double[] x, double[] k, double h) {
        double[] temp = new double[x.length];

        for (int i = 0; i < x.length; i++) {
            temp[i] = x[i] + h * k[i];
        }

        return temp;
    }

    public double[] advance(DrugModel model, double[] x, double rate, double h) {
        double[] k1 = model.rates(x, rate);

        double[] k2 = model.rates(add(x, k1, h / 2), rate);

        double[] k3 = model.rates(add(x, k2, h / 2), rate);

        double[] k4 = model.rates(add(x, k3, h), rate);

        double[] next = new double[x.length];

        for (int i = 0; i < x.length; i++) {
            next[i] = x[i] + h * (k1[i] + 2 * k2[i] + 2 * k3[i] + k4[i]) / 6;
        }

        return next;
    }
}
