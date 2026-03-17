import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<String> commands;
    private int currentIndex;
    private String currentCommand;

    public Parser(String filePath) throws IOException {
        commands = new ArrayList<>();
        currentIndex = -1;
        currentCommand = null;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = cleanLine(line);
                if (!line.isEmpty()) {
                    commands.add(line);
                }
            }
        }
    }

    private String cleanLine(String line) {
        int commentIndex = line.indexOf("//");
        if (commentIndex != -1) {
            line = line.substring(0, commentIndex);
        }
        line = line.trim();
        line = line.replaceAll("\\s+", "");
        return line;
    }

    public boolean hasMoreCommands() {
        return currentIndex + 1 < commands.size();
    }

    public void advance() {
        if (hasMoreCommands()) {
            currentIndex++;
            currentCommand = commands.get(currentIndex);
        }
    }

    public CommandType commandType() {
        if (currentCommand.startsWith("@")) {
            return CommandType.A_COMMAND;
        } else if (currentCommand.startsWith("(") && currentCommand.endsWith(")")) {
            return CommandType.L_COMMAND;
        } else {
            return CommandType.C_COMMAND;
        }
    }

    public String symbol() {
        if (commandType() == CommandType.A_COMMAND) {
            return currentCommand.substring(1);
        } else if (commandType() == CommandType.L_COMMAND) {
            return currentCommand.substring(1, currentCommand.length() - 1);
        }
        throw new IllegalStateException("symbol() only valid for A_COMMAND or L_COMMAND");
    }

    public String dest() {
        if (commandType() != CommandType.C_COMMAND) {
            throw new IllegalStateException("dest() only valid for C_COMMAND");
        }
        int eqIndex = currentCommand.indexOf('=');
        if (eqIndex == -1) {
            return "null";
        }
        return currentCommand.substring(0, eqIndex);
    }

    public String comp() {
        if (commandType() != CommandType.C_COMMAND) {
            throw new IllegalStateException("comp() only valid for C_COMMAND");
        }

        int eqIndex = currentCommand.indexOf('=');
        int semiIndex = currentCommand.indexOf(';');

        int start = (eqIndex == -1) ? 0 : eqIndex + 1;
        int end = (semiIndex == -1) ? currentCommand.length() : semiIndex;

        return currentCommand.substring(start, end);
    }

    public String jump() {
        if (commandType() != CommandType.C_COMMAND) {
            throw new IllegalStateException("jump() only valid for C_COMMAND");
        }
        int semiIndex = currentCommand.indexOf(';');
        if (semiIndex == -1) {
            return "null";
        }
        return currentCommand.substring(semiIndex + 1);
    }
}
