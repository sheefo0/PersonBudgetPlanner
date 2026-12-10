package ui;

import exception.*;
import model.*;
import repository.BudgetRepository;
import service.BudgetService;
import strategy.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final BudgetService service;
    private final BudgetRepository repository;
    private final BudgetAccount account;
    private final Scanner scanner;

    public ConsoleMenu(BudgetService service, BudgetRepository repository, BudgetAccount account) {
        this.service = service;
        this.repository = repository;
        this.account = account;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        handleWithdraw();
                        break;
                    case "2":
                        handleDeposit();
                        break;
                    case "3":
                        handleCreatePlan();
                        break;
                    case "4":
                        handleAllocateToPlan();
                        break;
                    case "5":
                        handleViewBalanceAndDetails();
                        break;
                    case "6":
                        handleCheckPendingActions();
                        break;
                    case "7":
                        handleSwitchStrategy();
                        break;
                    case "8":
                        handleSaveAndExit();
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option. Please choose a number from 1 to 8.");
                }
            } catch (InvalidAmountException | InsufficientFundsException | InvalidPlanDateException e) {
                System.out.println("Operation rejected: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please enter numeric values.");
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD (e.g., 2026-12-31).");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File error while saving: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n========= PERSONAL BUDGET PLANNER =========");
        System.out.println("1. Withdraw money");
        System.out.println("2. Deposit money");
        System.out.println("3. Create a savings plan");
        System.out.println("4. Allocate money to a savings plan");
        System.out.println("5. Check balance, plans & history");
        System.out.println("6. Check if I need to do anything else");
        System.out.println("7. Switch forecast strategy (Linear / Strict)");
        System.out.println("8. Save and Exit");
        System.out.print("Choose an option (1-8): ");
    }

    private void handleWithdraw() throws InvalidAmountException, InsufficientFundsException {
        System.out.print("Enter withdrawal amount: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Enter category (e.g., Food, Rent, Transport): ");
        String category = scanner.nextLine().trim();
        System.out.print("Enter note: ");
        String note = scanner.nextLine().trim();

        service.withdraw(amount, category, note);
        System.out.printf("Withdrawal of %.2f recorded successfully.%n", amount);
    }

    private void handleDeposit() throws InvalidAmountException, InsufficientFundsException {
        System.out.print("Enter deposit amount: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Enter category (e.g., Salary, Gift, Freelance): ");
        String category = scanner.nextLine().trim();
        System.out.print("Enter note: ");
        String note = scanner.nextLine().trim();

        service.deposit(amount, category, note);
        System.out.printf("Deposit of %.2f recorded successfully.%n", amount);
    }

    private void handleCreatePlan() throws InvalidAmountException, InvalidPlanDateException {
        System.out.print("Enter savings plan name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter target amount: ");
        double target = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Enter target end date (YYYY-MM-DD): ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine().trim());

        SavingsPlan plan = service.createPlan(name, target, endDate);
        System.out.println("Created plan #" + plan.getId() + ": " + plan.getPlanName() + " (Target: " + plan.getTargetAmount() + ")");
    }

    private void handleAllocateToPlan() throws InvalidAmountException, InsufficientFundsException {
        List<SavingsPlan> plans = service.getSavingsPlans();
        if (plans.isEmpty()) {
            System.out.println("No savings plans found. Create one first (Option 3).");
            return;
        }

        for (SavingsPlan p : plans) {
            System.out.printf("ID #%d | %s | Saved: %.2f / %.2f%n",
                    p.getId(), p.getPlanName(), p.getCurrentSaved(), p.getTargetAmount());
        }

        System.out.print("Enter plan ID to allocate funds to: ");
        int planId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Enter amount to allocate: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());

        service.contributeToPlan(planId, amount);
        System.out.printf("Allocated %.2f to plan #%d.%n", amount, planId);
    }

    private void handleViewBalanceAndDetails() throws InsufficientFundsException {
        System.out.println("\n--- ACCOUNT SUMMARY ---");
        System.out.printf("Total Balance:     %.2f%n", service.getTotalBalance());
        System.out.printf("Reserved in Plans: %.2f%n", service.getReservedBalance());
        System.out.printf("Available to Spend:%.2f%n", service.getAvailableBalance());

        System.out.println("\n--- SAVINGS PLANS ---");
        List<SavingsPlan> plans = service.getSavingsPlans();
        if (plans.isEmpty()) {
            System.out.println("No savings plans yet.");
        } else {
            for (SavingsPlan p : plans) {
                String status = p.isComplete() ? "COMPLETE" : "IN PROGRESS";
                System.out.printf("#%d %s: %.2f / %.2f (Due: %s) [%s]%n",
                        p.getId(), p.getPlanName(), p.getCurrentSaved(), p.getTargetAmount(), p.getEndDate(), status);
            }
        }

        System.out.println("\n--- RECENT TRANSACTIONS ---");
        List<Transaction> transactions = service.getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("No transactions recorded yet.");
        } else {
            for (Transaction t : transactions) {
                String type = (t instanceof Deposit) ? "+" : "-";
                System.out.printf("#%d [%s] %s%.2f | %s (%s)%n",
                        t.getId(), t.getDate(), type, t.getAmount(), t.getCategory(), t.getNote());
            }
        }
    }

    private void handleCheckPendingActions() throws InsufficientFundsException {
        List<ActionItem> actions = service.checkPendingActions(LocalDate.now());
        System.out.println("\n--- ACTION ITEMS & REMINDERS ---");

        if (actions.isEmpty()) {
            System.out.println("You are all caught up! No pending actions right now.");
            return;
        }

        for (ActionItem item : actions) {
            String tag = item.isUrgent() ? "[URGENT]" : "[TIP]";
            System.out.println(tag + " " + item.getTitle() + " -> " + item.getMessage());
        }
    }

    private void handleSwitchStrategy() {
        System.out.println("1. Linear Pace Strategy (exact daily average)");
        System.out.println("2. Strict Buffer Strategy (+15% safety cushion)");
        System.out.print("Choose strategy (1 or 2): ");
        String choice = scanner.nextLine().trim();

        if (choice.equals("1")) {
            service.setForecastStrategy(new LinearPaceStrategy());
            System.out.println("Switched to Linear Pace Strategy.");
        } else if (choice.equals("2")) {
            service.setForecastStrategy(new StrictBufferStrategy());
            System.out.println("Switched to Strict Buffer Strategy.");
        } else {
            System.out.println("Invalid choice. Strategy unchanged.");
        }
    }

    private void handleSaveAndExit() throws IOException {
        repository.save(account);
        System.out.println("All data saved to budget_data.txt. Goodbye!");
    }
}