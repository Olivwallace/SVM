package SVM;

import Enums.ArgType;

public class OpArgument {

    public final ArgType type;
    public final String raw;

    public OpArgument(ArgType type, String raw){
        this.type = type;
        this.raw = raw;
    }
}
