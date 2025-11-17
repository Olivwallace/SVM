package Interfaces;

import Exceptions.StackVMException;

@FunctionalInterface
public interface BinaryOp {
    Integer apply(Integer a, Integer b) throws StackVMException;
}
