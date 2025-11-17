package IO;

import java.util.*;
import java.io.*;

public class IO {
    public static List<String> loadFile(String file) throws IOException {
        List<String> byteCode = new ArrayList<>();

        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;

        while ((line = br.readLine()) != null) {
            byteCode.add(line.trim());
        }

        br.close();
        return byteCode;
    }

    public static Integer read() throws Exception {
        Scanner scanner = new Scanner(System.in);
        int value = scanner.nextInt();
        scanner.close();
        return value;
    }

    public static void write(Integer value){
        write(String.valueOf(value));
    }

    public static void write(String value) {
        System.out.println(value);
    }
}
