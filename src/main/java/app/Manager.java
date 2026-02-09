package app;

import app.auth.AuthService;
import app.db.Db;

import java.sql.Connection;
import java.util.Scanner;

public class Manager {

    public static void main(String[] args) {
        try (Connection conn = Db.getConnection();
             Scanner sc = new Scanner(System.in)) {

            System.out.println("===== LOGIN =====");
            boolean ok = false;

            for (int attempts = 1; attempts <= 3 && !ok; attempts++) {
                System.out.print("Username: ");
                String username = sc.nextLine().trim();
                System.out.print("Password: ");
                String password = sc.nextLine(); // console input

                ok = AuthService.login(conn, username, password);

                if (!ok) {
                    System.out.println("Invalid credentials (" + attempts + "/3).");
                }
            }

            if (!ok) {
                System.out.println("Too many failed attempts. Exiting.");
                return;
            }

            System.out.println("Login successful.");
            System.out.println("Next step: quiz + competitor features (Part One/Two/Three).");

        } catch (Exception e) {
            System.out.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}