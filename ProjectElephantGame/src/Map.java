public class Map {
    // Stage and Player objects represent the current stage and player in the game
    private Stage stage;
    private Player player;

    // List of obstacles (rectangles defined by [x1, y1, x2, y2] coordinates)
    private int[][] obstacles = {
            new int[]{0, 120, 120, 270}, new int[]{0, 270, 168, 330},
            new int[]{0, 330, 30, 480}, new int[]{0, 480, 180, 600},
            new int[]{180, 570, 680, 600}, new int[]{270, 540, 300, 570},
            new int[]{590, 540, 620, 570}, new int[]{680, 510, 800, 600},
            new int[]{710, 450, 800, 510}, new int[]{740, 420, 800, 450},
            new int[]{770, 300, 800, 420}, new int[]{680, 240, 800, 300},
            new int[]{680, 300, 710, 330}, new int[]{770, 180, 800, 240},
            new int[]{0, 120, 800, 150}, new int[]{560, 150, 800, 180},
            new int[]{530, 180, 590, 210}, new int[]{530, 210, 560, 240},
            new int[]{320, 150, 440, 210}, new int[]{350, 210, 440, 270},
            new int[]{220, 270, 310, 300}, new int[]{360, 360, 480, 390},
            new int[]{530, 310, 590, 340}, new int[]{560, 400, 620, 430}
    };

    // Button and button floor for interaction (x1, y1, x2, y2 coordinates)
    private int[] button = new int[]{400, 390, 470, 410};
    private int[] buttonFloor = new int[]{400, 390, 470, 400};

    // Start and exit pipes, represented as an array of rectangles
    private int[][] startPipe = {new int[]{115, 450, 145, 480}, new int[]{110, 430, 150, 450}};
    private int[][] exitPipe = {new int[]{720, 175, 740, 215}, new int[]{740, 180, 770, 210}};

    // List of spikes (rectangles)
    private int[][] spikes = {
            new int[]{30, 333, 50, 423}, new int[]{121, 150, 207, 170},
            new int[]{441, 150, 557, 170}, new int[]{591, 180, 621, 200},
            new int[]{750, 301, 769, 419}, new int[]{680, 490, 710, 510},
            new int[]{401, 550, 521, 570}
    };

    // Timer area (a rectangular region for timing-based events)
    private int[] timerArea = new int[]{0, 0, 800, 120};

    // Door location (x1, y1, x2, y2 coordinates)
    private int[] door = new int[]{685, 180, 700, 240};

    // Real obstacles, including the door
    private int[][] realObstacles = {
            new int[]{0, 120, 120, 270}, new int[]{0, 270, 168, 330},
            new int[]{0, 330, 30, 480}, new int[]{0, 480, 180, 600},
            new int[]{180, 570, 680, 600}, new int[]{270, 540, 300, 570},
            new int[]{590, 540, 620, 570}, new int[]{680, 510, 800, 600},
            new int[]{710, 450, 800, 510}, new int[]{740, 420, 800, 450},
            new int[]{770, 300, 800, 420}, new int[]{680, 240, 800, 300},
            new int[]{680, 300, 710, 330}, new int[]{770, 180, 800, 240},
            new int[]{0, 120, 800, 150}, new int[]{560, 150, 800, 180},
            new int[]{530, 180, 590, 210}, new int[]{530, 210, 560, 240},
            new int[]{320, 150, 440, 210}, new int[]{350, 210, 440, 270},
            new int[]{220, 270, 310, 300}, new int[]{360, 360, 480, 390},
            new int[]{530, 310, 590, 340}, new int[]{560, 400, 620, 430}, door
    };

    // Button press counter and door open flag
    private int buttonPressNum = 0;
    private boolean isDoorOpen = false;
    private boolean isInArea = false;

    // Constructor to initialize the stage and player objects
    public Map(Stage stage, Player player) {
        this.stage = stage;
        this.player = player;
    }

    // Move the player in the specified direction, checking for collisions
    public void movePlayer(char direction) {
        boolean canMoveDown = true;
        boolean canMoveUp = true;
        boolean canMoveRight = true;
        boolean canMoveLeft = true;
        boolean canJump = false;

        // Check if player can jump, and check for collisions with obstacles
        for (int[] obstacle : realObstacles) {
            // Jumping detection (can jump when player is above obstacle)
            if (player.getY() == obstacle[3] + 10 && player.getX() >= obstacle[0] - 10 && player.getX() <= obstacle[2] + 10) {
                canJump = true;
            }

            // Check collision with obstacles and adjust position accordingly
            if (checkCollision(player.getX(), player.getY() + player.getVelocityY() - 10, obstacle)) {
                if (player.getVelocityY() <= 0) {
                    player.setVelocityY(0);
                    player.setY(10 + obstacle[3]);
                    canMoveDown = false;
                }
            }

            // Check collision in upward direction (for jump)
            if (checkCollision(player.getX(), player.getY() + player.getVelocityY() + 10, obstacle)) {
                if (player.getVelocityY() > 0) {
                    player.setVelocityY(0);
                    player.setY(obstacle[1] - 10);
                    canMoveUp = false;
                }
            }

            // Check collision on the right side
            if (checkCollision(player.getX() + stage.getVelocityX() + 10, player.getY(), obstacle)) {
                if (direction == 'R') {
                    canMoveRight = false;
                    player.setX(obstacle[0] - 10);
                }
            }

            // Check collision on the left side
            if (checkCollision(player.getX() - stage.getVelocityX() - 10, player.getY(), obstacle)) {
                if (direction == 'L') {
                    canMoveLeft = false;
                    player.setX(obstacle[2] + 10);
                }
            }
        }

        // Movement logic for left ('L') and right ('R')
        switch (direction) {
            case 'L': // Move left
                player.setDirection('L');
                if (stage.getStageNumber() == 1) {
                    player.setDirection('R');
                }
                if (canMoveLeft) {
                    player.setX(player.getX() - stage.getVelocityX());
                }
                break;
            case 'R': // Move right
                player.setDirection('R');
                if (stage.getStageNumber() == 1) {
                    player.setDirection('L');
                }
                if (canMoveRight) {
                    player.setX(player.getX() + stage.getVelocityX());
                }
                break;
        }
        // Handle jumping for 'U' direction
        if ((direction == 'U' || stage.getStageNumber() == 2) && canJump) {
            player.setVelocityY(stage.getVelocityY());
        }

        // Apply gravity if the player is not jumping or falling
        if (canMoveDown && canMoveUp) {
            player.setVelocityY(player.getVelocityY() + stage.getGravity());
            player.setY(player.getY() + player.getVelocityY());
        }
    }

    // Collision detection method
    private boolean checkCollision(double nextX, double nextY, int[] obstacle) {
        return nextX <= obstacle[2] && nextX >= obstacle[0] && nextY <= obstacle[3] && nextY >= obstacle[1];
    }

    // Check if the player has reached the exit pipe to change the stage
    public boolean changeStage() {
        return exitPipe[0][0] < player.getX() - 10 && exitPipe[0][2] > player.getX() && exitPipe[0][1] < player.getY() && exitPipe[0][3] > player.getY();
    }

    // Method to press the button and open the door
    public void pressButton() {
        if (player.getX() >= button[0] && player.getX() <= button[2] &&
                player.getY() >= button[1] && player.getY() <= button[3]) {
            if (stage.getStageNumber() != 3) {
                isDoorOpen = true;
            }
            if (stage.getStageNumber() == 3) {
                if (buttonPressNum >= 5) {
                    isDoorOpen = true;
                }
            }

            // Increment the button press counter if the player is in the area
            if (!isInArea) {
                isInArea = true;
                buttonPressNum++;
            }
        } else {
            // Reset the flag if the player leaves the area
            isInArea = false;
        }

        // Adjust door position if open
        if (isDoorOpen && door[3] != 180) {
            door[1] -= 2;
            door[3] -= 2;
        }
    }

    // Restart the stage, resetting player and door
    public void restartStage() {
        player.setX(130);
        player.setY(465);
        isDoorOpen = false;
        door[0] = 685;
        door[1] = 180;
        door[2] = 700;
        door[3] = 240;
        buttonPressNum = 0;
    }

    // Getters for stage and player objects
    public Stage getStage() {
        return stage;
    }

    public Player getPlayer() {
        return player;
    }

    // Method to draw the stage, obstacles, and player
    public void draw() {
        StdDraw.setPenColor(0, 110, 0);
        StdDraw.filledRectangle((door[0] + door[2]) / 2.0, (door[1] + door[3]) / 2.0, (-door[0] + door[2]) / 2.0, (-door[1] + door[3]) / 2.0);
        StdDraw.setPenColor(stage.getColor());

        // Draw obstacles
        for (int[] obstacle : obstacles) {
            StdDraw.filledRectangle((obstacle[0] + obstacle[2]) / 2.0, (obstacle[1] + obstacle[3]) / 2.0, (-obstacle[0] + obstacle[2]) / 2.0, (-obstacle[1] + obstacle[3]) / 2.0);
        }

        // Draw spikes
        StdDraw.picture((spikes[0][0]+spikes[0][2])/2.0,(spikes[0][1]+spikes[0][3])/2.0,"misc/Spikes.png",(-spikes[0][1]+spikes[0][3]),(-spikes[0][0]+spikes[0][2]),90);
        StdDraw.picture((spikes[1][0]+spikes[1][2])/2.0,(spikes[1][1]+spikes[1][3])/2.0,"misc/Spikes.png",(-spikes[1][0]+spikes[1][2]),(-spikes[1][1]+spikes[1][3]),180);
        StdDraw.picture((spikes[2][0]+spikes[2][2])/2.0,(spikes[2][1]+spikes[2][3])/2.0,"misc/Spikes.png",(-spikes[2][0]+spikes[2][2]),(-spikes[2][1]+spikes[2][3]),180);
        StdDraw.picture((spikes[3][0]+spikes[3][2])/2.0,(spikes[3][1]+spikes[3][3])/2.0,"misc/Spikes.png",(-spikes[3][0]+spikes[3][2]),(-spikes[3][1]+spikes[3][3]),180);
        StdDraw.picture((spikes[4][0]+spikes[4][2])/2.0,(spikes[4][1]+spikes[4][3])/2.0,"misc/Spikes.png",(-spikes[4][1]+spikes[4][3]),(-spikes[4][0]+spikes[4][2]),270);
        StdDraw.picture((spikes[5][0]+spikes[5][2])/2.0,(spikes[5][1]+spikes[5][3])/2.0,"misc/Spikes.png",(-spikes[5][0]+spikes[5][2]),(-spikes[5][1]+spikes[5][3]),0);
        StdDraw.picture((spikes[6][0]+spikes[6][2])/2.0,(spikes[6][1]+spikes[6][3])/2.0,"misc/Spikes.png",(-spikes[6][0]+spikes[6][2]),(-spikes[6][1]+spikes[6][3]),0);

        // Draw button and button floor
        StdDraw.setPenColor(230, 0, 0);
        if (!(player.getX() >= button[0] && player.getX() <= button[2] &&
                player.getY() >= button[1] && player.getY() <= button[3])) {
            StdDraw.filledRectangle((button[0] + button[2]) / 2.0, (button[1] + button[3]) / 2.0, (-button[0] + button[2]) / 2.0, (-button[1] + button[3]) / 2.0);
        }

        StdDraw.setPenColor(32, 32, 32);
        StdDraw.filledRectangle((buttonFloor[0] + buttonFloor[2]) / 2.0, (buttonFloor[1] + buttonFloor[3]) / 2.0, (-buttonFloor[0] + buttonFloor[2]) / 2.0, (-buttonFloor[1] + buttonFloor[3]) / 2.0);

        // Draw player
        player.draw();

        // Draw start and exit pipes
        StdDraw.setPenColor(255, 195, 0);
        for (int[] pipe : startPipe) {
            StdDraw.filledRectangle((pipe[0] + pipe[2]) / 2.0, (pipe[1] + pipe[3]) / 2.0, (-pipe[0] + pipe[2]) / 2.0, (-pipe[1] + pipe[3]) / 2.0);
        }
        for (int[] pipe : exitPipe) {
            StdDraw.filledRectangle((pipe[0] + pipe[2]) / 2.0, (pipe[1] + pipe[3]) / 2.0, (-pipe[0] + pipe[2]) / 2.0, (-pipe[1] + pipe[3]) / 2.0);
        }
    }
}
