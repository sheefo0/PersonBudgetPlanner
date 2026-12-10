package model;

import exception.InvalidAmountException;

import java.time.LocalDate;

public class Deposit extends Transaction {
    public Deposit (int id, double amount, LocalDate date, String category, String note) throws InvalidAmountException {
        super(id, amount, date, category, note);
    }

    @Override
    public double applyTo(double currentBalance){

        return currentBalance + getAmount();
    }

    @Override
    public String toString() {
        return "";
    }
}
