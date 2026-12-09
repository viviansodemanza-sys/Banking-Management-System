package com.BankingApp.BankingManagementSystem.database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    public static Connection getConnection() {

        String url = "jdbc:postgresql://ep-autumn-fog-bdtg7b4a-pooler.c-8.us-east-2.aws.neon.tech/neondb?";
        String user = "neondb_owner";
        String password = System.getenv("DB_PASSWORD");

        if (password == null) {
            System.out.println("DB_PASSWORD is not set.");
            return null;
        }

        try {
            Connection connection = DriverManager.getConnection(url, user, password);
            System.out.println("Database connection established successfully");

            createTables(connection);
            return connection;

        } catch (SQLException error) {
            System.out.println("Database connection failed. reason:  " + error.getMessage());
        }
        return null;
    }

    public static void createTables(Connection connection) throws SQLException {
        try {

            String createTable1 = "CREATE TABLE IF NOT EXISTS customers (" +
                    "id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "fullName VARCHAR(50), " +
                    "email VARCHAR(50) UNIQUE, " +
                    "phoneNumber VARCHAR(20), " +
                    "address VARCHAR(50)" +
                    ")";

            String createTable2 = "CREATE TABLE IF NOT EXISTS accounts (" +
                    "id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "account_number VARCHAR(50), " +
                    "account_type VARCHAR(50), " +
                    "balance NUMERIC(15,2), " +
                    "status VARCHAR(10) default 'ACTIVE', " +
                    "customer_id INT REFERENCES Customers(id)" +
                    ")";

            String createTable3 = "CREATE TABLE IF NOT EXISTS transactions (" +
                    "id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, " +
                    "transaction_reference VARCHAR(50), " +
                    "transaction_type VARCHAR(50), " +
                    "amount NUMERIC(15,2), " +
                    "description VARCHAR(50), " +
                    "transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "account_id INT REFERENCES Accounts(id)" +
                    ")";

            Statement statement = connection.createStatement();
            statement.executeUpdate(createTable1);

            Statement statement1 = connection.createStatement();
            statement1.executeUpdate(createTable2);

            Statement statement2 = connection.createStatement();
            statement2.executeUpdate(createTable3);
        } catch (SQLException error) {
            System.out.println("Table creation failed. Reason: " + error.getMessage());
        }
    }

}
