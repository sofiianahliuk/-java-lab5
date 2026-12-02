import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

abstract class Pair {
    abstract Pair add(Pair p);
    abstract Pair subtract(Pair p);
    abstract Pair multiply(Pair p);
    abstract double abs(); 
}

class Complex extends Pair implements Comparable<Complex> {
    private double re, im;

    Complex(double re, double im) {
        this.re = re;
        this.im = im;
    }

    Pair add(Pair p) {
        Complex c = (Complex) p;
        return new Complex(re + c.re, im + c.im);
    }

    Pair subtract(Pair p) {
        Complex c = (Complex) p;
        return new Complex(re - c.re, im - c.im);
    }

    Pair multiply(Pair p) {
        Complex c = (Complex) p;
        return new Complex(re * c.re - im * c.im, re * c.im + im * c.re);
    }

    double abs() {
        return Math.hypot(re, im);
    }

    @Override
    public int compareTo(Complex o) {
        int r = Double.compare(abs(), o.abs());
        if (r == 0) r = Double.compare(re, o.re);
        if (r == 0) r = Double.compare(im, o.im);
        return r;
    }

    @Override
    public String toString() {
        return im < 0 ? re + " - " + (-im) + "i" : re + " + " + im + "i";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Complex c && re == c.re && im == c.im;
    }
}

class Rational extends Pair implements Comparable<Rational> {
    private int num, den;

    Rational(int num, int den) {
        if (den == 0) throw new IllegalArgumentException("Знаменник не може дорівнювати 0");
        if (den < 0) { num = -num; den = -den; }
        int g = gcd(Math.abs(num), den);
        this.num = num / g;
        this.den = den / g;
    }

    static int gcd(int a, int b) {
        return b == 0 ? (a == 0 ? 1 : a) : gcd(b, a % b);
    }

    Pair add(Pair p) {
        Rational r = (Rational) p;
        return new Rational(num * r.den + r.num * den, den * r.den);
    }

    Pair subtract(Pair p) {
        Rational r = (Rational) p;
        return new Rational(num * r.den - r.num * den, den * r.den);
    }

    Pair multiply(Pair p) {
        Rational r = (Rational) p;
        return new Rational(num * r.num, den * r.den);
    }

    double abs() {
        return Math.abs((double) num / den);
    }

    @Override
    public int compareTo(Rational o) {
        return Long.compare((long) num * o.den, (long) o.num * den);
    }

    @Override
    public String toString() {
        return num + "/" + den;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Rational r && num == r.num && den == r.den;
    }
}

class PairComparator implements Comparator<Pair> {
    @Override
    public int compare(Pair a, Pair b) {
        int r = Double.compare(a.abs(), b.abs());
        if (r == 0) r = a.getClass().getSimpleName().compareTo(b.getClass().getSimpleName());
        return r;
    }
}

public class Main {
    static BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    static PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    static String read(String text) throws IOException {
        out.print(text);
        String s = in.readLine();
        if (s == null) throw new EOFException("Кінець введення");
        return s.trim();
    }

