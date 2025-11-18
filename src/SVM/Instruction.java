package SVM;

import Enums.OpCode;

public class Instruction {

    public OpCode opCode;
    public OpArgument opArgument;
    public Integer sourceLine;

    public Instruction(OpCode op, Integer sourceLine){
        this.opCode = op;
        this.opArgument = null;
        this.sourceLine = sourceLine;
    }

    public Instruction(OpCode op, OpArgument argument, Integer sourceLine){
        this.opCode = op;
        this.opArgument = argument;
        this.sourceLine = sourceLine;
    }

    @Override
    public String toString() {
        if (opArgument != null) {
            return "\"" + opCode + "\" " + opArgument.raw;
        } else {
            return "\"" + opCode + "\"";
        }
    }
}
