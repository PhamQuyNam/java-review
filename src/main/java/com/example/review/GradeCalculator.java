package com.example.review;

import java.security.PublicKey;

public class GradeCalculator  {
    public String grade(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100");
        }
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        return "F";
    }

    // divide
    public int divide(int a, int b){
        return a / b;
    }

    // average
    public double average(int... values){
        if(values == null || values.length == 0) {
          throw new IllegalArgumentException("Number of values must be greater than 0");
        }
        int sum = 0;
        for(int i:values){
            sum += i;
        }
        return (double)sum/values.length;
    }
}
