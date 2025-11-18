// RunObfuscator.java
import java.io.*;

public class RunObfuscator {
    public static void main(String[] args) {
        // Укажите путь к директории с Java файлами
        String targetDirectory = "./"; // текущая директория

        if (args.length > 0) {
            targetDirectory = args[0];
        }

        JavaObfuscator.main(new String[]{targetDirectory});
    }
}