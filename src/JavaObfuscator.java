import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class JavaObfuscator {

    private static final String[] SHORT_NAMES = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m"};
    private static Map<String, String> identifierMap = new HashMap<>();
    private static int nameIndex = 0;

    public static void main(String[] args) {


        String filePath = "C:\\Users\\m3400\\Obphuscation\\src\\BankAccount.java";
        processFile(Paths.get(filePath));
    }

    private static void processFile(Path filePath) {
        try {


            String content = Files.readString(filePath);
            // Обфускация
            String obfuscatedContent = obfuscateJavaCode(content);

            String newFileName = "Obfuscated_BankAccount.java";
            Path newFilePath = filePath.getParent().resolve(newFileName);
            Files.write(newFilePath, obfuscatedContent.getBytes());


        } catch (Exception e) {
            System.err.println("Ошибка при обработке файла: " + e.getMessage());
            e.printStackTrace();
        }
    }
// метод для обфускации
    private static String obfuscateJavaCode(String code) {
        identifierMap.clear();
        nameIndex = 0;
        String step1 = removeComments(code);
        String step2 = replaceIdentifiers(step1);
        String step3 = replaceClassAndConstructors(step2);
        String step4 = compressWhitespace(step3);

        return step4;
    }

    // удаление комментариев
    private static String removeComments(String code) {
        String noMultiLine = code.replaceAll("/\\*[^*]*\\*+(?:[^/*][^*]*\\*+)*/", "");
        String noSingleLine = noMultiLine.replaceAll("//[^\\n]*", "");
        return noSingleLine;
    }

    // метод замены идентификаторов
    private static String replaceIdentifiers(String code) {
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_$][a-zA-Z\\d_$]*)\\b");
        Matcher matcher = pattern.matcher(code);

        StringBuffer result = new StringBuffer();
        Set<String> processed = new HashSet<>();

        while (matcher.find()) {
            String identifier = matcher.group(1);

            if (isJavaKeyword(identifier) || isSystemClass(identifier) ||
                    "main".equals(identifier) || identifier.length() <= 1) {
                matcher.appendReplacement(result, identifier);
                continue;
            }

            if (!processed.contains(identifier)) {
                String newName = nameIndex < SHORT_NAMES.length ? SHORT_NAMES[nameIndex] : "var" + nameIndex;
                identifierMap.put(identifier, newName);
                processed.add(identifier);
                nameIndex++;
                System.out.println("  " + identifier + " -> " + newName);
            }

            matcher.appendReplacement(result, identifierMap.get(identifier));
        }

        matcher.appendTail(result);
        return result.toString();
    }

    // метод замены имён классов и их контрукторов соответственно
    private static String replaceClassAndConstructors(String code) {

        Pattern classPattern = Pattern.compile("public\\s+class\\s+(\\w+)");
        Matcher classMatcher = classPattern.matcher(code);

        if (classMatcher.find()) {
            String oldClassName = classMatcher.group(1);
            String newClassName = "O" + System.currentTimeMillis() % 10000;

            System.out.println("  Замена класса: " + oldClassName + " -> " + newClassName);

            // Замена имени класса в объявлении
            code = code.replace("public class " + oldClassName, "public class " + newClassName);
            // Замена конструкторов
            code = code.replace(oldClassName + "(", newClassName + "(");
        }

        return code;
    }

    // метод убирает лишние пробелы
    private static String compressWhitespace(String code) {
        code = code.replaceAll("\\s+", " ");
        code = code.replaceAll("\\s*([{}();,.=+\\-*/])\\s*", "$1");
        code = code.replaceAll(";\\s*", ";");
        return code.trim();
    }

    private static boolean isJavaKeyword(String word) {
        String[] keywords = {
                "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
                "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
                "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
                "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super",
                "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void", "volatile", "while"
        };
        return Arrays.asList(keywords).contains(word);
    }

    private static boolean isSystemClass(String word) {
        String[] systemClasses = {
                "String", "System", "Object", "Integer", "Double", "Float", "Boolean", "Math",
                "Random", "Scanner", "Thread", "Exception", "File", "ReentrantLock", "Condition",
                "InterruptedException", "IOException", "Path", "Paths", "Files"
        };
        return Arrays.asList(systemClasses).contains(word);
    }
}