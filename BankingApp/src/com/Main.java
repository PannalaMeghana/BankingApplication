package com;
import java.util.*;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
public class Main {
        private static final Bank bank = new Bank();
        private static final Scanner sc = new Scanner(System.in);
        public static void main(String[] args) {
            boolean running = true;
            while (running) {
                printMainMenu();
                try {
                    int choice = Integer.parseInt(sc.nextLine().trim());
                    switch (choice) {
                        case 1:
                            handleCreateAccount();
                            break;
                        case 2:
                            handleUseAccount();
                            break;
                        case 3:
                            running = false;
                            System.out.println("Thank you for using Banking System Simulator");
                            break;
                        default:
                            System.out.println("Invalid choice. Please enter 1-3.");
                    }
                } catch (NumberFormatException nfe) {
                    System.out.println("Invalid input. Please enter a valid number.");
                }
            }
            sc.close();
        }
    private static void printMainMenu() {
        System.out.println("Main Menu:");
        System.out.println("1) Create an account");
        System.out.println("2) Perform operations on existing accounts");
        System.out.println("3) Exit");
        System.out.print("Enter choice: ");
    }

    private static void handleCreateAccount() {
        System.out.print("Enter your full name: ");
        String name = sc.nextLine();
        try {
            Account acc = bank.createAccount(name);
            System.out.println("Account created successfully!");
            System.out.println(acc);
        } catch (InvalidNameException ine) {
            System.out.println("Could not create account: " + ine.getMessage());
        }
    }
    private static void handleUseAccount() {
        System.out.print("Enter account number to access (or type 'list' to see all accounts, 'search' to find by name): ");
        String input = sc.nextLine().trim();
        try {
            if (input.equalsIgnoreCase("list")) {
                List<Account> all = bank.listAllAccounts();
                if (all.isEmpty()) System.out.println("No accounts found.");
                else all.forEach(System.out::println);
                return;
            }
            if (input.equalsIgnoreCase("search")) {
                System.out.print("Enter holder name search query: ");
                String q = sc.nextLine();
                List<Account> matches = bank.searchByHolderName(q);
                if (matches.isEmpty()) System.out.println("No matches.");
                else matches.forEach(System.out::println);
                return;
            }
            Account accessed = bank.findAccount(input);
            System.out.println("Access granted for: " + accessed.getHolderName() + " (" + accessed.getAccountNumber() + ")");
            accountOperationsMenu(accessed.getAccountNumber());
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }
    private static void accountOperationsMenu(String accountNumber) {
        boolean back = false;
        while (!back) {
            System.out.println("\nAccount Menu for " + accountNumber + ":");
            System.out.println("1) Deposit");
            System.out.println("2) Withdraw");
            System.out.println("3) Transfer");
            System.out.println("4) Show balance");
            System.out.println("5) Simulate concurrent transactions (multithreading demo)");
            System.out.println("6) Return to main menu");
            System.out.print("Enter choice: ");
            try {
                int choice = Integer.parseInt(sc.nextLine().trim());
                switch (choice) {
                    case 1:
                        doDeposit(accountNumber);
                        break;
                    case 2:
                        doWithdraw(accountNumber);
                        break;
                    case 3:
                        doTransfer(accountNumber);
                        break;
                    case 4:
                        doShowBalance(accountNumber);
                        break;
                    case 5:
                        doMultithreadDemo(accountNumber);
                        break;
                    case 6:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter 1-6.");
                }
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
    private static void doDeposit(String accNum) {
        try {
            System.out.print("Enter deposit amount: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            bank.deposit(accNum, amt);
            System.out.println("Deposit successful. New balance: " + bank.findAccount(accNum).getBalance());
        } catch (NumberFormatException nfe) {
            System.out.println("Please enter a valid numeric amount.");
        } catch (AccountNotFoundException | InvalidAmountException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }
    private static void doWithdraw(String accNum) {
        try {
            System.out.print("Enter withdrawal amount: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            try {
                bank.withdraw(accNum, amt);
                System.out.println("Withdrawal successful. New balance: " + bank.findAccount(accNum).getBalance());
            } catch (InsufficientBalanceException ibe) {
                System.out.println("Operation failed: " + ibe.getMessage());
            }
        } catch (NumberFormatException nfe) {
            System.out.println("Please enter a valid numeric amount.");
        } catch (AccountNotFoundException | InvalidAmountException e) {
            System.out.println("Operation failed: " + e.getMessage());
        }
    }

    private static void doTransfer(String fromAcc) {
        try {
            System.out.print("Enter destination account number: ");
            String toAcc = sc.nextLine().trim();
            System.out.print("Enter transfer amount: ");
            double amt = Double.parseDouble(sc.nextLine().trim());
            try {
                bank.transfer(fromAcc, toAcc, amt);
                System.out.println("Transfer successful.");
            } catch (InsufficientBalanceException ibe) {
                System.out.println("Transfer failed: " + ibe.getMessage());
            }
        } catch (NumberFormatException nfe) {
            System.out.println("Please enter a valid numeric amount.");
        } catch (AccountNotFoundException | InvalidAmountException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }
    private static void doShowBalance(String accNum) {
        try {
            Account a = bank.findAccount(accNum);
            System.out.println(a);
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }
    private static void doMultithreadDemo(String accNum) {
        System.out.println("Starting multithreading demo on account: " + accNum);
        System.out.println("This will spawn several threads that deposit/withdraw concurrently.");
        ExecutorService ex = Executors.newFixedThreadPool(6);
        try {
            bank.deposit(accNum, 1000.0);
        } catch (Exception ignored) { }


        ex.execute(new TransactionRunnable(bank, accNum, true, 500));
        ex.execute(new TransactionRunnable(bank, accNum, false, 300));
        ex.execute(new TransactionRunnable(bank, accNum, false, 700));
        ex.execute(new TransactionRunnable(bank, accNum, true, 200));
        ex.execute(new TransactionRunnable(bank, accNum, false, 400));
        ex.execute(new TransactionRunnable(bank, accNum, true, 150));


        ex.shutdown();
        try {
            if (!ex.awaitTermination(5, TimeUnit.SECONDS)) ex.shutdownNow();
        } catch (InterruptedException e) {
            ex.shutdownNow();
            Thread.currentThread().interrupt();
        }


        try {
            System.out.println("Final balance: " + bank.findAccount(accNum).getBalance());
        } catch (AccountNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }
}
