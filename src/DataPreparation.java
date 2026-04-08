import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

/**
 * Converts raw dock event logs to binary occupancy matrix.
 * Input: CSV with date,dock_id,truck_id,carrier,order_id,arrival_time,departure_time,...
 * Output: Binary matrix CSV with docks as rows and time slots as columns
 */
public class DataPreparation {

    private static final int SLOT_MINUTES = 30; // Δ = 30 minutes
    private static final LocalTime START_TIME = LocalTime.of(6, 30);
    private static final LocalTime END_TIME = LocalTime.of(22, 0);

    public static void main(String[] args) {
        String inputFile = args.length > 0 ? args[0] : "dock_events.csv";
        String outputFile = args.length > 1 ? args[1] : "dock_occupancy.csv";
        String targetDate = args.length > 2 ? args[2] : "2025-10-29";
        
        try {
            convertToOccupancyMatrix(inputFile, outputFile, targetDate);
            System.out.println("Successfully created: " + outputFile);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static void convertToOccupancyMatrix(String inputFile, String outputFile, 
                                                  String targetDate) throws IOException {
        // Calculate number of time slots
        int totalMinutes = (int) Duration.between(START_TIME, END_TIME).toMinutes();
        int numSlots = totalMinutes / SLOT_MINUTES;
        
        // Generate time slot headers
        String[] slotHeaders = new String[numSlots];
        for (int i = 0; i < numSlots; i++) {
            LocalTime slotStart = START_TIME.plusMinutes(i * SLOT_MINUTES);
            LocalTime slotEnd = slotStart.plusMinutes(SLOT_MINUTES);
            slotHeaders[i] = String.format("%02d:%02d-%02d:%02d", 
                slotStart.getHour(), slotStart.getMinute(), 
                slotEnd.getHour(), slotEnd.getMinute());
        }
        
        // Parse events and build occupancy map
        Map<String, int[]> dockOccupancy = new TreeMap<>(); // TreeMap for sorted dock names
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        BufferedReader br = new BufferedReader(new FileReader(inputFile));
        br.readLine(); // Skip header
        String line;
        
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length < 7) continue;
            
            String date = parts[0].trim();
            if (!date.equals(targetDate)) continue;
            
            String dockId = parts[1].trim();
            String arrivalStr = parts[5].trim();
            String departureStr = parts[6].trim();
            
            LocalDateTime arrival = LocalDateTime.parse(arrivalStr, dtf);
            LocalDateTime departure = LocalDateTime.parse(departureStr, dtf);
            
            // Initialize dock if not exists
            if (!dockOccupancy.containsKey(dockId)) {
                dockOccupancy.put(dockId, new int[numSlots]);
            }
            
            // Mark occupied slots
            int[] slots = dockOccupancy.get(dockId);
            for (int i = 0; i < numSlots; i++) {
                LocalTime slotStart = START_TIME.plusMinutes(i * SLOT_MINUTES);
                LocalTime slotEnd = slotStart.plusMinutes(SLOT_MINUTES);
                
                LocalTime arrTime = arrival.toLocalTime();
                LocalTime depTime = departure.toLocalTime();
                
                // Check if event overlaps with this slot (any overlap > 0)
                if (arrTime.isBefore(slotEnd) && depTime.isAfter(slotStart)) {
                    slots[i] = 1;
                }
            }
        }
        br.close();
        
        // Write output CSV
        PrintWriter pw = new PrintWriter(new FileWriter(outputFile));
        
        // Header row
        pw.print(",");
        pw.println(String.join(",", slotHeaders));
        
        // Data rows
        for (Map.Entry<String, int[]> entry : dockOccupancy.entrySet()) {
            pw.print(entry.getKey());
            for (int val : entry.getValue()) {
                pw.print("," + val);
            }
            pw.println();
        }
        pw.close();
        
        // Print summary
        System.out.println("\n=== DATA PREPARATION SUMMARY ===");
        System.out.println("Target Date: " + targetDate);
        System.out.println("Slot Length (Δ): " + SLOT_MINUTES + " minutes");
        System.out.println("Time Range: " + START_TIME + " - " + END_TIME);
        System.out.println("Number of Docks (R): " + dockOccupancy.size());
        System.out.println("Number of Slots (T): " + numSlots);
        
        int totalOnes = 0;
        for (int[] slots : dockOccupancy.values()) {
            for (int v : slots) totalOnes += v;
        }
        int totalCells = dockOccupancy.size() * numSlots;
        double sparsity = 1.0 - (double) totalOnes / totalCells;
        
        System.out.println("Total Ones: " + totalOnes);
        System.out.println("Total Cells: " + totalCells);
        System.out.printf("Sparsity: %.4f%n", sparsity);
    }
}