import java.awt.*;
import java.util.Arrays;
import java.util.Random;

public class DxBallGameModified {
    // ---------------------------
    // Canvas and Color Setup
    // ---------------------------
    // Define canvas dimensions for the game window
    final static double xScale = 800.0, yScale = 400.0;
    // Define an array of colors used for bricks
    final static Color[] colors = {
            new Color(75, 0, 130),   // Dark Violet
            new Color(106, 13, 173), // Deep Violet
            new Color(138, 43, 226), // Bright Violet
            new Color(179, 138, 197), // Soft Violet
            new Color(209, 163, 218), // Pastel Violet
            new Color(230, 204, 255), // Light Lavender
            new Color(0, 128, 128),   // Teal
            new Color(211, 211, 211)  // Light Gray
    };

    // ---------------------------
    // Game Components: Ball
    // ---------------------------
    final static double[] ballRadius = {3};           // Radius of the ball
    final static double ballVelocity = 8;         // Initial speed (magnitude) of the ball
    final static Color ballColor = new Color (48, 213, 200); // Color of the ball (turquoise)
    final static double[] initialBallPos = {400, 10+ballRadius[0]}; // Initial ball position {x, y}

    // ---------------------------
    // Game Components: Paddle
    // ---------------------------
    final static double[] paddlePos = {400, 5};     // Initial paddle center position
    final static double[] paddleHalfwidth = {60};       // Half of paddle's width
    final static double paddleHalfheight = 5;       // Half of paddle's height
    final static double paddleSpeed = 20;           // Speed at which paddle moves
    final static Color paddleColor = new Color(0,0,0); // Paddle color (gray)

    // ---------------------------
    // Game Components: Bricks
    // ---------------------------
    final static double brickHalfwidth = 50;       // Half of brick's width
    final static double brickHalfheight = 10;      // Half of brick's height
    // Boolean array to track if a brick is still present (true if brick exists)
    final static boolean[] isThereBrick = new boolean[44];

    // 2D array containing the center coordinates of each brick in the format {x, y}
    final static double[][] brickCoordinates = new double[][]{
            // Row 1 (6 bricks, y = 320)
            {100, 320}, {220, 320}, {340, 320}, {460, 320}, {580, 320}, {700, 320},
            // Row 2 (5 bricks, y = 290)
            {160, 290}, {280, 290}, {400, 290}, {520, 290}, {640, 290},
            // Row 3 (6 bricks, y = 260)
            {100, 260}, {220, 260}, {340, 260}, {460, 260}, {580, 260}, {700, 260},
            // Row 4 (5 bricks, y = 230)
            {160, 230}, {280, 230}, {400, 230}, {520, 230}, {640, 230},
            // Row 5 (6 bricks, y = 200)
            {100, 200}, {220, 200}, {340, 200}, {460, 200}, {580, 200}, {700, 200},
            // Row 6 (5 bricks, y = 170)
            {160, 170}, {280, 170}, {400, 170}, {520, 170}, {640, 170},
            // Row 7 (6 bricks, y = 140)
            {100, 140}, {220, 140}, {340, 140}, {460, 140}, {580, 140}, {700, 140},
            // Row 8 (5 bricks, y = 110)
            {160, 110}, {280, 110}, {400, 110}, {520, 110}, {640, 110}};

    // Colors assigned to each brick, using the colors array defined above
    final static Color[] brickColors = new Color[] {
            colors[6], colors[1], colors[2], colors[3],
            colors[2], colors[7], colors[3], colors[6], colors[4], colors[5],
            colors[5], colors[0], colors[1], colors[5], colors[2], colors[3], colors[6], colors[4],
            colors[1], colors[3], colors[2], colors[4], colors[0], colors[7], colors[2], colors[1],
            colors[7], colors[0], colors[6], colors[1], colors[2], colors[3], colors[0], colors[5],
            colors[1], colors[4], colors[0], colors[5], colors[1], colors[2],
            colors[3], colors[2], colors[7], colors[0]
    };
    // ---------------------------
    // Game State Variables
    // ---------------------------
    final static double[] score = {0};            // Score counter (using array for mutable double)
    final static boolean[] gameOver = {false};     // Game over flag
    final static double[] angle = {0};             // Launching angle for the ball
    final static double dt = 0.3;                   // Time per frame (delta time)
    final static boolean[] victory = {false};      // Victory flag

