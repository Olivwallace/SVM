package Interfaces;

import Exceptions.StackVMException;

@FunctionalInterface
public interface PrintStackOp {
    void apply(String a) throws StackVMException;
}
