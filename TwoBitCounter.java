public class TwoBitCounter {
    private int value;

    public TwoBitCounter() {
        this.value = 2; // weakly taken
    }

    public boolean getPredictedResult() {
        return value >= 2;
    }

    public void increment() {
        if (value < 3) value++;
    }

    public void decrement() {
        if (value > 0) value--;
    }

    public int getValue() { return value; }
}
