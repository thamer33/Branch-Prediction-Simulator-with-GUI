import java.util.HashMap;
import java.util.Map;

public class BiasFreePredictor extends PerceptronPredictor {
    private final Map<Long, BST> bst = new HashMap<>();

    public BiasFreePredictor(int tableBits, int historyLength) {
        super(tableBits, historyLength);
    }

    private BST nextState(BST oldState, boolean actual) {
        switch (oldState) {
            case NOT_FOUND:
                return actual ? BST.TAKEN : BST.NOT_TAKEN;
            case TAKEN:
                return actual ? BST.TAKEN : BST.BIAS_FREE;
            case NOT_TAKEN:
                return actual ? BST.BIAS_FREE : BST.NOT_TAKEN;
            case BIAS_FREE:
            default:
                return BST.BIAS_FREE;
        }
    }

    @Override
    public boolean GetPrediction(long branchAddress) {
        BST state = bst.getOrDefault(branchAddress, BST.NOT_FOUND);
        if (state == BST.TAKEN) {
            lastPrediction = true;
            lastHashedIndex = -1;
            return true;
        }
        if (state == BST.NOT_TAKEN) {
            lastPrediction = false;
            lastHashedIndex = -1;
            return false;
        }
        return super.GetPrediction(branchAddress);
    }

    @Override
    public void UpdatePredictor(long branchAddress, boolean actualDirection, boolean predictedDirection) {
        BST oldState = bst.getOrDefault(branchAddress, BST.NOT_FOUND);
        totalPredictions++;
        if (predictedDirection == actualDirection) totalCorrectPrediction++;
        else totalIncorrectPrediction++;

        if (oldState == BST.BIAS_FREE) {
            int idx = getIndex(branchAddress);
            int y = computeY(idx);
            if (shouldTrain(actualDirection, predictedDirection, y)) {
                int t = actualDirection ? 1 : -1;
                weights[idx][0] += t;
                for (int i = 0; i < historyLength; i++) {
                    weights[idx][i + 1] += t * history[i];
                }
            }
            lastHashedIndex = idx;
        } else {
            lastHashedIndex = -1;
        }

        bst.put(branchAddress, nextState(oldState, actualDirection));
        shiftHistory(actualDirection);
    }

    @Override
    public String getName() { return "BiasFree"; }
}