    // ---------------------------
    // Function: updatePaddlePos
    // ---------------------------
    // Updates the paddle's horizontal position based on arrow key input.
    private static double[] updatePaddlePos(double[] pos) {
        // Move paddle right if right arrow is pressed and within canvas boundary
        if (StdDraw.isKeyPressed(39) && pos[0] < xScale - paddleHalfwidth[0]) {
            pos[0] += dt * paddleSpeed; // Increase x-coordinate
        }
        // Move paddle left if left arrow is pressed and within canvas boundary
        if (StdDraw.isKeyPressed(37) && pos[0] > paddleHalfwidth[0]) {
            pos[0] -= dt * paddleSpeed; // Decrease x-coordinate
        }
        return pos;
    }

    // ---------------------------
    // Function: launchingDirection
    // ---------------------------
    // Allows the user to set the ball's launching angle using arrow keys
    // and launches the ball when spacebar is pressed.
    private static double[] launchingDirection(double oldVelocity) {
        boolean gameStart = false;
        double radians = Math.toRadians(angle[0]);

        // Loop until spacebar is pressed to start the game
        while (!gameStart) {
            // Clear the canvas for redrawing
            StdDraw.clear(StdDraw.WHITE);
            // Draw the paddle at its current position
            StdDraw.setPenColor(paddleColor);
            StdDraw.filledRectangle(paddlePos[0], paddlePos[1], paddleHalfwidth[0], paddleHalfheight);
            // Draw the ball at its initial position
            StdDraw.setPenColor(ballColor);
            StdDraw.filledCircle(initialBallPos[0], initialBallPos[1], ballRadius[0]);

            // Display the current launch angle
            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.text(50, 380, "Angle: " + angle[0]);

            // Draw all bricks on the screen
            for (int a = 0; a < brickCoordinates.length; a++) {
                StdDraw.setPenColor(brickColors[a]);
                StdDraw.filledRectangle(brickCoordinates[a][0], brickCoordinates[a][1], brickHalfwidth, brickHalfheight);
            }
            // Calculate and draw a line showing the launch direction
            radians = Math.toRadians(angle[0]);
            double launchX = initialBallPos[0] + 50 * Math.cos(radians);
            double launchY = initialBallPos[1] + 50 * Math.sin(radians);
            StdDraw.setPenColor(Color.RED);
            StdDraw.line(initialBallPos[0], initialBallPos[1], launchX, launchY);

            // Adjust angle using left arrow (increase angle) if within bounds
            if (StdDraw.isKeyPressed(37) && 178 >= angle[0] && angle[0] >= 0) {
                angle[0] += 2;
            }
            // Adjust angle using right arrow (decrease angle) if within bounds
            if (StdDraw.isKeyPressed(39) && 180 >= angle[0] && angle[0] >= 2) {
                angle[0] -= 2;
            }
            // Set gameStart to true when spacebar is pressed to launch the ball
            if (StdDraw.isKeyPressed(32)) {
                gameStart = true;
            }
            StdDraw.show();
            StdDraw.pause(40);
        }
        // Update ball velocity based on the chosen angle
        double[] newVelocity = {oldVelocity * Math.cos(radians), oldVelocity * Math.sin(radians)};
        return newVelocity;
    }

