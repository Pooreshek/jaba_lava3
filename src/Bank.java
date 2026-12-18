
import java.util.ArrayList;
import java.util.List;

public class Bank {
    private List<Account> accounts;
    private List<String> transactions;

    private int successfulTransfers;
    private int failedTransfers;

    private int successfulDeposits;
    private int successfulWithdrawals;
    private int failedWithdrawals;
    private long totalDeposited;
    private long totalWithdrawn;

    public Bank() {
        accounts = new ArrayList<>();
        transactions = new ArrayList<>();

        successfulTransfers = 0;
        failedTransfers = 0;

        successfulDeposits = 0;
        successfulWithdrawals = 0;
        failedWithdrawals = 0;
        totalDeposited = 0;
        totalWithdrawn = 0;
    }

    public synchronized void createAccount(int id, long balance) {
        if (balance < 0 || findAccount(id) != null) {
            throw new IllegalArgumentException(
                    "Некорректный идентификатор или баланс счета"
            );
        }

        accounts.add(new Account(id, balance));
    }

    public synchronized boolean transfer(
            int fromId, int toId, long amount) {

        if (amount <= 0 || fromId == toId) {
            transactions.add("Отклонен некорректный перевод");
            failedTransfers++;
            return false;
        }

        Account from = findAccount(fromId);
        Account to = findAccount(toId);

        if (from == null || to == null) {
            transactions.add("Отклонен перевод: счет не найден");
            failedTransfers++;
            return false;
        }

        if (!from.withdraw(amount)) {
            transactions.add("Отклонен перевод: недостаточно средств");
            failedTransfers++;
            return false;
        }

        to.deposit(amount);

        transactions.add(
                "Перевод: счет " + fromId +
                        " -> счет " + toId +
                        ", сумма: " + amount + " коп."
        );

        successfulTransfers++;
        return true;
    }

    public synchronized boolean deposit(int id, long amount) {
        Account account = findAccount(id);

        if (account == null || amount <= 0) {
            transactions.add("Отклонено пополнение счета " + id);
            return false;
        }

        account.deposit(amount);

        totalDeposited += amount;
        successfulDeposits++;

        transactions.add(
                "Пополнение счета " + id + ": " + amount + " коп."
        );

        return true;
    }

    public synchronized boolean withdraw(int id, long amount) {
        Account account = findAccount(id);

        if (account == null || !account.withdraw(amount)) {
            failedWithdrawals++;
            transactions.add(
                    "Отклонено снятие со счета " + id +
                            ": недостаточно средств или некорректная сумма"
            );
            return false;
        }

        totalWithdrawn += amount;
        successfulWithdrawals++;

        transactions.add(
                "Снятие со счета " + id + ": " + amount + " коп."
        );

        return true;
    }

    private Account findAccount(int id) {
        for (Account account : accounts) {
            if (account.getId() == id) {
                return account;
            }
        }

        return null;
    }

    public synchronized long getTotalBalance() {
        long total = 0;

        for (Account account : accounts) {
            total += account.getBalance();
        }

        return total;
    }

    public synchronized boolean hasNoNegativeBalances() {
        for (Account account : accounts) {
            if (account.getBalance() < 0) {
                return false;
            }
        }

        return true;
    }

    public synchronized int getSuccessfulTransfers() {
        return successfulTransfers;
    }

    public synchronized int getFailedTransfers() {
        return failedTransfers;
    }

    public synchronized int getSuccessfulDeposits() {
        return successfulDeposits;
    }

    public synchronized int getSuccessfulWithdrawals() {
        return successfulWithdrawals;
    }

    public synchronized int getFailedWithdrawals() {
        return failedWithdrawals;
    }

    public synchronized long getTotalDeposited() {
        return totalDeposited;
    }

    public synchronized long getTotalWithdrawn() {
        return totalWithdrawn;
    }

    public synchronized void printAccounts() {
        System.out.println("\nБалансы счетов:");

        for (Account account : accounts) {
            System.out.println(
                    "Счет " + account.getId() +
                            ": " + account.getBalance() + " коп."
            );
        }
    }

    public synchronized void printTransactions(int limit) {
        System.out.println("\nПоследние записи журнала:");

        int start = Math.max(0, transactions.size() - limit);

        for (int i = start; i < transactions.size(); i++) {
            System.out.println(transactions.get(i));
        }
    }

    public synchronized int getTransactionCount() {
        return transactions.size();
    }
}
