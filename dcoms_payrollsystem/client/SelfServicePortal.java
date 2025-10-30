package dcoms_payrollsystem.client;

import dcoms_payrollsystem.common.Employee;
import dcoms_payrollsystem.common.EmployeeService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class SelfServicePortal {

    // one shared scanner; do NOT close System.in
    private static final Scanner SC = new Scanner(System.in);

    public static void selfServiceMenu(String icPassport) {
        try {
            Registry registry = LocateRegistry.getRegistry("10.156.188.160", 1099);
            EmployeeService service = (EmployeeService) registry.lookup("EmployeeService");

            int choice;
            do {
                System.out.println("\n===== Self-Service Menu =====");
                System.out.println("1. Update First Name");
                System.out.println("2. Update Last Name");
                System.out.println("3. Change Password");
                System.out.println("4. Enter Worked Days (This Month)");
                System.out.println("5. Add/Update Allowance");
                System.out.println("6. View Payroll Report");
                System.out.println("0. Exit");

                choice = readInt("Choose: ");

                switch (choice) {
                    case 1: {
                        String newFirst = readLine("Enter new first name: ");
                        try {
                            if (service.updateFirstName(icPassport, newFirst)) {
                                System.out.println("First name updated.");
                            } else {
                                System.out.println("Update failed.");
                            }
                        } catch (Exception ex) {
                            System.err.println("Error: " + ex.getMessage());
                        }
                        break;
                    }
                    case 2: {
                        String newLast = readLine("Enter new last name: ");
                        try {
                            if (service.updateLastName(icPassport, newLast)) {
                                System.out.println("Last name updated.");
                            } else {
                                System.out.println("Update failed.");
                            }
                        } catch (Exception ex) {
                            System.err.println("Error: " + ex.getMessage());
                        }
                        break;
                    }
                    case 3: {
                        String newPass = readLine("Enter new password: ");
                        try {
                            if (service.updatePassword(icPassport, newPass)) {
                                System.out.println("Password updated.");
                            } else {
                                System.out.println("Update failed.");
                            }
                        } catch (Exception ex) {
                            System.err.println("Error: " + ex.getMessage());
                        }
                        break;
                    }
                    case 4: {
                        try {
                            int worked = readInt("Enter total worked days this month: ");
                            service.setWorkedDaysThisMonth(icPassport, worked);
                            int[] days = service.getDayCountsThisMonth(icPassport);
                            System.out.println("Saved. Worked days = " + days[0] + " / Business days in month = " + days[1]);
                        } catch (Exception ex) {
                            System.err.println("Error: " + ex.getMessage());
                        }
                        break;
                    }
                    case 5: {
                        try {
                            double allowance = readDouble("Enter allowance amount (RM): ");
                            service.setAllowanceThisMonth(icPassport, allowance);
                            System.out.println("Allowance saved to database.");
                        } catch (Exception ex) {
                            System.err.println("Error: " + ex.getMessage());
                        }
                        break;
                    }
                    case 6: {
                        try {
                            // fetch payroll breakdown and day counts from DB
                            double[] nums = service.getPayrollBreakdownThisMonth(icPassport);
                            int[] days = service.getDayCountsThisMonth(icPassport);

                            // console report ONLY (PDF removed)
                            Employee.viewReport(
                                nums[0], // base pay
                                nums[1], // EPF
                                nums[2], // SOCSO
                                nums[3], // net pay (before allowance)
                                nums[4], // allowance
                                nums[5], // final net (after allowance)
                                days[0], // worked days
                                days[1]  // total business days
                            );
                        } catch (Exception ex) {
                            System.err.println("Error: " + ex.getMessage());
                        }
                        break;
                    }
                    case 0:
                        System.out.println("Exiting self-service menu...");
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } while (choice != 0);

        } catch (Exception e) {
            System.err.println("Self-service error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ---------- safe input helpers ----------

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

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!SC.hasNextLine()) {
                System.out.println("\nInput stream closed. Exiting.");
                System.exit(0);
            }
            String s = SC.nextLine().trim();
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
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

    // ---------- optional: run directly ----------
    public static void main(String[] args) {
        String ic = (args != null && args.length > 0) ? args[0] : readLine("Enter your IC/Passport to login to Self-Service: ");
        if (ic.isEmpty()) {
            System.out.println("IC/Passport cannot be empty.");
            return;
        }
        selfServiceMenu(ic);
    }
}
