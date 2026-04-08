#!/bin/bash

echo "============================================"
echo "  Most Utilized Dock - Experiment Runner"
echo "============================================"
echo

# Compile all Java files
echo "[1/5] Compiling Java files..."
javac -encoding UTF-8 *.java
if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi
echo "Compilation successful."
echo

# Step 1: Data Preparation (if raw event log exists)
if [ -f "dock_events.csv" ]; then
    echo "[2/5] Running Data Preparation..."
    java DataPreparation dock_events.csv dock_occupancy.csv 2025-10-29
    echo
else
    echo "[2/5] Using existing dock_occupancy.csv..."
    echo
fi

# Step 2: Run main algorithm
echo "[3/5] Running Main Algorithm Analysis..."
java MostUtilizedDock dock_occupancy.csv
echo

# Step 3: Generate visualizations
echo "[4/5] Generating Visualizations..."
java Visualization dock_occupancy.csv
echo

# Step 4: Run scalability tests
echo "[5/5] Running Scalability Tests..."
java ScalabilityTest
echo

echo "============================================"
echo "  All experiments completed!"
echo "============================================"
echo
echo "Output files:"
echo "  - heatmap.png"
echo "  - barchart.png"
echo "  - scalability_T.csv"
echo "  - scalability_R.csv"
echo "  - scalability_both.csv"