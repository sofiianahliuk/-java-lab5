import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {
    static BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    static PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8)), true);

    static String read(String text) throws IOException {
        out.print(text);
        out.flush();
        String s = console.readLine();
        if (s == null) throw new EOFException("Кінець введення");
        return s.trim();
    }

    static BufferedReader openInput(String text) throws IOException {
        while (true) {
            File f = new File(read(text));
            if (f.isFile()) {
                return new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
            }
            out.println("Файл не знайдено. Спробуйте ще раз.");
        }
    }

    static BufferedWriter openOutput(String text) throws IOException {
        while (true) {
            File f = new File(read(text));
            boolean append = false;
            if (!f.exists()) {
                String a = read("Файл не існує. Створити? (т/н): ");
                if (!a.equalsIgnoreCase("т")) continue;
            } else {
                String a = read("Файл існує. 1 - перезаписати, 2 - дописати в кінець: ");
                append = a.equals("2");
            }
            try {
                return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f, append), StandardCharsets.UTF_8));
            } catch (IOException e) {
                out.println("Не вдалося відкрити файл для запису: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws IOException {
        try {
            while (true) {
                out.println("\n1 - Завдання 1 (варіант 7, пошук слів у тексті)");
                out.println("2 - Завдання 2 (пункт 4, кількість символів у файлах)");
                out.println("0 - Вихід");
                String choice = read("Оберіть завдання: ");
                if (choice.equals("1")) task1();
                else if (choice.equals("2")) task2();
                else if (choice.equals("0")) return;
            }
        } catch (EOFException e) {
            out.println("\nВвід завершено.");
        }
    }

    static List<String> readWords(BufferedReader reader) throws IOException {
        List<String> words = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            for (String w : line.toLowerCase().split("[^\\p{L}]+")) {
                if (!w.isEmpty()) words.add(w);
            }
        }
        reader.close();
        return words;
    }

    static void task1() throws IOException {
        BufferedReader r1 = openInput("Файл зі списком слів для пошуку: ");
        Set<String> searchWords = new TreeSet<>(readWords(r1));

        BufferedReader r2 = openInput("Файл з текстом: ");
        List<String> textWords = readWords(r2);

        out.println("\nСлово - кількість входжень:");
        for (String w : searchWords) {
            out.println(w + " - " + Collections.frequency(textWords, w));
        }

        BufferedWriter w = openOutput("Вихідний файл: ");
        for (String word : new TreeSet<>(textWords)) {
            w.write(word);
            w.newLine();
        }
        w.close();
        out.println("Готово");
    }

    static int countChars(File f) throws IOException {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            int c;
            while ((c = reader.read()) != -1) {
                if (c != ' ' && c != '\t' && c != '\r' && c != '\n') count++;
            }
        }
        return count;
    }

    static void task2() throws IOException {
        while (true) {
            String path = read("\nШлях до файлу або папки (Enter - завершити): ");
            if (path.isEmpty()) return;
            File f = new File(path);
            if (!f.exists()) {
                out.println("Файл не знайдено. Спробуйте ще раз.");
            } else if (f.isDirectory()) {
                File[] files = f.listFiles((dir, name) -> name.endsWith(".txt"));
                Arrays.sort(files);
                for (File file : files) out.println(file.getName() + ": " + countChars(file));
            } else {
                out.println(f.getName() + ": " + countChars(f));
            }
        }
    }
}
