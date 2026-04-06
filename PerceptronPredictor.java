public class PerceptronPredictor extends BranchPredictor {
    protected final int historyLength;
    protected final int tableSize;
    protected final int[][] weights;
    protected final int[] history;
    protected final int threshold;

    public PerceptronPredictor(int tableBits, int historyLength) {
        this.historyLength = historyLength;
        this.tableSize = 1 << tableBits;
        this.weights = new int[tableSize][historyLength + 1];
        this.history = new int[historyLength];
        this.threshold = (int)Math.floor(1.93 * historyLength + 14);
    }

    protected int getIndex(long address) {
        return (int)(address % tableSize);
    }

    protected int computeY(int idx) {
        int y = weights[idx][0];
        for (int i = 0; i < historyLength; i++) {
            y += weights[idx][i + 1] * history[i];
        }
        return y;
    }

    protected void shiftHistory(boolean taken) {
        for (int i = historyLength - 1; i > 0; i--) history[i] = history[i - 1];
        history[0] = taken ? 1 : -1;
    }

    @Override
    public boolean GetPrediction(long branchAddress) {
        int idx = getIndex(branchAddress);
        lastHashedIndex = idx;
        int y = computeY(idx);
        lastPrediction = y >= 0;
        return lastPrediction;
    }

    protected boolean shouldTrain(boolean actualDirection, boolean predictedDirection, int y) {
        return predictedDirection != actualDirection || Math.abs(y) <= threshold;
    }

    @Override
    public void UpdatePredictor(long branchAddress, boolean actualDirection, boolean predictedDirection) {
        int idx = getIndex(branchAddress);
        int y = computeY(idx);
        totalPredictions++;
        if (predictedDirection == actualDirection) totalCorrectPrediction++;
        else totalIncorrectPrediction++;

        if (shouldTrain(actualDirection, predictedDirection, y)) {
            int t = actualDirection ? 1 : -1;
            weights[idx][0] += t;
            for (int i = 0; i < historyLength; i++) {
                weights[idx][i + 1] += t * history[i];
            }
        }
        shiftHistory(actualDirection);
    }

    @Override
    public String getName() { return "Perceptron"; }
}