    // ---------------------------
    // Function: updateVelocities
    // ---------------------------
    // Updates the ball's velocity when collisions occur (walls, bricks, paddle).
    private static double[] updateVelocities(double[] pos, double[] vel, double radius) {
        // Check collision with left/right walls:
        // If the ball's next x-position is outside the canvas boundaries (taking radius into account)
        if ((Math.abs(pos[0] + vel[0]) >= 800.0 - radius) || (Math.abs(pos[0] + vel[0]) <= radius)) {
            vel[0] = -vel[0]; // Reverse x-component of velocity
        }
        // Check collision with top wall:
        if ((Math.abs(pos[1] + vel[1]) >= 400.0 - radius)) {
            vel[1] = -vel[1]; // Reverse y-component of velocity
        }
        // Check if the ball falls below the bottom of the canvas:
        if ((pos[1]) <= 0) {
            gameOver[0] = true;
            StdDraw.setPenColor(StdDraw.BLACK);
            Font gameOverFont = new Font("Times new Roman", Font.BOLD, 40);
            Font scoreFont = new Font("Courier New", Font.BOLD, 25);
            StdDraw.setFont(scoreFont);
            StdDraw.text(400, 100, "Score: " + score[0]);
            StdDraw.setFont(gameOverFont);
            StdDraw.text(400, 130, "GAME OVER !");
        }

        // Determine the movement direction and speed components for the ball
        double xDirection = vel[0] / Math.abs(vel[0]);
        double yDirection = vel[1] / Math.abs(vel[1]);
        double speedX = Math.abs(vel[0]);
        double speedY = Math.abs(vel[1]);
        double distanceX;
        double distanceY;

        // ---------------------------
        // Collision Detection with Bricks
        // ---------------------------
        for (int i = 0; i < brickCoordinates.length; i++) {
            // Calculate the coordinates for the four corners of the current brick
            double[][] corners = {
                    {brickCoordinates[i][0] - brickHalfwidth, brickCoordinates[i][1] - brickHalfheight}, // Bottom-left
                    {brickCoordinates[i][0] + brickHalfwidth, brickCoordinates[i][1] - brickHalfheight}, // Bottom-right
                    {brickCoordinates[i][0] - brickHalfwidth, brickCoordinates[i][1] + brickHalfheight}, // Top-left
                    {brickCoordinates[i][0] + brickHalfwidth, brickCoordinates[i][1] + brickHalfheight}  // Top-right
            };

            boolean collisionHappened = false;
            // Check collision for each corner of the brick
            for (double[] corner : corners) {
                double cornerX = corner[0];
                double cornerY = corner[1];

                // Calculate the vector from the brick's corner to the ball's center
                double compX = pos[0] - cornerX;
                double compY = pos[1] - cornerY;
                double length = Math.sqrt(compX * compX + compY * compY);

                // If the ball is close enough to the corner (considering ball's radius) and the brick exists
                if (length <= radius && isThereBrick[i]) {
                    // Normalize the vector (nx, ny)
                    double nx =compX/ length;
                    double ny =compY/ length;

                    // Reflect the velocity vector using the normalized vector
                    double dotProduct = vel[0] * nx + vel[1] * ny;
                    double[] oldVel = {vel[0], vel[1]};
                    vel[0] -= 2 * dotProduct * nx;
                    vel[1] -= 2 * dotProduct * ny;

                    // Mark the brick as removed
                    isThereBrick[i] = false;
                    // Check for any other brick sharing the same corner
                    for (int j = 0; j < brickCoordinates.length; j++) {
                        if (isThereBrick[j]) {
                            double[][] sameCorners = {
                                    {brickCoordinates[j][0] - brickHalfwidth, brickCoordinates[j][1] - brickHalfheight},
                                    {brickCoordinates[j][0] + brickHalfwidth, brickCoordinates[j][1] - brickHalfheight},
                                    {brickCoordinates[j][0] - brickHalfwidth, brickCoordinates[j][1] + brickHalfheight},
                                    {brickCoordinates[j][0] + brickHalfwidth, brickCoordinates[j][1] + brickHalfheight}
                            };
                            // If another brick has a corner matching the collision point, adjust velocity accordingly
                            for (double[] sameCorner : sameCorners) {
                                if (Arrays.equals(sameCorner, corner)) {
                                    if (brickCoordinates[j][0] - brickCoordinates[i][0] == 0) {
                                        score[0] += 10;//Add the score of the second brick
                                        vel[0] = -oldVel[0];
                                        vel[1] = oldVel[1];
                                    } else {
                                        score[0] += 10;//Add the score of the second brick
                                        vel[0] = oldVel[0];
                                        vel[1] = -oldVel[1];
                                    }
                                    // Remove the second brick as well
                                    isThereBrick[j] = false;
                                    break;
                                }
                            }
                        }
                    }
                    // Increase score for the collision and break out of the corner loop
                    score[0] += 10;
                    collisionHappened = true;
                    break;
                }
            }
            // If a collision was detected with a brick corner, no further collision tests are needed for this brick
            if (collisionHappened) break;

            // Check for collision on the brick's face
            if ((pos[0] + ballRadius[0] * xDirection >= brickCoordinates[i][0] - brickHalfwidth)
                    && (pos[0] + ballRadius[0] * xDirection <= brickCoordinates[i][0] + brickHalfwidth)) {
                if ((pos[1] + ballRadius[0] * yDirection >= brickCoordinates[i][1] - brickHalfheight)
                        && (pos[1] + ballRadius[0] * yDirection <= brickCoordinates[i][1] + brickHalfheight)
                        && isThereBrick[i]) {
                    // Calculate the horizontal and vertical distances to determine collision side
                    distanceX = Math.min(Math.abs(pos[0] - brickCoordinates[i][0] - brickHalfwidth),
                            Math.abs(pos[0] - brickCoordinates[i][0] + brickHalfwidth)) - ballRadius[0];
                    distanceY = Math.min(Math.abs(pos[1] - brickCoordinates[i][1] - brickHalfheight),
                            Math.abs(pos[1] - brickCoordinates[i][1] + brickHalfheight)) - ballRadius[0];

                    // Reverse velocity component based on which side was hit
                    if (distanceX / speedX > distanceY / speedY) {
                        vel[1] = -vel[1];
                    } else if (distanceX / speedX < distanceY / speedY) {
                        vel[0] = -vel[0];
                    }
                    // Increase score and remove the brick
                    score[0] += 10;
                    isThereBrick[i] = false;
                }
            }
        }

        // ---------------------------
        // Collision Detection with Paddle
        // ---------------------------
        // Define the top-left and top-right corners of the paddle
        double[][] paddleCorners = {
                {paddlePos[0] - paddleHalfwidth[0], paddlePos[1] + paddleHalfheight}, // Top-left
                {paddlePos[0] + paddleHalfwidth[0], paddlePos[1] + paddleHalfheight}  // Top-right
        };
        boolean collisionHappened = false;
        // Check if the ball collides with either paddle corner
        for (double[] corner : paddleCorners) {
            double cornerX = corner[0];
            double cornerY = corner[1];
            // Calculate the vector from the paddle's corner to the ball
            double compX = pos[0] - cornerX;
            double compY = pos[1] - cornerY;
            double length = Math.sqrt(compX * compX + compY * compY);
            // If collision is detected (within ball radius plus a buffer)
            if (length <= radius ) {
                double nx =compX/ length; // Normalize the vector
                double ny = compY/length;

                // Reflect the ball's velocity based on the collision normal
                double dotProduct = vel[0] * nx + vel[1] * ny;
                vel[0] -= 2 * dotProduct * nx;
                vel[1] -= 2 * dotProduct * ny;

                Random random= new Random();
                int randomBallRadius=random.nextInt(17)+2;//If the ball contacts with the paddle ball radius changes and gets a value between 2-19
                pos[1]=randomBallRadius+10;//10 is paddle width
                ballRadius[0]=randomBallRadius;
                Random rand= new Random();
                int randomPaddleHalfwidth=rand.nextInt(60)+3;//If the ball contacts with the paddle, paddle width changes and gets a value between 3-63
                if(-randomPaddleHalfwidth+paddlePos[0]<=0){//To avoid paddle sides to exceed canvas boundaries
                    paddlePos[0]=randomPaddleHalfwidth;
                }
                if(randomPaddleHalfwidth+paddlePos[0]>=800){
                  paddlePos[0]=800-randomPaddleHalfwidth;
                }
                paddleHalfwidth[0]=randomPaddleHalfwidth;
                collisionHappened = true;
            }
        }
        // If a corner collision with the paddle happened, return updated velocity
        if (collisionHappened) return vel;
        // Otherwise, check if the ball hits the paddle's top edge
        if (paddlePos[0] - paddleHalfwidth[0] < pos[0] && pos[0] < paddlePos[0] + paddleHalfwidth[0]
                && pos[1] < ballRadius[0] + paddlePos[1] + paddleHalfheight) {
            //Same code as paddle corner coll
            Random random= new Random();
            int randomBallRadius=random.nextInt(17)+2;//If the ball contacts with the paddle ball radius changes and gets a value between 2-19
            pos[1]=randomBallRadius+10;//10 is paddle width
            ballRadius[0]=randomBallRadius;
            Random rand= new Random();
            int randomPaddleHalfwidth=rand.nextInt(60)+3;//If the ball contacts with the paddle, paddle width changes and gets a value between 3-63
            if(-randomPaddleHalfwidth+paddlePos[0]<=0){//To avoid paddle sides to exceed canvas boundaries
                paddlePos[0]=randomPaddleHalfwidth;
            }
            if(randomPaddleHalfwidth+paddlePos[0]>=800){
                paddlePos[0]=800-randomPaddleHalfwidth;
            }
            paddleHalfwidth[0]=randomPaddleHalfwidth;
            vel[1] = -vel[1]; // Reverse the y-velocity component
        }
        return vel;
    }

