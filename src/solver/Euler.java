package solver;

import model.DrugModel;

public class Euler implements Solver {

    public double[] advance(DrugModel model, double[] x, double rate, double h) {
        double[] k = model.rates(x, rate);

        double[] next = new double[x.length];

        for (int i = 0; i < x.length; i++) {
            next[i] = x[i] + h * k[i];
        }

        return next;
    }
}
