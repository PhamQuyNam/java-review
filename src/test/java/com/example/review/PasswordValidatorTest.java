package com.example.review;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordValidatorTest {

    private final PasswordValidator passwordValidator = new PasswordValidator();

    @Test
    @DisplayName("Ném ngoại lệ khi mật khẩu truyền vào là null")
    void throwsExceptionWhenPasswordIsNull(){
        assertAll(
                () ->  assertThrows(IllegalArgumentException.class, () -> passwordValidator.checkNumberOfChar(null)),
                () ->  assertThrows(IllegalArgumentException.class, () -> passwordValidator.checkEmptyString((null))),
                () ->  assertThrows(IllegalArgumentException.class, () -> passwordValidator.checkMissNumber(null)),
                () ->  assertThrows(IllegalArgumentException.class, () -> passwordValidator.checkMissUppercaseLetters(null)),
                () ->  assertThrows(IllegalArgumentException.class, () -> passwordValidator.checkStringHasWhitespace(null))
        );

    }

    @ParameterizedTest
    @DisplayName("Từ chối khi mật khẩu ngắn hơn 8 kí tự")
    @ValueSource(strings = {"","1","1234567"})
    void rejectPasswordShorterThan8Chars(String password){
        assertFalse(passwordValidator.checkNumberOfChar(password));
    }

    @ParameterizedTest
    @DisplayName("Chấp nhận khi mật khẩu có 8 kí tự trở lên")
    @ValueSource(strings = {"12345678", "123456789"})
    void acceptPasswordWith8OrMoreChars(String password){
        assertTrue(passwordValidator.checkNumberOfChar(password));
    }


    @ParameterizedTest
    @DisplayName("Từ chối mật khẩu khi không có chữ số")
    @ValueSource(strings = {"abcsdfafsdf", "!@#$%^&*()_+"})
    void rejectPasswordWithoutDigits(String password){
        assertFalse(passwordValidator.checkMissNumber(password));
    }

    @ParameterizedTest
    @DisplayName("Chấp nhận mật khẩu khi có chữ số")
    @ValueSource(strings = {"abc123445","123432432423", "ahfbfhf1","1ahbffgfh", "abfj1ahfj"})
    void acceptPasswordWithDigits(String password){
        assertTrue(passwordValidator.checkMissNumber(password));
    }

    @ParameterizedTest
    @DisplayName("Từ chối khi mật khẩu không có chữ in hoa ")
    @ValueSource(strings = {"aghfdjdf", "!@#$%^&*()_+"})
    void rejectPasswordWithoutUppercaseLetters(String password){
        assertFalse(passwordValidator.checkMissUppercaseLetters(password));
    }

    @ParameterizedTest
    @DisplayName("Chấp nhận khi mật khẩu có chữ in hoa")
    @ValueSource(strings = {"Abcdefgh", "abcDefgh", "abcdefgH", "ABCDEFGH"})
    void acceptPasswordWithUppercaseLetters(String password){
        assertTrue(passwordValidator.checkMissUppercaseLetters(password));
    }


    @ParameterizedTest
    @DisplayName("Từ chối khi mật khẩu có khoảng trắng")
    @ValueSource(strings = {"abc bjdfdf", " abcbjdfdf", "abcasdfsdaf ","\t","\n", "\r", "abcas\ndfsda", "abca\tsdfsda", "abcas\rdfsda"})
    void rejectPasswordHaveWhitespace(String password){
        assertFalse(  passwordValidator.checkStringHasWhitespace(password));
    }

    @ParameterizedTest
    @DisplayName("Chấp nhận khi mật khẩu không có khoảng trắng")
    @ValueSource(strings = {"abcbjdfdf"})
    void acceptPasswordWithoutWhitespace(String password){
        assertTrue(passwordValidator.checkStringHasWhitespace(password));
    }
}
