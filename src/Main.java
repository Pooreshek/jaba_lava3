
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        int accountCount = 10;
        int threadCount = 5;
        int operationsPerThread = 1000;

        Bank bank = new Bank();

        for (int i = 1; i <= accountCount; i++) {
            bank.createAccount(i, 1_000_000);
        }

        long initialBalance = bank.getTotalBalance();

        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                Random random = new Random();

                for (int j = 0; j < operationsPerThread; j++) {
                    int operation = j % 20;

                    int accountId = random.nextInt(accountCount) + 1;
                    long amount = random.nextInt(100_000) + 1;

                    if (operation < 14) {
                        // Перевод между счетами
                        int toId = random.nextInt(accountCount) + 1;
                        bank.transfer(accountId, toId, amount);

                    } else if (operation < 17) {
                        // Пополнение счета
                        bank.deposit(accountId, amount);

                    } else {
                        // Снятие со счета
                        bank.withdraw(accountId, amount);
                    }
                }
            });

            threads[i].start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Ожидание потоков прервано.");
                return;
            }
        }

        long finalBalance = bank.getTotalBalance();

        long expectedBalance = initialBalance
                + bank.getTotalDeposited()
                - bank.getTotalWithdrawn();

        boolean balanceCorrect = finalBalance == expectedBalance;
        boolean noNegativeBalances = bank.hasNoNegativeBalances();

        int totalOperations = threadCount * operationsPerThread;
        int countedOperations =
                bank.getSuccessfulTransfers()
                        + bank.getFailedTransfers()
                        + bank.getSuccessfulDeposits()
                        + bank.getSuccessfulWithdrawals()
                        + bank.getFailedWithdrawals();

        System.out.println("========== ОТЧЕТ БАНКА ==========");

        System.out.println("Количество счетов: " + accountCount);
        System.out.println("Количество потоков: " + threadCount);
        System.out.println("Операций на поток: " + operationsPerThread);
        System.out.println("Всего операций: " + totalOperations);
        System.out.println("\nПроверка учета операций: " +
                (countedOperations == totalOperations
                        ? "УСПЕШНО" : "ОШИБКА"));

        System.out.println("\nПереводы:");
        System.out.println("Успешных: " +
                bank.getSuccessfulTransfers());
        System.out.println("Неуспешных: " +
                bank.getFailedTransfers());

        System.out.println("\nПополнения:");
        System.out.println("Успешных: " +
                bank.getSuccessfulDeposits());
        System.out.println("Общая сумма: " +
                bank.getTotalDeposited() + " коп.");

        System.out.println("\nСнятия:");
        System.out.println("Успешных: " +
                bank.getSuccessfulWithdrawals());
        System.out.println("Неуспешных: " +
                bank.getFailedWithdrawals());
        System.out.println("Общая сумма: " +
                bank.getTotalWithdrawn() + " коп.");

        bank.printAccounts();

        System.out.println("\nНачальная сумма: " +
                initialBalance + " коп.");

        System.out.println("Ожидаемая конечная сумма: " +
                expectedBalance + " коп.");

        System.out.println("Фактическая конечная сумма: " +
                finalBalance + " коп.");

        System.out.println("\nПроверка сохранения средств: " +
                (balanceCorrect ? "УСПЕШНО" : "ОШИБКА"));

        System.out.println("Проверка отрицательных балансов: " +
                (noNegativeBalances ? "УСПЕШНО" : "ОШИБКА"));

        System.out.println("\nКоличество записей в журнале: " +
                bank.getTransactionCount());

        System.out.println("=================================");

        bank.printTransactions(15);
    }
}
