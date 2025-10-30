
package dcoms_payrollsystem.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface EmployeeService extends Remote {
    // Existing APIs (keep your real implementations server-side)
    void register(Employee emp) throws RemoteException;
    boolean icExists(String ic) throws RemoteException;
    boolean login(String firstName, String lastName, String icPassport, String password) throws RemoteException;
    boolean updateFirstName(String icPassport, String newFirstName) throws RemoteException;
    boolean updateLastName(String icPassport, String newLastName) throws RemoteException;
    boolean updatePassword(String icPassport, String newPassword) throws RemoteException;

    // === New payroll-related APIs ===
    Employee getEmployeeByIcPassport(String icPassport) throws RemoteException;
    void setWorkedDaysThisMonth(String icPassport, int workedDays) throws RemoteException;  // employee input
    void setAllowanceThisMonth(String icPassport, double allowance) throws RemoteException; // HR input
    double[] getPayrollBreakdownThisMonth(String icPassport) throws RemoteException; // [base, epf, socso, net, allowance, finalNet]
    int[] getDayCountsThisMonth(String icPassport) throws RemoteException; // [workedDays, workingDaysInMonth]
}
