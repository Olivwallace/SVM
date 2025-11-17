package Interfaces;

import Exceptions.StackVMException;

@FunctionalInterface
public interface PushSourceOp {
    Integer get() throws StackVMException;
}
