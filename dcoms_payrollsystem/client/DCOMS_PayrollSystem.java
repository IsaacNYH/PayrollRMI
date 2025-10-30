package dcoms_payrollsystem.client;
import java.util.Scanner;

public class DCOMS_PayrollSystem {

    // One shared Scanner for the whole app; never close System.in.
    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Starting Payroll System...");

        while (true) {
            System.out.println("\n===== Payroll System Main Menu =====");
            System.out.println("1. Register Employee");
            System.out.println("2. Login");
            System.out.println("0. Exit");

            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1: {
                    System.out.println("Employee Registration selected.");
                    RegisterEmployee.registerEmployee();
                    break;
                }
                case 2: {
                    System.out.println("Login selected.");

                    String firstName = readLine("Enter first name: ");
                    String lastName  = readLine("Enter last name: ");
                    String ic        = readLine("Enter IC/Passport number: ");
                    String password  = readLine("Enter password: ");

                    if (LoginEmployee.login(firstName, lastName, ic, password)) {
                        System.out.println("Login successful. Welcome, " + firstName + "!");

                        System.out.println("1. Go to Self-Service Portal");
                        System.out.println("2. Return to Main Menu");
                        int loginChoice = readInt("Enter your choice: ");

                        if (loginChoice == 1) {
                            // Launch the self-service menu for this user
                            SelfServicePortal.selfServiceMenu(ic);
                        } else {
                            System.out.println("Returning to Main Menu...");
                        }
                    } else {
                        System.out.println("Invalid credentials. Please try again.");
                    }
                    break;
                }
                case 0: {
                    System.out.println("Exiting system...");
                    return; // IMPORTANT: do not SC.close(); keep stdin open
                }
                default: {
                    System.out.println("Invalid choice. Try again.");
                }
            }
        }
    }

    // ---- Helpers to avoid Scanner pitfalls ----

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!SC.hasNextLine()) {
                System.out.println("\nInput stream closed. Exiting.");
                System.exit(0);
            }
            String s = SC.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {
            System.out.println("\nInput stream closed. Exiting.");
            System.exit(0);
        }
        return SC.nextLine().trim();
    }
}

