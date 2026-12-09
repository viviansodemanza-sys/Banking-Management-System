package com.BankingApp.BankingManagementSystem.services;
import com.BankingApp.BankingManagementSystem.models.Account;
import com.BankingApp.BankingManagementSystem.models.Customer;

import java.sql.*;
import java.util.List;
import java.util.Random;

public class AccountService {

    public static boolean createAccount(Connection connection, Customer customer, Account account) {

        if (connection == null) {
            return false;
        }

        try {

            connection.setAutoCommit(false);
            String accountNumber = generateAccountNumber(connection);

            String customerSql = "INSERT INTO customers " +
                    "(fullname, email, phonenumber, address) " +
                    "VALUES (?, ?, ?, ?) RETURNING id";

            int customerId;

            try (PreparedStatement customerStatement =
                         connection.prepareStatement(customerSql)) {

                customerStatement.setString(1, customer.getFullName());
                customerStatement.setString(2, customer.getEmail());
                customerStatement.setString(3, customer.getPhoneNumber());
                customerStatement.setString(4, customer.getAddress());

                try (ResultSet resultSet = customerStatement.executeQuery()) {

                    if (!resultSet.next()) {
                        throw new SQLException("Customer ID was not generated.");
                    }

                    customerId = resultSet.getInt("id");
                }
            }

            // Step 2: Insert account using the generated customer ID
            String accountSql = "INSERT INTO accounts " +
                    "(account_number, account_type, balance, status, customer_id) " +
                    "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement accountStatement =
                         connection.prepareStatement(accountSql)) {

                accountStatement.setString(1, accountNumber);
                accountStatement.setString(2, account.getAccountType());
                accountStatement.setBigDecimal(3, account.getBalance());

                accountStatement.setString(4,
                        account.getStatus() ? "ACTIVE" : "INACTIVE");

                accountStatement.setInt(5, customerId);

                accountStatement.executeUpdate();
            }

            connection.commit();

            System.out.println("Account created successfully! Your account number is: " + accountNumber);
            return true;

        } catch (SQLException error) {

            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                rollbackError.printStackTrace();
            }

            System.out.println("Account creation failed!");
            error.printStackTrace();

            return false;

        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException error) {
                error.printStackTrace();
            }
        }
    }

    public static String generateAccountNumber(Connection connection) throws SQLException {
        Random random = new Random();

        while (true) {
            long number = 1_000_000_000L + (long) (random.nextDouble() * 9_000_000_000L);
            String accountNumber = String.valueOf(number);

            String sql = "SELECT 1 FROM accounts WHERE account_number = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, accountNumber);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        return accountNumber;
                    }
                }
            }
        }
    }

    public static void viewAccount(Connection connection, String accountNumber) {

        if (connection == null) {
            System.out.println("No database connection.");
            return;
        }

        String sql = "SELECT a.account_number, a.account_type, a.balance, a.status, " +
                "c.fullname, c.email, c.phonenumber, c.address " +
                "FROM accounts a " +
                "JOIN customers c ON a.customer_id = c.id " +
                "WHERE a.account_number = ?";

        try(PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try(ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    System.out.println("Account " + accountNumber + " not found.");
                    return;
                }

                System.out.println("\n--- Account Details ---");
                System.out.println("Account Number: " + resultSet.getString("account_number"));
                System.out.println("Account Type: " + resultSet.getString("account_type"));
                System.out.println("Balance: " + resultSet.getBigDecimal("balance"));
                System.out.println("Status: " + resultSet.getString("status"));
                System.out.println("Customer Name: " + resultSet.getString("fullname"));
                System.out.println("Email: " + resultSet.getString("email"));
                System.out.println("Phone: " + resultSet.getString("phonenumber"));
                System.out.println("Address: " + resultSet.getString("address"));

            }
        } catch (SQLException error) {
            System.out.println("Could not retrieve account.");
            error.printStackTrace();
        }
    }

    public static void checkBalance(Connection connection, String accountNumber) {

        if (connection == null) {
            System.out.println("No database connection.");
            return;
        }

        String sql = "SELECT balance FROM accounts WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    System.out.println("Account " + accountNumber + " not found.");
                    return;
                }

                System.out.println("Current balance for account " + accountNumber + ": "
                        + resultSet.getBigDecimal("balance"));
            }
        }  catch (SQLException error) {
            System.out.println("Could not check balance.");
            error.printStackTrace();
        }

    }

    public static void checkBalances(Connection connection, List<String> accountNumbers) {

        if (connection == null) {
            System.out.println("No database connection.");
            return;
        }

        if (accountNumbers == null || accountNumbers.isEmpty()) {
            System.out.println("No account numbers were given.");
            return;
        }

        for (String accountNumber : accountNumbers) {
            checkBalance(connection, accountNumber);
        }
    }

}
