package Lion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * GUI-based Fibonacci sequence generator using Dynamic Programming
 */
public class FibonacciDynamicProgramming extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField inputField;
    private JButton generateButton;
    private JTextArea resultArea;
    private JLabel statusLabel;

    public FibonacciDynamicProgramming() {
        setTitle("Fibonacci Sequence (Dynamic Programming)");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top Panel - Input
        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Enter number of terms:"));
        inputField = new JTextField(10);
        inputPanel.add(inputField);

        generateButton = new JButton("Generate");
        inputPanel.add(generateButton);

        add(inputPanel, BorderLayout.NORTH);

        // Center Panel - Output
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel - Status
        JPanel statusPanel = new JPanel();
        statusLabel = new JLabel("Enter a positive integer and press Generate.");
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);

        // Button Action
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateFibonacci();
            }
        });
    }

    private void generateFibonacci() {
        String inputText = inputField.getText().trim();
        resultArea.setText("");

        try {
            int n = Integer.parseInt(inputText);
            if (n <= 0) {
                statusLabel.setText("Please enter a positive integer.");
                return;
            }

            long[] fib = new long[n];
            if (n >= 1) fib[0] = 0;
            if (n >= 2) fib[1] = 1;

            for (int i = 2; i < n; i++) {
                fib[i] = fib[i - 1] + fib[i - 2]; // DP approach
            }

            StringBuilder result = new StringBuilder("Fibonacci Sequence:\n");
            for (int i = 0; i < n; i++) {
                result.append("F(").append(i).append(") = ").append(fib[i]).append("\n");
            }

            resultArea.setText(result.toString());
            statusLabel.setText("Successfully generated " + n + " terms.");
        } catch (NumberFormatException ex) {
            statusLabel.setText("Invalid input. Please enter a valid number.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FibonacciDynamicProgramming frame = new FibonacciDynamicProgramming();
            frame.setVisible(true);
        });
    }
}
