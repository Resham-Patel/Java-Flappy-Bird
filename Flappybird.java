import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.Timer;
import java.util.*;

public class Flappybird extends JPanel implements ActionListener, KeyListener {
    // Variables should be declared at the class level
    int boardwidth = 360;
    int boardheight = 640;

    // Images
    Image backgro_imag;
    Image bird_img;
    Image bottompipe_img;
    Image toppipe_img;

    // bird
    int birdx = boardwidth / 8;
    int birdy = boardheight / 2;
    int birdwidth = 34;
    int birdheight = 24;

    class Bird {
        int x = birdx;
        int y = birdy;
        int width = birdwidth;
        int height = birdheight;
        Image img;

        Bird(Image img) {
            this.img = img;
        }
    }

    // Pipes
    int pipe_x = boardwidth;
    int pipe_y = 0;
    int pipe_width = 64; // scaaled by 1/6
    int pipe_height = 512;

    class Pipe {
        int x = pipe_x;
        int y = pipe_y;
        int width = pipe_width;
        int height = pipe_height;
        Image img;
        boolean passed = false;

        Pipe(Image img) {
            this.img = img;
        }
    }

    // game logic
    Bird bird;

    Timer gameloop;
    Timer pipetimer;

    int velocity_x = -4; // moves pipes to left speech(simulates bird moving right)
    int velocity_y = 0; // move bird up/down speed
    int gravity = 1;

    ArrayList<Pipe> pipes;
    Random random = new Random();

    boolean gameOver = false;
    double score = 0;

    // Constructor
    Flappybird() {
        setPreferredSize(new Dimension(boardwidth, boardheight));
        setFocusable(true);
        addKeyListener(this);

        // Set up the images
        backgro_imag = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        bird_img = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
        toppipe_img = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
        bottompipe_img = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();

        // bird
        bird = new Bird(bird_img);
        pipes = new ArrayList<Pipe>();

        // pipe timer
        pipetimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                placePipes();
            }
        });
        pipetimer.start();

        // game timer
        gameloop = new Timer(1000 / 60, this); // 1000/60=16.6;
        gameloop.start();
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird");
        Flappybird game = new Flappybird();
        frame.add(game);
        frame.pack();
        game.requestFocus();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public void placePipes() {
        // (0-1) * pipeheight/2->0-256
        int randompipe_y = (int) (pipe_y - pipe_height / 4 - Math.random() * (pipe_height / 2));
        int openingSpace = boardheight / 4;

        Pipe topPipe = new Pipe(toppipe_img);
        topPipe.y = randompipe_y;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottompipe_img);
        bottomPipe.y = topPipe.y + pipe_height + openingSpace;
        pipes.add(bottomPipe);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        g.drawImage(backgro_imag, 0, 0, boardwidth, boardheight, null);
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 32));
        if (gameOver) {
            g.drawString("Game Over: " + String.valueOf((int) score), 10, 35);
        } else {
            g.drawString(String.valueOf((int) score), 10, 35);
        }
    }

    public void move() {
        // bird
        velocity_y += gravity;
        bird.y += velocity_y;
        bird.y = Math.max(bird.y, 0);
        // pipes
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocity_x;

            if (!pipe.passed && bird.x > pipe.x + pipe.width) {
                pipe.passed = true;
                score += 0.5;// 0.5 because there are two pipes top and bottom
            }
            if (collision(bird, pipe)) {
                gameOver = true;
            }
        }
        if (bird.y > boardheight) {
            gameOver = true;
        }
    }

    public boolean collision(Bird a, Pipe b) {
        return a.x < b.x + b.width && // a's top left corner doesnt reach b's top right corner
                a.x + a.width > b.x && // a's top right corner passes b's top left corner
                a.y < b.y + b.height && // a's top left corner doesnt reach b's bottom left corner
                a.y + a.height > b.y; // a's bottom left corner passes b's top left corner
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) {
            pipetimer.stop();
            gameloop.stop();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocity_y = -9;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}