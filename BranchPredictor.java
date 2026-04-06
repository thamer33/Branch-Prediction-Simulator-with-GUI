public abstract class BranchPredictor {
    protected long totalPredictions = 0;
    protected long totalCorrectPrediction = 0;
    protected long totalIncorrectPrediction = 0;
    protected boolean lastPrediction = false;
    protected int lastHashedIndex = -1;

    public abstract boolean GetPrediction(long branchAddress);
    public abstract void UpdatePredictor(long branchAddress, boolean actualDirection, boolean predictedDirection);
    public abstract String getName();

    public double getAccuracy() {
        return totalPredictions == 0 ? 0.0 : (100.0 * totalCorrectPrediction / totalPredictions);
    }

    public long getTotalPredictions() { return totalPredictions; }
    public long getTotalCorrectPrediction() { return totalCorrectPrediction; }
    public long getTotalIncorrectPrediction() { return totalIncorrectPrediction; }
    public boolean getLastPrediction() { return lastPrediction; }
    public int getLastHashedIndex() { return lastHashedIndex; }
}
