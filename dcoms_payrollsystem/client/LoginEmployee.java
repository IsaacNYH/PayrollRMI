package dcoms_payrollsystem.client;

import dcoms_payrollsystem.common.EmployeeService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class LoginEmployee {

    // Same regexes as server (Java 8 compatible)
    private static final String NAME_NO_DIGITS = "^[A-Za-z][A-Za-z' -]*$";
    private static final String IC_12_DIGITS   = "^\\d{12}$";
    // For login, we won't block on password format locally (server compares anyway).
    // If you want to enforce locally too, uncomment:
    // private static final String PASSWORD_RULE  = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$";

    public static boolean login(String firstName, String lastName, String icOrPassport, String password) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            EmployeeService service = (EmployeeService) registry.lookup("EmployeeService");
            return service.login(firstName, lastName, icOrPassport, password);
        } catch (Exception e) {
            System.err.println("Login failed: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Employee Login ===");
        System.out.println("Reminders:");
        System.out.println(" - IC/Passport: must be exactly 12 digits");
        System.out.println(" - First/Last name: letters only (no numbers)");
        System.out.println(" - Password: ≥ 6 chars with letters AND digits (server will check)");
        System.out.println();

        System.out.print("Enter first name: ");
        String firstName = sc.nextLine().trim();

        System.out.print("Enter last name: ");
        String lastName = sc.nextLine().trim();

        System.out.print("Enter IC/Passport number: ");
        String ic = sc.nextLine().trim();

        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();

        // Local sanity checks (match server)
        if (firstName.isEmpty() || lastName.isEmpty() || ic.isEmpty() || password.isEmpty()) {
            System.out.println("❌ All fields are required.");
            sc.close();
            return;
        }
        if (!firstName.matches(NAME_NO_DIGITS)) {
            System.out.println("❌ First name must contain letters only (spaces/'/- allowed).");
            sc.close();
            return;
        }
        if (!lastName.matches(NAME_NO_DIGITS)) {
            System.out.println("❌ Last name must contain letters only (spaces/'/- allowed).");
            sc.close();
            return;
        }
        if (!ic.matches(IC_12_DIGITS)) {
            System.out.println("❌ IC/Passport must be exactly 12 digits.");
            sc.close();
            return;
        }
        // Optional local password rule — uncomment if you want to block at client too
        // if (!password.matches(PASSWORD_RULE)) {
        //     System.out.println("❌ Password must be ≥6, alphanumeric, include at least one letter and one digit.");
        //     sc.close();
        //     return;
        // }

        boolean ok = login(firstName, lastName, ic, password);
        if (ok) {
            System.out.println("✅ Login successful. Welcome, " + firstName + "!");
        } else {
            System.out.println("❌ Invalid credentials. Please try again.");
        }

        sc.close();
    }
}
