public class Player {
    // Position and size of the player
    private double x;        // X coordinate of the player
    private double y;        // Y coordinate of the player
    private double width = 20; // Width of the player (default is 20)
    private double height = 20; // Height of the player (default is 20)

    // Player's vertical velocity and direction
    private double velocityY = 0;  // Velocity in the Y direction (initially 0)
    private char direction = 'R';  // Player's movement direction ('R' for right, 'L' for left)

    // Constructor to initialize player position
    public Player(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // Setter method for the X coordinate of the player
    public void setX(double x) {
        this.x = x;
    }

    // Setter method for the Y coordinate of the player
    public void setY(double y) {
        this.y = y;
    }

    // Getter method for the Y velocity
    public double getVelocityY() {
        return velocityY;
    }

    // Setter method for the Y velocity
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }

    // Getter method for the X coordinate
    public double getX() {
        return x;
    }

    // Setter method for the movement direction ('R' or 'L')
    public void setDirection(char direction) {
        this.direction = direction;
    }

    // Getter method for the Y coordinate
    public double getY() {
        return y;
    }

    // Respawn method to set the player back to a specified spawn point
    public void respawn(int[] spawnPoint) {
        this.x = spawnPoint[0];  // Set X to spawn point X
        this.y = spawnPoint[1];  // Set Y to spawn point Y
    }

    // Draw method to display the player on screen
    public void draw() {
        // If the player is facing right, draw the right-facing image
        if (direction == 'R') {
            StdDraw.picture(x, y, "misc/ElephantRight.png", width, height);
        }
        // If the player is facing left, draw the left-facing image
        else {
            StdDraw.picture(x, y, "misc/ElephantLeft.png", width, height);
        }
    }
}
