package SVM;

public final class ConstantEvaluator {

    private ConstantEvaluator() {}

    public static Integer add(Integer a, Integer b)  {
        return a + b;
    }

    public static Integer sub(Integer a, Integer b) {
        return a - b;
    }

    public static Integer mul(Integer a, Integer b) {
        return a * b;
    }

    public static Integer div(Integer a, Integer b) {
        if (b == 0) return null;
        return a / b;
    }

    public static Integer mod(Integer a, Integer b) {
        if (b == 0) return null;
        return a % b;
    }

    public static Integer neg(Integer a) {
        return -a;
    }

    // Booleanos
    public static Integer eq(Integer a, Integer b) {
        return (a.equals(b)) ? 1 : 0;
    }

    public static Integer neq(Integer a, Integer b) {
        return (!a.equals(b)) ? 1 : 0;
    }

    public static Integer lt(Integer a, Integer b) { return (a < b) ? 1 : 0; }
    public static Integer gt(Integer a, Integer b) { return (a > b) ? 1 : 0; }
    public static Integer le(Integer a, Integer b) { return (a <= b) ? 1 : 0; }
    public static Integer ge(Integer a, Integer b) { return (a >= b) ? 1 : 0; }
}

