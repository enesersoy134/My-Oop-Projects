import java.awt.Color;
import java.util.Random;

public class Stage {
    // Data variables: these define the properties of a stage
    private int stageNumber;  // The stage number
    private double gravity;   // The gravity value for the stage
    private double velocityX; // The velocity in the X direction
    private double velocityY; // The velocity in the Y direction
    private int rightCode;    // The key code for moving right
    private int leftCode;     // The key code for moving left
    private int upCode;       // The key code for moving up
    private String clue;      // The clue provided for the stage
    private String help;      // Help text for the stage

    // Random object used for generating random color
    Random random = new Random();

    // Color for the stage (randomly generated)
    private Color color = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));

    // Constructor to initialize all the variables
    public Stage(double gravity, double velocityX, double velocityY, int stageNumber,
                 int rightCode, int leftCode, int upCode, String clue, String help) {
        this.gravity = gravity;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.stageNumber = stageNumber;
        this.rightCode = rightCode;
        this.leftCode = leftCode;
        this.upCode = upCode;
        this.clue = clue;
        this.help = help;
    }

    // Getter method for the stage number
    public int getStageNumber() {
        return stageNumber;
    }

    // Getter method for gravity
    public double getGravity() {
        return gravity;
    }

    // Getter method for velocity in the X direction
    public double getVelocityX() {
        return velocityX;
    }

    // Getter method for velocity in the Y direction
    public double getVelocityY() {
        return velocityY;
    }

    // Getter method to retrieve an array of key codes (right, left, up)
    public int[] getKeyCodes() {
        return new int[]{rightCode, leftCode, upCode};
    }

    // Getter method for the clue
    public String getClue() {
        return clue;
    }

    // Getter method for help
    public String getHelp() {
        return help;
    }

    // Getter method for the random color
    public Color getColor() {
        return color;
    }
}
