package Lion;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.locks.*;
import java.util.Random;

public class DiningPhilosophersMonitor extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final int THINKING = 0;
    private static final int HUNGRY = 1;
    private static final int EATING = 2;

    private final int numPhilosophers = 5;
    private final String[] philosophers = {"NTR", "Prabhas", "Mahesh", "Balakrishna", "Arjun"};
    private final int[] state = new int[numPhilosophers];
    private final Condition[] conditions = new Condition[numPhilosophers];
    private final Lock lock = new ReentrantLock();

    private JLabel[] statusLabels = new JLabel[numPhilosophers];
    private JButton startButton, stopButton;
    private JSlider speedSlider;

    private PhilosopherThread[] threads = new PhilosopherThread[numPhilosophers];
    private volatile boolean running = false;

    private JPanel canvas;

    public DiningPhilosophersMonitor() {
        setTitle("Dining Philosophers (Monitor)");
        setSize(1000, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Initialize conditions
        for (int i = 0; i < numPhilosophers; i++) {
            conditions[i] = lock.newCondition();
            state[i] = THINKING;
        }

        // Canvas panel for drawing philosophers around a circle
        canvas = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawTable(g);
            }
        };
        canvas.setPreferredSize(new Dimension(600, 400));
        add(canvas, BorderLayout.CENTER);

        // Status panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new GridLayout(numPhilosophers, 1));
        for (int i = 0; i < numPhilosophers; i++) {
            statusLabels[i] = new JLabel(philosophers[i] + ": Thinking");
            statusLabels[i].setForeground(Color.ORANGE.darker());
            statusPanel.add(statusLabels[i]);
        }
        add(statusPanel, BorderLayout.EAST);

        // Controls panel
        JPanel controlsPanel = new JPanel();

        startButton = new JButton("Start");
        stopButton = new JButton("Stop");
        stopButton.setEnabled(false);

        controlsPanel.add(startButton);
        controlsPanel.add(stopButton);

        controlsPanel.add(new JLabel("Speed:"));
        speedSlider = new JSlider(10, 2000, 1000);
        speedSlider.setMajorTickSpacing(500);
        speedSlider.setPaintTicks(true);
        controlsPanel.add(speedSlider);

        add(controlsPanel, BorderLayout.SOUTH);

        // Button actions
        startButton.addActionListener(e -> startSimulation());
        stopButton.addActionListener(e -> stopSimulation());
    }

    private void drawTable(Graphics g) {
        int centerX = canvas.getWidth() / 2;
        int centerY = canvas.getHeight() / 2;
        int radius = 150;

        for (int i = 0; i < numPhilosophers; i++) {
            double angle = 2 * Math.PI * i / numPhilosophers;
            int x = centerX + (int)(radius * Math.cos(angle));
            int y = centerY + (int)(radius * Math.sin(angle));

            // Choose color based on state
            Color color;
            switch(state[i]) {
                case THINKING: color = Color.ORANGE; break;
                case HUNGRY: color = Color.RED; break;
                case EATING: color = Color.BLUE; break;
                default: color = Color.GRAY;
            }

            g.setColor(color);
            g.fillOval(x - 30, y - 30, 60, 60);
            g.setColor(Color.BLACK);
            g.drawOval(x - 30, y - 30, 60, 60);
            g.drawString(Integer.toString(i + 1), x - 5, y + 5);
        }
    }

    private int left(int i) {
        return (i + numPhilosophers - 1) % numPhilosophers;
    }

    private int right(int i) {
        return (i + 1) % numPhilosophers;
    }

    private void test(int i) {
        if (state[i] == HUNGRY &&
            state[left(i)] != EATING &&
            state[right(i)] != EATING) {
            state[i] = EATING;
            conditions[i].signal();
        }
    }

    private void takeForks(int i) throws InterruptedException {
        lock.lock();
        try {
            state[i] = HUNGRY;
            updateStatus(i);
            test(i);
            while (state[i] != EATING) {
                conditions[i].await();
            }
        } finally {
            lock.unlock();
        }
    }

    private void putForks(int i) {
        lock.lock();
        try {
            state[i] = THINKING;
            updateStatus(i);
            test(left(i));
            test(right(i));
        } finally {
            lock.unlock();
        }
    }

    private void updateStatus(int i) {
        SwingUtilities.invokeLater(() -> {
            String statusText;
            Color color;
            switch (state[i]) {
                case THINKING:
                    statusText = "Thinking";
                    color = Color.ORANGE.darker();
                    break;
                case HUNGRY:
                    statusText = "Hungry";
                    color = Color.RED;
                    break;
                case EATING:
                    statusText = "Eating";
                    color = Color.BLUE;
                    break;
                default:
                    statusText = "Unknown";
                    color = Color.BLACK;
            }
            statusLabels[i].setText(philosophers[i] + ": " + statusText);
            statusLabels[i].setForeground(color);
            canvas.repaint();
        });
    }

    private void startSimulation() {
        running = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);

        for (int i = 0; i < numPhilosophers; i++) {
            threads[i] = new PhilosopherThread(i);
            threads[i].start();
        }
    }

    private void stopSimulation() {
        running = false;
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
    }

    private class PhilosopherThread extends Thread {
        private final int id;
        private final Random rand = new Random();

        PhilosopherThread(int id) {
            this.id = id;
        }

        public void run() {
            try {
                while (running) {
                    // Thinking
                    state[id] = THINKING;
                    updateStatus(id);
                    Thread.sleep(rand.nextInt(1000) + 1000);

                    // Hungry and try to eat
                    takeForks(id);

                    // Eating
                    updateStatus(id);
                    Thread.sleep(rand.nextInt(1000) + 1000);

                    // Done eating
                    putForks(id);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DiningPhilosophersMonitor frame = new DiningPhilosophersMonitor();
            frame.setVisible(true);
        });
    }
}
