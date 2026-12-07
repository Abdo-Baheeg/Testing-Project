package org.example;

public class Main {
    public static void main(String[] args) {
        Account account = new Account(1000.0, "Verified");
        account.deposit(250.0);
        account.withdraw(150.0);
        System.out.println("Current balance: " + account.getBalance());
    }
}
