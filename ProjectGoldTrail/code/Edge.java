// Edge.java: represents a connection from one Tile to another with an associated travel cost.
public class Edge {
    // The neighboring tile this edge leads to
    private final Tile tile;
    // Cost of traveling along this edge
    private final double cost;

    /**
     * Constructs an edge to the specified tile with the given cost.
     * @param tile the destination tile
     * @param cost the movement cost to reach that tile
     */
    public Edge(Tile tile, double cost) {
        this.tile = tile;
        this.cost = cost;
    }

    /**
     * Returns the neighboring tile associated with this edge.
     * @return destination Tile
     */
    public Tile getTile() { return tile; }

    /**
     * Returns the cost to travel along this edge.
     * @return movement cost as a double
     */
    public double getCost() { return cost; }
}
