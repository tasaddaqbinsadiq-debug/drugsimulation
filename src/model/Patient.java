package model;

import java.util.Random;

public class Patient {
    public double weight;
    public double clearance;
    public double volume;
    public double kel;

    public Patient(Settings s, Random random) {
        weight = s.weight;
        double changeCL = 0;
        double changeV = 0;

        if (s.population) {
            int attempts = 0;
            do {
                weight = s.meanWeight + s.sdWeight * random.nextGaussian();
                attempts++;

                if (attempts > 10000) {
                    throw new IllegalArgumentException("Check sdWeight for 40-150 kg.");
                }
            } while (weight < 40 || weight > 150);
            changeCL = s.omegaCL * random.nextGaussian();
            changeV = s.omegaV * random.nextGaussian();
        }

        clearance = s.clearance * Math.pow(weight / 70, 0.75) * Math.exp(changeCL);
        volume = s.volume * (weight / 70) * Math.exp(changeV);
        kel = clearance / volume;

        if (kel <= 0 || !Double.isFinite(kel)) {
            throw new IllegalArgumentException("Check CL, volume, weight and spread.");
        }
    }
}
