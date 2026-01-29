import java.awt.*;
import java.util.ArrayList;

public class Game {
    // Game variables to track the current stage, deaths, game time, and reset state
    private int stageIndex = 0;  // Tracks the current stage
    private ArrayList<Stage> stages;  // List of all stages in the game
    private int deathNumber;  // Counter for the number of deaths
    private double gameTime;  // Tracks the game time
    private long resetTime = 0;  // Time spent on previous stages for game reset
    private boolean resetGame;  // Flag indicating if the game needs to be reset

    // List of spike obstacles defined by their rectangular coordinates [x1, y1, x2, y2]
    private int[][] spikes = {
            new int[]{30, 333, 50, 423}, new int[]{121, 150, 207, 170},
            new int[]{441, 150, 557, 170}, new int[]{591, 180, 621, 200},
            new int[]{750, 301, 769, 419}, new int[]{680, 490, 710, 510},
            new int[]{401, 550, 521, 570}
    };

    // Constructor to initialize the game with the list of stages
    public Game(ArrayList<Stage> stages) {
        this.stages = stages;
    }

    // Main game loop to handle the gameplay logic
    public void play() {
        long startTime;
        long currentTime = 0;
        boolean quit = false;
        StdDraw.setCanvasSize(800, 600);  // Set the canvas size
        StdDraw.setXscale(0, 800);  // Set the X-axis scale
        StdDraw.setYscale(0, 600);  // Set the Y-axis scale
        StdDraw.enableDoubleBuffering();  // Enable double buffering for smoother rendering

        // Loop through stages until the player completes all 5 stages or quits
        while (stageIndex < 5 && !quit) {
            // Create a new player and map for each stage
            Player player = new Player(130, 465);
            Map map = new Map(stages.get(stageIndex), player);
            String clueOrHelp = "Clue:";
            String clueOrHelpText = stages.get(stageIndex).getClue();
            startTime = System.currentTimeMillis();  // Record the start time

            // While the player hasn't reached the exit of the current stage, keep playing
            while (!map.changeStage()) {
                // Check for spike collisions and handle death
                if (map.getStage().getStageNumber() != 4) {
                    for (int[] spike : spikes) {
                        if (Math.abs((spike[0] + spike[2]) / 2.0 - player.getX()) <= (-spike[0] + spike[2]) / 2.0 + 10
                                && Math.abs((spike[1] + spike[3]) / 2.0 - player.getY()) <= (-spike[1] + spike[3]) / 2.0 + 10) {
                            deathNumber++;  // Increment death counter
                            map.restartStage();  // Restart the stage
                            break;  // Exit the loop if player dies
                        }
                    }
                }

                // Handle mouse clicks for different interactions (e.g., reset, help, restart)
                if (StdDraw.isMousePressed()) {
                    double mouseX = StdDraw.mouseX();
                    double mouseY = StdDraw.mouseY();
                    // Check if the restart button is clicked
                    if (mouseX < 590 && mouseX > 510 && mouseY > 70 && mouseY < 100) {
                        map.restartStage();
                        deathNumber++;
                        StdDraw.pause(200);
                    }
                    // Check if the reset game button is clicked
                    if (mouseX < 480 && mouseX > 320 && mouseY > 5 && mouseY < 35) {
                        resetGame = true;
                        stageIndex = 0;
                        resetTime = 0;
                        deathNumber = 0;
                        StdDraw.setPenColor(0, 120, 0);
                        StdDraw.filledRectangle(400, 300, 400, 80);  // Draw reset message box
                        StdDraw.setPenColor(255, 255, 255);
                        Font font = new Font("Arial", Font.BOLD, 50);
                        StdDraw.setFont(font);
                        StdDraw.text(400, 320, "RESETTING THE GAME...");
                        StdDraw.show();
                        StdDraw.pause(2000);  // Pause for a moment to show reset message
                        StdDraw.clear();  // Clear screen after resetting
                        StdDraw.setFont();  // Reset font
                        break;  // Exit loop after reset
                    }
                    // Check if the help button is clicked
                    if (mouseX < 290 && mouseX > 210 && mouseY > 70 && mouseY < 100) {
                        clueOrHelp = "Help:";
                        clueOrHelpText = stages.get(stageIndex).getHelp();
                        StdDraw.pause(100);
                    }
                }

                // Update the screen and show the current game status
                StdDraw.clear();
                currentTime = System.currentTimeMillis() - startTime;  // Calculate elapsed time
                String timeDisplay = String.format("%02d : %02d : %02d", (currentTime + resetTime) / 60000, ((currentTime + resetTime) / 1000) % 60, ((currentTime + resetTime) % 100));
                StdDraw.setPenColor(new Color(56, 93, 172));  // Color for the bottom UI area
                StdDraw.filledRectangle(400, 60, 400, 60);  // Draw the bottom UI area
                StdDraw.setPenColor(StdDraw.WHITE);

                // Draw buttons for Help, Restart, and Reset the Game
                StdDraw.text(250, 85, "Help");
                StdDraw.rectangle(250, 85, 40, 15);
                StdDraw.text(550, 85, "Restart");
                StdDraw.rectangle(550, 85, 40, 15);
                StdDraw.text(400, 20, "RESET THE GAME");
                StdDraw.rectangle(400, 20, 80, 15);
                StdDraw.text(700, 75, "Deaths: " + deathNumber);
                StdDraw.text(700, 50, "Stage: " + (stageIndex + 1));
                StdDraw.text(100, 50, timeDisplay);
                StdDraw.text(100, 75, "Level: 1");
                StdDraw.text(400, 85, clueOrHelp);
                StdDraw.text(400, 55, clueOrHelpText);

                // Handle the player input and move the player accordingly
                map.pressButton();
                handleInput(map);

                // Draw the current stage and the player
                map.draw();
                StdDraw.show();  // Display the updated frame
                StdDraw.pause(25);  // Pause to control the game speed
            }

            // If the player completed the last stage
            if (stageIndex == 4) {
                // Display a message for the player indicating they have completed the game
                while (true) {
                    StdDraw.setPenColor(0, 120, 0);
                    StdDraw.filledRectangle(400, 300, 400, 80);
                    StdDraw.setPenColor(255, 255, 255);
                    Font font = new Font("Arial", Font.BOLD, 30);
                    StdDraw.setFont(font);
                    StdDraw.text(400, 330, "CONGRATULATIONS YOU FINISHED THE LEVEL");
                    StdDraw.text(400, 290, "PRESS 'A' TO PLAY AGAIN");
                    Font fontB = new Font("Arial", Font.PLAIN, 20);
                    StdDraw.setFont(fontB);
                    StdDraw.text(400, 250, String.format("You finished with %d deaths in %02d : %02d : %02d", deathNumber,
                            (currentTime + resetTime) / 60000, ((currentTime + resetTime) / 1000) % 60, ((currentTime + resetTime) % 100)));
                    StdDraw.show();
                    StdDraw.pause(30);
                    StdDraw.clear();
                    StdDraw.setFont();

                    // Listen for 'A' key to play again or 'Q' key to quit
                    if (StdDraw.isKeyPressed(65)) {
                        resetGame = true;
                        stageIndex = 0;
                        resetTime = 0;
                        deathNumber = 0;
                        break;
                    }
                    if (StdDraw.isKeyPressed(81)) {
                        StdDraw.close();
                        quit = true;
                        break;
                    }
                }
            }

            // Handle game reset
            if (resetGame) {
                resetGame = false;
                continue;
            }

            // Handle passing the current stage
            if (stageIndex < 4) {
                resetTime += currentTime;
                StdDraw.setPenColor(0, 120, 0);
                StdDraw.filledRectangle(400, 300, 400, 80);
                StdDraw.setPenColor(255, 255, 255);
                Font font = new Font("Arial", Font.BOLD, 30);
                StdDraw.setFont(font);
                StdDraw.text(400, 320, "You passed the stage");
                StdDraw.text(400, 280, "But is the level over?!");

                // Show the transition message
                StdDraw.show();
                StdDraw.pause(2000);
                StdDraw.clear();
                StdDraw.setFont();
            }

            // Move to the next stage
            stageIndex++;
        }
    }

