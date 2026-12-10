package model;

import exception.InvalidAmountException;
import java.util.Collections;
import exception.InsufficientFundsException;
import java.util.List;
import java.util.ArrayList;
public class BudgetAccount {
    private final String accountName;
    private final List<Transaction> transactions;
    private final List <SavingsPlan> savingPlan;

    public BudgetAccount(String accountName, List<Transaction> transactions, List<SavingsPlan> savingPlan) {
        this.accountName = accountName;
        this.transactions = transactions;
        this.savingPlan = savingPlan;
    }

    public double getTotalBalance() throws InsufficientFundsException{
        double balance =0.0;
        for (Transaction t : transactions){
            balance = t.applyTo(balance);
        }
        return balance;
    }

    public double getReservedBalance(){
        double reserved = 0.0;
        for (SavingsPlan plan : savingPlan){
            if (!plan.isComplete()){
                reserved +=plan.getCurrentSaved();
            }
        }
        return reserved;
    }

    public double getAvailableBalance() throws InsufficientFundsException{
        return getTotalBalance() - getReservedBalance();
    }

    public void addTransaction(Transaction transaction) throws InsufficientFundsException{
        if (transaction == null) {
            throw new IllegalArgumentException("the transaction can not be null");
        }
        transaction.applyTo(getAvailableBalance());
        transactions.add(transaction);
    }

    public void addSavingPlan(SavingsPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("the saving plan can not be null");
        }
        savingPlan.add(plan);
    }

    public void allocateToPlan(int planId, double amount) throws InvalidAmountException, InsufficientFundsException {
        if (amount > getAvailableBalance()) {
            throw new InsufficientFundsException("not enough balance to allocate this plan");
        }
        for (SavingsPlan plan : savingPlan){
            if (plan.getId() == planId) {
                plan.allocateFunds(amount);
                return;
            }
        }throw new IllegalArgumentException("No savings plan found with ID: " + planId);
    }
    public List<Transaction> getTransactions(){
        return Collections.unmodifiableList(transactions);
    }

    public List<SavingsPlan> getSavingsPlans() {
        return Collections.unmodifiableList(savingPlan);
    }
}
