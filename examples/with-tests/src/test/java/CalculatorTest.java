import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Calculator Tests")
public class CalculatorTest {

    @Test
    @DisplayName("Addition should work correctly")
    void testAddition() {
        Calculator calc = new Calculator();
        assertEquals(15, calc.add(10, 5));
        assertEquals(0, calc.add(-5, 5));
        assertEquals(-10, calc.add(-5, -5));
    }

    @Test
    @DisplayName("Subtraction should work correctly")
    void testSubtraction() {
        Calculator calc = new Calculator();
        assertEquals(5, calc.subtract(10, 5));
        assertEquals(-10, calc.subtract(-5, 5));
        assertEquals(0, calc.subtract(5, 5));
    }

    @Test
    @DisplayName("Multiplication should work correctly")
    void testMultiplication() {
        Calculator calc = new Calculator();
        assertEquals(50, calc.multiply(10, 5));
        assertEquals(-25, calc.multiply(-5, 5));
        assertEquals(25, calc.multiply(-5, -5));
        assertEquals(0, calc.multiply(0, 100));
    }

    @Test
    @DisplayName("Division should work correctly")
    void testDivision() {
        Calculator calc = new Calculator();
        assertEquals(2, calc.divide(10, 5));
        assertEquals(-1, calc.divide(-5, 5));
        assertEquals(1, calc.divide(-5, -5));
    }

    @Test
    @DisplayName("Division by zero should throw exception")
    void testDivisionByZero() {
        Calculator calc = new Calculator();
        assertThrows(IllegalArgumentException.class, () -> calc.divide(10, 0));
    }
}
