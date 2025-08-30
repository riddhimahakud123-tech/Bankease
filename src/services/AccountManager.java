package services;

import database.DatabaseUtil;
import entities.Customer;
import exceptions.LowBalanceException;

import java.sql.*;
import java.util.InputMismatchException;
import java.util.Scanner;

public class AccountManager {
    private final Scanner input = new Scanner(System.in);

    public void signupUser() {
        System.out.print("Enter full name: ");
        String name = input.nextLine();
        System.out.print("Enter email: ");
        String email = input.nextLine();
        System.out.print("Set password: ");
        String pass = input.nextLine();

        try (Connection conn = DatabaseUtil.connect()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO users (name, email, password, is_admin) VALUES (?, ?, ?, false)");
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, pass);
            ps.executeUpdate();
            System.out.println("Account created successfully!");
        } catch (SQLException e) {
            System.err.println("Signup failed: " + e.getMessage());
        }
    }

    public Customer authenticateUser() {
        System.out.print("Email: ");
        String email = input.nextLine();
        System.out.print("Password: ");
        String pass = input.nextLine();

        try (Connection conn = DatabaseUtil.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE email=? AND password=?");
            ps.setString(1, email);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Customer c = new Customer();
                c.setCustomerId(rs.getInt("user_id"));
                return c;
            } else {
                System.out.println("Invalid credentials.");
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }
        return null;
    }

    public void openAccount(Customer c) {
        try (Connection conn = DatabaseUtil.connect()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO accounts (user_id, balance) VALUES (?, 0.0)");
            ps.setInt(1, c.getCustomerId());
            ps.executeUpdate();
            System.out.println("New account opened!");
        } catch (SQLException e) {
            System.err.println("Failed to open account: " + e.getMessage());
        }
    }

    public void creditAmount(Customer c) {
        try {
            System.out.print("Enter account number: ");
            int acc = input.nextInt();
            System.out.print("Enter deposit amount: ");
            double amt = input.nextDouble();

            try (Connection conn = DatabaseUtil.connect()) {
                conn.setAutoCommit(false);
                PreparedStatement ps = conn.prepareStatement("UPDATE accounts SET balance = balance + ? WHERE account_number = ? AND user_id = ?");
                ps.setDouble(1, amt);
                ps.setInt(2, acc);
                ps.setInt(3, c.getCustomerId());
                int updated = ps.executeUpdate();
                if (updated > 0) {
                    PreparedStatement txn = conn.prepareStatement("INSERT INTO transactions (account_number, type, amount) VALUES (?, 'CREDIT', ?)");
                    txn.setInt(1, acc);
                    txn.setDouble(2, amt);
                    txn.executeUpdate();
                    conn.commit();
                    System.out.println("Deposit successful.");
                } else {
                    System.out.println("Unauthorized account.");
                    conn.rollback();
                }
            }
        } catch (SQLException | InputMismatchException e) {
            System.err.println("Deposit failed: " + e.getMessage());
            input.nextLine();
        }
    }

    public void debitAmount(Customer c) {
        try {
            System.out.print("Enter account number: ");
            int acc = input.nextInt();
            System.out.print("Enter withdrawal amount: ");
            double amt = input.nextDouble();

            try (Connection conn = DatabaseUtil.connect()) {
                conn.setAutoCommit(false);
                PreparedStatement check = conn.prepareStatement("SELECT balance FROM accounts WHERE account_number=? AND user_id=?");
                check.setInt(1, acc);
                check.setInt(2, c.getCustomerId());
                ResultSet rs = check.executeQuery();
                if (rs.next() && rs.getDouble(1) >= amt) {
                    PreparedStatement ps = conn.prepareStatement("UPDATE accounts SET balance = balance - ? WHERE account_number=?");
                    ps.setDouble(1, amt);
                    ps.setInt(2, acc);
                    ps.executeUpdate();

                    PreparedStatement txn = conn.prepareStatement("INSERT INTO transactions (account_number, type, amount) VALUES (?, 'DEBIT', ?)");
                    txn.setInt(1, acc);
                    txn.setDouble(2, amt);
                    txn.executeUpdate();

                    conn.commit();
                    System.out.println("Withdrawal successful.");
                } else {
                    throw new LowBalanceException("Insufficient funds.");
                }
            }
        } catch (SQLException | LowBalanceException | InputMismatchException e) {
            System.err.println("Withdrawal failed: " + e.getMessage());
            input.nextLine();
        }
    }
}
