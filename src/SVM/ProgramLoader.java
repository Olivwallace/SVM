package SVM;

import Enums.ArgType;
import Enums.OpCode;
import Enums.OpLabel;
import Exceptions.BytecodeSytaxError;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProgramLoader {

    private List<String> bytecode;
    public List<Instruction> instructions;
    public Map<String, Integer> labels;

    public ProgramLoader(List<String> bytecode){
        this.bytecode = bytecode;
        instructions = new ArrayList<>();
        labels = new HashMap<>();
    }

    public void load() throws BytecodeSytaxError {
        for(int lineCount = 0; lineCount < bytecode.size(); lineCount++){

            String line = bytecode.get(lineCount);

            // Remove comentários
            line = line.replaceAll("#.*", "").trim();

            // Obtem argumentos
            String[] args = line.split("\\s+");

            // Se linha vazia continua para próxima
            if(args.length == 0 || args[0].isEmpty()) continue;

            // Captura Labels do tipo: <label>:
            if (args[0].endsWith(":")) {
                loadLabel(args, lineCount, OpLabel.LineLabel);
                continue;
            }

            // Captura Labels do tipo: LABEL <label>
            if(args[0].startsWith("LABEL")) {
                loadLabel(args, lineCount, OpLabel.InstructionLabel);
                continue;
            }

            // Captura Instrução da Linha
            loadInstruction(args, lineCount);
        }

        // Se o último elemento não finalizar operação, por segurança adiciona Halt.
        if(instructions.get(instructions.size() - 1).opCode != OpCode.HALT){
            instructions.add(new Instruction(OpCode.HALT, instructions.size()));
        }
    }

    private void loadLabel(String[] args, Integer lineCount, OpLabel type) throws BytecodeSytaxError {
        if (type == OpLabel.InstructionLabel && args.length != 2)
            throw  new BytecodeSytaxError("Uso incorreto de instrucao \"LABEL\" na linha: " + lineCount);

        String label = (type == OpLabel.InstructionLabel) ? args[1] : args[0].substring(0, (args[0].length() - 1));

        if(label.isEmpty()) throw new BytecodeSytaxError("Label vazio na linha: " + lineCount);
        if(labels.containsKey(label)) throw new BytecodeSytaxError("Label \"" + label + "\" ja declarada na linha: " + lineCount);

        labels.put(label, instructions.size());
    }

    private void loadInstruction(String[] args, Integer lineCount) throws BytecodeSytaxError {
        OpCode opCode;
        OpArgument argument = null;

        // Válida Operador
        try {
            opCode = OpCode.valueOf(args[0]);
        } catch (IllegalArgumentException e) {
            throw  new BytecodeSytaxError("Comando \"" + args[0] + "\" invalido na linha: " + lineCount);
        }

        // Obtem Argumentos
        if(args.length == 2)
            argument = parseArgument(args[1], lineCount);
        else if (args.length > 3)
            throw new BytecodeSytaxError("Muitos argumentos na chamada de \"" + opCode + "\", na linha " + lineCount);


        // Obtem Instrução
        switch (opCode){
            case PUSH:
                if(argument == null || argument.type != ArgType.NUMBER)
                    throw new BytecodeSytaxError("\"PUSH\" requer um valor em sua chamada na linha: " + lineCount);
                instructions.add(new Instruction(opCode, argument, lineCount));
                break;

            case JMP:
            case JZ:
            case JNZ:
            case CALL:
                if(argument == null)
                    throw new BytecodeSytaxError("\"" + opCode + "\" requer 1 argumento em sua chamada na linha: " + lineCount);
                instructions.add(new Instruction(opCode, argument, lineCount));
                break;

            case POP:
            case ADD:
            case SUB:
            case MUL:
            case DIV:
            case MOD:
            case NEG:
            case HALT:
            case EQ:
            case NEQ:
            case LT:
            case GT:
            case LE:
            case GE:
            case RET:
            case PRINT:
            case READ:
                if(argument != null)
                    throw new BytecodeSytaxError("\"" + opCode + "\" nao aceita argumentos em sua chamada na linha: " + lineCount);
                instructions.add( new Instruction(opCode, lineCount));
                break;

            case STORE:
            case LOAD:
                if(argument == null || argument.type != ArgType.IDENTIFIER)
                    throw new BytecodeSytaxError("\"" + opCode + " requer uma indentificador valido em sua chamada na linha: " + lineCount);
                instructions.add(new Instruction(opCode, argument, lineCount));
                break;
        }
    }

    private OpArgument parseArgument(String raw, Integer line) throws BytecodeSytaxError {
        if (raw == null)
            return new OpArgument(ArgType.NONE, null);

        // 1) Número
        try {
            Integer.parseInt(raw);
            return new OpArgument(ArgType.NUMBER, raw);
        } catch (NumberFormatException ignored) {}

        // 2) Identificador (inclui nomes de labels)
        if (raw.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            return new OpArgument(ArgType.IDENTIFIER, raw);
        }

        throw new BytecodeSytaxError("Argumento \"" + raw  + "\" eh invalido, na linha: " + line);
    }

}
