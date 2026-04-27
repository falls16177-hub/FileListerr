package com.example.recursivelister;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;

public class RecursiveListerFrame extends JFrame {
    private final JTextArea outputArea = new JTextArea();
    private final JButton startButton = new JButton("Start");
    private final JButton quitButton = new JButton("Quit");
    private final JLabel titleLabel = new JLabel("Recursive File Lister", SwingConstants.CENTER);

    private SwingWorker<Void, String> worker;

    public RecursiveListerFrame() {
        super("Recursive Lister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);

        initUi();
        wireActions();
    }

    private void initUi() {
        setLayout(new BorderLayout(10, 10));

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 20f));
        titleLabel.setBorder(new EmptyBorder(10, 10, 0, 10));
        add(titleLabel, BorderLayout.NORTH);

        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(new EmptyBorder(0, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBorder(new EmptyBorder(0, 10, 10, 10));
        bottom.add(startButton);
        bottom.add(quitButton);
        add(bottom, BorderLayout.SOUTH);
    }

    private void wireActions() {
        startButton.addActionListener(this::onStart);
        quitButton.addActionListener(e -> System.exit(0));
    }

    private void onStart(ActionEvent e) {
        if (worker != null && !worker.isDone()) {
            return; // already running
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Choose a directory to list");
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File dir = chooser.getSelectedFile();
        outputArea.setText("");
        appendLine("Selected directory: " + dir.getAbsolutePath());
        appendLine("Listing files... this may take a while for large folders.\n");

        startButton.setEnabled(false);

        long startTime = System.currentTimeMillis();

        worker = new SwingWorker<>() {
            private long fileCount = 0;
            private long dirCount = 0;

            @Override
            protected Void doInBackground() {
                listRecursive(dir, 0);
                return null;
            }

            private void listRecursive(File current, int depth) {
                if (isCancelled()) return;

                if (current == null) return;
                if (!current.exists()) {
                    publish(indent(depth) + "[Missing] " + current.getName());
                    return;
                }

                if (current.isFile()) {
                    fileCount++;
                    publish(indent(depth) + current.getName());
                    return;
                }

                // Directory
                dirCount++;
                publish(indent(depth) + "[Dir] " + current.getName());

                File[] children = current.listFiles();
                if (children == null) {
                    publish(indent(depth + 1) + "<Unable to list contents>" );
                    return;
                }

                // Sort by name for stable output
                java.util.Arrays.sort(children, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));

                for (File child : children) {
                    listRecursive(child, depth + 1);
                    if (isCancelled()) return;
                }
            }

            private String indent(int depth) {
                if (depth <= 0) return "";
                StringBuilder sb = new StringBuilder(depth * 2);
                for (int i = 0; i < depth; i++) sb.append("  ");
                return sb.toString();
            }

            @Override
            protected void process(List<String> chunks) {
                for (String line : chunks) {
                    appendLine(line);
                }
            }

            @Override
            protected void done() {
                long elapsed = System.currentTimeMillis() - startTime;
                appendLine(String.format("\nDone. Directories: %d, Files: %d, Elapsed: %.2f seconds",
                        dirCount, fileCount, elapsed / 1000.0));
                startButton.setEnabled(true);
            }
        };

        worker.execute();
    }

    private void appendLine(String text) {
        outputArea.append(text + System.lineSeparator());
        // Auto-scroll to bottom
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }
}
