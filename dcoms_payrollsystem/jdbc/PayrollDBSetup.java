// File: PayrollDBSetup.java
package dcoms_payrollsystem.jdbc;

import java.sql.*;

public class PayrollDBSetup {

    public static void initialize() {
        String url = "jdbc:derby://172.20.10.13:1527/PayrollDB;create=true";
        String username = "username";
        String password = "password";

        String[] tableSQLs = {
            "CREATE TABLE EMPLOYEE (" +
                "ID VARCHAR(50) PRIMARY KEY, " +
                "FIRST_NAME VARCHAR(100), " +
                "LAST_NAME VARCHAR(100), " +
                "ROLE VARCHAR(100), " +
                "SALARY DOUBLE, " +
                "IC_PASSPORT VARCHAR(100) UNIQUE, " +
                "PASSWORD VARCHAR(50))",

            "CREATE TABLE PAYROLL (" +
                "ID INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                "EMPLOYEE_ID VARCHAR(50) REFERENCES EMPLOYEE(ID), " +
                "WORKED_DAYS INT, " +
                "ALLOWANCE DECIMAL(10,2), " +
                "GROSS_PAY DECIMAL(10,2), " +
                "DEDUCTIONS DECIMAL(10,2), " +
                "NET_PAY DECIMAL(10,2))",
        };

        try (Connection conn = DriverManager.getConnection(url, username, password);
             Statement stmt = conn.createStatement()) {
            Class.forName("org.apache.derby.jdbc.ClientDriver");

            for (String sql : tableSQLs) {
                try {
                    stmt.executeUpdate(sql);
                    System.out.println("Table created.");
                } catch (SQLException e) {
                    if ("X0Y32".equals(e.getSQLState())) {
                        System.out.println("Table already exists. Skipping.");
                    } else {
                        throw e;
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("DB Setup Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("Initializing Payroll Database...");
        initialize();
        System.out.println("Database setup complete.");
    }
}
