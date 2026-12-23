package simulation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.*;

public class Metrics {
    public Patient patient;
    public ArrayList<Sample> samples;
    public double peak;
    public double peakTime;
    public double auc;
    public double halfLife;
    public double ratio;
    public double steady;
    public double firstDose;
    public double below;
    public double inside;
    public double above;
    public double duration;
    public String halfLifeNote = "";

    public Metrics(Settings s, Patient patient, ArrayList<Sample> list, double dose) {
        this.patient = patient;
        samples = list;
        duration = s.endTime();
        firstDose = s.firstDose(patient, dose);
        steady = s.availability() * dose / (patient.clearance * s.interval);

        double firstPeak = 0;
        double lastPeak = 0;

        for (int i = 0; i < list.size(); i++) {
            Sample b = list.get(i);
            double c = b.concentration;

            if (c > peak) {
                peak = c;
                peakTime = b.time;
            }

            if (b.time < s.interval || (b.time == s.interval && !b.event.startsWith("Dose "))) {
                firstPeak = Math.max(firstPeak, c);
            }

            if (b.time >= s.lastStart() && b.time <= s.lastStart() + s.interval
                    && !b.event.equals("Before dose")) {
                lastPeak = Math.max(lastPeak, c);
            }

            if (i == 0) {
                continue;
            }

            Sample a = list.get(i - 1);
            double hours = b.time - a.time;

            if (hours == 0) {
                continue;
            }

            auc += hours * (a.concentration + c) / 2;
            window(a.concentration, c, hours, s.low, s.high);
        }

        if (firstPeak > 0) {
            ratio = lastPeak / firstPeak;
        } else {
            ratio = Double.NaN;
        }

        findHalfLife(list, s.lastEnd());
    }

    private void window(double a, double b, double hours, double low, double high) {
        double[] points = {0, hours, 0, 0};
        int count = 2;

        for (double limit : new double[]{low, high}) {
            if (Math.min(a, b) < limit && limit < Math.max(a, b)) {
                points[count] = (limit - a) / (b - a) * hours;
                count++;
            }
        }

        Arrays.sort(points, 0, count);

        for (int i = 1; i < count; i++) {
            double length = points[i] - points[i - 1];
            double mid = (points[i] + points[i - 1]) / 2;
            double c = a + (b - a) * (mid / hours);

            if (c < low) {
                below += length;
            } else if (c > high) {
                above += length;
            } else {
                inside += length;
            }
        }
    }

    private void findHalfLife(ArrayList<Sample> list, double lastEnd) {
        halfLifeNote = "Short follow-up. Need 5 positive samples.";

        if (list.size() < 5) {
            return;
        }

        double meanTime = 0;
        double meanLog = 0;
        List<Sample> tail = list.subList(list.size() - 5, list.size());

        for (Sample a : tail) {
            if (a.time < lastEnd || a.concentration <= 0 || a.event.equals("Before dose")) {
                return;
            }

            meanTime += a.time / 5;
            meanLog += Math.log(a.concentration) / 5;
        }

        double top = 0;
        double bottom = 0;

        for (Sample a : tail) {
            double dt = a.time - meanTime;
            top += dt * (Math.log(a.concentration) - meanLog);
            bottom += dt * dt;
        }

        double slope = top / bottom;
        halfLifeNote = "No final decline.";

        if (slope < 0) {
            halfLife = Math.log(2) / (-slope);
            halfLifeNote = "";
        }
    }

    public double percent(double hours) {
        return hours / duration * 100;
    }
}