    public static void main(String[] args) throws IOException {
        try {
            while (true) {
                out.println("\n1 - Завдання 1 (колекції ArrayList, Comparable, Comparator)");
                out.println("2 - Завдання 2 (варіант 9, множення многочленів)");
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

    // ---------- Завдання 1 ----------

    // файл відкривається, доки не буде введено існуючу назву
    static BufferedReader openInput(String text) throws IOException {
        while (true) {
            File f = new File(read(text));
            if (f.isFile()) {
                return new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
            }
            out.println("Файл не знайдено. Спробуйте ще раз.");
        }
    }

    static List<Complex> readComplex(String fileName) throws IOException {
        List<Complex> list = new ArrayList<>();
        try (BufferedReader r = openInput(fileName)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.trim().split("\\s+");
                list.add(new Complex(Double.parseDouble(p[0]), Double.parseDouble(p[1])));
            }
        }
        return list;
    }

    static List<Rational> readRational(String fileName) throws IOException {
        List<Rational> list = new ArrayList<>();
        try (BufferedReader r = openInput(fileName)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.trim().split("\\s+");
                list.add(new Rational(Integer.parseInt(p[0]), Integer.parseInt(p[1])));
            }
        }
        return list;
    }

    static void print(String title, List<?> list) {
        out.println(title);
        for (Object o : list) out.println("  " + o);
    }

    static void task1() throws IOException {
        ArrayList<Complex> complexes = new ArrayList<>(readComplex("Файл з комплексними числами: "));
        ArrayList<Rational> rationals = new ArrayList<>(readRational("Файл з раціональними числами: "));
        print("\nПрочитані комплексні числа:", complexes);
        print("Прочитані раціональні числа:", rationals);

        Collections.sort(complexes);
        Collections.sort(rationals);
        print("\nКомплексні числа після сортування:", complexes);
        print("Раціональні числа після сортування:", rationals);

        double re = Double.parseDouble(read("\nКомплексне число, дійсна частина: "));
        double im = Double.parseDouble(read("Комплексне число, уявна частина: "));
        complexes.add(new Complex(re, im));
        int num = Integer.parseInt(read("Раціональне число, чисельник: "));
        int den = Integer.parseInt(read("Раціональне число, знаменник: "));
        rationals.add(new Rational(num, den));

        Collections.sort(complexes);
        Collections.sort(rationals);
        print("\nКомплексні числа після додавання та сортування:", complexes);
        print("Раціональні числа після додавання та сортування:", rationals);

        ArrayList<Pair> all = new ArrayList<>();
        all.addAll(complexes);
        all.addAll(rationals);
        Collections.sort(all, new PairComparator());
        print("\nЗагальний список Pair після сортування:", all);

        String fileName = read("\nВихідний файл: ");
        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            for (Pair p : all) {
                w.write(p.getClass().getSimpleName() + ": " + p);
                w.newLine();
            }
        }
        out.println("Готово");
    }

    // ---------- Завдання 2, варіант 9 ----------

    // коефіцієнти зберігаються у списку: елемент з індексом i - коефіцієнт при x^i
    static List<Double> readPolynomial(String name) throws IOException {
        int degree = Integer.parseInt(read("Степінь многочлена " + name + ": "));
        List<Double> coef = new ArrayList<>();
        for (int i = 0; i <= degree; i++) {
            coef.add(Double.parseDouble(read("  коефіцієнт при x^" + i + ": ")));
        }
        return coef;
    }

    static List<Double> multiply(List<Double> a, List<Double> b) {
        List<Double> result = new ArrayList<>();
        for (int i = 0; i < a.size() + b.size() - 1; i++) result.add(0.0);
        for (int i = 0; i < a.size(); i++) {
            for (int j = 0; j < b.size(); j++) {
                result.set(i + j, result.get(i + j) + a.get(i) * b.get(j));
            }
        }
        return result;
    }

    static String num(double d) {
        return d == (long) d ? String.valueOf((long) d) : String.valueOf(d);
    }

    static String toString(List<Double> coef) {
        StringBuilder sb = new StringBuilder();
        for (int i = coef.size() - 1; i >= 0; i--) {
            double c = coef.get(i);
            if (c == 0) continue;
            if (sb.length() > 0) sb.append(c < 0 ? " - " : " + ");
            else if (c < 0) sb.append("-");
            double abs = Math.abs(c);
            if (i == 0 || abs != 1) sb.append(num(abs));
            if (i >= 1) sb.append("x");
            if (i >= 2) sb.append("^").append(i);
        }
        return sb.length() == 0 ? "0" : sb.toString();
    }

    static void task2() throws IOException {
        List<Double> a = readPolynomial("A");
        List<Double> b = readPolynomial("B");
        out.println("\nA(x) = " + toString(a));
        out.println("B(x) = " + toString(b));
        List<Double> c = multiply(a, b);
        out.println("A(x) * B(x) = " + toString(c));
    }
}
