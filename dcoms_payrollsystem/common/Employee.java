
package dcoms_payrollsystem.common;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Represents an employee in the DCOMS Payroll System.
 * This class is serializable for use in data transfer or storage.
 */
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String firstName;
    private String lastName;
    private String role;
    private double salary;
    private String icPassport;
    private String password;

    public Employee() {}

    public Employee(String id, String firstName, String lastName, String role, double salary, String icPassport, String password) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.salary = salary;
        this.icPassport = icPassport;
        this.password = password;
    }

    // Getters
    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getRole() { return role; }
    public double getSalary() { return salary; }
    public String getIcPassport() { return icPassport; }
    public String getPassword() { return password; }

    // Setters (minimal)
    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + id + "), Role: " + role + ", Salary: RM" + salary;
    }

    /** Prints a nice payroll report in the console. */
    public static void viewReport(
            double baseMonthly,
            double epf,
            double socso,
            double net,
            double allowance,
            double finalNet,
            int workedDays,
            int workingDaysInMonth
    ) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("ms", "MY"));
        System.out.println("\n===== Payroll Report (This Month) =====");
        System.out.printf("Working days in month : %d\n", workingDaysInMonth);
        System.out.printf("Employee worked days  : %d\n", workedDays);
        System.out.println("----------------------------------------");
        System.out.printf("Prorated gross salary: %s\n", nf.format(baseMonthly));
        System.out.printf("EPF (11%%) deducted   : %s\n", nf.format(epf));
        System.out.printf("SOCSO (0.05%%) deducted: %s\n", nf.format(socso));
        System.out.println("----------------------------------------");
        System.out.printf("Net after deductions : %s\n", nf.format(net));
        System.out.printf("Allowance (added)    : %s\n", nf.format(allowance));
        System.out.println("----------------------------------------");
        System.out.printf("Final payable amount : %s\n", nf.format(finalNet));
        System.out.println("========================================\n");
    }
}
