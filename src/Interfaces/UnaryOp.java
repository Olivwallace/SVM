package Interfaces;

import Exceptions.StackVMException;

@FunctionalInterface
public interface UnaryOp {
    Integer apply(Integer a) throws StackVMException;
}
