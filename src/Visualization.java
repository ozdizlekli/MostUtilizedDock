
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

/**
 * Creates heatmap and bar chart visualizations for dock occupancy data.
 * Saves images as PNG files.
 */
public class Visualization {

    private int[][] matrix;
    private String[] dockNames;
    private String[] timeSlots;
    private int R, T;

    public static void main(String[] args) {
        String csvFile = args.length > 0 ? args[0] : "dock_occupancy.csv";
        
        Visualization viz = new Visualization();
        try {
            viz.loadData(csvFile);
            viz.createHeatmap("heatmap.png");
            viz.createBarChart("barchart.png");
            System.out.println("Visualizations saved: heatmap.png, barchart.png");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public void loadData(String filename) throws IOException {
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filename));
        
        String header = br.readLine();
        String[] headerParts = header.split(",");
        timeSlots = new String[headerParts.length - 1];
        System.arraycopy(headerParts, 1, timeSlots, 0, timeSlots.length);
        T = timeSlots.length;
        
        String line;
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

    public void createHeatmap(String outputFile) throws IOException {
        int cellWidth = 25;
        int cellHeight = 40;
        int labelWidth = 80;
        int headerHeight = 100;
        int legendHeight = 50;
        
        int width = labelWidth + T * cellWidth + 20;
        int height = headerHeight + R * cellHeight + legendHeight;
        
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        
        // Title
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Dock Occupancy Heatmap", width / 2 - 100, 25);
        
        // Draw time slot headers (rotated)
        g.setFont(new Font("Arial", Font.PLAIN, 9));
        for (int j = 0; j < T; j++) {
            Graphics2D g2 = (Graphics2D) g.create();
            int x = labelWidth + j * cellWidth + cellWidth / 2;
            int y = headerHeight - 5;
            g2.translate(x, y);
            g2.rotate(-Math.PI / 4);
            g2.drawString(timeSlots[j], 0, 0);
            g2.dispose();
        }
        
        // Draw cells and dock labels
        g.setFont(new Font("Arial", Font.BOLD, 12));
        for (int i = 0; i < R; i++) {
            // Dock label
            g.setColor(Color.BLACK);
            g.drawString(dockNames[i], 10, headerHeight + i * cellHeight + cellHeight / 2 + 5);
            
            // Cells
            for (int j = 0; j < T; j++) {
                int x = labelWidth + j * cellWidth;
                int y = headerHeight + i * cellHeight;
                
                if (matrix[i][j] == 1) {
                    g.setColor(new Color(46, 125, 50)); // Green - occupied
                } else {
                    g.setColor(new Color(239, 83, 80)); // Red - empty
                }
                g.fillRect(x, y, cellWidth - 1, cellHeight - 1);
                
                g.setColor(Color.WHITE);
                g.drawRect(x, y, cellWidth - 1, cellHeight - 1);
            }
        }
        
        // Legend
        int legendY = headerHeight + R * cellHeight + 15;
        g.setColor(new Color(46, 125, 50));
        g.fillRect(width / 2 - 100, legendY, 20, 20);
        g.setColor(Color.BLACK);
        g.drawString("Occupied", width / 2 - 75, legendY + 15);
        
        g.setColor(new Color(239, 83, 80));
        g.fillRect(width / 2 + 20, legendY, 20, 20);
        g.setColor(Color.BLACK);
        g.drawString("Empty", width / 2 + 45, legendY + 15);
        
        g.dispose();
        ImageIO.write(image, "PNG", new File(outputFile));
    }

    public void createBarChart(String outputFile) throws IOException {
        int barWidth = 60;
        int maxBarHeight = 300;
        int labelHeight = 80;
        int topMargin = 60;
        int leftMargin = 60;
        
        int width = leftMargin + R * (barWidth + 20) + 40;
        int height = topMargin + maxBarHeight + labelHeight;
        
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        
        // Calculate totals
        int[] totals = new int[R];
        int maxTotal = 0;
        for (int i = 0; i < R; i++) {
            for (int j = 0; j < T; j++) {
                totals[i] += matrix[i][j];
            }
            maxTotal = Math.max(maxTotal, totals[i]);
        }
        
        // Title
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Per-Dock Occupancy Totals", width / 2 - 100, 30);
        
        // Y-axis
        g.setFont(new Font("Arial", Font.PLAIN, 10));
        g.drawLine(leftMargin, topMargin, leftMargin, topMargin + maxBarHeight);
        for (int i = 0; i <= 5; i++) {
            int y = topMargin + maxBarHeight - (i * maxBarHeight / 5);
            int val = (int) (i * maxTotal / 5.0);
            g.drawLine(leftMargin - 5, y, leftMargin, y);
            g.drawString(String.valueOf(val), leftMargin - 30, y + 5);
        }
        
        // Draw bars
        Color[] colors = {
            new Color(66, 133, 244),   // Blue
            new Color(219, 68, 55),    // Red
            new Color(244, 180, 0),    // Yellow
            new Color(15, 157, 88),    // Green
            new Color(171, 71, 188),   // Purple
            new Color(255, 112, 67)    // Orange
        };
        
        g.setFont(new Font("Arial", Font.BOLD, 11));
        for (int i = 0; i < R; i++) {
            int barHeight = (int) ((double) totals[i] / maxTotal * maxBarHeight);
            int x = leftMargin + 20 + i * (barWidth + 20);
            int y = topMargin + maxBarHeight - barHeight;
            
            g.setColor(colors[i % colors.length]);
            g.fillRect(x, y, barWidth, barHeight);
            
            g.setColor(Color.BLACK);
            g.drawRect(x, y, barWidth, barHeight);
            
            // Value on top
            String valStr = String.valueOf(totals[i]);
            g.drawString(valStr, x + barWidth / 2 - 8, y - 5);
            
            // Dock label below
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x + barWidth / 2, topMargin + maxBarHeight + 15);
            g2.rotate(Math.PI / 4);
            g2.drawString(dockNames[i], 0, 0);
            g2.dispose();
        }
        
        g.dispose();
        ImageIO.write(image, "PNG", new File(outputFile));
    }
}