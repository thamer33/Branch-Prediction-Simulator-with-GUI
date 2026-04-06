public class GShare extends BranchPredictor {
    private final TwoBitCounter[] patternHistoryTable;
    private final int historyBits;
    private final int bitMask;
    private int branchHistoryRegister = 0;

    public GShare(int tableBits, int historyBits) {
        int size = 1 << tableBits;
        this.patternHistoryTable = new TwoBitCounter[size];
        for (int i = 0; i < size; i++) patternHistoryTable[i] = new TwoBitCounter();
        this.historyBits = historyBits;
        this.bitMask = size - 1;
    }

    private int calculateIndex(long branchAddress, int bhr) {
        int pcIndex = (int)(branchAddress & bitMask);
        int historyMask = (1 << historyBits) - 1;
        int mixed = (pcIndex & ~historyMask) | ((pcIndex ^ bhr) & historyMask);
        return mixed & bitMask;
    }

    @Override
    public boolean GetPrediction(long branchAddress) {
        int index = calculateIndex(branchAddress, branchHistoryRegister);
        lastHashedIndex = index;
        lastPrediction = patternHistoryTable[index].getPredictedResult();
        return lastPrediction;
    }

    @Override
    public void UpdatePredictor(long PC, boolean actualDirection, boolean predictedDirection) {
        int index = calculateIndex(PC, branchHistoryRegister);
        lastHashedIndex = index;
        totalPredictions++;
        if (predictedDirection == actualDirection) totalCorrectPrediction++;
        else totalIncorrectPrediction++;

        if (actualDirection) patternHistoryTable[index].increment();
        else patternHistoryTable[index].decrement();

        int historyMask = (1 << historyBits) - 1;
        branchHistoryRegister = ((branchHistoryRegister << 1) | (actualDirection ? 1 : 0)) & historyMask;
    }

    @Override
    public String getName() { return "GShare"; }
}
