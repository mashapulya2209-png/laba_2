package java.Calculator;
import Calculator.MathExpressionCalculator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для калькулятора математических выражений
 */
class MathExpressionCalculatorTest {
    private final MathExpressionCalculator calculator = new MathExpressionCalculator();

    @Test
    void testValidExpressions() {
        assertTrue(calculator.checkMathExpr("5 + 7"));
        assertTrue(calculator.checkMathExpr("(8 + 6) * 3"));
        assertTrue(calculator.checkMathExpr("15.3 - 4.8"));
        assertTrue(calculator.checkMathExpr("4 * (7 + 2) / 3"));
        assertTrue(calculator.checkMathExpr("9 + 5 * 2 - 8 / 4"));
    }

    @Test
    void testInvalidExpressions() {
        assertFalse(calculator.checkMathExpr("6 + ")); // Заканчивается на оператор
        assertFalse(calculator.checkMathExpr("/ 5 + 8")); // Начинается с /
        assertFalse(calculator.checkMathExpr("4 + 2)")); // Несбалансированные скобки
        assertFalse(calculator.checkMathExpr("(7 + 1")); // Несбалансированные скобки
        assertFalse(calculator.checkMathExpr("3 + 4x")); // Недопустимый символ
        assertFalse(calculator.checkMathExpr("1..8 + 5")); // Две точки в числе
        assertFalse(calculator.checkMathExpr("3 * / 7")); // Два оператора подряд
        assertFalse(calculator.checkMathExpr("")); // Пустая строка
        assertFalse(calculator.checkMathExpr("   ")); // Только пробелы
    }

    @Test
    void testEvaluation() {
        assertEquals(12.0, calculator.compute("5 + 7"));
        assertEquals(42.0, calculator.compute("(8 + 6) * 3"));
        assertEquals(10.5, calculator.compute("15.3 - 4.8"));
        assertEquals(12.0, calculator.compute("4 * (7 + 2) / 3"));
        assertEquals(17.0, calculator.compute("9 + 5 * 2 - 8 / 4"));
        assertEquals(3.0, calculator.compute("(4 + 5) * 2 / (3 + 3)"));
    }

    @Test
    void testComplexExpressions() {
        assertEquals(26.0, calculator.compute("5 + 7 * 3"));
        assertEquals(33.0, calculator.compute("(5 + 6) * 3"));
        assertEquals(3.75, calculator.compute("15 / 4"));
        assertEquals(20.0, calculator.compute("5 * (2 + 2)"));
        assertEquals(8.0, calculator.compute("16 / (3 - 1)"));
    }

    @Test
    void testDecimalNumbers() {
        assertEquals(3.5, calculator.compute("1.5 + 2.0"));
        assertEquals(7.2, calculator.compute("10.5 - 3.3"));
        assertEquals(12.0, calculator.compute("3.0 * 4.0"));
        assertEquals(2.5, calculator.compute("5.0 / 2.0"));
    }

    @Test
    void testOperatorPrecedence() {
        assertEquals(19.0, calculator.compute("3 + 4 * 4"));
        assertEquals(28.0, calculator.compute("(3 + 4) * 4"));
        assertEquals(5.0, calculator.compute("20 / 4 + 1 - 1"));
        assertEquals(10.0, calculator.compute("2 * 3 + 8 / 2"));
    }

    @Test
    void testEdgeCases() {
        assertEquals(-3.0, calculator.compute("2 - 5"));
        assertEquals(12.0, calculator.compute("3 * 4"));
        assertEquals(0.0, calculator.compute("5 - 5"));
        assertEquals(1.0, calculator.compute("7 / 7"));
    }

    @Test
    void testNestedParentheses() {
        assertEquals(23.0, calculator.compute("(3 + 4) * (2 + 1) + 2"));
        assertEquals(35.0, calculator.compute("(2 * (3 + 4)) * 2 + 7"));
        assertEquals(10.0, calculator.compute("((2 + 3) * 2)"));
        assertEquals(13.0, calculator.compute("1 + (2 * (3 + 2))"));
    }

    @Test
    void testUnaryOperators() {
        assertEquals(-5.0, calculator.compute("-5"));
        assertEquals(3.0, calculator.compute("+3"));
        assertEquals(2.0, calculator.compute("5 + -3"));
        assertEquals(8.0, calculator.compute("10 + -2"));
    }

    @Test
    void testDivisionByZero() {
        // Проверяем, что выражение с делением на ноль считается некорректным
        assertFalse(calculator.checkMathExpr("5 / 0"));
        assertFalse(calculator.checkMathExpr("10 / (5 - 5)"));
    }

    @Test
    void testWhitespaceHandling() {
        assertTrue(calculator.checkMathExpr("  5  +  7  "));
        assertEquals(12.0, calculator.compute("  5  +  7  "));
        assertEquals(15.0, calculator.compute("( 3 + 2 ) * 3"));
        assertEquals(8.0, calculator.compute("4 * 2 "));
    }
}