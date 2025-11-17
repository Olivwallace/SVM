package Interfaces;

import Exceptions.StackVMException;

@FunctionalInterface
public interface PopStackOp {
    void apply(Integer a) throws StackVMException;
}
