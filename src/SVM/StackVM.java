package SVM;

import java.util.*;

import Enums.ArgType;
import Enums.JumpType;
import Enums.OpCode;
import Exceptions.StackVMException;
import IO.IO;
import Interfaces.*;

public class StackVM {

    List<Instruction> instructions;
    Map<String, Integer> labels;
    Map<String, Integer> memory;
    Deque<Integer> stack;

    Integer pc;
    boolean isRunning;

    boolean trace = false;

    public void toggleTrace(){
        this.trace = !this.trace;
    }

    public StackVM(List<Instruction> instructions, Map<String, Integer> labels){
        this.instructions = instructions;
        this.labels = labels;
        this.memory = new HashMap<>();
        this.stack = new ArrayDeque<>();
        this.pc = 0;
        this.isRunning = false;
    }

    public void run() throws StackVMException {
        isRunning = true;
        int lastInstruction = -1;

        while (isRunning) {

            if (pc < 0 || pc >= instructions.size()) {

                int offendingLine = -1;

                if (lastInstruction >= 0 && lastInstruction < instructions.size()) {
                    offendingLine = instructions.get(lastInstruction).sourceLine;
                }

                throw new StackVMException("Acesso ilegal a memoria causado pela instrucao na linha: " + offendingLine);
            }

            Instruction inst = instructions.get(pc);

            if (trace) System.out.println("Linha: " + inst.sourceLine + " | PC = " + pc + " -> " + inst.toString());

            lastInstruction = pc;

            pc++;

            execute(inst);
        }
    }


    private void execute(Instruction inst) throws StackVMException {
        OpCode op = inst.opCode;
        OpArgument arg = inst.opArgument;

        switch (op) {
            // ------------ PUSH <número>
            case PUSH: executePushSourceOp(() -> Integer.parseInt(arg.raw)); break;

            // ------------ POP
            case POP: executePopStackOp((value) -> {}, op); break;

            // ------------ Aritmética (via executeBinaryOp)
            case ADD: executeBinaryOp(ConstantEvaluator::add, op); break;
            case SUB: executeBinaryOp(ConstantEvaluator::sub, op); break;
            case MUL: executeBinaryOp(ConstantEvaluator::mul, op); break;

            case DIV:
                executeBinaryOp((a, b) -> {
                    if (b == 0)
                        throw new StackVMException("Divisao por zero na linha: " +  inst.sourceLine);
                    return ConstantEvaluator.div(a,b);
                }, op);
                break;

            case MOD: executeBinaryOp((a, b) -> {
                if (b == 0)
                    throw new StackVMException("Aplicando mod por zero na linha: " + inst.sourceLine);
                return ConstantEvaluator.mod(a, b);
            }, op); break;

            // ------------ Boolean
            case NEG: executeUnaryOp(ConstantEvaluator::neg, op); break;
            case EQ:  executeBinaryOp(ConstantEvaluator::eq, op); break;
            case NEQ: executeBinaryOp(ConstantEvaluator::neq, op); break;
            case LT:  executeBinaryOp(ConstantEvaluator::lt, op); break;
            case GT:  executeBinaryOp(ConstantEvaluator::gt, op); break;
            case LE:  executeBinaryOp(ConstantEvaluator::le, op); break;
            case GE:  executeBinaryOp(ConstantEvaluator::ge, op); break;

            // ------------ Memória
            case STORE: executePopStackOp((value) -> memory.put(arg.raw, value), op); break;

            case LOAD: executePushSourceOp(() -> {
                if (!memory.containsKey(arg.raw))
                    throw new StackVMException("Variavel " + arg.raw + " nao inicializada na linha: " + inst.sourceLine);
                return memory.get(arg.raw);
            });
            break;

            // ------------ Jumps
            case JMP:   executeJump(JumpType.ALWAYS, inst); break;
            case JZ:    executeJump(JumpType.IF_ZERO, inst); break;
            case JNZ:   executeJump(JumpType.IF_NOT_ZERO, inst); break;

            // ------------ Funções
            case CALL:
                executePushSourceOp(() -> pc);
                pc = resolveJump(arg);
                break;

            case RET: executePopStackOp((addr) -> pc = addr, op); break;

            // ------------ IO
            case PRINT: executePrintStackOp((a) -> IO.write(a), op); break;
            case READ:
                executePushSourceOp(() -> {
                    try {
                        return IO.read();
                    } catch (Exception e) {
                        throw new StackVMException("Erro de I/O no READ da linha: " + inst.sourceLine);
                    }
                });
                break;
            // ------------ HALT
            case HALT: isRunning = false; break;
            default:
                throw new StackVMException("Opcode nao implementado: " + op);
        }
    }

    // --------------- Blocos de Operação Com A Pilha

    private void executePrintStackOp(PrintStackOp printStackOp, OpCode opCode) throws StackVMException {
        Integer a = stack.peek();
        if (a != null) {
            printStackOp.apply(String.valueOf(a));
        } else {
            printStackOp.apply("");
        }
    }

    private void executePushSourceOp(PushSourceOp pushSourceOp) throws  StackVMException {
        Integer value = pushSourceOp.get();
        stack.push(value);
    }

    private void executePopStackOp(PopStackOp popStackOp, OpCode opCode) throws StackVMException {
        ensureStack(1, opCode);
        int a = stack.pop();
        popStackOp.apply(a);
    }

    private void executeJump(JumpType type, Instruction inst) throws StackVMException {
        int cond = 0;

        if (type != JumpType.ALWAYS) {
            ensureStack(1, inst.opCode);
            cond = stack.pop();
        }

        boolean shouldJump =
                (type == JumpType.ALWAYS) ||
                (type == JumpType.IF_ZERO     && cond == 0) ||
                (type == JumpType.IF_NOT_ZERO && cond != 0);

        if (shouldJump)
            pc = resolveJump(inst.opArgument);
    }

    private void executeBinaryOp(BinaryOp binaryOp, OpCode opCode) throws StackVMException {
        ensureStack(2, opCode);
        int b = stack.pop();
        int a = stack.pop();
        stack.push(binaryOp.apply(a, b));
    }

    private void executeUnaryOp(UnaryOp unaryOp, OpCode opCode) throws StackVMException {
        ensureStack(1, opCode);
        int a = stack.pop();
        stack.push(unaryOp.apply(a));
    }

    // --------------- Avaliadores

    private void ensureStack(int needed, OpCode op) throws StackVMException {
        if (stack.size() < needed)
            throw new StackVMException("Stack underflow: " + op + " requer " + needed + " operandos, mas so existem " + stack.size());
    }

    private int resolveJump(OpArgument arg) throws StackVMException {
        // NUMBER → endereço direto
        if (arg.type == ArgType.NUMBER) {
            return Integer.parseInt(arg.raw);
        }

        // IDENTIFIER → label
        if (arg.type == ArgType.IDENTIFIER) {
            if (!labels.containsKey(arg.raw))
                throw new StackVMException("UnknowLabel: Label \"" + arg.raw + "\" nao encontrada.");
            return labels.get(arg.raw);
        }

        throw new StackVMException("Argumento invalido para jump: " + arg.raw);
    }
}
