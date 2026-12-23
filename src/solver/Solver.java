package solver;

import model.DrugModel;

public interface Solver {
    double[] advance(DrugModel model, double[] x, double rate, double h);
}