    // Main Game Loop
    public static void main(String[] args) {
        // Enable double buffering for smoother animation
        StdDraw.enableDoubleBuffering();
        StdDraw.setCanvasSize(800, 400);
        StdDraw.setXscale(0.0, xScale);
        StdDraw.setYscale(0.0, yScale);
        // Initialize all bricks as present
        Arrays.fill(isThereBrick, true);
        // Set the initial ball position and launch its velocity based on chosen angle
        double[] ball_positions = initialBallPos;
        double[] ball_velocities = launchingDirection(ballVelocity);
        boolean gameBegin = true;

        // Main game loop: runs until game over or victory condition
        while (!gameOver[0] && !victory[0]) {
            // Clear the background for the new frame
            StdDraw.clear(StdDraw.WHITE);
            StdDraw.setPenColor(StdDraw.BLACK);
            // Display current score at top-right of canvas
            StdDraw.text(750, 380, "Score: " + score[0]);

            // Check for victory condition (score equals 440)
            if (score[0] == 440) {
                StdDraw.setPenColor(StdDraw.BLACK);
                Font victoryFont = new Font("Times new Roman", Font.BOLD, 40);
                Font scoreFont = new Font("Courier New", Font.BOLD, 22);
                StdDraw.setFont(scoreFont);
                StdDraw.text(400, 100, "Score:" + score[0]);
                StdDraw.setFont(victoryFont);
                StdDraw.text(400, 150, "VICTORY!");
                //Draw ball
                StdDraw.setPenColor(ballColor);
                StdDraw.filledCircle(ball_positions[0], ball_positions[1], ballRadius[0]);
                // Draw Paddle
                StdDraw.setPenColor(paddleColor);
                StdDraw.filledRectangle(paddlePos[0], paddlePos[1], paddleHalfwidth[0], paddleHalfheight);

                StdDraw.show();
                // Set victory flag to true in order to stop the game loop
                victory[0] = true;
            }
            // Draw Paddle
            StdDraw.setPenColor(paddleColor);
            // Update paddle position based on user input and draw it
            StdDraw.filledRectangle(updatePaddlePos(paddlePos)[0], paddlePos[1], paddleHalfwidth[0], paddleHalfheight);
            // Draw Bricks
            for (int i = 0; i < brickCoordinates.length; i++) {
                // Draw only if the brick still exists
                if (isThereBrick[i]) {
                    StdDraw.setPenColor(brickColors[i]);
                    StdDraw.filledRectangle(brickCoordinates[i][0], brickCoordinates[i][1], brickHalfwidth, brickHalfheight);
                }
            }

            // Draw Ball and Update Position/Velocity
            StdDraw.setPenColor(ballColor);
            StdDraw.filledCircle(ball_positions[0], ball_positions[1], ballRadius[0]);
            // Update ball velocity based on collisions
            ball_velocities = updateVelocities(ball_positions, ball_velocities, ballRadius[0]);
            // Update ball position based on its velocity and the time delta
            ball_positions[0] = ball_positions[0] + dt * ball_velocities[0];
            ball_positions[1] = ball_positions[1] + dt * ball_velocities[1];
            // Pause/Resume Feature
            // Check if spacebar is pressed to pause the game
            if (StdDraw.isKeyPressed(32)) {
                boolean paused = true;
                while (paused) {
                    StdDraw.setPenColor(StdDraw.BLACK);
                    StdDraw.text(40, 380, "PAUSED");
                    StdDraw.show();
                    // First pause after the game starts
                    if (gameBegin) {
                        gameBegin = false;
                        StdDraw.pause(100);
                        break;
                    }
                    StdDraw.pause(200);
                    // Exit pause if spacebar is pressed again
                    if (StdDraw.isKeyPressed(32)) {
                        StdDraw.pause(200);
                        break;
                    }
                }
            }
            // Show the current frame and pause briefly before next frame update
            StdDraw.show();
            StdDraw.pause(15);
        }
    }
}
