package strategy;

import model.SavingsPlan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LinearPaceStrategy implements ForecastStrategy{

    @Override
    public double calculateRequiredDailySaving(SavingsPlan plan, LocalDate currentDate) {
        if (plan.isComplete()){
            return 0.0;

        }
        long daysLeft = plan.getDaysRemaining(currentDate);
        if (daysLeft <= 0){
            return plan.getRemainingAmount();
        }
        return plan.getRemainingAmount() / daysLeft;
    }
    @Override
    public boolean isBehindSchedule(SavingsPlan plan, LocalDate currentDate) {
        if (plan.isComplete()){
            return false;
        }
        long totalDays = ChronoUnit.DAYS.between(plan.getStartDate(), plan.getEndDate());
        long elapsedDays = ChronoUnit.DAYS.between(plan.getStartDate() , currentDate);
        if (elapsedDays <= 0) {
            return false;
        }
        if (elapsedDays >= totalDays){
            return true;
        }
        double expectedSaved = plan.getTargetAmount() * ((double) elapsedDays / totalDays);
        return plan.getCurrentSaved() < expectedSaved;
    }
}


