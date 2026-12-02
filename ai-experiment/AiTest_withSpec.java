package mn.edu.must.sqat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AiScholarshipCalculatorTest {

    private ScholarshipCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new ScholarshipCalculator();
    }

    // ---------- letterGrade ----------

    @Test
    @DisplayName("letterGrade: A range")
    void letterGradeA() {
        assertEquals("A", calc.letterGrade(100));
        assertEquals("A", calc.letterGrade(95));
        assertEquals("A", calc.letterGrade(90));
    }

    @Test
    @DisplayName("letterGrade: B range")
    void letterGradeB() {
        assertEquals("B", calc.letterGrade(89.99));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("B", calc.letterGrade(80));
    }

    @Test
    @DisplayName("letterGrade: C range")
    void letterGradeC() {
        assertEquals("C", calc.letterGrade(79.99));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("C", calc.letterGrade(70));
    }

    @Test
    @DisplayName("letterGrade: D range")
    void letterGradeD() {
        assertEquals("D", calc.letterGrade(69.99));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("D", calc.letterGrade(60));
    }

    @Test
    @DisplayName("letterGrade: F range")
    void letterGradeF() {
        assertEquals("F", calc.letterGrade(59.99));
        assertEquals("F", calc.letterGrade(30));
        assertEquals("F", calc.letterGrade(0));
    }

    @Test
    @DisplayName("letterGrade: out of range throws")
    void letterGradeInvalid() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-0.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(100.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ---------- gpa ----------

    @Test
    @DisplayName("gpa: null throws")
    void gpaNull() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
    }

    @Test
    @DisplayName("gpa: empty throws")
    void gpaEmpty() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[0]));
    }

    @Test
    @DisplayName("gpa: single scores for each letter")
    void gpaSingleScores() {
        assertEquals(4.0, calc.gpa(new double[]{95}), 1e-9);
        assertEquals(3.0, calc.gpa(new double[]{85}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{75}), 1e-9);
        assertEquals(1.0, calc.gpa(new double[]{65}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);
    }

    @Test
    @DisplayName("gpa: mixed grades average")
    void gpaMixed() {
        // A,B,C,D,F -> (4+3+2+1+0)/5 = 2.0
        assertEquals(2.0, calc.gpa(new double[]{90, 80, 70, 60, 59}), 1e-9);
        // A,A,B -> 11/3
        assertEquals(11.0 / 3.0, calc.gpa(new double[]{100, 91, 80}), 1e-9);
    }

    @Test
    @DisplayName("gpa: invalid score inside array throws")
    void gpaInvalidScore() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{90, 101}));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{-5, 80}));
    }

    // ---------- scholarship ----------

    @Test
    @DisplayName("scholarship: violation gives 0")
    void scholarshipViolation() {
        assertEquals(0, calc.scholarship(4.0, 20, true));
        assertEquals(0, calc.scholarship(3.0, 0, true));
    }

    @Test
    @DisplayName("scholarship: 100% tier")
    void scholarship100() {
        assertEquals(100, calc.scholarship(3.8, 15, false));
        assertEquals(100, calc.scholarship(4.0, 30, false));
    }

    @Test
    @DisplayName("scholarship: 100% tier boundaries fall to lower tiers")
    void scholarship100Boundaries() {
        assertEquals(70, calc.scholarship(3.8, 14, false));
        assertEquals(70, calc.scholarship(3.79, 15, false));
    }

    @Test
    @DisplayName("scholarship: 70% tier")
    void scholarship70() {
        assertEquals(70, calc.scholarship(3.4, 12, false));
        assertEquals(70, calc.scholarship(3.6, 13, false));
    }

    @Test
    @DisplayName("scholarship: 70% tier boundaries fall to 50")
    void scholarship70Boundaries() {
        assertEquals(50, calc.scholarship(3.4, 11, false));
        assertEquals(50, calc.scholarship(3.39, 12, false));
    }

    @Test
    @DisplayName("scholarship: 50% tier")
    void scholarship50() {
        assertEquals(50, calc.scholarship(3.0, 0, false));
        assertEquals(50, calc.scholarship(3.2, 18, false));
    }

    @Test
    @DisplayName("scholarship: below 3.0 gives 0")
    void scholarshipZero() {
        assertEquals(0, calc.scholarship(2.99, 20, false));
        assertEquals(0, calc.scholarship(0, 0, false));
    }

    @Test
    @DisplayName("scholarship: invalid inputs throw")
    void scholarshipInvalid() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.5, -1, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(5, 10, true));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.5, -1, true));
    }

    @Test
    @DisplayName("scholarship: valid extreme boundaries")
    void scholarshipExtremes() {
        assertDoesNotThrow(() -> calc.scholarship(0, 0, false));
        assertDoesNotThrow(() -> calc.scholarship(4, 0, false));
    }
}
