package com.example.review;

public class BankAccount {
    private long balanceCents;

    public BankAccount(long initialCents) {
        if (initialCents < 0) {
            throw new IllegalArgumentException("Initial balance must not be negative");
        }
        this.balanceCents = initialCents;
    }

    public long getBalanceCents() {
        return balanceCents;
    }

    public void deposit(long cents){
        if (cents <= 0) {
            throw new IllegalArgumentException("Deposit must not be negative");
        }
        balanceCents += cents;
    }
    public void withdraw(long cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("Withdrawal must be positive");
        }
        if (cents > balanceCents) {
            throw new IllegalStateException("Insufficient funds");
        }
        balanceCents -= cents;
    }

    public void transferTo(BankAccount target, long cents) {
        if(target == null){
            throw new IllegalArgumentException("Target account must not be null");
        }
        if(cents <= 0){
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if(cents > balanceCents){
            throw new IllegalStateException("Insufficient funds");
        }
        withdraw(cents);
        target.deposit(cents);
    }
}
