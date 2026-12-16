import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Завдання 1: пошук рядка з максимальною кількістю слів.
 */
public final class MaxWordsLineFinder {
    // Слово — послідовність літер або цифр, можна з апострофом чи дефісом усередині: Мар'яна, будь-який
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+(?:['’-][\\p{L}\\p{N}]+)*");

    /** Результат пошуку: номер рядка (з 1), сам рядок і кількість слів у ньому. */
    public record Result(int lineNumber, String line, int wordCount) {
    }

    private MaxWordsLineFinder() {
    }

    public static int countWords(String line) {
        Matcher matcher = WORD.matcher(line);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    /**
     * Повертає перший рядок з найбільшою кількістю слів
     * або null, якщо у файлі немає жодного слова.
     */
    public static Result find(List<String> lines) {
        Result best = null;
        for (int i = 0; i < lines.size(); i++) {
            int count = countWords(lines.get(i));
            if (count > 0 && (best == null || count > best.wordCount())) {
                best = new Result(i + 1, lines.get(i), count);
            }
        }
        return best;
    }
}
