package com.BankingApp.BankingManagementSystem;

import com.BankingApp.BankingManagementSystem.database.DatabaseConnection;
import com.BankingApp.BankingManagementSystem.models.Account;
import com.BankingApp.BankingManagementSystem.models.Customer;
import com.BankingApp.BankingManagementSystem.services.AccountService;
import com.BankingApp.BankingManagementSystem.services.TransactionService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                System.out.println("Could not connect to database. Exiting.");
                return;
            }

            boolean running = true;

            while (running) {
                System.out.println("\n==== BANKING APP ====");
                System.out.println("1. Create Account");
                System.out.println("2. View Account");
                System.out.println("3. Deposit Money");
                System.out.println("4. Withdraw Money");
                System.out.println("5. Transfer Money");
                System.out.println("6. Check Balance");
                System.out.println("7. Transaction History");
                System.out.println("8. Exit");
                System.out.println("Choose an option: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1": {
                        String fullName = askText(scanner, "Full name: ");
                        String email = askText(scanner, "Email: ");
                        String phone = askText(scanner, "Phone number: ");
                        String address = askText(scanner, "Address: ");
                        String type = askText(scanner, "Account type (Savings/Current): ");

                        Customer customer = new Customer(fullName, email, phone, address);
                        Account account = new Account(type, BigDecimal.ZERO);
                        AccountService.createAccount(connection, customer, account);
                        break;
                    }
                    case "2": {
                        AccountService.viewAccount(connection, askText(scanner, "Account number: "));
                        break;
                    }
                    case "3": {
                        String number = askText(scanner, "Account number: ");
                        BigDecimal amount = askAmount(scanner, "Amount to deposit: ");
                        TransactionService.deposit(connection, number, amount);
                        break;
                    }
                    case "4": {
                        String number = askText(scanner, "Account number: ");
                        BigDecimal amount = askAmount(scanner, "Amount to withdraw: ");
                        TransactionService.withdraw(connection, number, amount);
                        break;
                    }
                    case "5": {
                        String from = askText(scanner, "Sender account number: ");
                        String to = askText(scanner, "Receiver account number: ");
                        BigDecimal amount = askAmount(scanner, "Amount to transfer: ");
                        TransactionService.transfer(connection, from, to, amount);
                        break;
                    }
                    case "6": {
                        String input = askText(scanner, "Account number(s), separated by commas: ");

                        List<String> numbers = new ArrayList<>();
                        for (String part : input.split(",")) {
                            String number = part.trim();
                            if (!number.isEmpty()) {
                                numbers.add(number);
                            }
                        }

                        AccountService.checkBalances(connection, numbers);
                        break;
                    }
                    case "7": {
                        TransactionService.transactionHistory(connection, askText(scanner, "Account number: "));
                        break;
                    }
                    case "8": {
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    }
                    default:
                        System.out.println("Invalid option. Please choose 1 to 8.");
                    }
                }
            } catch (SQLException error) {
            error.printStackTrace();
        }

    }

    private static String askText(Scanner scanner, String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private static BigDecimal askAmount(Scanner scanner, String message) {
        while (true) {
            System.out.println(message);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException error) {
                System.out.println("Please enter a valid number, for example 5000 or 2500.50");
            }
        }
    }
}
