package strategy;

import model.SavingsPlan;
import java.time.LocalDate;

public interface ForecastStrategy {

    double calculateRequiredDailySaving (SavingsPlan plan, LocalDate currentDate);

    boolean isBehindSchedule(SavingsPlan plan, LocalDate currentDate);
}
