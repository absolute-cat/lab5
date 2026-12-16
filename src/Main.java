import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.PrintStream;
import java.io.StreamCorruptedException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Консольна програма до Task 5 (I/O Streams): завдання 1, 3, 4
 * і збереження / читання статистики тегів через об'єктні потоки.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Остання отримана статистика тегів — її можна зберегти у файл
    private static TagStatistics lastStats;

    public static void main(String[] args) {
        while (true) {
            out.println();
            out.println("===== I/O Streams =====");
            out.println("1 - Знайти рядок з максимальною кількістю слів у файлі");
            out.println("2 - Зашифрувати файл");
            out.println("3 - Розшифрувати файл");
            out.println("4 - Зашифрувати / розшифрувати рядок з клавіатури");
            out.println("5 - Підрахувати теги на сторінці за URL");
            out.println("6 - Зберегти статистику тегів у файл");
            out.println("7 - Завантажити статистику тегів з файлу");
            out.println("0 - Вихід");
            int choice = readInt("Ваш вибір: ", 0, 7);
            try {
                switch (choice) {
                    case 1 -> findMaxWordsLine();
                    case 2 -> encryptFile();
                    case 3 -> decryptFile();
                    case 4 -> encryptText();
                    case 5 -> countTags();
                    case 6 -> saveStats();
                    case 7 -> loadStats();
                    case 0 -> {
                        out.println("До побачення!");
                        return;
                    }
                    default -> { }
                }
            } catch (FileNotFoundException e) {
                out.println("Помилка: файл не знайдено або немає доступу (" + e.getMessage() + ")");
            } catch (InvalidClassException | StreamCorruptedException e) {
                out.println("Помилка: файл не містить збереженої статистики тегів.");
            } catch (ClassNotFoundException e) {
                out.println("Помилка: невідомий тип об'єкта у файлі.");
            } catch (IOException e) {
                out.println("Помилка вводу-виводу: " + e.getMessage());
            }
        }
    }

    // ---------- завдання 1 ----------

    private static void findMaxWordsLine() throws IOException {
        String path = readNonEmpty("Шлях до текстового файлу: ");
        List<String> lines = FileManager.readLines(path);
        MaxWordsLineFinder.Result result = MaxWordsLineFinder.find(lines);
        if (result == null) {
            out.println("У файлі немає жодного слова.");
            return;
        }
        out.println("Рядків у файлі: " + lines.size());
        out.println("Рядок №" + result.lineNumber() + " містить " + result.wordCount() + " слів:");
        out.println(result.line());
    }

    // ---------- завдання 3 ----------

    private static void encryptFile() throws IOException {
        String source = readNonEmpty("Файл для шифрування: ");
        String target = readNonEmpty("Куди зберегти зашифрований файл: ");
        char key = readKey();
        Cipher.encryptFile(source, target, key);
        out.println("Файл зашифровано: " + target);
    }

    private static void decryptFile() throws IOException {
        String source = readNonEmpty("Зашифрований файл: ");
        String target = readNonEmpty("Куди зберегти розшифрований файл: ");
        char key = readKey();
        Cipher.decryptFile(source, target, key);
        out.println("Файл розшифровано: " + target);
    }

    private static void encryptText() throws IOException {
        String text = readNonEmpty("Текст: ");
        char key = readKey();
        String encrypted = Cipher.encrypt(text, key);
        out.println("Зашифровано:  " + encrypted);
        out.println("Розшифровано: " + Cipher.decrypt(encrypted, key));
    }

    // ---------- завдання 4 ----------

    private static void countTags() throws IOException {
        String url = readNonEmpty("URL сторінки (наприклад, https://example.com): ");
        out.println("Завантаження сторінки...");
        lastStats = TagCounter.countFromUrl(url);
        printStats(lastStats);
    }

    private static void saveStats() throws IOException {
        if (lastStats == null) {
            out.println("Спершу підрахуйте теги (пункт 5) або завантажте статистику з файлу (пункт 7).");
            return;
        }
        String path = readNonEmpty("Шлях і ім'я файлу для збереження (наприклад, C:\\data\\tags.ser): ");
        FileManager.saveObject(lastStats, path);
        out.println("Статистику збережено у файл " + path);
    }

    private static void loadStats() throws IOException, ClassNotFoundException {
        String path = readNonEmpty("Шлях до файлу зі статистикою: ");
        lastStats = FileManager.loadObject(path, TagStatistics.class);
        out.println("Статистику завантажено.");
        printStats(lastStats);
    }

    private static void printStats(TagStatistics stats) {
        out.println("\nСторінка: " + stats.getUrl() + " (дані від " + stats.getCreatedAt().format(TIME_FORMAT) + ")");
        if (stats.getCounts().isEmpty()) {
            out.println("Тегів не знайдено.");
            return;
        }
        out.println("Різних тегів: " + stats.getCounts().size() + ", усього тегів: " + stats.getTotalTags());

        out.println("\nа) Теги в лексикографічному порядку:");
        printEntries(stats.sortedByName());
        out.println("\nб) Теги в порядку зростання частоти:");
        printEntries(stats.sortedByFrequency());
    }

    private static void printEntries(List<Map.Entry<String, Integer>> entries) {
        for (Map.Entry<String, Integer> e : entries) {
            out.printf("  %-12s %5d%n", e.getKey(), e.getValue());
        }
    }

    // ---------- введення з перевіркою ----------

    private static String readLine(String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            out.println("\nВведення завершено.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            out.println("Помилка: значення не може бути порожнім.");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt));
                if (value < min || value > max) {
                    throw new IllegalArgumentException();
                }
                return value;
            } catch (IllegalArgumentException e) {   // NumberFormatException теж сюди потрапляє
                out.println("Помилка: введіть число від " + min + " до " + max + ".");
            }
        }
    }

    private static char readKey() {
        while (true) {
            try {
                String value = readLine("Ключовий символ (один символ): ");
                if (value.length() != 1) {
                    throw new IllegalArgumentException("ключ має складатися рівно з одного символу");
                }
                return value.charAt(0);
            } catch (IllegalArgumentException e) {
                out.println("Помилка: " + e.getMessage() + ".");
            }
        }
    }
}
