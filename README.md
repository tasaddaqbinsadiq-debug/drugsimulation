# Drug Simulation

**The Hospital** is a Java Swing desktop simulator for exploring how drug concentration and effect change over time. Run a single virtual patient or a reproducible population, compare three numerical methods, and export the results.

> For coursework only. All examples use fictional values. The simulator has not been validated for clinical use.

![The Hospital showing concentration and effect after four simulated IV boluses](docs/bolus.png)

## Quick start

Use a desktop **JDK 21**. The project uses only the Java standard library.

### Eclipse

1. Clone this repository or extract its ZIP.
2. Choose **File → Import → General → Existing Projects into Workspace**.
3. Select the folder containing `.project` as the root directory. Eclipse lists the project as `HospitalEclipse`.
4. Open `src/app/Main.java` and choose **Run As → Java Application**.

The first run opens [bolus.txt](inputs/bolus.txt) automatically. If the file is missing, check that Eclipse uses the project folder as the working directory, or select **Open input** and choose it manually.

### Terminal

Run these commands from the repository root with a full JDK on your path.

```sh
javac -encoding UTF-8 -d build -sourcepath src src/app/Main.java
java -cp build app.Main
```

## Try the examples

Choose **Open input**, select an example, then click **Run simulation**. Run again after editing any field.

| Input | Model and route | What to look for |
| --- | --- | --- |
| [bolus.txt](inputs/bolus.txt) | One compartment, IV bolus | Four jumps at hours 0, 8, 16 and 24. The fourth peak reaches about 6.97 mg/L. |
| [infusion.txt](inputs/infusion.txt) | Two compartments, IV infusion | The first 200 mg infusion lasts two hours. The last infusion ends at hour 26. |
| [oral.txt](inputs/oral.txt) | Oral absorption, two compartments | Compare the delayed effect across 25 virtual patients. Seed 212 reproduces the group. |

In the bolus example, compare **120 mg** and **160 mg** on the **Dose search** tab. The 160 mg run spends more time in the specified range (68.66% vs. 61.30%), but also spends 5.12% of the run above it. The 120 mg run never crosses the upper limit. The ranking prioritizes average time in range, then less time above it, then a smaller dose.

## Read the results

- **Graphs** plots plasma concentration and effect. The shaded band marks the configured concentration range.
- **Measures** shows peak concentration, time to peak, area under the curve (AUC), terminal half-life, accumulation and time in range.
- **Methods** compares Euler, RK4 and adaptive RK45 with the analytical reference for the selected patient.
- **Dose search** tests five regular doses from 50% to 150% of the entered value, reusing the same virtual patients.

**Save input** writes the current form. **Export results** writes the last completed run to a new results folder with two CSV tables, two PNG graphs, a summary and the settings. See the [simulation guide](docs/simulation.md) for details.

## Project structure

| Package | Responsibility |
| --- | --- |
| [app](src/app) | Launch the desktop window and load the default example |
| [ui](src/ui) | Read inputs, start background work and draw the graphs |
| [model](src/model) | Validate settings, create patient parameters and evaluate the equations |
| [solver](src/solver) | Advance the state with Euler, RK4 or RK45 |
| [simulation](src/simulation) | Schedule doses, collect samples and compare results |
| [files](src/files) | Read settings and export tables and summaries |

## Run the checks

The [test program](tests/SimulationChecks.java) runs without a display or external test framework.

```sh
javac -encoding UTF-8 -d build -sourcepath src tests/SimulationChecks.java
java -cp build SimulationChecks
```

It checks the bundled examples, analytical bolus results, all three solvers, input validation, and seeded population reproducibility.
