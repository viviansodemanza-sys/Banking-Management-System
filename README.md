# Banking Management System

A console banking application built with **Java, JDBC and PostgreSQL**. It lets a user create accounts, deposit, withdraw, transfer money and view transaction history. All money is simulated.

## Features

- Create an account for a new customer (the 10-digit account number is generated automatically)
- View account details with the owner's information
- Deposit and withdraw money
- Transfer money between two accounts
- Check the balance of one or several accounts in one call
- View transaction history, newest first
- Console menu built with a `switch` statement

## Built with

- Java
- JDBC
- PostgreSQL (hosted on Neon)
- Maven

## Key concepts used

- **Database transactions** (`setAutoCommit(false)`, `commit()`, `rollback()`) so multi-step operations either fully succeed or fully fail
- **PreparedStatement** to prevent SQL injection
- **BigDecimal** for exact money values
- **SQL JOINs** across `customers`, `accounts` and `transactions`
- **Validation**: amounts must be above zero, withdrawals and transfers need enough balance, and a transfer to the same account is refused
- **Layered structure**: models, services and database classes are kept separate

## Project structure

```
src/main/java/com/BankingApp/BankingManagementSystem
├── database/   DatabaseConnection (connection and table creation)
├── dtos/       TransactionRequest
├── models/     Customer, Account, SavingsAccount, CurrentAccount, Transactions
├── services/   AccountService, TransactionService
└── Main.java   Console menu
```

## Database

Three linked tables are created automatically on the first run:

- `customers`
- `accounts` (linked to `customers`)
- `transactions` (linked to `accounts`)

## How to run

1. Install a JDK ([version from your pom.xml]) and have a PostgreSQL database available.
2. Clone the repository:
   ```
   git clone https://github.com/viviansodemanza-sys/Banking-Management-System.git
   ```
3. In `DatabaseConnection.java`, set the `url` and `user` for your own database.
4. Set the database password as an environment variable named `DB_PASSWORD`.
5. Run `Main.java`.

## Screenshot

[Add a screenshot of the console menu here]

## Author

Vivian Sodemanza
[LinkedIn] (https://www.linkedin.com/in/vivian-sodemanza)

Vivian Sodemanza
[Add your LinkedIn or contact link here]
