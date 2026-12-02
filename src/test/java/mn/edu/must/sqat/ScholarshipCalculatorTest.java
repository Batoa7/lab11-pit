package mn.edu.must.sqat;

// ЛАБ 11-ийн ЭХЛЭЛИЙН тестийн багц.
// АНХААР: Энэ багц JaCoCo-гоор Line 100% (Branch 38/41) өгдөг —
// гэхдээ assertion-ууд нь ЗОРИУДААР СУЛ бичигдсэн.
// Таны даалгавар: PIT-ээр амьд үлдсэн мутантуудыг олж,
// тестүүдийг ХҮЧТЭЙ болгож mutation score-ийг өсгөх.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ---- letterGrade: бүх салааг дайрдаг, гэхдээ юу ч нарийн шалгадаггүй ----

    // B1: assertNotNull -> ЯГ утгын assertEquals
    @Test
    void letterGrade_returnsSomethingForAllRanges() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ---- gpa: давталт, switch-ийн бүх салаа — гэхдээ зөвхөн муж шалгана ----

    @Test
    void gpa_isAlwaysInRange() {
        double g1 = calc.gpa(new double[]{95, 85});
        double g2 = calc.gpa(new double[]{75, 65});
        double g3 = calc.gpa(new double[]{40});
        // B1: assertTrue(муж) -> ЯГ утгын assertEquals
        assertEquals(3.5, g1, 1e-9);   // (4 + 3) / 2
        assertEquals(1.5, g2, 1e-9);   // (2 + 1) / 2
        assertEquals(0.0, g3, 1e-9);   // F -> 0
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ---- scholarship: бүх дүрмийн салаа — гэхдээ зөвхөн муж шалгана ----

    @Test
    void scholarship_isAlwaysValidPercent() {
        int s1 = calc.scholarship(3.9, 16, false);
        int s2 = calc.scholarship(3.5, 13, false);
        int s3 = calc.scholarship(3.1, 5, false);
        int s4 = calc.scholarship(2.0, 1, false);
        int s5 = calc.scholarship(4.0, 20, true);
        // B1: assertTrue(муж) -> ЯГ утгын assertEquals
        assertEquals(100, s1);
        assertEquals(70, s2);
        assertEquals(50, s3);
        assertEquals(0, s4);
        assertEquals(0, s5);
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }

    // ================================================================
    // B2: ЗААГ УТГЫН ТЕСТҮҮД
    // ================================================================

    // ---- letterGrade: 90/89.99, 80/79.99, 70/69.99, 60/59.99, 0, 100 ----

    @Test
    void letterGrade_boundary_90() {
        assertEquals("A", calc.letterGrade(90));
        assertEquals("B", calc.letterGrade(89.99));
    }

    @Test
    void letterGrade_boundary_80() {
        assertEquals("B", calc.letterGrade(80));
        assertEquals("C", calc.letterGrade(79.99));
    }

    @Test
    void letterGrade_boundary_70() {
        assertEquals("C", calc.letterGrade(70));
        assertEquals("D", calc.letterGrade(69.99));
    }

    @Test
    void letterGrade_boundary_60() {
        assertEquals("D", calc.letterGrade(60));
        assertEquals("F", calc.letterGrade(59.99));
    }

    @Test
    void letterGrade_inputLimits_0_and_100_areValid() {
        assertEquals("F", calc.letterGrade(0));
        assertEquals("A", calc.letterGrade(100));
    }

    @Test
    void letterGrade_justOutsideLimits_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-0.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(100.01));
    }

    // ---- gpa: switch-ийн бүх үсгэн дүн тус бүрдээ ----

    @Test
    void gpa_eachLetter_singleScore() {
        assertEquals(4.0, calc.gpa(new double[]{90}), 1e-9);    // A
        assertEquals(3.0, calc.gpa(new double[]{80}), 1e-9);    // B
        assertEquals(2.0, calc.gpa(new double[]{70}), 1e-9);    // C
        assertEquals(1.0, calc.gpa(new double[]{60}), 1e-9);    // D
        assertEquals(0.0, calc.gpa(new double[]{59.99}), 1e-9); // F
    }

    @Test
    void gpa_allLetters_average() {
        // (4 + 3 + 2 + 1 + 0) / 5 = 2.0
        assertEquals(2.0, calc.gpa(new double[]{100, 89.99, 79.99, 69.99, 0}), 1e-9);
    }

    // ---- scholarship: 3.8/15, 3.4/12, 3.0 заагууд ----

    @Test
    void scholarship_boundary_38_15() {
        assertEquals(100, calc.scholarship(3.8, 15, false));
        assertEquals(70, calc.scholarship(3.79, 15, false));
        assertEquals(70, calc.scholarship(3.8, 14, false));
    }

    @Test
    void scholarship_boundary_34_12() {
        assertEquals(70, calc.scholarship(3.4, 12, false));
        assertEquals(50, calc.scholarship(3.39, 12, false));
        assertEquals(50, calc.scholarship(3.4, 11, false));
    }

    @Test
    void scholarship_boundary_30() {
        assertEquals(50, calc.scholarship(3.0, 0, false));
        assertEquals(0, calc.scholarship(2.99, 20, false));
    }

    // ---- scholarship: оролтын хязгаар (gpa 0 ба 4, credits 0) ----

    @Test
    void scholarship_inputLimits_areValid() {
        assertEquals(0, calc.scholarship(0.0, 0, false));
        assertEquals(100, calc.scholarship(4.0, 15, false));
        assertEquals(0, calc.scholarship(4.0, 15, true));
    }

    @Test
    void scholarship_justOutsideLimits_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.01, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.01, 10, false));
    }
}
