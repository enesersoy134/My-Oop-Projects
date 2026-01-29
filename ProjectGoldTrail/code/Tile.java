// Represents a grid cell (tile) in the map with coordinates, terrain type, and adjacent edges.
import java.util.*;

public class Tile {
    // Column index of this tile
    private final int col;
    // Row index of this tile
    private final int row;
    // Terrain type: 0=grass, 1=sand, 2=impassable
    private final int type;
    // List of edges to neighboring tiles, storing movement cost
    private final List<Edge> neighbors;

    /**
     * Constructs a Tile with given column, row, and type.
     * Initializes an empty neighbor list.
     */
    public Tile(int col, int row, int type) {
        this.col = col;
        this.row = row;
        this.type = type;
        this.neighbors = new ArrayList<>();
    }

    /** @return column index of this tile */
    public int getCol() { return col; }
    /** @return row index of this tile */
    public int getRow() { return row; }
    /** @return terrain type of this tile */
    public int getType() { return type; }
    /** @return list of edges to adjacent tiles */
    public List<Edge> getNeighbors() { return neighbors; }

    /**
     * Adds a directed edge from this tile to neighbor 't' with given movement cost.
     */
    public void addNeighbor(Tile t, double cost) {
        neighbors.add(new Edge(t, cost));
    }

    /**
     * Two tiles are equal if they share the same column and row.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tile)) return false;
        Tile t = (Tile)o;
        return col == t.col && row == t.row;
    }

    /**
     * Hash code based on column and row for use in hash-based collections.
     */
    @Override
    public int hashCode() {
        return Objects.hash(col, row);
    }
}
