package Exceptions;

public class BytecodeSytaxError extends StackVMException {
    public BytecodeSytaxError(String message) {
        super(message);
    }
}
