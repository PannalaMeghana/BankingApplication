package com;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
public class Bank {
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    public String generateAccountNumber(String name) throws InvalidNameException {
        if (name == null || name.trim().isEmpty()) throw new InvalidNameException("Name cannot be empty.");
        String[] parts = name.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty()) initials.append(Character.toUpperCase(p.charAt(0)));
        }
        int num = ThreadLocalRandom.current().nextInt(1000, 10000);
        return initials.toString() + num;
    }
    public Account createAccount(String name) throws InvalidNameException {
        String accNum = generateAccountNumber(name);
        while (accounts.containsKey(accNum)) {
            accNum = generateAccountNumber(name);
        }
        Account acc = new Account(accNum, name.trim());
        accounts.put(accNum, acc);
        return acc;
    }
    public Account findAccount(String accountNumber) throws AccountNotFoundException {
        Account a = accounts.get(accountNumber);
        if (a == null) throw new AccountNotFoundException("Account not found: " + accountNumber);
        return a;
    }
    public void deposit(String accountNumber, double amount) throws AccountNotFoundException, InvalidAmountException {
        Account acc = findAccount(accountNumber);
        acc.deposit(amount);
    }
    public void withdraw(String accountNumber, double amount) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        Account acc = findAccount(accountNumber);
        acc.withdraw(amount);
    }
    public void transfer(String fromAccNum, String toAccNum, double amount) throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        if (fromAccNum.equals(toAccNum)) throw new InvalidAmountException("Source and destination accounts are same.");
        Account from = findAccount(fromAccNum);
        Account to = findAccount(toAccNum);
        Account firstLock = fromAccNum.compareTo(toAccNum) < 0 ? from : to;
        Account secondLock = firstLock == from ? to : from;


        synchronized (firstLock) {
            synchronized (secondLock) {
                if (amount <= 0) throw new InvalidAmountException("Transfer amount must be positive.");
                if (from.getBalance() < amount) throw new InsufficientBalanceException("Insufficient balance in source account.");
                from.withdraw(amount);
                to.deposit(amount);
            }
        }
    }
    public List<Account> searchByHolderName(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return accounts.values().stream()
                .filter(a -> a.getHolderName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }


    public List<Account> listAllAccounts() {
        return new ArrayList<>(accounts.values());
    }
}

