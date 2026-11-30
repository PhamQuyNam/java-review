package com.example.review;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class BankAccountTest {
    private final BankAccount bankAccount = new BankAccount(1000000);

    @Test
    @DisplayName("Ném lỗi khởi tạo số dư đầu âm")
    void throwsExceptionInitialBalanceIsNegative(){
         assertThrows(IllegalArgumentException.class, () ->new BankAccount(-10000));
    }


    @ParameterizedTest
    @DisplayName("Ném lỗi số tiền nhận nhỏ hơn 0")
    @ValueSource(longs = {-10000,-1, 0})
    void throwsExceptionDepositAmountIsNegative(long amount){
        assertThrows(IllegalArgumentException.class,()-> bankAccount.deposit(amount));
    }

    @ParameterizedTest
    @DisplayName("Chấp nhận số tiền nhận và cộng vào số dư")
    @ValueSource(longs = {10000})
    void acceptDeposit(long amount){
        BankAccount bankAccountDeposit = new BankAccount(1000000);
        bankAccountDeposit.deposit(amount);
        assertEquals(1000000 + amount, bankAccountDeposit.getBalanceCents());
    }

    @ParameterizedTest
    @DisplayName("Ném lỗi số tiền gửi nhỏ hơn 0")
    @ValueSource(longs = {-10000,-1, 0})
    void throwsExceptionWithdrawAmountIsNegative(long amount){
        assertThrows(IllegalArgumentException.class,()-> bankAccount.withdraw(amount));
    }

    @ParameterizedTest
    @DisplayName("Ném lỗi số tiền gửi lớn hơn số dư và số dư không đổi")
    @ValueSource(longs = {1000001, 20000000})
    void throwsExceptionWithdrawAmountMoreBalance(long amount){
        long balanceBefore = bankAccount.getBalanceCents();
        assertThrows(IllegalStateException.class,()-> bankAccount.withdraw(amount));
        long balanceAfter = bankAccount.getBalanceCents();
        assertEquals(balanceBefore, balanceAfter);
    }

    @ParameterizedTest
    @DisplayName("Chấp nhận số tiền gửi và trừ vào số dư")
    @ValueSource(longs = {10000, 1000000})
    void acceptWithdraw(long amount){
        BankAccount bankAccountWithdraw = new BankAccount(1000000);
        bankAccountWithdraw.withdraw(amount);
        assertEquals(1000000 - amount, bankAccountWithdraw.getBalanceCents());
    }

    @Test
    @DisplayName("Ném lỗi khi target null và không tài khoản nào thay đổi")
    void throwsExceptionTargetNull(){
        long bankAccountBefore = bankAccount.getBalanceCents();
        assertThrows(IllegalArgumentException.class, ()-> bankAccount.transferTo(null, 10000));
        long bankAccountAfter = bankAccount.getBalanceCents();
        assertEquals(bankAccountBefore, bankAccountAfter);
    }

    @ParameterizedTest
    @DisplayName("từ chối cho giao dịch khi rút thất bại với số tiền giao dịch <= 0 và không tài khoản nào thay đổi")
    @ValueSource(longs = {0,-1})
    void rejectTransferWhenWithdrawFails1(long amount){
        BankAccount bankAccountWithdraw = new BankAccount(1000000);
        BankAccount bankAccountDeposit = new BankAccount(1000000);
        long bankAccountWithdrawBefore = bankAccountWithdraw.getBalanceCents();
        long bankAccountDepositBefore = bankAccountDeposit.getBalanceCents();
        assertThrows(IllegalArgumentException.class,()-> bankAccountWithdraw.transferTo(bankAccountDeposit, amount));
        long bankAccountWithdrawAfter = bankAccountWithdraw.getBalanceCents();
        long bankAccountDepositAfter = bankAccountDeposit.getBalanceCents();
        assertEquals(bankAccountWithdrawBefore, bankAccountWithdrawAfter);
        assertEquals(bankAccountDepositBefore, bankAccountDepositAfter);
    }

    @ParameterizedTest
    @DisplayName("từ chối cho giao dịch khi rút thất bại với số tiền giao dịch lơn hơn số dư và không tài khoản nào thay đổi")
    @ValueSource(longs = {1000001, 1000000000})
    void rejectTranferWhenWithdrawFails2(long amount){
        BankAccount bankAccountWithdraw = new BankAccount(1000000);
        BankAccount bankAccountDeposit = new BankAccount(1000000);
        long bankAccountWithdrawBefore = bankAccountWithdraw.getBalanceCents();
        long bankAccountDepositBefore = bankAccountDeposit.getBalanceCents();
        assertThrows(IllegalStateException.class,()-> bankAccountWithdraw.transferTo(bankAccountDeposit, amount));
        long bankAccountWithdrawAfter = bankAccountWithdraw.getBalanceCents();
        long bankAccountDepositAfter = bankAccountDeposit.getBalanceCents();
        assertEquals(bankAccountWithdrawBefore, bankAccountWithdrawAfter);
        assertEquals(bankAccountDepositBefore, bankAccountDepositAfter);
    }



}
