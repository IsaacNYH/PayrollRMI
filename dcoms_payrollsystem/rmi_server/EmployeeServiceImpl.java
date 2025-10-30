package dcoms_payrollsystem.rmi_server;

import dcoms_payrollsystem.common.EmployeeService;
import dcoms_payrollsystem.common.Employee;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import java.util.regex.Pattern;

public class EmployeeServiceImpl extends UnicastRemoteObject implements EmployeeService {

    private static final String DB_URL  = "jdbc:derby://172.20.10.13:1527/PayrollDB;create=true";
    private static final String DB_USER = "username";
    private static final String DB_PASS = "password";

    // ===== Validation rules =====
    private static final Pattern IC_12_DIGITS      = Pattern.compile("^\\d{12}$");
    private static final Pattern NAME_NO_DIGITS    = Pattern.compile("^[A-Za-z][A-Za-z' -]*$");
    private static final Pattern PASSWORD_RULE     = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$");
    private static final Pattern EMP_ID_NUMERIC    = Pattern.compile("^\\d+$");

    private static boolean isBlank(String s) { return (s == null || s.trim().isEmpty()); }
    private static String safe(String s) { return s == null ? "" : s.trim(); }

    private static void validateEmployeeId(String id) throws RemoteException {
        if (isBlank(id) || !EMP_ID_NUMERIC.matcher(id).matches()) {
            throw new RemoteException("Employee ID must contain only digits.");
        }
    }

    private static void validateIC(String ic) throws RemoteException {
        if (ic.isEmpty() || !IC_12_DIGITS.matcher(ic).matches()) {
            throw new RemoteException("IC/Passport must be exactly 12 digits.");
        }
    }

    private static void validateName(String label, String name) throws RemoteException {
        if (name.isEmpty() || !NAME_NO_DIGITS.matcher(name).matches()) {
            throw new RemoteException(label + " must contain letters only.");
        }
    }

    private static void validatePassword(String pwd) throws RemoteException {
        if (pwd.isEmpty() || !PASSWORD_RULE.matcher(pwd).matches()) {
            throw new RemoteException("Password must be at least 6 characters, contain letters and digits.");
        }
    }

    public EmployeeServiceImpl() throws RemoteException { super(); }

