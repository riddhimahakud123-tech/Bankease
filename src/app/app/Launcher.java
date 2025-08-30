package app;

import entities.Customer;
import services.AccountManager;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Launcher {
    public static void main(String[] args) {
        AccountManager manager = new AccountManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            try {
                System.out.println("\n=== Welcome to BankEase V2 ===");
                System.out.println("1. Signup");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Choose option: ");

                int choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1 -> manager.signupUser();
                    case 2 -> {
                        Customer c = manager.authenticateUser();
                        if (c != null) {
                            int ch;
                            do {
                                System.out.println("\n1. Open Account\n2. Deposit\n3. Withdraw\n4. Logout");
                                ch = sc.nextInt();
                                sc.nextLine();
                                switch (ch) {
                                    case 1 -> manager.openAccount(c);
                                    case 2 -> manager.creditAmount(c);
                                    case 3 -> manager.debitAmount(c);
                                }
                            } while (ch != 4);
                        }
                    }
                    case 3 -> {
                        System.out.println("Thanks for banking with us!");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Please enter a valid number.");
                sc.nextLine();
            }
        }
    }
}
