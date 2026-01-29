import java.util.*;

/**
 * PathFinder: Computes shortest path between two tiles using Dijkstra's algorithm.
 */
public class PathFinder {
    /**
     * Encapsulates the result of a path search:
     * - path: sequence of tiles from source to target
     * - edgeCosts: list of movement costs for each step
     * - totalCost: sum of all edgeCosts
     */
    public static class PathResult {
        private final List<Tile> path;
        private final List<Double> edgeCosts;
        private final double totalCost;

        /**
         * Constructs a PathResult.
         * @param path sequence of tiles
         * @param edgeCosts movement cost per edge
         * @param totalCost cumulative cost of entire path
         */
        public PathResult(List<Tile> path, List<Double> edgeCosts, double totalCost) {
            this.path = path;
            this.edgeCosts = edgeCosts;
            this.totalCost = totalCost;
        }

        /** @return full tile path */
        public List<Tile> getPath()       { return path; }
        /** @return list of costs for each path segment */
        public List<Double> getEdgeCosts(){ return edgeCosts; }
        /** @return total cost of the path */
        public double getTotalCost()      { return totalCost; }
    }

    /**
     * Finds the shortest path from source to target tile using Dijkstra's algorithm.
     * @param source starting tile
     * @param target destination tile
     * @return PathResult containing path, segment costs, and total cost
     */
    public static PathResult findPath(Tile source, Tile target) {
        // Maps each tile to its current shortest distance from source
        Map<Tile, Double> dist = new HashMap<>();
        // Tracks previous tile in shortest path tree for reconstruction
        Map<Tile, Tile> prev = new HashMap<>();
        // Priority queue ordered by smallest tentative distance
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(n -> n.dist));

        // Initialize source distance and enqueue
        dist.put(source, 0.0);
        pq.add(new Node(source, 0.0));

        // Main loop: process closest unsettled node
        while (!pq.isEmpty()) {
            Node u = pq.poll();
            // Skip if we have found a better path
            if (u.dist > dist.get(u.tile)) continue;
            // Stop early if target reached
            if (u.tile.equals(target)) break;

            // Relax edges from current tile
            for (Edge e : u.tile.getNeighbors()) {
                Tile v = e.getTile();
                double alt = u.dist + e.getCost();
                // If new path to v is shorter, update
                if (alt < dist.getOrDefault(v, Double.POSITIVE_INFINITY)) {
                    dist.put(v, alt);
                    prev.put(v, u.tile);
                    pq.add(new Node(v, alt));
                }
            }
        }

        // If target was never reached, return empty result
        if (!dist.containsKey(target))
            return new PathResult(Collections.emptyList(), Collections.emptyList(), Double.POSITIVE_INFINITY);

        // Reconstruct path backwards from target to source
        List<Tile> path = new ArrayList<>();
        for (Tile at = target; at != null; at = prev.get(at))
            path.add(at);
        Collections.reverse(path);

        // Compute cost of each path segment
        List<Double> costs = new ArrayList<>();
        for (int i = 1; i < path.size(); i++) {
            Tile p = path.get(i-1), c = path.get(i);
            double step = dist.get(c) - dist.get(p);
            costs.add(step);
        }

        // Return full result
        return new PathResult(path, costs, dist.get(target));
    }

    /**
     * Node used in priority queue: holds tile and its current distance.
     * Static nested class as it only supports findPath.
     */
    private static class Node {
        final Tile tile;
        final double dist;
        /**
         * Constructs a Node for the given tile and distance.
         * @param tile the tile node
         * @param dist its tentative distance from source
         */
        Node(Tile tile, double dist) { this.tile = tile; this.dist = dist; }
    }
}
