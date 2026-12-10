package service;

import exception.InsufficientFundsException;
import exception.InvalidAmountException;
import exception.InvalidPlanDateException;
import model.ActionItem;
import model.BudgetAccount;
import model.Deposit;
import model.SavingsPlan;
import model.Transaction;
import model.Withdrawal;
import strategy.ForecastStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BudgetService {
    private static final int UPCOMING_DEADLINE_DAYS = 7;
    private static final double LOW_BALANCE_THRESHOLD = 100.0;

    private final BudgetAccount account;
    private ForecastStrategy forecastStrategy;
    private int nextTransactionId;
    private int nextPlanId;

    public BudgetService(BudgetAccount account, ForecastStrategy forecastStrategy) {
        if (account == null || forecastStrategy == null) {
            throw new IllegalArgumentException("Account and forecast strategy cannot be null.");
        }
        this.account = account;
        this.forecastStrategy = forecastStrategy;
        this.nextTransactionId = 1;
        this.nextPlanId = 1;
    }

    public void setForecastStrategy(ForecastStrategy forecastStrategy) {
        if (forecastStrategy == null) {
            throw new IllegalArgumentException("Forecast strategy cannot be null.");
        }
        this.forecastStrategy = forecastStrategy;
    }

    // Feature 1: Withdraw money
    public Withdrawal withdraw(double amount, String category, String note)
            throws InvalidAmountException, InsufficientFundsException {
        Withdrawal withdrawal = new Withdrawal(nextTransactionId, amount, LocalDate.now(), category, note);
        account.addTransaction(withdrawal);
        nextTransactionId++;
        return withdrawal;
    }

    // Feature 2: Deposit money
    public Deposit deposit(double amount, String category, String note)
            throws InvalidAmountException, InsufficientFundsException {
        Deposit deposit = new Deposit(nextTransactionId, amount, LocalDate.now(), category, note);
        account.addTransaction(deposit);
        nextTransactionId++;
        return deposit;
    }

    // Feature 3: Create a savings plan & allocate funds to it
    public SavingsPlan createPlan(String planName, double targetAmount, LocalDate endDate)
            throws InvalidAmountException, InvalidPlanDateException {
        SavingsPlan plan = new SavingsPlan(nextPlanId, planName, targetAmount, LocalDate.now(), endDate);
        account.addSavingPlan(plan);
        nextPlanId++;
        return plan;
    }

    public void contributeToPlan(int planId, double amount)
            throws InvalidAmountException, InsufficientFundsException {
        account.allocateToPlan(planId, amount);
    }

    // Feature 4: Check balances & history
    public double getTotalBalance() throws InsufficientFundsException {
        return account.getTotalBalance();
    }

    public double getReservedBalance() {
        return account.getReservedBalance();
    }

    public double getAvailableBalance() throws InsufficientFundsException {
        return account.getAvailableBalance();
    }

    public List<Transaction> getTransactions() {
        return account.getTransactions();
    }

    public List<SavingsPlan> getSavingsPlans() {
        return account.getSavingsPlans();
    }

    // Feature 5: Check if the user needs to do anything else
    public List<ActionItem> checkPendingActions(LocalDate currentDate) throws InsufficientFundsException {
        if (currentDate == null) {
            throw new IllegalArgumentException("Current date cannot be null.");
        }

        List<ActionItem> actions = new ArrayList<>();

        for (SavingsPlan plan : account.getSavingsPlans()) {
            if (plan.isComplete()) {
                continue;
            }

            long daysLeft = plan.getDaysRemaining(currentDate);

            if (daysLeft < 0) {
                actions.add(new ActionItem(
                        "Overdue Plan: " + plan.getPlanName(),
                        "Passed end date (" + plan.getEndDate() + "). Still need " + String.format("%.2f", plan.getRemainingAmount()),
                        true
                ));
            } else if (forecastStrategy.isBehindSchedule(plan, currentDate)) {
                double dailyNeeded = forecastStrategy.calculateRequiredDailySaving(plan, currentDate);
                actions.add(new ActionItem(
                        "Behind Schedule: " + plan.getPlanName(),
                        "Save " + String.format("%.2f", dailyNeeded) + " per day to finish on time.",
                        true
                ));
            } else if (daysLeft <= UPCOMING_DEADLINE_DAYS) {
                actions.add(new ActionItem(
                        "Due Soon: " + plan.getPlanName(),
                        "On pace, but ends in " + daysLeft + " day(s) on " + plan.getEndDate() + ".",
                        false
                ));
            }
        }

        if (account.getReservedBalance() > 0 && account.getAvailableBalance() < LOW_BALANCE_THRESHOLD) {
            actions.add(new ActionItem(
                    "Low Free Balance",
                    "Available cash is down to " + String.format("%.2f", account.getAvailableBalance()),
                    false
            ));
        }

        return actions;
    }
}