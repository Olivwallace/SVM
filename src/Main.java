import Exceptions.BytecodeSytaxError;
import Exceptions.OptimizationException;
import Exceptions.StackVMException;
import SVM.BytecodeOptimizer;
import SVM.OptimizationResult;
import SVM.ProgramLoader;
import IO.*;
import SVM.StackVM;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Uso: java Main <caminho_para_programa.txt>");
            return;
        }

        try {
            List<String> bytecode = IO.loadFile(args[0]);

            ProgramLoader loader = new ProgramLoader(bytecode);
            loader.load();

            StackVM svm = new StackVM(loader.instructions, loader.labels);

//            BytecodeOptimizer optimizer = new BytecodeOptimizer(loader.instructions,loader.labels);
//            OptimizationResult result = optimizer.optimaze();
//            StackVM svm = new StackVM(result.getInstructions(), result.getLabels());

            // Ativar trace para depuração (opcional)
//            svm.toggleTrace();

            svm.run();

        } catch (BytecodeSytaxError e) { // Erros detectados pelo Loader (Fase de Carregamento)
            System.err.println("--- ERRO DE SINTAXE DO BYTECODE ---");
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (StackVMException e) { // Erros detectados pelo SVM.StackVM (Fase de Execução)
            System.err.println("--- ERRO DE EXECUCAO DA VM ---");
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (OptimizationException e) { // Erros detectados pelo SVM.StackVM (Fase de Execução)
            System.err.println("--- ERRO DE OTIMIZACAO ---");
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (Exception e) { // Outros erros (como I/O de arquivo)
            System.err.println("--- ERRO INESPERADO ---");
            System.err.println("Ocorreu um erro: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}