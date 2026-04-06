import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class mainWindow extends JFrame {
    private final JTextField tracePathField = new JTextField();
    private final JLabel currentBranchLabel = new JLabel("No trace loaded");
    private final JLabel progressLabel = new JLabel("0 / 0");

    private final PredictorView gshareView;
    private final PredictorView perceptronView;
    private final PredictorView biasFreeView;

    private List<BranchInstruction> instructions;
    private int currentIndex = 0;

    private GShare gshare;
    private PerceptronPredictor perceptron;
    private BiasFreePredictor biasFree;

    public mainWindow() {
        super("Branch Prediction Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);

        resetPredictors();

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        root.add(buildTopPanel(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        gshareView = new PredictorView("GShare");
        perceptronView = new PredictorView("Perceptron");
        biasFreeView = new PredictorView("Bias-Free");

        tabs.addTab("GShare", gshareView);
        tabs.addTab("Perceptron", perceptronView);
        tabs.addTab("Bias-Free", biasFreeView);

        root.add(tabs, BorderLayout.CENTER);
        refreshViews(null);
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel filePanel = new JPanel(new BorderLayout(5, 5));
        tracePathField.setEditable(false);
        JButton browseButton = new JButton("Browse Trace");
        browseButton.addActionListener(e -> browseTrace());
        filePanel.add(tracePathField, BorderLayout.CENTER);
        filePanel.add(browseButton, BorderLayout.EAST);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton restartButton = new JButton("Restart Simulation");
        JButton stepButton = new JButton("Single Step");
        JButton runAllButton = new JButton("Run All");

        restartButton.addActionListener(e -> restartSimulation());
        stepButton.addActionListener(e -> singleStep());
        runAllButton.addActionListener(e -> runAll());

        controlPanel.add(restartButton);
        controlPanel.add(stepButton);
        controlPanel.add(runAllButton);
        controlPanel.add(new JLabel("Current branch:"));
        controlPanel.add(currentBranchLabel);
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(new JLabel("Progress:"));
        controlPanel.add(progressLabel);

        panel.add(filePanel, BorderLayout.NORTH);
        panel.add(controlPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void browseTrace() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                instructions = FileParser.parseBranchTrace(file.getAbsolutePath());
                tracePathField.setText(file.getAbsolutePath());
                currentIndex = 0;
                resetPredictors();
                refreshViews(null);
                if (instructions == null || instructions.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "The selected file contains no valid branch entries.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to load trace: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetPredictors() {
        gshare = new GShare(10, 8);
        perceptron = new PerceptronPredictor(10, 16);
        biasFree = new BiasFreePredictor(10, 16);
    }

    private void restartSimulation() {
        currentIndex = 0;
        resetPredictors();
        refreshViews(null);
    }

    private void singleStep() {
        if (instructions == null || instructions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load a trace file first.");
            return;
        }
        if (currentIndex >= instructions.size()) {
            JOptionPane.showMessageDialog(this, "Simulation already reached the end of the trace.");
            return;
        }

        BranchInstruction inst = instructions.get(currentIndex);
        stepPredictor(gshare, inst);
        stepPredictor(perceptron, inst);
        stepPredictor(biasFree, inst);
        currentIndex++;
        refreshViews(inst);
    }

    private void runAll() {
        if (instructions == null || instructions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load a trace file first.");
            return;
        }
        while (currentIndex < instructions.size()) {
            BranchInstruction inst = instructions.get(currentIndex);
            stepPredictor(gshare, inst);
            stepPredictor(perceptron, inst);
            stepPredictor(biasFree, inst);
            currentIndex++;
        }
        BranchInstruction last = instructions.get(instructions.size() - 1);
        refreshViews(last);
    }

    private void stepPredictor(BranchPredictor predictor, BranchInstruction inst) {
        boolean prediction = predictor.GetPrediction(inst.address);
        predictor.UpdatePredictor(inst.address, inst.taken, prediction);
    }

    private void refreshViews(BranchInstruction current) {
        String branchText = current == null ? "-" : String.format("0x%X -> %s", current.address, current.taken ? "T" : "N");
        currentBranchLabel.setText(branchText);
        int total = instructions == null ? 0 : instructions.size();
        progressLabel.setText(currentIndex + " / " + total);

        gshareView.updateFrom(gshare, current, currentIndex, total);
        perceptronView.updateFrom(perceptron, current, currentIndex, total);
        biasFreeView.updateFrom(biasFree, current, currentIndex, total);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new mainWindow().setVisible(true));
    }

    static class PredictorView extends JPanel {
        private final JLabel nameValue = new JLabel();
        private final JLabel lastPredictionValue = new JLabel();
        private final JLabel lastIndexValue = new JLabel();
        private final JLabel totalValue = new JLabel();
        private final JLabel correctValue = new JLabel();
        private final JLabel incorrectValue = new JLabel();
        private final JLabel accuracyValue = new JLabel();
        private final JLabel currentBranchValue = new JLabel();
        private final JProgressBar accuracyBar = new JProgressBar(0, 100);
        private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Metric", "Value"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        PredictorView(String title) {
            super(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(10, 10, 10, 10));

            JPanel summary = new JPanel(new GridLayout(0, 2, 8, 8));
            summary.add(new JLabel("Predictor")); summary.add(nameValue);
            summary.add(new JLabel("Current branch")); summary.add(currentBranchValue);
            summary.add(new JLabel("Last prediction")); summary.add(lastPredictionValue);
            summary.add(new JLabel("Last hashed index")); summary.add(lastIndexValue);
            summary.add(new JLabel("Total predictions")); summary.add(totalValue);
            summary.add(new JLabel("Correct")); summary.add(correctValue);
            summary.add(new JLabel("Incorrect")); summary.add(incorrectValue);
            summary.add(new JLabel("Accuracy")); summary.add(accuracyValue);

            accuracyBar.setStringPainted(true);

            JTable table = new JTable(tableModel);
            table.setFillsViewportHeight(true);
            JScrollPane scrollPane = new JScrollPane(table);

            JPanel north = new JPanel(new BorderLayout(10, 10));
            north.add(new JLabel(title), BorderLayout.NORTH);
            north.add(summary, BorderLayout.CENTER);
            north.add(accuracyBar, BorderLayout.SOUTH);

            add(north, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
        }

        void updateFrom(BranchPredictor predictor, BranchInstruction current, int currentIndex, int total) {
            nameValue.setText(predictor.getName());
            currentBranchValue.setText(current == null ? "-" : String.format("0x%X -> %s", current.address, current.taken ? "T" : "N"));
            lastPredictionValue.setText(predictor.getTotalPredictions() == 0 ? "-" : (predictor.getLastPrediction() ? "Taken" : "Not Taken"));
            lastIndexValue.setText(String.valueOf(predictor.getLastHashedIndex()));
            totalValue.setText(String.valueOf(predictor.getTotalPredictions()));
            correctValue.setText(String.valueOf(predictor.getTotalCorrectPrediction()));
            incorrectValue.setText(String.valueOf(predictor.getTotalIncorrectPrediction()));
            accuracyValue.setText(String.format("%.2f%%", predictor.getAccuracy()));
            accuracyBar.setValue((int)Math.round(predictor.getAccuracy()));
            accuracyBar.setString(String.format("%.2f%%", predictor.getAccuracy()));

            tableModel.setRowCount(0);
            tableModel.addRow(new Object[]{"Simulation progress", currentIndex + " / " + total});
            tableModel.addRow(new Object[]{"Predictor type", predictor.getClass().getSimpleName()});
            tableModel.addRow(new Object[]{"Last branch prediction", predictor.getTotalPredictions() == 0 ? "-" : (predictor.getLastPrediction() ? "Taken" : "Not Taken")});
            tableModel.addRow(new Object[]{"Last table index", predictor.getLastHashedIndex()});
            tableModel.addRow(new Object[]{"Total predictions", predictor.getTotalPredictions()});
            tableModel.addRow(new Object[]{"Correct predictions", predictor.getTotalCorrectPrediction()});
            tableModel.addRow(new Object[]{"Incorrect predictions", predictor.getTotalIncorrectPrediction()});
            tableModel.addRow(new Object[]{"Accuracy", String.format("%.2f%%", predictor.getAccuracy())});
        }
    }
}
