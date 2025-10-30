package dcoms_payrollsystem.client;

import dcoms_payrollsystem.common.Employee;
import dcoms_payrollsystem.common.EmployeeService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class RegisterEmployee {

    // Same regexes as server (Java 8 compatible)
    private static final String EMP_ID_NUMERIC = "^\\d+$";
    private static final String NAME_NO_DIGITS = "^[A-Za-z][A-Za-z' -]*$";
    private static final String IC_12_DIGITS   = "^\\d{12}$";
    private static final String PASSWORD_RULE  = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$";

    public static void registerEmployee() {
        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("=== Employee Registration ===");
            System.out.println("Reminders:");
            System.out.println(" - Employee ID: digits only");
            System.out.println(" - IC/Passport: exactly 12 digits");
            System.out.println(" - First/Last name: letters only (no numbers; spaces/'/- allowed)");
            System.out.println(" - Password: ≥ 6 chars, alphanumeric, includes letters AND digits");
            System.out.println(" - Salary: must be > 0");
            System.out.println();

            System.out.print("Enter employee ID: ");
            String id = scanner.nextLine().trim();

            System.out.print("Enter first name: ");
            String firstName = scanner.nextLine().trim();

            System.out.print("Enter last name: ");
            String lastName = scanner.nextLine().trim();

            System.out.print("Enter employee role: ");
            String role = scanner.nextLine().trim();

            System.out.print("Enter employee salary (RM): ");
            double salary;
            try {
                salary = Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException nfe) {
                System.out.println("❌ Salary must be a number.");
                return;
            }

            System.out.print("Enter IC/Passport number: ");
            String icPassport = scanner.nextLine().trim();

            System.out.print("Enter password: ");
            String password = scanner.nextLine().trim();

            // Local validation mirroring server rules
            if (id.isEmpty() || firstName.isEmpty() || lastName.isEmpty()
                    || role.isEmpty() || salary <= 0 || icPassport.isEmpty() || password.isEmpty()) {
                System.out.println("❌ All fields must be filled correctly and salary > 0.");
                return;
            }
            if (!id.matches(EMP_ID_NUMERIC)) {
                System.out.println("❌ Employee ID must contain digits only.");
                return;
            }
            if (!firstName.matches(NAME_NO_DIGITS)) {
                System.out.println("❌ First name must contain letters only (spaces/'/- allowed).");
                return;
            }
            if (!lastName.matches(NAME_NO_DIGITS)) {
                System.out.println("❌ Last name must contain letters only (spaces/'/- allowed).");
                return;
            }
            if (!icPassport.matches(IC_12_DIGITS)) {
                System.out.println("❌ IC/Passport must be exactly 12 digits.");
                return;
            }
            if (!password.matches(PASSWORD_RULE)) {
                System.out.println("❌ Password must be ≥6, alphanumeric, include at least one letter and one digit.");
                return;
            }

            // Connect to RMI Registry
            Registry registry = LocateRegistry.getRegistry("10.156.188.160", 1099);
            EmployeeService service = (EmployeeService) registry.lookup("EmployeeService");

            // Check if IC/Passport exists
            if (service.icExists(icPassport)) {
                System.out.println("❌ IC/Passport already exists. Please use a different one.");
                return;
            }

            // Create and send
            Employee emp = new Employee(id, firstName, lastName, role, salary, icPassport, password);
            service.register(emp);
            System.out.println("✅ Employee registered successfully!");

        } catch (Exception e) {
            System.err.println("Error during registration: " + e.getMessage());
        }
    }
}
