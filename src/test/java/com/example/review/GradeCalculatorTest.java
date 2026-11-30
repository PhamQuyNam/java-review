package com.example.review;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class GradeCalculatorTest {

    private final GradeCalculator gradeCalculator = new GradeCalculator();

    @ParameterizedTest
    @DisplayName("Quy đổi đúng thang điểm từ 0-100 sang điểm chữ A, B, C, F")
    @CsvSource({
            "100, A", "90, A", "89, B", "80, B",
            "79, C", "70, C", "69, F", "0, F"
    })
    void returnsExpectedGrade(int score, String expected){
        assertEquals(expected, gradeCalculator.grade(score));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void rejectsScoreOutOfRange(int score){
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class, () ->
                        gradeCalculator.grade(score));
        assertEquals("Score must be between 0 and 100", ex.getMessage());
    }

    @Test
    void gradesTwoScoresInOneTest(){
        assertAll(
                () -> assertEquals("A", gradeCalculator.grade(95)),
                () -> assertEquals("F", gradeCalculator.grade(10))
        );
    }

    @Test
    void devidesTwoScoresInOneTest(){
        assertThrows(ArithmeticException.class, () ->gradeCalculator.divide(1,0));
    }

     @Test
    void averagesInOneTest(){
        assertEquals(2.5, gradeCalculator.average(2,3), 1e-9);
     }
     @DisplayName("Kiểm thử tất cả các test")
     @Test
    void testAll(){
        assertAll(
                () -> assertEquals("A", gradeCalculator.grade(95)),
                () -> assertThrows(ArithmeticException.class, () -> gradeCalculator.divide(1,0)),
                () -> assertEquals(1.5, gradeCalculator.average(1 , 2), 1e-9)
        );
     }
}
