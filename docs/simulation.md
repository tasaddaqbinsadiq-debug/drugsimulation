# Simulation guide

[Return to the README](../README.md)

## From inputs to graphs

Save settings as UTF-8. The reader accepts files with or without a byte order mark (BOM). Each file contains one `key=value` pair per line. Start with [bolus.txt](../inputs/bolus.txt) and keep every field filled, including fields used only by other modes. A zero is a value. An empty field fails validation.

| Tab | Settings | Units or constraints |
| --- | --- | --- |
| Dose | Medicine, model, route, regular dose, timing and loading | Amounts in mg, times in hours. Pair Oral with OralTwo. |
| Drug | Clearance, volume, transfer rates, absorption, F and window | Reference values use 70 kg. Clearance is in L/h and volume in L. The window is in mg/L. |
| Effect | Linear or Hill response, baseline, slope and delay | Delayed response uses the effect-site concentration. The window always uses plasma. |
| People | Single weight or population settings and seed | Weights are in kg. Generated population weights are restricted to 40–150 kg. |
| Solver | Method, fixed step, tolerance and adaptive bounds | Euler and RK4 use a fixed step between events. RK45 adjusts the step using its error estimate. |

The first dose starts at hour zero. A loading dose replaces the first scheduled dose. Each bolus adds to the amount already present. An infusion supplies a rate over its duration. An oral dose enters the gut first. Follow-up starts when the final administration ends.

## Check the first example by hand

For the [bolus example](../inputs/bolus.txt), clearance is 4 L/h and volume is 40 L. The elimination constant is 4 / 40 = 0.1 per hour. The first 160 mg dose gives 160 / 40 = 4 mg/L.

At hour 8, the first dose contributes 4 × exp(−0.1 × 8) ≈ 1.7973 mg/L. The second bolus adds another 4 mg/L, bringing the concentration to 5.7973 mg/L. Both readings appear in the time series at the same timestamp. The jump takes zero simulated time, so it adds no area to the AUC.

| RK4 measure | Expected result |
| --- | ---: |
| Duration | 48 h |
| Peak | 6.9678 mg/L at hour 24 |
| AUC | 153.6803 mg·h/L |
| Estimated terminal half-life | 6.9315 h |
| Time within 2–6 mg/L | 32.957 h (68.66%) |

## How a run works

```mermaid
flowchart TD
    A["Form or input file"] --> B["Validate settings"]
    B --> C["Create virtual patient"]
    C --> D["Apply scheduled events"]
    D --> E["Evaluate rates and advance state"]
    E --> F{"Accept step?"}
    F -->|RK45 retry| E
    F -->|Yes| G["Record concentration and effect"]
    G --> H{"Follow-up complete?"}
    H -->|No| D
    H -->|Yes| I["Calculate patient metrics"]
    I --> J{"More patients?"}
    J -->|Yes| C
    J -->|No| K["Compare doses and show results"]
```

[Simulation](../src/simulation/Simulation.java) shortens a step at a scheduled event. [DrugModel](../src/model/DrugModel.java) supplies the rates. The selected [Solver](../src/solver/Solver.java) estimates the next state. [Metrics](../src/simulation/Metrics.java) integrates AUC using trapezoids and estimates window crossings by linear interpolation.

## Files written by Export results

| File | Contents |
| --- | --- |
| `settings.txt` | Settings and seed for the completed run. Reopen this to reproduce it. |
| `time_series.csv` | Time, event, compartment amounts, concentration, effect and window status per patient |
| `patient_metrics.csv` | One row per patient with exposure and time-in-range measures |
| `summary.txt` | Group averages, dose comparison, selected patient, method comparison and settings |
| `concentration.png` and `effect.png` | Charts for the selected patient |

## Limits and troubleshooting

- The main study allows up to one million stored samples across all patients. Reduce the number of patients or shorten the run if the limit is reached. The Methods tab checks each alternative solver separately. If a comparison is too large, the selected run stays available.
- A half-life estimate needs five suitable final samples and a negative log-concentration slope. A longer follow-up may help if the estimate is unavailable.
- Smaller steps can reduce numerical error but increase the number of samples. Compare results with the analytical reference in **Methods**.
- The examples assume simplified compartment models. A dose ranking describes only the configured virtual experiment.
