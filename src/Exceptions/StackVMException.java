package Exceptions;

public class StackVMException extends RuntimeException {
    public StackVMException(String message){
        super(message);
    }

    public StackVMException(String message, Throwable cause){
        super(message, cause);
    }
}
