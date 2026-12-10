package strategy;

import model.SavingsPlan;

import java.time.LocalDate;

import java.time.temporal.ChronoUnit;

public class StrictBufferStrategy implements ForecastStrategy{

    private static final double BUFFER_MULTIPLIER = 1.15;


    @Override
    public double calculateRequiredDailySaving(SavingsPlan plan, LocalDate currentDate) {
        if (plan.isComplete()) {
            return 0.0;
        }
        long daysLift = plan.getDaysRemaining(currentDate);

        if (daysLift <= 0 ){
            return plan.getDaysRemaining(currentDate);
        }
        double bufferDaily = (plan.getRemainingAmount() / daysLift) * BUFFER_MULTIPLIER;

        return Math.min (plan.getRemainingAmount() , bufferDaily );
    }

    @Override
    public boolean isBehindSchedule(SavingsPlan plan, LocalDate currentDate) {
        if (plan.isComplete()) {
            return false;
        }
        long totalDays = ChronoUnit.DAYS.between(plan.getStartDate(), plan.getEndDate());
        long elapsedDays = ChronoUnit.DAYS.between( plan.getStartDate() , currentDate);

        if (elapsedDays <= 0 ) {
            return false;
        }
        if (elapsedDays >= totalDays) {
            return true;
        }

        double bufferedExpected = plan.getTargetAmount() * ((double)elapsedDays / totalDays) * BUFFER_MULTIPLIER;

        double targetBenchmark = Math.min(plan.getTargetAmount() , bufferedExpected);

        return plan.getCurrentSaved() < targetBenchmark;
    }

}
