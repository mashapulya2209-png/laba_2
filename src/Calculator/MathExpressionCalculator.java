package Calculator;

import java.util.*;

/**
 * Калькулятор для вычисления математических выражений
 * Поддерживает основные арифметические операции и скобки
 */
public class MathExpressionCalculator {

    /**
     * Проверяет корректность математического выражения
     */
    public boolean checkMathExpr(String expr) {
        if (expr == null || expr.trim().isEmpty()) return false;

        // Убираем пробелы для упрощения обработки
        String cleanExpr = expr.replaceAll("\\s+", "");

        // Проверяем все аспекты выражения
        return checkBrackets(cleanExpr) &&
                checkSymbols(cleanExpr) &&
                checkOps(cleanExpr) &&
                checkNums(cleanExpr);
    }

    /**
     * Проверяет баланс скобок в выражении
     */
    private boolean checkBrackets(String s) {
        int cnt = 0; // счетчик открытых скобок
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '(') cnt++;
            else if (ch == ')') cnt--;
            // Если закрывающих скобок больше чем открывающих - ошибка
            if (cnt < 0) return false;
        }
        // Все скобки должны быть закрыты
        return cnt == 0;
    }

    /**
     * Проверяет допустимые символы в выражении
     */
    private boolean checkSymbols(String s) {
        // Допустимы только цифры, операторы, скобки и точка
        return s.matches("^[0-9+\\-*/().]+$");
    }

    /**
     * Проверяет корректность операторов
     */
    private boolean checkOps(String s) {
        // Выражение не может начинаться с */)
        if (s.matches("^[*/)]")) return false;
        // Выражение не может заканчиваться оператором
        if (s.matches(".*[+\\-*/]$")) return false;

        // Проверяем последовательности операторов
        for (int i = 0; i < s.length() - 1; i++) {
            char c1 = s.charAt(i);
            char c2 = s.charAt(i + 1);

            // После */ не может идти +-*/)
            if ("*/".indexOf(c1) != -1 && "+-*/)".indexOf(c2) != -1) return false;
            // После + не может идти +*/)
            if (c1 == '+' && "+*/)".indexOf(c2) != -1) return false;
            // После - не может идти +*/)
            if (c1 == '-' && "+*/)".indexOf(c2) != -1) return false;
        }
        return true;
    }

    /**
     * Проверяет корректность чисел (количество точек)
     */
    private boolean checkNums(String s) {
        // Разбиваем выражение на части между операторами
        String[] segments = s.split("[+\\-*/()]");
        for (String seg : segments) {
            if (!seg.isEmpty()) {
                // Считаем количество точек в числе
                int dotNum = (int) seg.chars().filter(ch -> ch == '.').count();
                // В числе не может быть больше одной точки
                if (dotNum > 1) return false;
                // Точка не может быть в начале или конце числа
                if (seg.startsWith(".") || seg.endsWith(".")) return false;
            }
        }
        return true;
    }

    /**
     * Вычисляет значение математического выражения
     */
    public double compute(String expr) {
        if (!checkMathExpr(expr)) {
            throw new IllegalArgumentException("Invalid math expression");
        }

        String cleanExpr = expr.replaceAll("\\s+", "");
        return calculate(cleanExpr);
    }

    /**
     * Основной метод вычисления выражения
     */
    private double calculate(String expr) {
        // Сначала обрабатываем все выражения в скобках
        while (expr.contains("(")) {
            expr = processBrackets(expr);
        }

        // Затем умножение и деление
        expr = processMulDiv(expr);
        // И наконец сложение и вычитание
        return processAddSub(expr);
    }

    /**
     * Обрабатывает выражения в скобках (самые внутренние сначала)
     */
    private String processBrackets(String expr) {
        int start = -1, end = -1;
        int level = 0;

        // Ищем самые внутренние скобки
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') {
                start = i;
                level = 1;
                // Ищем соответствующую закрывающую скобку
                for (int j = i + 1; j < expr.length(); j++) {
                    char c2 = expr.charAt(j);
                    if (c2 == '(') level++;
                    if (c2 == ')') level--;
                    if (level == 0) {
                        end = j;
                        break;
                    }
                }
                break;
            }
        }

        if (start != -1 && end != -1) {
            // Вычисляем выражение внутри скобок
            String inner = expr.substring(start + 1, end);
            double res = calculate(inner);

            // Получаем части выражения до и после скобок
            String leftPart = expr.substring(0, start);
            String rightPart = expr.substring(end + 1);

            // Обрабатываем унарные операторы перед скобками
            if (!leftPart.isEmpty()) {
                char lastCh = leftPart.charAt(leftPart.length() - 1);
                if (lastCh == '+' || lastCh == '-') {
                    // Проверяем является ли оператор унарным
                    if (leftPart.length() == 1 ||
                            "+-*/(".indexOf(leftPart.charAt(leftPart.length() - 2)) != -1) {
                        if (lastCh == '-') res = -res; // Унарный минус
                        leftPart = leftPart.substring(0, leftPart.length() - 1);
                    }
                }
            }

            // Заменяем выражение в скобках на результат
            return leftPart + res + rightPart;
        }

        return expr;
    }

    /**
     * Выполняет умножение и деление слева направо
     */
    private String processMulDiv(String expr) {
        // Разбиваем выражение на токены (числа и операторы)
        List<String> parts = splitExpr(expr);

        // Обрабатываем умножение и деление
        for (int i = 1; i < parts.size() - 1; i += 2) {
            String op = parts.get(i);
            if (op.equals("*") || op.equals("/")) {
                double a = Double.parseDouble(parts.get(i - 1));
                double b = Double.parseDouble(parts.get(i + 1));
                double r = op.equals("*") ? a * b : a / b;

                // Заменяем три токена на результат операции
                parts.set(i - 1, String.valueOf(r));
                parts.remove(i);
                parts.remove(i);
                i -= 2; // Корректируем индекс после удаления элементов
            }
        }

        // Собираем выражение обратно в строку
        return String.join("", parts);
    }

    /**
     * Выполняет сложение и вычитание слева направо
     */
    private double processAddSub(String expr) {
        List<String> parts = splitExpr(expr);
        double total = Double.parseDouble(parts.get(0));

        // Обрабатываем сложение и вычитание
        for (int i = 1; i < parts.size(); i += 2) {
            String op = parts.get(i);
            double val = Double.parseDouble(parts.get(i + 1));

            if (op.equals("+")) total += val;
            else if (op.equals("-")) total -= val;
        }

        return total;
    }

    /**
     * Разбивает выражение на токены (числа и операторы)
     */
    private List<String> splitExpr(String expr) {
        List<String> result = new ArrayList<>();
        StringBuilder temp = new StringBuilder();

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            // Если встретили оператор
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (temp.length() > 0) {
                    result.add(temp.toString());
                    temp.setLength(0);
                }

                // Проверяем является ли + или - унарным оператором
                if ((c == '+' || c == '-') &&
                        (result.isEmpty() || result.get(result.size() - 1).matches("[+\\-*/]"))) {
                    temp.append(c); // Это унарный оператор, добавляем к числу
                } else {
                    result.add(String.valueOf(c)); // Это бинарный оператор
                }
            } else {
                temp.append(c); // Добавляем цифру или точку
            }
        }

        // Добавляем последнее накопленное число
        if (temp.length() > 0) {
            result.add(temp.toString());
        }

        return result;
    }

    /**
     * Основной метод для демонстрации работы калькулятора
     */
    public static void main(String[] args) {
        MathExpressionCalculator calc = new MathExpressionCalculator();
        Scanner sc = new Scanner(System.in);

        System.out.println("=== MATH EXPRESSION CALCULATOR ===");
        System.out.println("Operations: +, -, *, /, brackets ()");
        System.out.println("Type 'quit' to exit");

        while (true) {
            System.out.print("\nEnter expression: ");
            String input = sc.nextLine().trim();

            if (input.equalsIgnoreCase("quit")) break;
            if (input.isEmpty()) continue;

            try {
                if (calc.checkMathExpr(input)) {
                    double r = calc.compute(input);
                    System.out.println("Result: " + r);
                } else {
                    System.out.println("ERROR: Invalid expression");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }

        sc.close();
        System.out.println("Program finished.");
    }
}