package model;

import exception.InvalidAmountException;
import exception.InvalidPlanDateException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SavingsPlan {
    private final int id;
    private final String planName;
    private final double targetAmount;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private double currentSaved;

    public SavingsPlan (int id, String planName, double targetAmount, LocalDate startDate, LocalDate endDate) throws InvalidAmountException, InvalidPlanDateException {
        this.id = id;
        this.planName = planName;
        this.targetAmount = targetAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.currentSaved = 0.0;

        if (planName == null || planName.trim().isEmpty()) {
            throw new IllegalArgumentException("The plan must have a name.");
        }
        if (targetAmount <= 0){
            throw new InvalidAmountException("Target can not be negative.");
        }
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new InvalidPlanDateException("End date must be after the start date.");
        }
    }

    public double allocateFunds(double amount) throws InvalidAmountException {
        if (amount < 0){
            throw new InvalidAmountException("The amount must be positive.");

        }
        return currentSaved += amount;
    }

    public double getRemainingAmount(){
        return Math.max(0.0, targetAmount - currentSaved);
    }

    public boolean isComplete(){
        return currentSaved >= targetAmount;
    }

    public Long getDaysRemaining(LocalDate currentDate){
        return ChronoUnit.DAYS.between(currentDate,endDate);
    }

    public double getProgressPercentage(){
        return Math.min(100.0, currentSaved / targetAmount);
    }

    public int getId() {
        return id;
    }

    public String getPlanName() {
        return planName;
    }

    public double getCurrentSaved() {
        return currentSaved;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    @Override
    public String toString(){
        return "";
    }
}

