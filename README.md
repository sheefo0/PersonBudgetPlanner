# Personal Budget Planner (Java)

A console-based Personal Budget Planner built in Java demonstrating object-oriented design, custom checked exceptions, composition, polymorphism, the Strategy design pattern, and file persistence.

## Architecture & Packages

- **`exception`** — Custom checked exceptions (`InvalidAmountException`, `InsufficientFundsException`, `InvalidPlanDateException`) for domain validation.
- **`model`** — Core domain entities: abstract `Transaction` with `Deposit` and `Withdrawal` subclasses (runtime polymorphism via `applyTo`), `SavingsPlan`, `ActionItem`, and `BudgetAccount` (composition root).
- **`strategy`** — Strategy design pattern via `ForecastStrategy`, implemented by `LinearPaceStrategy` (exact daily average) and `StrictBufferStrategy` (+15% safety cushion), switchable at runtime.
- **`service`** — `BudgetService` orchestrating account operations, automatic ID generation, and prioritized pending-action recommendations.
- **`repository`** — `BudgetRepository` handling pipe-delimited (`|`) file persistence (`budget_data.txt`) via `BufferedWriter` and `BufferedReader`.
- **`ui`** — `ConsoleMenu` handling user interaction and centralized exception handling.

## How to Run

1. Open the project in IntelliJ IDEA (JDK 17+).
2. Run `src/Main.java`.
3. Select **Option 8 (Save and Exit)** to persist transactions and savings plans to `budget_data.txt`.