    // Method to handle keyboard input for player movement (left, right, up, down)
    private void handleInput(Map map) {
        int[] keyCodes = stages.get(stageIndex).getKeyCodes();

        // Check which key is pressed and move the player accordingly
        if (StdDraw.isKeyPressed(keyCodes[0]) && !StdDraw.isKeyPressed(keyCodes[1]) && !StdDraw.isKeyPressed(keyCodes[2])) {//Right
            map.movePlayer('R');
            map.movePlayer('D');
        }
        if (!StdDraw.isKeyPressed(keyCodes[0]) && StdDraw.isKeyPressed(keyCodes[1]) && !StdDraw.isKeyPressed(keyCodes[2])) {//Left
            map.movePlayer('L');
            map.movePlayer('D');
        }
        if (!StdDraw.isKeyPressed(keyCodes[0]) && !StdDraw.isKeyPressed(keyCodes[1]) && StdDraw.isKeyPressed(keyCodes[2])) {//Up
            map.movePlayer('U');
            map.movePlayer('D');
        }
        if (StdDraw.isKeyPressed(keyCodes[0]) && !StdDraw.isKeyPressed(keyCodes[1]) && StdDraw.isKeyPressed(keyCodes[2])) {//Up and right
            map.movePlayer('U');
            map.movePlayer('R');
        }
        if (!StdDraw.isKeyPressed(keyCodes[0]) && StdDraw.isKeyPressed(keyCodes[1]) && StdDraw.isKeyPressed(keyCodes[2])) {//Left and up
            map.movePlayer('L');
            map.movePlayer('U');
        }
        if (StdDraw.isKeyPressed(keyCodes[0]) && StdDraw.isKeyPressed(keyCodes[1]) && !StdDraw.isKeyPressed(keyCodes[2])) {
            map.movePlayer('D');
            map.movePlayer('D');
        }
        if (!StdDraw.isKeyPressed(keyCodes[0]) && !StdDraw.isKeyPressed(keyCodes[1]) && !StdDraw.isKeyPressed(keyCodes[2])) {
            map.movePlayer('D');
            map.movePlayer('D');
        }
        if (StdDraw.isKeyPressed(keyCodes[0]) && StdDraw.isKeyPressed(keyCodes[1]) && StdDraw.isKeyPressed(keyCodes[2])) {//Up
            map.movePlayer('U');
            map.movePlayer('D');
        }
    }

    // Getter methods for game information
    public int getStageIndex() {
        return stageIndex;
    }

    public int getDeathNumber() {
        return deathNumber;
    }

    public Stage getCurrentStage() {
        return stages.get(stageIndex);
    }
}
