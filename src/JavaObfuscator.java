import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class JavaObfuscator {
    private static final String[] SINGLE_LETTER_NAMES = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m",
            "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"};
    private static final String[] DOUBLE_LETTER_NAMES = {"aa", "ab", "ac", "ad", "ae", "af", "ag", "ah", "ai", "aj", "ak", "al", "am",
            "an", "ao", "ap", "aq", "ar", "as", "at", "au", "av", "aw", "ax", "ay", "az",
            "ba", "bb", "bc", "bd", "be", "bf", "bg", "bh", "bi", "bj", "bk", "bl", "bm"};

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Использование: java JavaObfuscator <директория>");
            return;
        }

        String directoryPath = args[0];
        processDirectory(directoryPath);
    }

    public static void processDirectory(String directoryPath) {
        try {
            Files.walk(Paths.get(directoryPath))
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(JavaObfuscator::processJavaFile);
        } catch (IOException e) {
            System.err.println("Ошибка при обработке директории: " + e.getMessage());
        }
    }

    public static void processJavaFile(Path javaFile) {
        try {
            System.out.println("Обработка файла: " + javaFile);

            // Чтение исходного файла
            String content = new String(Files.readAllBytes(javaFile));

            // Выполнение обфускации
            content = removeComments(content);
            content = compressWhitespace(content);
            content = replaceIdentifiers(content);

            // Получаем новое имя класса и переименовываем файл
            String newClassName = getNewClassName();
            content = replaceClassNameAndConstructors(content, newClassName);

            // Запись обфусцированного файла
            Path newFilePath = renameJavaFile(javaFile, newClassName);
            Files.write(newFilePath, content.getBytes());

            System.out.println("Файл обфусцирован: " + newFilePath);

        } catch (IOException e) {
            System.err.println("Ошибка при обработке файла " + javaFile + ": " + e.getMessage());
        }
    }

    // Удаление комментариев
    public static String removeComments(String content) {
        // Удаление однострочных комментариев
        content = content.replaceAll("//.*", "");
        // Удаление многострочных комментариев
        content = content.replaceAll("/\\*.*?\\*/", "");
        return content;
    }

    // Сжатие пробелов и переносов строк
    public static String compressWhitespace(String content) {
        // Замена множественных пробелов на один
        content = content.replaceAll("\\s+", " ");
        // Удаление пробелов вокруг операторов и скобок для лучшего сжатия
        content = content.replaceAll("\\s*([{}()\\[\\]=+\\-*/%!&|<>.,;:])\\s*", "$1");
        // Удаление лишних пробелов в начале/конце строк (если остались)
        content = content.trim();
        return content;
    }

    // Замена идентификаторов
    public static String replaceIdentifiers(String content) {
        // Находим все идентификаторы (имена переменных, методов)
        Set<String> identifiers = new LinkedHashSet<>();

        // Регулярное выражение для поиска идентификаторов
        Pattern pattern = Pattern.compile("\\b([a-zA-Z_$][a-zA-Z0-9_$]*)\\b");
        Matcher matcher = pattern.matcher(content);

        while (matcher.find()) {
            String identifier = matcher.group(1);
            // Пропускаем ключевые слова Java и стандартные типы
            if (!isJavaKeyword(identifier) && !isJavaType(identifier) &&
                    !identifier.matches("^[A-Z][A-Z0-9_]*$")) { // Пропускаем константы
                identifiers.add(identifier);
            }
        }

        // Создаем mapping старых имен на новые
        Map<String, String> nameMapping = new HashMap<>();
        List<String> identifierList = new ArrayList<>(identifiers);

        for (int i = 0; i < identifierList.size(); i++) {
            String oldName = identifierList.get(i);
            String newName;

            if (identifierList.size() <= SINGLE_LETTER_NAMES.length) {
                newName = SINGLE_LETTER_NAMES[i % SINGLE_LETTER_NAMES.length];
            } else {
                newName = DOUBLE_LETTER_NAMES[i % DOUBLE_LETTER_NAMES.length];
            }

            // Добавляем суффикс если имя уже используется
            int suffix = 1;
            String baseName = newName;
            while (nameMapping.containsValue(newName)) {
                newName = baseName + suffix++;
            }

            nameMapping.put(oldName, newName);
        }

        // Заменяем идентификаторы в коде
        for (Map.Entry<String, String> entry : nameMapping.entrySet()) {
            content = content.replaceAll("\\b" + Pattern.quote(entry.getKey()) + "\\b", entry.getValue());
        }

        return content;
    }

    // Замена имени класса и конструкторов
    public static String replaceClassNameAndConstructors(String content, String newClassName) {
        // Находим имя текущего класса
        Pattern classPattern = Pattern.compile("\\bclass\\s+([a-zA-Z_$][a-zA-Z0-9_$]*)");
        Matcher classMatcher = classPattern.matcher(content);

        if (classMatcher.find()) {
            String oldClassName = classMatcher.group(1);

            // Заменяем имя класса в объявлении
            content = content.replaceAll("\\bclass\\s+" + Pattern.quote(oldClassName), "class " + newClassName);

            // Заменяем имя класса в конструкторах
            content = content.replaceAll("\\b" + Pattern.quote(oldClassName) + "\\s*\\(", newClassName + "(");
        }

        return content;
    }

    // Генерация нового имени класса
    public static String getNewClassName() {
        Random random = new Random();
        StringBuilder className = new StringBuilder();

        // Имя класса начинается с заглавной буквы
        className.append((char) ('A' + random.nextInt(26)));

        // Добавляем 5-10 случайных символов
        int length = 5 + random.nextInt(6);
        for (int i = 0; i < length; i++) {
            if (random.nextBoolean()) {
                className.append((char) ('a' + random.nextInt(26)));
            } else {
                className.append((char) ('A' + random.nextInt(26)));
            }
        }

        return className.toString();
    }

    // Переименование файла
    public static Path renameJavaFile(Path oldFile, String newClassName) throws IOException {
        Path parentDir = oldFile.getParent();
        Path newFile = parentDir.resolve(newClassName + ".java");

        // Если файл с таким именем уже существует, удаляем его
        if (Files.exists(newFile)) {
            Files.delete(newFile);
        }

        Files.move(oldFile, newFile);
        return newFile;
    }

    // Проверка на ключевые слова Java
    public static boolean isJavaKeyword(String word) {
        String[] keywords = {
                "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
                "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
                "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
                "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super",
                "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void", "volatile", "while",
                "true", "false", "null"
        };

        return Arrays.asList(keywords).contains(word);
    }

    // Проверка на стандартные типы Java
    public static boolean isJavaType(String word) {
        String[] types = {
                "String", "Integer", "Double", "Float", "Long", "Short", "Byte", "Character", "Boolean",
                "List", "Set", "Map", "ArrayList", "LinkedList", "HashSet", "HashMap", "Object"
        };

        return Arrays.asList(types).contains(word);
    }
}