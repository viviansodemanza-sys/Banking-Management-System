package com.BankingApp.BankingManagementSystem.services;
import com.BankingApp.BankingManagementSystem.dtos.TransactionRequest;

import java.math.BigDecimal;
import java.sql.*;
import java.util.UUID;

public class TransactionService {

    public static boolean deposit(Connection connection, String accountNumber, BigDecimal amount) {

        if (connection == null) {
            System.out.println("No database connection.");
            return false;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Deposit amount must be greater than zero.");
            return false;
        }
        try {
            connection.setAutoCommit(false);

            String findSql = "SELECT id FROM accounts WHERE account_number = ?";
            int accountId;

            try (PreparedStatement findStatement = connection.prepareStatement(findSql)) {
                findStatement.setString(1, accountNumber);

                try (ResultSet resultSet = findStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        System.out.print("Account " + accountNumber + " not found.");
                        return false;
                    }
                    accountId = resultSet.getInt("id");
                }
            }
            String updateSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setBigDecimal(1, amount);
                updateStatement.setString(2, accountNumber);
                updateStatement.executeUpdate();
            }

            String insertSql = "INSERT INTO transactions " +
                    "(transaction_reference, transaction_type, amount, description, account_id)" +
                    " VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setString(1, UUID.randomUUID().toString().substring(0,8));
                insertStatement.setString(2, "DEPOSIT");
                insertStatement.setBigDecimal(3, amount);
                insertStatement.setString(4, "Deposit into account " + accountNumber);
                insertStatement.setInt(5, accountId);
                insertStatement.executeUpdate();
            }
            connection.commit();
            System.out.println("Deposit successful! Amount: " + amount);
            return true;

        } catch (SQLException error) {

            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                rollbackError.printStackTrace();
            }
            System.out.println("Deposit failed!");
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

    public static boolean withdraw(Connection connection, String accountNumber, BigDecimal amount) {
        if (connection == null) {
            System.out.println("No database connection.");
            return false;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return false;
        }

        try {
            connection.setAutoCommit(false);
            String findSql = "SELECT id, balance FROM accounts WHERE account_number = ?";
            int accountId;
            BigDecimal currentBalance;

            try (PreparedStatement findStatement = connection.prepareStatement(findSql)) {
                findStatement.setString(1, accountNumber);

                try (ResultSet resultSet = findStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        System.out.println("Account " + accountNumber + " not found.");
                        return false;
                    }
                    accountId = resultSet.getInt("id");
                    currentBalance = resultSet.getBigDecimal("balance");
                }
            }

            if (currentBalance.compareTo(amount) < 0) {
                System.out.println("Insufficient funds. Available balance: " + currentBalance);
                return false;
            }

            String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setBigDecimal(1, amount);
                updateStatement.setString(2, accountNumber);
                updateStatement.executeUpdate();
            }
            String insertSql = "INSERT INTO transactions " +
                    "(transaction_reference, transaction_type, amount, description, account_id) " +
                    "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setString(1, UUID.randomUUID().toString().substring(0,8));
                insertStatement.setString(2, "WITHDRAWAL");
                insertStatement.setBigDecimal(3, amount);
                insertStatement.setString(4, "Withdrawal from account " + accountNumber);
                insertStatement.setInt(5, accountId);
                insertStatement.executeUpdate();
            }
            connection.commit();
            System.out.println("Withdrawal successful! Amount: " + amount);
            return true;

        } catch (SQLException error) {

            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                rollbackError.printStackTrace();
            }

            System.out.println("Withdrawal failed!");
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

    private static void recordTransaction(Connection connection, TransactionRequest request)
            throws SQLException {
        String insertSql = "INSERT INTO transactions " +
                "(transaction_reference, transaction_type, amount, description, account_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
            insertStatement.setString(1, request.getReference());
            insertStatement.setString(2, request.getType());
            insertStatement.setBigDecimal(3, request.getAmount());
            insertStatement.setString(4, request.getDescription());
            insertStatement.setInt(5, request.getAccountId());
            insertStatement.executeUpdate();
        }
    }

    public static boolean transfer(Connection connection, String fromAccount,
                                   String toAccount, BigDecimal amount) {
        if (connection == null) {
            System.out.println("No database connection");
            return false;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Transfer amount must be greater than zero.");
            return false;
        }

        if (fromAccount.equals(toAccount)) {
            System.out.println("You cannot transfer to the same account.");
            return false;
        }

        try {
            connection.setAutoCommit(false);

            int fromId;
            BigDecimal fromBalance;

            String senderSql = "SELECT id, balance FROM accounts WHERE account_number = ?";
            try (PreparedStatement senderStatement = connection.prepareStatement(senderSql)) {
                senderStatement.setString(1, fromAccount);

                try (ResultSet resultSet = senderStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        System.out.println("Sender account " + fromAccount + " not found.");
                        return false;
                    }
                    fromId = resultSet.getInt("id");
                    fromBalance = resultSet.getBigDecimal("balance");
                }
            }

            int toId;

            String receiverSql = "SELECT id FROM accounts WHERE account_number = ?";
            try (PreparedStatement receiverStatement = connection.prepareStatement(receiverSql)) {
                receiverStatement.setString(1, toAccount);

                try (ResultSet resultSet = receiverStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        System.out.println("Receiver account " + toAccount + "not found");
                        return false;
                    }
                    toId = resultSet.getInt("id");
                }
            }

            if (fromBalance.compareTo(amount) < 0) {
                System.out.println("Insufficient funds. Available balance: " + fromBalance);
                return false;
            }

            String debitSql = "UPDATE accounts SET balance = balance - ? WHERE id = ?";
            try (PreparedStatement debitStatement = connection.prepareStatement(debitSql)) {
                debitStatement.setBigDecimal(1, amount);
                debitStatement.setInt(2, fromId);
                debitStatement.executeUpdate();
            }

            String creditSql = "UPDATE accounts SET balance = balance + ? WHERE ID = ?";
            try (PreparedStatement creditStatement = connection.prepareStatement(creditSql)) {
                creditStatement.setBigDecimal(1, amount);
                creditStatement.setInt(2, toId);
                creditStatement.executeUpdate();
            }

            String reference = UUID.randomUUID().toString().substring(0, 8);

            TransactionRequest tnxRequest = new TransactionRequest(
                    reference, "TRANSFER_OUT", amount, "Transfer to account " + toAccount, fromId
            );

            TransactionRequest tnsRequest = new TransactionRequest(
                    reference,"TRANSFER_IN", amount, "Transfer from account " + fromAccount, toId);

            recordTransaction(connection, tnxRequest);
            recordTransaction(connection, tnsRequest);

            connection.commit();
            System.out.println("Transfer successful! Amount: " + amount);
            return true;
        } catch (SQLException error) {

            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                rollbackError.printStackTrace();
            }

            System.out.println("Transfer failed!");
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

    public static void transactionHistory(Connection connection, String accountNumber) {

        if (connection == null) {
            System.out.println("No database connection.");
            return;
        }

        String sql = "SELECT t.transaction_reference, t.transaction_type, t.amount, " +
                "t.description, t.transaction_date " +
                "FROM transactions t " +
                "JOIN accounts a ON t.account_id = a.id " +
                "WHERE a.account_number = ? " +
                "ORDER BY t.transaction_date DESC";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                boolean found = false;
                System.out.println("\n--- Transaction History for " + accountNumber + " ---");

                while (resultSet.next()) {
                    found = true;
                    System.out.println(resultSet.getString("transaction_reference")
                            + " | " + resultSet.getString("transaction_type")
                            + " | " + resultSet.getBigDecimal("amount")
                            + " | " + resultSet.getString("description")
                            + " | " + resultSet.getTimestamp("transaction_date"));
                }

                if (!found) {
                    System.out.println("No transactions found for this account.");
                }
            }
        } catch (SQLException error) {
            System.out.println("Could not retrieve transaction history.");
            error.printStackTrace();
        }
    }
}
