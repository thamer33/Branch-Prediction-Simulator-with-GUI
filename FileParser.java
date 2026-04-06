import java.io.*;
import java.util.*;

public class FileParser {
    public static java.util.List<BranchInstruction> parseBranchTrace(String fileName) throws IOException {
        List<BranchInstruction> instructions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < 2) continue;
                long address = Long.parseUnsignedLong(parts[0], 16);
                boolean taken = parts[1].equalsIgnoreCase("t") || parts[1].equalsIgnoreCase("T");
                instructions.add(new BranchInstruction(address, taken));
            }
        }
        return instructions;
    }
}
