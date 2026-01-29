import java.awt.Color;
import java.io.*;
import java.util.*;
import java.util.Locale;

// Main.java: Entry point for the Knight’s Path Finder program.
// Reads map, costs, and objectives from text files,
// computes shortest paths sequentially, writes them to output.txt,
// and optionally shows an animated visualization with StdDraw.
public class Main {
    // Maps "x,y" keys to Tile objects representing each grid cell
    private static Map<String, Tile> tileMap;
    // Number of columns and rows in the grid
    private static int cols, rows;
    // List of gold-coin objectives still to collect
    private static List<Tile> remainingCoins;
    // Positions visited so far (for drawing red dots)
    private static Set<Position> redDots;

    public static void main(String[] args) throws Exception {
        // Use period as decimal separator in formatted output
        Locale.setDefault(Locale.US);

        // Check for optional "-draw" flag
        boolean draw = false;
        int ai = 0;
        if (args.length > 0 && args[0].equals("-draw")) {
            draw = true;
            ai = 1;
        }
        // Verify required arguments: mapData, travelCosts, objectives
        if (args.length - ai < 3) {
            System.err.println("Usage: Main [-draw] mapData.txt travelCosts.txt objectives.txt");
            return;
        }

        // Load input data
        loadMap(args[ai]);           // populates tileMap, cols, rows
        loadCosts(args[ai + 1]);     // populates neighbor edges
        List<Tile> objectives = loadObjectives(args[ai + 2]);

        // Prepare coin list and trail tracking
        remainingCoins = new ArrayList<>(objectives.subList(1, objectives.size()));
        redDots = new LinkedHashSet<>();

        // Initialize drawing canvas if requested
        if (draw) {
            StdDraw.setCanvasSize(cols * 30, rows * 30);
            StdDraw.setXscale(0, cols);
            StdDraw.setYscale(0, rows);
            StdDraw.enableDoubleBuffering();
        }

        // Open output.txt for writing steps
        try (PrintWriter w = new PrintWriter("out/output.txt")) {
            double grandTotalCost = 0.0;
            int grandTotalSteps = 0;
            int objIdx = 1;
            Tile current = objectives.get(0);  // starting position

            // Mark starting position in trail
            redDots.add(new Position(current.getCol(), current.getRow()));
            if (draw) redrawAll();

            // Process each objective sequentially
            for (Tile target : new ArrayList<>(objectives.subList(1, objectives.size()))) {
                PathFinder.PathResult result = PathFinder.findPath(current, target);
                if (result.getPath().isEmpty()) {
                    // No path found
                    w.printf("Objective %d cannot be reached!%n", objIdx);
                } else {
                    double objectiveCost = 0.0;
                    w.printf("Starting position: (%d, %d)%n", current.getCol(), current.getRow());

                    List<Tile> path = result.getPath();         // sequence of tiles
                    List<Double> costs = result.getEdgeCosts(); // per-segment costs

                    // Iterate steps along path
                    for (int i = 1; i < path.size(); i++) {
                        Tile step = path.get(i);
                        objectiveCost += costs.get(i - 1);

                        // Add to red-dot trail
                        Position pos = new Position(step.getCol(), step.getRow());
                        redDots.add(pos);

                        if (draw) {
                            // Redraw map, trail, then knight
                            redrawAll();
                            double x = pos.x + 0.5;
                            double y = (rows - pos.y - 1) + 0.5;
                            StdDraw.picture(x, y, "misc/knight.png", 1.0, 1.0);
                            StdDraw.show();
                            StdDraw.pause(100);
                        }

                        // Log step
                        w.printf("Step Count: %d, move to (%d, %d). Total Cost: %.2f.%n",
                                i, step.getCol(), step.getRow(), objectiveCost);
                        grandTotalSteps++;
                    }

                    // Objective reached
                    w.printf("Objective %d reached!%n", objIdx);
                    remainingCoins.remove(target);  // coin collected
                    redDots.clear();                // reset trail
                    current = target;               // new start
                    redDots.add(new Position(current.getCol(), current.getRow()));
                    if (draw) redrawAll();         // show new start

                    grandTotalCost += objectiveCost;
                }
                objIdx++;
            }

            // Final totals
            w.printf("Total Step: %d, Total Cost: %.2f%n", grandTotalSteps, grandTotalCost);
        }
    }

    /**
     * Redraws entire scene: terrain tiles, coins, and red-dot trail.
     */
    private static void redrawAll() {
        StdDraw.clear();
        // Draw base map
        for (Tile t : tileMap.values()) {
            double x = t.getCol() + 0.5;
            double y = (rows - t.getRow() - 1) + 0.5;
            String img;
            switch (t.getType()) {
                case 0: img = "misc/grassTile.jpeg"; break;
                case 1: img = "misc/sandTile.png"; break;
                default: img = "misc/impassableTile.jpeg"; break;
            }
            StdDraw.picture(x, y, img, 1.0, 1.0);
        }
        // Draw remaining coins
        for (Tile c : remainingCoins) {
            double x = c.getCol() + 0.5;
            double y = (rows - c.getRow() - 1) + 0.5;
            StdDraw.picture(x, y, "misc/coin.png", 1.0, 1.0);
        }
        // Draw trail
        StdDraw.setPenColor(Color.RED);
        for (Position d : redDots) {
            double x = d.x + 0.5;
            double y = (rows - d.y - 1) + 0.5;
            StdDraw.filledCircle(x, y, 0.1);
        }
    }

    // Loads map dimensions and tiles from file (populates tileMap, cols, rows)
    private static void loadMap(String mapFile) throws IOException {
        tileMap = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(mapFile))) {
            String[] d = br.readLine().trim().split("\\s+|,");
            cols = Integer.parseInt(d[0]);
            rows = Integer.parseInt(d[1]);
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.trim().split("\\s+|,");
                tileMap.put(key(Integer.parseInt(p[0]), Integer.parseInt(p[1])),
                        new Tile(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])));
            }
        }
    }

    // Reads edge costs between adjacent tiles from file
    private static void loadCosts(String costFile) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(costFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.trim().split("\\s+|,");
                Tile t1 = tileMap.get(key(Integer.parseInt(p[0]), Integer.parseInt(p[1])));
                Tile t2 = tileMap.get(key(Integer.parseInt(p[2]), Integer.parseInt(p[3])));
                double c = Double.parseDouble(p[4]);
                if (t1 != null && t2 != null) {
                    t1.addNeighbor(t2, c);
                    t2.addNeighbor(t1, c);
                }
            }
        }
    }

    // Loads starting position and objectives (coins) from file
    private static List<Tile> loadObjectives(String objFile) throws IOException {
        List<Tile> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(objFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.trim().split("\\s+|,");
                Tile t = tileMap.get(key(Integer.parseInt(p[0]), Integer.parseInt(p[1])));
                if (t != null) list.add(t);
            }
        }
        return list;
    }

    // Helper for coordinate key
    private static String key(int x, int y) { return x + "," + y; }

    // Position class for storing grid coordinates in the red-dot trail
    private static class Position {
        final int x, y;
        Position(int x, int y) { this.x = x; this.y = y; }
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Position)) return false;
            Position p = (Position) o;
            return x == p.x && y == p.y;
        }
        @Override
        public int hashCode() { return Objects.hash(x, y); }
    }
}
