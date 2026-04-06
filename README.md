# Branch Prediction Simulator

## Overview
This project implements a **branch prediction simulator** in Java to evaluate and compare different dynamic branch prediction techniques used in modern computer architectures.

The simulator includes three predictors:
- GShare Predictor
- Perceptron Predictor
- Bias-Free Predictor

---

## Features
- Java (JDK 8+) implementation
- GUI (Swing)
- CLI mode for batch runs
- Step-by-step execution
- Accuracy metrics per predictor
- Support for custom trace files

---

## Project Structure
branch-prediction-simulator/
│
├── src/        # Java source files
├── lib/        # External libraries (JFreeChart, JCommon)
├── data/       # Sample trace files
├── results/    # Output results
├── README.md
└── .gitignore

---

## Requirements
- Java JDK 8 or newer
- (Optional for charts) JFreeChart + JCommon JARs inside `lib/`

Verify Java:
```bash
java -version
javac -version
```

---

## Build (Compilation)

### Linux / macOS
```bash
# from project root
javac -cp "lib/*" -d out src/*.java
```

### Windows (PowerShell / CMD)
```bat
REM from project root
javac -cp "lib/*" -d out src\*.java
```

Notes:
- `-d out` puts compiled `.class` files in `out/`
- If you do not use charts, you can compile without `-cp "lib/*"`

---

## Run (GUI)

### Linux / macOS
```bash
# run from project root
java -cp "out:lib/*" mainWindow
```

### Windows
```bat
java -cp "out;lib/*" mainWindow
```

Expected:
- A window opens.
- Use "Browse" to select a trace file from `data/`.
- Buttons:
  - **Single Step**: processes one branch at a time
  - **Run All**: processes entire file
  - **Restart**: reset state
- Tabs show stats for each predictor.

Troubleshooting:
- If GUI does not open on remote machines, ensure X11/GUI support is available.
- If class not found, verify classpath (`out` and `lib/*`).

---

## Run (CLI)

### Linux / macOS
```bash
java -cp "out" BBSimulatorTesting data/sample.trace
```

### Windows
```bat
java -cp "out" BBSimulatorTesting data\sample.trace
```

Expected output:
- Total branches processed
- Accuracy per predictor (GShare / Perceptron / Bias-Free)

---

## Trace File Format
Each line:
```
<branch_address> <0|1>
```
Example:
```
1000 1
1004 0
```
Where:
- `1` = Taken
- `0` = Not Taken

---

## Optional: Using UPenn Traces (Raw Format)
If using full traces (many fields), pre-process to extract:
- branch address
- outcome (0/1)

You can extend `FileParser.java` to parse the full format or use a preprocessing script.

---

## Notes
- This is a **reconstructed implementation** based on an academic report.
- Intended for educational/research use.
- Results may differ from production-grade simulators.

---

## Limitations
- No full pipeline timing model
- Simplified memory/latency effects
- Large traces may require optimization (streaming / buffering)

---

## Author
Thamer Alamoudi
