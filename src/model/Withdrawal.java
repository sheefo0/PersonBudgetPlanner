package model;

import exception.InsufficientFundsException;
import exception.InvalidAmountException;

import java.time.LocalDate;

public class Withdrawal extends Transaction {
    public Withdrawal(int id, double amount, LocalDate date, String category, String note) throws InvalidAmountException {
        super(id, amount, date, category, note);

    }

    @Override
    public double applyTo(double currentBalance) throws InsufficientFundsException {
        if (getAmount() > currentBalance) {
            throw new InsufficientFundsException("Insufficient balance for this withdrawal.");
        }
        return currentBalance - getAmount();
    }

    @Override
    public String toString() {
        return "";
    }
}
