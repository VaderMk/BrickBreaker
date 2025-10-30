import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Gameplay extends JPanel implements KeyListener, ActionListener {
    private static final int FRAME_WIDTH = 692;
    private static final int FRAME_HEIGHT = 592;
    private static final int BORDER_THICKNESS = 3;
    private static final int PADDLE_START_X = 310;
    private static final int PADDLE_Y = 550;
    private static final int PADDLE_WIDTH = 100;
    private static final int PADDLE_HEIGHT = 8;
    private static final int BALL_START_X = 120;
    private static final int BALL_START_Y = 350;
    private static final int BALL_DIAMETER = 20;
    private static final int BALL_START_DIR_X = -1;
    private static final int BALL_START_DIR_Y = -2;
    private static final int INITIAL_DELAY = 8;
    private static final int INITIAL_BRICK_ROWS = 4;
    private static final int INITIAL_BRICK_COLS = 12;
    private static final int FONT_SIZE_SCORE = 25;
    private static final int FONT_SIZE_MSG = 30;
    private static final int FONT_SIZE_RESTART = 20;
    private static final int SCORE_X = 590;
    private static final int SCORE_Y = 30;
    private static final int MSG_X = 260;
    private static final int MSG_Y = 300;
    private static final int RESTART_MSG_X = 230;
    private static final int RESTART_MSG_Y = 350;
    private static final int GAME_OVER_MSG_X = 190;
    private static final int PLAYER_MIN_X = 10;
    private static final int PLAYER_MAX_X = 600;
    private static final int PLAYER_MOVE = 20;
    private static final int BALL_MAX_Y = 570;
    private static final int BALL_MAX_X = 670;
    private static final int BRICK_HIT_SCORE = 5;

    private boolean play = false;
    private int score = 0;
    private int totalBricks = INITIAL_BRICK_ROWS * INITIAL_BRICK_COLS;
    private Timer timer;
    private final int delay = INITIAL_DELAY;
    private int playerX = PADDLE_START_X;
    private int ballposX = BALL_START_X;
    private int ballposY = BALL_START_Y;
    private int ballXdir = BALL_START_DIR_X;
    private int ballYdir = BALL_START_DIR_Y;
    private MapGenerator map;

    public Gameplay() {
        map = new MapGenerator(INITIAL_BRICK_ROWS, INITIAL_BRICK_COLS);
        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        timer = new Timer(delay, this);
        timer.start();
    }

    public void paint(Graphics g) {
        // background
        g.setColor(Color.black);
        g.fillRect(1, 1, FRAME_WIDTH, FRAME_HEIGHT);

        // drawing map
        map.draw((Graphics2D) g);

        // borders
        g.setColor(Color.yellow);
        g.fillRect(0, 0, BORDER_THICKNESS, FRAME_HEIGHT);
        g.fillRect(0, 0, FRAME_WIDTH, BORDER_THICKNESS);
        g.fillRect(FRAME_WIDTH - 1, 0, BORDER_THICKNESS, FRAME_HEIGHT);

        // the scores
        g.setColor(Color.white);
        g.setFont(new Font("serif", Font.BOLD, FONT_SIZE_SCORE));
        g.drawString("" + score, SCORE_X, SCORE_Y);

        // the paddle
        g.setColor(Color.green);
        g.fillRect(playerX, PADDLE_Y, PADDLE_WIDTH, PADDLE_HEIGHT);

        // the ball
        g.setColor(Color.yellow);
        g.fillOval(ballposX, ballposY, BALL_DIAMETER, BALL_DIAMETER);

        // when you won the game
        if (totalBricks <= 0) {
            play = false;
            ballXdir = 0;
            ballYdir = 0;
            g.setColor(Color.RED);
            g.setFont(new Font("serif", Font.BOLD, FONT_SIZE_MSG));
            g.drawString("You Won", MSG_X, MSG_Y);

            g.setColor(Color.RED);
            g.setFont(new Font("serif", Font.BOLD, FONT_SIZE_RESTART));
            g.drawString("Press (Enter) to Restart", RESTART_MSG_X, RESTART_MSG_Y);
        }

        // when you lose the game
        if (ballposY > BALL_MAX_Y) {
            play = false;
            ballXdir = 0;
            ballYdir = 0;
            g.setColor(Color.RED);
            g.setFont(new Font("serif", Font.BOLD, FONT_SIZE_MSG));
            g.drawString("Game Over, Scores: " + score, GAME_OVER_MSG_X, MSG_Y);

            g.setColor(Color.RED);
            g.setFont(new Font("serif", Font.BOLD, FONT_SIZE_RESTART));
            g.drawString("Press (Enter) to Restart", RESTART_MSG_X, RESTART_MSG_Y);
        }
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            if (playerX >= PLAYER_MAX_X) {
                playerX = PLAYER_MAX_X;
            } else {
                moveRight();
            }
        }

        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            if (playerX < PLAYER_MIN_X) {
                playerX = PLAYER_MIN_X;
            } else {
                moveLeft();
            }
        }
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!play) {
                play = true;
                ballposX = BALL_START_X;
                ballposY = BALL_START_Y;
                ballXdir = BALL_START_DIR_X;
                ballYdir = BALL_START_DIR_Y;
                playerX = PADDLE_START_X;
                score = 0;
                totalBricks = INITIAL_BRICK_ROWS * INITIAL_BRICK_COLS;
                map = new MapGenerator(INITIAL_BRICK_ROWS, INITIAL_BRICK_COLS);

                repaint();
            }
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void moveRight() {
        play = true;
        playerX += PLAYER_MOVE;
    }

    public void moveLeft() {
        play = true;
        playerX -= PLAYER_MOVE;
    }

    public void actionPerformed(ActionEvent e) {
        timer.start();
        if (play) {
            Rectangle ballRect = new Rectangle(ballposX, ballposY, BALL_DIAMETER, BALL_DIAMETER);
            Rectangle paddleRect = new Rectangle(playerX, PADDLE_Y, PADDLE_WIDTH, PADDLE_HEIGHT);

            if (ballRect.intersects(paddleRect)) {
                ballYdir = -ballYdir;
                if (ballposX < playerX + PADDLE_WIDTH / 3) {
                    ballXdir = -2;
                } else if (ballposX > playerX + PADDLE_WIDTH * 2 / 3) {
                    ballXdir = 2;
                } else {
                    ballXdir = 0;
                }
            }

            // check map collision with the ball
            A:
            for (int i = 0; i < map.map.length; i++) {
                for (int j = 0; j < map.map[0].length; j++) {
                    if (map.map[i][j] > 0) {
                        int brickX = j * map.brickWidth + 80;
                        int brickY = i * map.brickHeight + 50;
                        int brickWidth = map.brickWidth;
                        int brickHeight = map.brickHeight;

                        Rectangle rect = new Rectangle(brickX, brickY, brickWidth, brickHeight);
                        Rectangle ballRect = new Rectangle(ballposX, ballposY, BALL_DIAMETER, BALL_DIAMETER);
                        Rectangle brickRect = rect;

                        if (ballRect.intersects(brickRect)) {
                            map.setBrickValue(0, i, j);
                            score += BRICK_HIT_SCORE;
                            totalBricks--;

                            // when ball hit right or left of brick
                            if (ballposX + BALL_DIAMETER - 1 <= brickRect.x || ballposX + 1 >= brickRect.x + brickRect.width) {
                                ballXdir = -ballXdir;
                            }
                            // when ball hits top or bottom of brick
                            else {
                                ballYdir = -ballYdir;
                            }

                            break A;
                        }
                    }
                }
            }

            ballposX += ballXdir;
            ballposY += ballYdir;

            if (ballposX < 0) {
                ballXdir = -ballXdir;
            }
            if (ballposY < 0) {
                ballYdir = -ballYdir;
            }
            if (ballposX > BALL_MAX_X) {
                ballXdir = -ballXdir;
            }

            repaint();
        }
    }
}
