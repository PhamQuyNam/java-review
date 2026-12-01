package com.example.review;

public class PasswordValidator {

    public boolean checkNumberOfChar(String password){
        if(password == null){
            throw  new IllegalArgumentException("Password cannot be null");
        }
        if( password.length()<8) return false;
        return true;
    }

    public boolean checkMissNumber(String password) {
        if(password == null){
            throw  new IllegalArgumentException("Password cannot be null");
        }
        for(char c : password.toCharArray()){
            if(Character.isDigit(c)){
                return true;
            }
        }
        return false;
    }

    public boolean checkMissUppercaseLetters(String password) {
        if(password == null){
            throw  new IllegalArgumentException("Password cannot be null");
        }
        for(char c : password.toCharArray()){
            if(Character.isUpperCase(c)){
                return true;
            }
        }
        return false;
    }

    public boolean checkEmptyString(String password) {
        if(password == null){
            throw  new IllegalArgumentException("Password cannot be null");
        }
        if(password.isEmpty()) return false;
        return true;
    }

    public boolean checkStringHasWhitespace(String password) {
        if(password == null){
            throw  new IllegalArgumentException("Password cannot be null");
        }
        for(char c : password.toCharArray()){
            if(Character.isWhitespace(c)){
                return false;
            }
        }
        return true;
    }
}
