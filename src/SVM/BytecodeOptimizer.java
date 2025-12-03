package SVM;

import Enums.ArgType;
import Enums.OpCode;
import Exceptions.BytecodeSytaxError;
import Exceptions.OptimizationException;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

public class BytecodeOptimizer {

    List<Instruction> instructions;
    Map<String, Integer> labels;

    public BytecodeOptimizer(List<Instruction> instructions, Map<String, Integer> labels){
        this.instructions = instructions;
        this.labels = labels;
    }

    public OptimizationResult optimaze() throws OptimizationException {
        constantFolding();
        return new OptimizationResult(instructions,labels);
    }

    private void constantFolding() throws OptimizationException  {
        // Fronteiras de Segurança
        Set<Integer> jumpTargets = new HashSet<>(labels.values());
        Set<OpCode> terminators = new HashSet<OpCode>() {{
            add(OpCode.JMP); add(OpCode.JZ); add(OpCode.JNZ);
            add(OpCode.CALL); add(OpCode.RET); add(OpCode.HALT);
            add(OpCode.STORE); add(OpCode.LOAD);
        }};

        // Operadores Binários
        Set<OpCode> binaryOps = new HashSet<OpCode>() {{
            add(OpCode.ADD); add(OpCode.SUB); add(OpCode.MUL); add(OpCode.DIV); add(OpCode.MOD);
            add(OpCode.EQ); add(OpCode.NEQ); add(OpCode.LT); add(OpCode.GT); add(OpCode.LE); add(OpCode.GE);
        }};

        // Itera até instructions.size() - 2 para garantir o padrão (a, b, c)
        for (int i = 0; i < instructions.size() - 2; i++) {
            Instruction a = instructions.get(i);
            Instruction b = instructions.get(i + 1);
            Instruction c = instructions.get(i + 2);

            // Verifica se alguma das instruções é um terminador (quebra de fluxo ou memória)
            if (terminators.contains(a.opCode) || terminators.contains(b.opCode) || terminators.contains(c.opCode)) {
                continue;
            }

            // Se 'b' ou 'c' (as instruções a serem REMOVIDAS) forem alvos de salto, pule.
            if (jumpTargets.contains(i + 1) || jumpTargets.contains(i + 2)) {
                continue;
            }

            // Verifica se é PUSH <Número>, PUSH <Número>, Operação Binária
            if (a.opCode == OpCode.PUSH && a.opArgument.type == ArgType.NUMBER &&
                    b.opCode == OpCode.PUSH && b.opArgument.type == ArgType.NUMBER &&
                    binaryOps.contains(c.opCode)) {

                int v1 = Integer.parseInt(a.opArgument.raw);
                int v2 = Integer.parseInt(b.opArgument.raw);

                // Calcula o resultado da operação
                Integer result;
                switch (c.opCode) {
                    case ADD: result = ConstantEvaluator.add(v1, v2); break;
                    case SUB: result = ConstantEvaluator.sub(v1, v2); break;
                    case MUL: result = ConstantEvaluator.mul(v1, v2); break;
                    case DIV:
                        if (v2 == 0) throw new OptimizationException("Divisao por zero.");
                        result = ConstantEvaluator.div(v1, v2);
                        break;
                    case MOD:
                        if (v2 == 0) throw new OptimizationException("Mod por zero.");
                        result = ConstantEvaluator.mod(v1, v2);
                        break;
                    case EQ:  result = ConstantEvaluator.eq(v1, v2); break;
                    case NEQ: result = ConstantEvaluator.neq(v1, v2); break;
                    case LT:  result = ConstantEvaluator.lt(v1, v2); break;
                    case GT:  result = ConstantEvaluator.gt(v1, v2); break;
                    case LE:  result = ConstantEvaluator.le(v1, v2); break;
                    case GE:  result = ConstantEvaluator.ge(v1, v2); break;
                    default: continue;
                }

                // Substitui a primeira instrução (a) por PUSH Resultado
                instructions.set(i, new Instruction(
                        OpCode.PUSH,
                        new OpArgument(ArgType.NUMBER, String.valueOf(result)),
                        a.sourceLine
                ));

                // Remove as duas instruções seguintes (b e c)
                instructions.remove(i + 1); // Remove b
                instructions.remove(i + 1); // Remove c (que moveu para a posição i+1)

                for (Map.Entry<String, Integer> entry : labels.entrySet()) {
                    int oldIndex = entry.getValue();

                    // Se o label aponta para um índice maior que o ponto de remoção (i + 1),
                    // ele foi deslocado em 2 posições para cima.
                    if (oldIndex > i) {
                        entry.setValue(oldIndex - 2);
                    }
                }

                // Recalcula o Set de alvos de salto, pois os índices mudaram.
                jumpTargets = new HashSet<>(labels.values());

                // Ajusta o contador para reavaliar a nova instrução 'a'
                i--;
            }
        }
    }


}


