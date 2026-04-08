import java.io.*;
import java.util.*;

public class MostUtilizedDock {

    private int[][] matrix;
    private int R; // rows (docks)
    private int T; // columns (time slots)
    private String[] dockNames;
    private String[] timeSlots;

    public static void main(String[] args) {
        MostUtilizedDock solver = new MostUtilizedDock();
        
        String csvFile = args.length > 0 ? args[0] : "dock_occupancy.csv";
        
        try {
            solver.loadFromCSV(csvFile);
            solver.printMatrixInfo();
            solver.runExperiments();
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    public void loadFromCSV(String filename) throws IOException {
        List<String[]> rows = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        
        // Read header for time slots
        String header = br.readLine();
        String[] headerParts = header.split(",");
        timeSlots = Arrays.copyOfRange(headerParts, 1, headerParts.length);
        T = timeSlots.length;
        
        // Read data rows
        while ((line = br.readLine()) != null) {
            rows.add(line.split(","));
        }
        br.close();
        
        R = rows.size();
        matrix = new int[R][T];
        dockNames = new String[R];
        
        for (int i = 0; i < R; i++) {
            String[] parts = rows.get(i);
            dockNames[i] = parts[0];
            for (int j = 0; j < T; j++) {
                matrix[i][j] = Integer.parseInt(parts[j + 1].trim());
            }
        }
    }

    public void printMatrixInfo() {
        int totalOnes = 0;
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < T; j++) {
                totalOnes += matrix[i][j];
            }
        }
        double sparsity = 1.0 - (double) totalOnes / (R * T);
        
        System.out.println("=".repeat(60));
        System.out.println("DATASET SUMMARY");
        System.out.println("=".repeat(60));
        System.out.printf("Number of Docks (R): %d%n", R);
        System.out.printf("Number of Time Slots (T): %d%n", T);
        System.out.printf("Total Ones: %d%n", totalOnes);
        System.out.printf("Total Cells: %d%n", R * T);
        System.out.printf("Sparsity: %.4f (%.2f%% zeros)%n", sparsity, sparsity * 100);
        System.out.println("=".repeat(60));
    }

    // ==================== SEQUENTIAL METHOD ====================
    public int[] sequentialMethod() {
        int bestRow = 0;
        int bestCount = 0;
        
        for (int i = 0; i < R; i++) {
            int count = 0;
            for (int j = 0; j < T; j++) {
                count += matrix[i][j];
            }
            if (count > bestCount) {
                bestCount = count;
                bestRow = i;
            }
            // Tie-breaking: keep smallest index (already handled by >)
        }
        return new int[]{bestRow, bestCount};
    }

    // ==================== DIVIDE & CONQUER METHOD ====================
    public int[] divideAndConquerMethod() {
        // Step 1: Compute row sums using D&C on columns
        int[] rowSums = computeRowSumsDC(0, T - 1);
        
        // Step 2: Find argmax using D&C tournament
        int bestRow = findArgMaxDC(rowSums, 0, R - 1);
        
        return new int[]{bestRow, rowSums[bestRow]};
    }

    // D&C to compute row sums by splitting columns
    private int[] computeRowSumsDC(int left, int right) {
        int[] sums = new int[R];
        
        // Base case: single column
        if (left == right) {
            for (int i = 0; i < R; i++) {
                sums[i] = matrix[i][left];
            }
            return sums;
        }
        
        // Divide
        int mid = left + (right - left) / 2;
        int[] leftSums = computeRowSumsDC(left, mid);
        int[] rightSums = computeRowSumsDC(mid + 1, right);
        
        // Combine: vector addition
        for (int i = 0; i < R; i++) {
            sums[i] = leftSums[i] + rightSums[i];
        }
        return sums;
    }

    // D&C tournament to find argmax (index of maximum value)
    private int findArgMaxDC(int[] arr, int left, int right) {
        // Base case: single element
        if (left == right) {
            return left;
        }
        
        // Divide
        int mid = left + (right - left) / 2;
        int leftMax = findArgMaxDC(arr, left, mid);
        int rightMax = findArgMaxDC(arr, mid + 1, right);
        
        // Combine: compare and return winner
        // Tie-breaking: prefer smaller index
        if (arr[leftMax] >= arr[rightMax]) {
            return leftMax;
        } else {
            return rightMax;
        }
    }

    // ==================== EXPERIMENTS ====================
    public void runExperiments() {
        int N = 10; // Number of repetitions
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ALGORITHM RESULTS");
        System.out.println("=".repeat(60));
        
        // Run Sequential Method
        int[] seqResult = sequentialMethod();
        System.out.printf("Sequential Method: Best Row = %d (%s), Count = %d%n", 
                seqResult[0], dockNames[seqResult[0]], seqResult[1]);
        
        // Run D&C Method
        int[] dcResult = divideAndConquerMethod();
        System.out.printf("D&C Method:        Best Row = %d (%s), Count = %d%n", 
                dcResult[0], dockNames[dcResult[0]], dcResult[1]);
        
        // Verify results match
        if (seqResult[0] == dcResult[0] && seqResult[1] == dcResult[1]) {
            System.out.println("\n✓ Both methods return identical results!");
        } else {
            System.out.println("\n✗ WARNING: Results do not match!");
        }
        
        System.out.println("\nTie-breaking rule: Smallest row index is selected");
        
        // Timing experiments
        System.out.println("\n" + "=".repeat(60));
        System.out.println("TIMING EXPERIMENTS (N = " + N + " repetitions)");
        System.out.println("=".repeat(60));
        
        double[] seqTimes = new double[N];
        double[] dcTimes = new double[N];
        
        // Warm-up runs
        for (int i = 0; i < 5; i++) {
            sequentialMethod();
            divideAndConquerMethod();
        }
        
        // Timed runs
        for (int i = 0; i < N; i++) {
            long start = System.nanoTime();
            sequentialMethod();
            seqTimes[i] = (System.nanoTime() - start) / 1_000_000.0;
            
            start = System.nanoTime();
            divideAndConquerMethod();
            dcTimes[i] = (System.nanoTime() - start) / 1_000_000.0;
        }
        
        double seqMean = mean(seqTimes);
        double seqStd = stdDev(seqTimes, seqMean);
        double dcMean = mean(dcTimes);
        double dcStd = stdDev(dcTimes, dcMean);
        
        System.out.printf("Sequential: %.4f ± %.4f ms%n", seqMean, seqStd);
        System.out.printf("D&C:        %.4f ± %.4f ms%n", dcMean, dcStd);
        
        // Print per-dock totals
        printPerDockTotals();
    }

    private void printPerDockTotals() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("PER-DOCK OCCUPANCY TOTALS");
        System.out.println("=" .repeat(60));
        
        int[] totals = new int[R];
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < T; j++) {
                totals[i] += matrix[i][j];
            }
            System.out.printf("%s: %d slots occupied%n", dockNames[i], totals[i]);
        }
    }

    private double mean(double[] arr) {
        double sum = 0;
        for (double v : arr) sum += v;
        return sum / arr.length;
    }

    private double stdDev(double[] arr, double mean) {
        double sum = 0;
        for (double v : arr) sum += (v - mean) * (v - mean);
        return Math.sqrt(sum / arr.length);
    }

    // Getters for visualization
    public int[][] getMatrix() { return matrix; }
    public int getR() { return R; }
    public int getT() { return T; }
    public String[] getDockNames() { return dockNames; }
    public String[] getTimeSlots() { return timeSlots; }
}