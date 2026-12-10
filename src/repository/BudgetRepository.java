package repository;

import model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

public class BudgetRepository {
    private final Path filePath;

    public BudgetRepository(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be empty.");
        }
        this.filePath = Paths.get(fileName);
    }

    public void save(BudgetAccount account) throws IOException {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            for (Transaction t : account.getTransactions()) {
                String type = (t instanceof Deposit) ? "DEPOSIT" : "WITHDRAWAL";
                writer.write(type + "|"
                        + t.getId() + "|"
                        + t.getAmount() + "|"
                        + t.getDate() + "|"
                        + t.getCategory() + "|"
                        + t.getNote());
                writer.newLine();
            }

            for (SavingsPlan p : account.getSavingsPlans()) {
                writer.write("PLAN|"
                        + p.getId() + "|"
                        + p.getPlanName() + "|"
                        + p.getTargetAmount() + "|"
                        + p.getCurrentSaved() + "|"
                        + p.getStartDate() + "|"
                        + p.getEndDate());
                writer.newLine();
            }
        }
    }

    public void load(BudgetAccount account) throws IOException {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        if (!Files.exists(filePath)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                try {
                    String recordType = parts[0];

                    if (recordType.equals("DEPOSIT") || recordType.equals("WITHDRAWAL")) {
                        int id = Integer.parseInt(parts[1]);
                        double amount = Double.parseDouble(parts[2]);
                        LocalDate date = LocalDate.parse(parts[3]);
                        String category = parts[4];
                        String note = parts[5];

                        Transaction transaction = recordType.equals("DEPOSIT")
                                ? new Deposit(id, amount, date, category, note)
                                : new Withdrawal(id, amount, date, category, note);

                        account.addTransaction(transaction);

                    } else if (recordType.equals("PLAN")) {
                        int id = Integer.parseInt(parts[1]);
                        String name = parts[2];
                        double targetAmount = Double.parseDouble(parts[3]);
                        double currentSaved = Double.parseDouble(parts[4]);
                        LocalDate startDate = LocalDate.parse(parts[5]);
                        LocalDate endDate = LocalDate.parse(parts[6]);

                        SavingsPlan plan = new SavingsPlan(id, name, targetAmount, startDate, endDate);
                        if (currentSaved > 0) {
                            plan.allocateFunds(currentSaved);
                        }
                        account.addSavingPlan(plan);
                    }
                } catch (Exception e) {
                    throw new IOException("Failed to parse saved line: " + line, e);
                }
            }
        }
    }
}