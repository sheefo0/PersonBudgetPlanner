package model;
import java.time.LocalDate;
import java.util.Locale;
import exception.InvalidAmountException;
import exception.InsufficientFundsException;

public abstract class Transaction{
    private final int id;
    private final double amount;
    private final LocalDate date;
    private final String category;
    private final String note;

    public Transaction (int id, double amount, LocalDate date, String category, String note) throws InvalidAmountException {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.note = note;

        if (amount <= 0){
            throw new InvalidAmountException("The amount must be greater than 0");
        }
    }

    public int getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public String getNote() {
        return note;
    }

    public abstract double applyTo(double currentBalance) throws InsufficientFundsException;


    public abstract String toString ();
}