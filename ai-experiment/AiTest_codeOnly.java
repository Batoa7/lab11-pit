package mn.edu.must.sqat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class AiScholarshipCalculatorTest {

    private ScholarshipCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new ScholarshipCalculator();
    }

    // ---------- letterGrade ----------

    @ParameterizedTest
    @CsvSource({
        "100, A", "95, A", "90, A",
        "89.99, B", "85, B", "80, B",
        "79.99, C", "75, C", "70, C",
        "69.99, D", "65, D", "60, D",
        "59.99, F", "30, F", "0, F"
    })
    void letterGrade_mapsScoresToLetters(double score, String expected) {
        assertEquals(expected, calc.letterGrade(score));
    }

    @Test
    void letterGrade_negativeScoreThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-0.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-50));
    }

    @Test
    void letterGrade_scoreAbove100Throws() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(100.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(150));
    }

    @Test
    void letterGrade_nanIsNotRejectedAndFallsToF() {
        // NaN fails every comparison, so it is neither rejected nor >= any threshold
        assertEquals("F", calc.letterGrade(Double.NaN));
    }

    // ---------- gpa ----------

    @Test
    void gpa_nullThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
    }

    @Test
    void gpa_emptyThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[0]));
    }

    @Test
    void gpa_invalidScoreThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{90, 101}));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{-1, 80}));
    }

    @Test
    void gpa_singleScoreForEachGrade() {
        assertEquals(4.0, calc.gpa(new double[]{95}), 1e-9);
        assertEquals(3.0, calc.gpa(new double[]{85}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{75}), 1e-9);
        assertEquals(1.0, calc.gpa(new double[]{65}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);
    }

    @Test
    void gpa_mixedScoresAverage() {
        // A(4) + B(3) + C(2) + D(1) + F(0) = 10 / 5 = 2.0
        assertEquals(2.0, calc.gpa(new double[]{95, 85, 75, 65, 10}), 1e-9);
    }

    @Test
    void gpa_nonIntegerAverage() {
        // 4 + 3 = 7 / 2 = 3.5
        assertEquals(3.5, calc.gpa(new double[]{90, 80}), 1e-9);
        // 4 + 4 + 3 = 11 / 3
        assertEquals(11.0 / 3.0, calc.gpa(new double[]{100, 90, 89}), 1e-9);
    }

    @Test
    void gpa_allPerfectAndAllFailing() {
        assertEquals(4.0, calc.gpa(new double[]{100, 90, 99}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{0, 59, 20}), 1e-9);
    }

    @Test
    void gpa_boundaryScoresInArray() {
        // 90->A(4), 80->B(3), 70->C(2), 60->D(1) => 10 / 4 = 2.5
        assertEquals(2.5, calc.gpa(new double[]{90, 80, 70, 60}), 1e-9);
    }

    // ---------- scholarship ----------

    @Test
    void scholarship_violationAlwaysZero() {
        assertEquals(0, calc.scholarship(4.0, 30, true));
        assertEquals(0, calc.scholarship(3.5, 12, true));
        assertEquals(0, calc.scholarship(3.0, 0, true));
    }

    @Test
    void scholarship_full100() {
        assertEquals(100, calc.scholarship(4.0, 20, false));
        assertEquals(100, calc.scholarship(3.8, 15, false)); // exact boundaries
    }

    @Test
    void scholarship_highGpaButFewCreditsFallsToLowerTier() {
        // gpa >= 3.8 but credits < 15 -> 70 if credits >= 12
        assertEquals(70, calc.scholarship(3.9, 14, false));
        assertEquals(70, calc.scholarship(3.8, 12, false));
        // credits < 12 -> falls to 50
        assertEquals(50, calc.scholarship(3.9, 11, false));
    }

    @Test
    void scholarship_70Percent() {
        assertEquals(70, calc.scholarship(3.4, 12, false)); // exact boundaries
        assertEquals(70, calc.scholarship(3.79, 20, false));
    }

    @Test
    void scholarship_justBelowTierBoundaries() {
        assertEquals(70, calc.scholarship(3.79, 15, false)); // gpa just below 3.8
        assertEquals(50, calc.scholarship(3.39, 12, false)); // gpa just below 3.4
        assertEquals(50, calc.scholarship(3.4, 11, false));  // credits just below 12
    }

    @Test
    void scholarship_50Percent() {
        assertEquals(50, calc.scholarship(3.0, 0, false));
        assertEquals(50, calc.scholarship(3.2, 5, false));
        assertEquals(50, calc.scholarship(3.39, 30, false));
    }

    @Test
    void scholarship_belowThresholdIsZero() {
        assertEquals(0, calc.scholarship(2.99, 20, false));
        assertEquals(0, calc.scholarship(0.0, 0, false));
    }

    @Test
    void scholarship_invalidGpaThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
    }

    @Test
    void scholarship_negativeCreditsThrows() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.5, -1, false));
    }

    @Test
    void scholarship_validationHappensBeforeViolationCheck() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(5.0, 10, true));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -5, true));
    }

    @Test
    void scholarship_gpaBoundsAreInclusive() {
        assertEquals(0, calc.scholarship(0.0, 0, false));
        assertEquals(100, calc.scholarship(4.0, 15, false));
    }
}
