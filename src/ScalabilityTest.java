import java.io.*;
import java.util.*;

/**
 * Tests scalability by varying R (rows) and T (columns).
 * Generates runtime vs input size data for plotting.
 */
public class ScalabilityTest {

    public static void main(String[] args) throws IOException {
        System.out.println("SCALABILITY ANALYSIS");
        System.out.println("=".repeat(70));
        
        // Test 1: Vary T (columns) with fixed R
        System.out.println("\n--- Varying T (Time Slots) with R = 6 ---");
        System.out.printf("%-10s %-15s %-15s%n", "T", "Sequential(ms)", "D&C(ms)");
        System.out.println("-".repeat(45));
        
        int fixedR = 6;
        int[] tValues = {10, 31, 50, 100, 200, 500, 1000, 2000};
        
        PrintWriter pwT = new PrintWriter(new FileWriter("scalability_T.csv"));
        pwT.println("T,Sequential_ms,DC_ms");
        
        for (int t : tValues) {
            double[] results = runScalabilityTest(fixedR, t, 20);
            System.out.printf("%-10d %-15.4f %-15.4f%n", t, results[0], results[1]);
            pwT.printf("%d,%.4f,%.4f%n", t, results[0], results[1]);
        }
        pwT.close();
        
        // Test 2: Vary R (rows) with fixed T
        System.out.println("\n--- Varying R (Docks) with T = 31 ---");
        System.out.printf("%-10s %-15s %-15s%n", "R", "Sequential(ms)", "D&C(ms)");
        System.out.println("-".repeat(45));
        
        int fixedT = 31;
        int[] rValues = {6, 10, 20, 50, 100, 200, 500, 1000};
        
        PrintWriter pwR = new PrintWriter(new FileWriter("scalability_R.csv"));
        pwR.println("R,Sequential_ms,DC_ms");
        
        for (int r : rValues) {
            double[] results = runScalabilityTest(r, fixedT, 20);
            System.out.printf("%-10d %-15.4f %-15.4f%n", r, results[0], results[1]);
            pwR.printf("%d,%.4f,%.4f%n", r, results[0], results[1]);
        }
        pwR.close();
        
        // Test 3: Vary both R and T proportionally
        System.out.println("\n--- Varying R×T (Both dimensions) ---");
        System.out.printf("%-8s %-8s %-12s %-15s %-15s%n", "R", "T", "R×T", "Sequential(ms)", "D&C(ms)");
        System.out.println("-".repeat(65));
        
        PrintWriter pwBoth = new PrintWriter(new FileWriter("scalability_both.csv"));
        pwBoth.println("R,T,RxT,Sequential_ms,DC_ms");
        
        int[][] sizes = {{6, 31}, {10, 50}, {20, 100}, {50, 200}, {100, 400}, {200, 800}};
        
        for (int[] size : sizes) {
            int r = size[0], t = size[1];
            double[] results = runScalabilityTest(r, t, 15);
            System.out.printf("%-8d %-8d %-12d %-15.4f %-15.4f%n", r, t, r*t, results[0], results[1]);
            pwBoth.printf("%d,%d,%d,%.4f,%.4f%n", r, t, r*t, results[0], results[1]);
        }
        pwBoth.close();
        
        System.out.println("\nScalability data saved to: scalability_T.csv, scalability_R.csv, scalability_both.csv");
    }
    
    // Returns [seqTime, dcTime] in milliseconds
    private static double[] runScalabilityTest(int R, int T, int iterations) {
        // Generate random matrix
        int[][] matrix = new int[R][T];
        Random rand = new Random(42); // Fixed seed for reproducibility
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < T; j++) {
                matrix[i][j] = rand.nextDouble() < 0.8 ? 1 : 0; // 80% occupancy
            }
        }
        
        // Warm-up
        for (int i = 0; i < 5; i++) {
            sequentialMethod(matrix, R, T);
            divideAndConquerMethod(matrix, R, T);
        }
        
        // Timed runs
        double seqTotal = 0, dcTotal = 0;
        for (int i = 0; i < iterations; i++) {
            long start = System.nanoTime();
            sequentialMethod(matrix, R, T);
            seqTotal += (System.nanoTime() - start) / 1_000_000.0;
            
            start = System.nanoTime();
            divideAndConquerMethod(matrix, R, T);
            dcTotal += (System.nanoTime() - start) / 1_000_000.0;
        }
        
        return new double[]{seqTotal / iterations, dcTotal / iterations};
    }
    
    private static int[] sequentialMethod(int[][] matrix, int R, int T) {
        int bestRow = 0, bestCount = 0;
        for (int i = 0; i < R; i++) {
            int count = 0;
            for (int j = 0; j < T; j++) {
                count += matrix[i][j];
            }
            if (count > bestCount) {
                bestCount = count;
                bestRow = i;
            }
        }
        return new int[]{bestRow, bestCount};
    }
    
    private static int[] divideAndConquerMethod(int[][] matrix, int R, int T) {
        int[] rowSums = computeRowSumsDC(matrix, R, 0, T - 1);
        int bestRow = findArgMaxDC(rowSums, 0, R - 1);
        return new int[]{bestRow, rowSums[bestRow]};
    }
    
    private static int[] computeRowSumsDC(int[][] matrix, int R, int left, int right) {
        int[] sums = new int[R];
        if (left == right) {
            for (int i = 0; i < R; i++) {
                sums[i] = matrix[i][left];
            }
            return sums;
        }
        int mid = left + (right - left) / 2;
        int[] leftSums = computeRowSumsDC(matrix, R, left, mid);
        int[] rightSums = computeRowSumsDC(matrix, R, mid + 1, right);
        for (int i = 0; i < R; i++) {
            sums[i] = leftSums[i] + rightSums[i];
        }
        return sums;
    }
    
    private static int findArgMaxDC(int[] arr, int left, int right) {
        if (left == right) return left;
        int mid = left + (right - left) / 2;
        int leftMax = findArgMaxDC(arr, left, mid);
        int rightMax = findArgMaxDC(arr, mid + 1, right);
        return arr[leftMax] >= arr[rightMax] ? leftMax : rightMax;
    }
}