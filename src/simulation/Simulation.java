package simulation;

import java.util.ArrayList;
import model.*;
import solver.*;

public class Simulation {
    private Settings s;
    private Patient p;
    private DrugModel model;
    private ArrayList<Sample> samples = new ArrayList<Sample>();
    private Solver solver;
    private RK45 adaptive;
    private double[] x = new double[4];
    private double time;
    private double step;
    private double rate;
    private int limit;

    public Simulation(Settings s, Patient p, String method, int limit) {
        this.s = s;
        this.p = p;
        this.limit = limit;
        model = new DrugModel(s, p);
        step = s.step;

        if (method.equals("Euler")) {
            solver = new Euler();
        } else if (method.equals("RK4")) {
            solver = new RK4();
        } else {
            adaptive = new RK45();
            solver = adaptive;
            step = s.maxStep;
        }
    }

    private void record(String event) {
        if (samples.size() >= limit) {
            throw new IllegalArgumentException("Too many samples. Reduce run size.");
        }

        samples.add(new Sample(time, x, p, s, model, event));
    }

    private void advanceTo(double stop) {
        while (time < stop) {
            double remaining = stop - time;
            double h = Math.min(step, remaining);

            if (remaining - h < 1e-12 * Math.max(step, stop)) {
                h = remaining;
            }

            if (time + h == time) {
                throw new IllegalArgumentException("Step too small for this duration.");
            }

            double[] next = solver.advance(model, x, rate, h);

            if (adaptive != null) {
                step = adaptive.newStep(h, s);

                if (adaptive.error > s.tolerance) {
                    continue;
                }
            }

            for (double value : next) {
                if (!Double.isFinite(value) || value < 0) {
                    throw new IllegalArgumentException("Unstable result. Try a smaller step.");
                }
            }

            x = next;

            if (h == remaining) {
                time = stop;
            } else {
                time = time + h;
            }

            record("");
        }
    }

    public ArrayList<Sample> run(double dose) {
        double first = s.firstDose(p, dose);
        boolean infusion = s.route.equals("Infusion");
        int compartment;

        if (s.route.equals("Oral")) {
            compartment = DrugModel.GUT;
        } else {
            compartment = DrugModel.CENTRAL;
        }

        int started = 0;
        int finished = 0;
        double intervalEnd = s.lastStart() + s.interval;
        double finish = s.endTime();

        while (time < finish) {
            double start;

            if (started < s.doses) {
                start = started * s.interval;
            } else {
                start = finish;
            }

            double end;

            if (infusion && finished < started) {
                end = finished * s.interval + s.infusion;
            } else {
                end = finish;
            }

            double stop = Math.min(start, end);

            if (time < intervalEnd && intervalEnd < stop) {
                advanceTo(intervalEnd);
            }

            advanceTo(stop);

            if (time == finish) {
                break;
            }

            if (!infusion) {
                if (started > 0) {
                    samples.get(samples.size() - 1).event = "Before dose";
                }

                if (started == 0) {
                    x[compartment] += first;
                } else {
                    x[compartment] += dose;
                }

                started++;
                record("Dose " + started);
            } else {
                if (time == 0) {
                    record("");
                }

                Sample last = samples.get(samples.size() - 1);

                if (time == end) {
                    finished++;
                    last.event = "Infusion end";
                }

                if (time == start) {
                    started++;

                    if (time == end) {
                        last.event = "Infusion end and start " + started;
                    } else {
                        last.event = "Infusion " + started;
                    }
                }

                int active = started - finished;
                double amount;

                if (finished == 0) {
                    amount = first + (active - 1) * dose;
                } else {
                    amount = active * dose;
                }

                rate = amount / s.infusion;
            }
        }

        return samples;
    }
}
