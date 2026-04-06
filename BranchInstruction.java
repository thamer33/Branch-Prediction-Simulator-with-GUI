public class BranchInstruction {
    public final long address;
    public final boolean taken;

    public BranchInstruction(long address, boolean taken) {
        this.address = address;
        this.taken = taken;
    }
}
