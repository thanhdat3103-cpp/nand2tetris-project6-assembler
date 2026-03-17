import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class Assembler {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java Assembler Prog.asm");
            return;
        }

        String inputFile = args[0];
        String outputFile = inputFile.replaceAll("\\.asm$", ".hack");

        try {
            SymbolTable symbolTable = new SymbolTable();

            firstPass(inputFile, symbolTable);
            secondPass(inputFile, outputFile, symbolTable);

            System.out.println("Done. Output written to: " + outputFile);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void firstPass(String inputFile, SymbolTable symbolTable) throws IOException {
        Parser parser = new Parser(inputFile);
        int romAddress = 0;

        while (parser.hasMoreCommands()) {
            parser.advance();
            CommandType type = parser.commandType();

            if (type == CommandType.L_COMMAND) {
                String label = parser.symbol();
                if (!symbolTable.contains(label)) {
                    symbolTable.addEntry(label, romAddress);
                }
            } else {
                romAddress++;
            }
        }
    }

    private static void secondPass(String inputFile, String outputFile, SymbolTable symbolTable) throws IOException {
        Parser parser = new Parser(inputFile);
        int nextVariableAddress = 16;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            while (parser.hasMoreCommands()) {
                parser.advance();
                CommandType type = parser.commandType();

                if (type == CommandType.A_COMMAND) {
                    String symbol = parser.symbol();
                    int address;

                    if (isNumeric(symbol)) {
                        address = Integer.parseInt(symbol);
                    } else {
                        if (!symbolTable.contains(symbol)) {
                            symbolTable.addEntry(symbol, nextVariableAddress);
                            nextVariableAddress++;
                        }
                        address = symbolTable.getAddress(symbol);
                    }

                    writer.write(to16BitBinary(address));
                    writer.newLine();

                } else if (type == CommandType.C_COMMAND) {
                    String compBits = Code.comp(parser.comp());
                    String destBits = Code.dest(parser.dest());
                    String jumpBits = Code.jump(parser.jump());

                    if (compBits == null || destBits == null || jumpBits == null) {
                        throw new IllegalArgumentException("Invalid C-instruction");
                    }

                    writer.write("111" + compBits + destBits + jumpBits);
                    writer.newLine();
                }
            }
        }
    }

    private static boolean isNumeric(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String to16BitBinary(int value) {
        String binary = Integer.toBinaryString(value);
        return String.format("%16s", binary).replace(' ', '0');
    }
}
