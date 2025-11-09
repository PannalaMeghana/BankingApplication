package com;

public class TransactionRunnable implements Runnable {
    private final Bank bank;
    private final String accountNumber;
    private final boolean isDeposit;
    private final double amount;


    public TransactionRunnable(Bank bank, String accountNumber, boolean isDeposit, double amount) {
        this.bank = bank;
        this.accountNumber = accountNumber;
        this.isDeposit = isDeposit;
        this.amount = amount;
    }
    @Override
    public void run() {
        try {
            if (isDeposit) {
                bank.deposit(accountNumber, amount);
                System.out.printf("[Thread %s] Deposited %.2f to %s\n", Thread.currentThread().getName(), amount, accountNumber);
            } else {
                bank.withdraw(accountNumber, amount);
                System.out.printf("[Thread %s] Withdrew %.2f from %s\n", Thread.currentThread().getName(), amount, accountNumber);
            }
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException e) {
            System.out.printf("[Thread %s] Transaction failed for %s: %s\n", Thread.currentThread().getName(), accountNumber, e.getMessage());
        }
    }
}
