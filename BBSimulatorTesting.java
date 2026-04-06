import java.util.*;

public class BBSimulatorTesting {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java BBSimulatorTesting <trace-file>");
            System.exit(1);
        }

        List<BranchInstruction> trace = FileParser.parseBranchTrace(args[0]);
        BranchPredictor[] predictors = new BranchPredictor[] {
            new GShare(15, 12),
            new PerceptronPredictor(9, 24),
            new BiasFreePredictor(9, 24)
        };

        for (BranchInstruction inst : trace) {
            for (BranchPredictor predictor : predictors) {
                boolean pred = predictor.GetPrediction(inst.address);
                predictor.UpdatePredictor(inst.address, inst.taken, pred);
            }
        }

        System.out.println("Processed branches: " + trace.size());
        System.out.println();
        for (BranchPredictor predictor : predictors) {
            System.out.printf("%-12s correct=%d incorrect=%d accuracy=%.2f%%%n",
                predictor.getName(),
                predictor.getTotalCorrectPrediction(),
                predictor.getTotalIncorrectPrediction(),
                predictor.getAccuracy());
        }
    }
}