    // ---------- Payroll helpers ----------
    private static int businessDaysInCurrentMonth() {
        YearMonth ym = YearMonth.now();
        LocalDate start = ym.atDay(1);
        LocalDate end   = ym.atEndOfMonth();
        int count = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            DayOfWeek dow = d.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) count++;
        }
        return count;
    }

    private static double r2(double v) { return Math.round(v * 100.0) / 100.0; }

    // ---------- New payroll API impls ----------
    @Override
    public Employee getEmployeeByIcPassport(String icPassport) throws RemoteException {
        Objects.requireNonNull(icPassport, "icPassport is required");
        final String sql = "SELECT ID, FIRST_NAME, LAST_NAME, ROLE, SALARY, IC_PASSPORT, PASSWORD " +
                           "FROM EMPLOYEE WHERE IC_PASSPORT = ?";
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, icPassport);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Employee(
                        rs.getString("ID"),
                        rs.getString("FIRST_NAME"),
                        rs.getString("LAST_NAME"),
                        rs.getString("ROLE"),
                        rs.getDouble("SALARY"),
                        rs.getString("IC_PASSPORT"),
                        rs.getString("PASSWORD")
                    );
                }
            }
            throw new RemoteException("Employee not found for IC/Passport: " + icPassport);
        } catch (SQLException e) {
            throw new RemoteException("DB error: " + e.getMessage(), e);
        }
    }

    @Override
    public void setWorkedDaysThisMonth(String icPassport, int workedDays) throws RemoteException {
        if (workedDays < 0) throw new RemoteException("Worked days cannot be negative.");
        int max = businessDaysInCurrentMonth();
        if (workedDays > max) throw new RemoteException("Worked days exceed business days in month (" + max + ").");

        Employee emp = getEmployeeByIcPassport(icPassport);

        String sql = "UPDATE PAYROLL SET WORKED_DAYS = ? WHERE EMPLOYEE_ID = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workedDays);
            ps.setString(2, emp.getId());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO PAYROLL (EMPLOYEE_ID, WORKED_DAYS, ALLOWANCE, GROSS_PAY, DEDUCTIONS, NET_PAY) " +
                    "VALUES (?, ?, 0, 0, 0, 0)")) {
                    insert.setString(1, emp.getId());
                    insert.setInt(2, workedDays);
                    insert.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to set worked days", e);
        }
    }

    @Override
    public void setAllowanceThisMonth(String icPassport, double allowance) throws RemoteException {
        if (allowance < 0) throw new RemoteException("Allowance cannot be negative.");
        Employee emp = getEmployeeByIcPassport(icPassport);

        String sql = "UPDATE PAYROLL SET ALLOWANCE = ? WHERE EMPLOYEE_ID = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, allowance);
            ps.setString(2, emp.getId());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                try (PreparedStatement insert = conn.prepareStatement(
                    "INSERT INTO PAYROLL (EMPLOYEE_ID, WORKED_DAYS, ALLOWANCE, GROSS_PAY, DEDUCTIONS, NET_PAY) " +
                    "VALUES (?, 0, ?, 0, 0, 0)")) {
                    insert.setString(1, emp.getId());
                    insert.setDouble(2, allowance);
                    insert.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to set allowance", e);
        }
    }

    @Override
    public double[] getPayrollBreakdownThisMonth(String icPassport) throws RemoteException {
        Employee emp = getEmployeeByIcPassport(icPassport);

        String sql = "SELECT WORKED_DAYS, ALLOWANCE FROM PAYROLL WHERE EMPLOYEE_ID = ?";
        int workedDays = 0;
        double allowance = 0.0;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    workedDays = rs.getInt("WORKED_DAYS");
                    allowance = rs.getDouble("ALLOWANCE");
                }
            }
        } catch (SQLException e) {
            throw new RemoteException("Error fetching payroll data", e);
        }

        int workingDays = businessDaysInCurrentMonth();
        double base     = (workingDays > 0) ? (emp.getSalary() / workingDays) * workedDays : 0.0;
        double epf      = base * 0.11;
        double socso    = base * 0.0005;
        double net      = base - epf - socso;
        double finalNet = net + allowance;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE PAYROLL SET GROSS_PAY=?, DEDUCTIONS=?, NET_PAY=? WHERE EMPLOYEE_ID=?")) {
            ps.setDouble(1, r2(base));
            ps.setDouble(2, r2(epf + socso));
            ps.setDouble(3, r2(finalNet));
            ps.setString(4, emp.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RemoteException("Error updating payroll breakdown", e);
        }

        return new double[]{ r2(base), r2(epf), r2(socso), r2(net), r2(allowance), r2(finalNet) };
    }

    @Override
    public int[] getDayCountsThisMonth(String icPassport) throws RemoteException {
        Employee emp = getEmployeeByIcPassport(icPassport);
        int workedDays = 0;
        String sql = "SELECT WORKED_DAYS FROM PAYROLL WHERE EMPLOYEE_ID = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    workedDays = rs.getInt("WORKED_DAYS");
                }
            }
        } catch (SQLException e) {
            throw new RemoteException("Error fetching day counts", e);
        }
        return new int[]{ workedDays, businessDaysInCurrentMonth() };
    }

    // ---------- Existing DB-backed APIs ----------
    @Override
    public void register(Employee emp) throws RemoteException {
        Objects.requireNonNull(emp, "Employee cannot be null");

        final String id        = safe(emp.getId());
        final String firstName = safe(emp.getFirstName());
        final String lastName  = safe(emp.getLastName());
        final String role      = safe(emp.getRole());
        final double salary    = emp.getSalary();
        final String ic        = safe(emp.getIcPassport());
        final String rawPwd    = safe(emp.getPassword());

        if (isBlank(id) || isBlank(firstName) || isBlank(lastName) ||
            isBlank(role) || salary <= 0 || isBlank(ic) || isBlank(rawPwd)) {
            throw new RemoteException("All fields must be filled and salary > 0.");
        }

        validateEmployeeId(id);
        validateName("First name", firstName);
        validateName("Last name", lastName);
        validateIC(ic);
        validatePassword(rawPwd);

        String hashed = rawPwd;

        final String sql = "INSERT INTO EMPLOYEE (ID, FIRST_NAME, LAST_NAME, ROLE, SALARY, IC_PASSPORT, PASSWORD) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.setString(4, role);
            stmt.setDouble(5, salary);
            stmt.setString(6, ic);
            stmt.setString(7, hashed);
            stmt.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new RemoteException("Registration failed: IC/Passport or Employee ID already exists.", e);
            }
            throw new RemoteException("Registration failed due to database error.", e);
        }
    }

    @Override
    public boolean icExists(String icPassport) throws RemoteException {
        final String ic = safe(icPassport);
        validateIC(ic);

        final String query = "SELECT 1 FROM EMPLOYEE WHERE IC_PASSPORT = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, ic);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RemoteException("Error checking IC existence.", e);
        }
    }

    @Override
    public boolean login(String firstName, String lastName, String icPassport, String password) throws RemoteException {
        final String f   = safe(firstName);
        final String l   = safe(lastName);
        final String ic  = safe(icPassport);
        final String pwd = safe(password);

        if (isBlank(f) || isBlank(l) || isBlank(ic) || isBlank(pwd)) {
            throw new RemoteException("All login fields must be filled.");
        }

        validateName("First name", f);
        validateName("Last name", l);
        validateIC(ic);

        final String query = "SELECT PASSWORD FROM EMPLOYEE WHERE FIRST_NAME = ? AND LAST_NAME = ? AND IC_PASSPORT = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, f);
            stmt.setString(2, l);
            stmt.setString(3, ic);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String stored = rs.getString(1);
                return stored.equals(pwd);
            }
        } catch (SQLException e) {
            throw new RemoteException("Login failed due to database error.", e);
        }
    }

    @Override
    public boolean updateFirstName(String icPassport, String newFirstName) throws RemoteException {
        final String ic   = safe(icPassport);
        final String name = safe(newFirstName);
        validateIC(ic);
        validateName("First name", name);
        return updateFieldWhitelisted(Column.FIRST_NAME, name, ic);
    }

    @Override
    public boolean updateLastName(String icPassport, String newLastName) throws RemoteException {
        final String ic   = safe(icPassport);
        final String name = safe(newLastName);
        validateIC(ic);
        validateName("Last name", name);
        return updateFieldWhitelisted(Column.LAST_NAME, name, ic);
    }

    @Override
    public boolean updatePassword(String icPassport, String newPassword) throws RemoteException {
        final String ic  = safe(icPassport);
        final String pwd = safe(newPassword);
        validateIC(ic);
        validatePassword(pwd);
        String hashed = pwd;
        return updateFieldWhitelisted(Column.PASSWORD, hashed, ic);
    }

    private enum Column {
        FIRST_NAME("FIRST_NAME"),
        LAST_NAME("LAST_NAME"),
        PASSWORD("PASSWORD");
        private final String col;
        Column(String c) { this.col = c; }
        public String col() { return col; }
    }

    private boolean updateFieldWhitelisted(Column column, String value, String icPassport) throws RemoteException {
        final String sql = "UPDATE EMPLOYEE SET " + column.col() + " = ? WHERE IC_PASSPORT = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, value);
            pstmt.setString(2, icPassport);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Update failed for " + column.col(), e);
        }
    }
}
