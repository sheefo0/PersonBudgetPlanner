import model.BudgetAccount;
import repository.BudgetRepository;
import service.BudgetService;
import strategy.LinearPaceStrategy;
import ui.ConsoleMenu;

import java.io.IOException;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        BudgetAccount account = new BudgetAccount("Personal Budget", new ArrayList<>(), new ArrayList<>());
        BudgetRepository repository = new BudgetRepository("budget_data.txt");

        try {
            repository.load(account);
            System.out.println("Loaded previous budget data.");
        } catch (IOException e) {
            System.out.println("Starting fresh (could not load previous file: " + e.getMessage() + ")");
        }

        BudgetService service = new BudgetService(account, new LinearPaceStrategy());
        ConsoleMenu menu = new ConsoleMenu(service, repository, account);
        menu.start();
    }
}