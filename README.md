# Most Utilized Dock - Algorithm Analysis Project

##  Overview
This project implements and compares two distinct algorithms (**Sequential Search** and **Divide & Conquer**) to identify the most utilized dock in a distribution center. The analysis is based on time slot occupancy data provided in a binary matrix format.

The goal is to analyze the efficiency and scalability of both approaches when processing large datasets.

---

##  Student Information

* **Name:** Zehra Sıla Özdizlekli
* **Student ID:** 230401107
* **Course:** Analysis & Design of Algorithms

---

##  Project Structure

```text
GroupID_MostUtilizedDock/
├── report.pdf                    # Project report with analysis and plots
├── README.md                     # This file
├── dock_occupancy.csv            # Input data (Binary Matrix)
└── src/
    ├── MostUtilizedDock.java     # Main algorithm implementation
    ├── DataPreparation.java      # Raw log to binary matrix converter
    ├── Visualization.java        # Heatmap and bar chart generator
    ├── ScalabilityTest.java      # Scalability analysis script
    ├── run_experiment.bat        # Runner script for Windows
    └── run_experiment.sh         # Runner script for Linux/macOS
```

---

##  Requirements
To run this project, ensure you have the following installed:

* **Java JDK:** Version 11 or higher.
* **Operating System:** Windows, macOS, or Linux.
* **Dependencies:** None (Uses standard Java libraries only).

---

##  How to Run
You can run the project using the provided automated scripts (recommended) or compile manually.

### Option 1: Using the Automated Script (Recommended)

This script compiles the code, runs the analysis, generates visualizations, and performs scalability tests automatically.

**For macOS / Linux:**
1. Open a terminal in the `src/` directory.
2. Make the script executable and run it:

```bash
cd src
chmod +x run_experiment.sh
./run_experiment.sh
```

**For Windows:**
1. Open Command Prompt (cmd) in the `src/` directory.
2. Run the batch file:

```cmd
cd src
run_experiment.bat
```

### Option 2: Manual Compilation

If you prefer to compile and run the components step-by-step:

```bash
cd src

# 1. Compile all Java files
javac -encoding UTF-8 *.java

# 2. Run the Main Algorithm
java MostUtilizedDock ../dock_occupancy.csv

# 3. Generate Visualizations
java Visualization ../dock_occupancy.csv

# 4. Run Scalability Tests
java ScalabilityTest
```

---

##  Outputs
After execution, the following files will be generated within the `src/` directory:

* **heatmap.png:** A visual representation of the dock occupancy matrix.
* **barchart.png:** A bar chart comparing the total usage per dock.
* **scalability_*.csv:** Raw data logs from the performance/scalability tests.

---

##  Notes
* The input file **`dock_occupancy.csv`** must be placed in the **project root** (one level above `src`) as shown in the file structure.
* The scripts are configured to look for the CSV file in the parent directory (`../dock_occupancy.csv`).