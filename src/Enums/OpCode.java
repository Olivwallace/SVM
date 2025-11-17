package Enums;

public enum OpCode {
    PUSH,   //PUSH <val> | PUSH 10              | [10]        | Empilha o valor <val>
    POP,    //POP        | POP                  | []          | Desempilha o valor do topo. Tratar pilha vazia.
    ADD,    //ADD        | PUSH 2, PUSH 3, ADD  | [5]         | v2 + v1.
    SUB,    //SUB        | PUSH 5, PUSH 3, SUB  | [2]         | v2 - v1.
    MUL,    //MUL        | PUSH 4, PUSH 2, MUL  | [8]         | v2 * v1.
    DIV,    //DIV        | PUSH 8, PUSH 4, DIV  | [2]         | v2 / v1. Tratar divisão por zero.
    MOD,    //MOD        | PUSH 10, PUSH 3, MOD | [1]         | v2 % v1.
    NEG,    //NEG        | PUSH 5, NEG          | [-5]        | -v1.

    STORE,  //STORE <var>| PUSH 10, STORE x     | -           | Desempilha o valor e salva em <var>.
    LOAD,   //LOAD <var> | LOAD x               | [10]        | Empilha o valor de <var> na pilha.

    JMP,    //JMP <addr> | JMP 8                | -           | Salta incondicionalmente para o endereço <addr>.
    JZ,     //JZ <addr>  | PUSH 0, JZ 20        | -           | Desempilha, se for ZERO, salta para <addr>.
    JNZ,    //JNZ <addr> | PUSH 1, JNZ 32       | -           | Desempilha, se for DIFERENTE de ZERO, salta para <addr>.
    HALT,   //HALT       | PUSH 3, HALT         | 3           | Encerra a execução do programa.

    EQ,     //EQ         | PUSH 3, PUSH 3, EQ   | -           | Desempilha v1, v2. Empilha 1 se v2 = v1, 0 caso contrário.
    NEQ,    //NEQ        | PUSH 3, PUSH 4, NEQ  | 1           | Desempilha v1, v2. Empilha 1 se v2 != v1, 0 caso contrário.
    LT,     //LT         | PUSH 2, PUSH 3, LT   | 1           | Desempilha v1, v2. Empilha 1 se v2 < v1, 0 caso contrário.
    GT,     //GT         | PUSH 5, PUSH 2, GT   | 1           | Desempilha v1, v2. Empilha 1 se v2 > v1, 0 caso contrário.
    LE,     //LE         | PUSH 2, PUSH 2, LE   | 1           | Desempilha v1, v2. Empilha 1 se v2 <= v1, 0 caso contrário.
    GE,     //GE         | PUSH 4, PUSH 3, GE   | 1           | Desempilha v1, v2. Empilha 1 se v2 >= v1, 0 caso contrário.

    CALL,   //CALL <addr>| CALL 16              | <addr ret>  | Empilha o endereço de retorno e salta para <addr>.
    RET,    //RET        | RET                  | -           | Desempilha e salta para o endereço de retorno.
    PRINT,  //PRINT      | PUSH 42, PRINT       | 42          | Desempilha o valor e o imprime na saída padrão.
    READ   //READ        | READ, STORE x        | <val lida>  | Lê da entrada padrão e empilha o valor lido.
}
