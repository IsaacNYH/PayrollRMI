// File: DatabaseAdminMenu.java
package dcoms_payrollsystem.jdbc;

import java.sql.*;
import java.util.Scanner;

public class DatabaseAdminMenu {
    private static final String DB_URL = "jdbc:derby://172.20.10.13:1527/PayrollDB";
    private static final String DB_USER = "username";
    private static final String DB_PASS = "password";

    public static void main(String[] args) {
        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Derby Driver not found.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== Database Admin Menu =====");
            System.out.println("1. View all tables, columns, and data");
            System.out.println("2. Clear all tables (drop everything)");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            while (!scanner.hasNextInt()) {
                System.out.print("Invalid input. Please enter a number: ");
                scanner.next();
            }

            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("Viewing database contents...");
                    new Thread(DatabaseAdminMenu::viewDatabaseContents).start(); // Threaded
                    break;
                case 2:
                    System.out.println("Dropping all tables...");
                    new Thread(DatabaseAdminMenu::dropAllTables).start(); // Threaded
                    break;
                case 0:
                    System.out.println("Exiting Admin Menu...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

            // Optional: give threads a moment to print output cleanly
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        } while (choice != 0);

        scanner.close();
    }

private static void viewDatabaseContents() {
    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
        DatabaseMetaData meta = conn.getMetaData();
        ResultSet tables = meta.getTables(null, DB_USER.toUpperCase(), "%", new String[]{"TABLE"});

        while (tables.next()) {
            String tableName = tables.getString("TABLE_NAME");
            System.out.println("\n--- Table: " + tableName + " ---");

            java.util.List<String> cols = new java.util.ArrayList<>();
            try (ResultSet c = meta.getColumns(null, DB_USER.toUpperCase(), tableName, "%")) {
                while (c.next()) cols.add(c.getString("COLUMN_NAME"));
            }

            String select = "SELECT " + String.join(", ", cols) + " FROM " + tableName;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(select)) {

                java.util.List<String[]> rows = new java.util.ArrayList<>();
                int colCount = cols.size();
                int[] widths = new int[colCount];
                for (int i = 0; i < colCount; i++) widths[i] = cols.get(i).length();

                while (rs.next()) {
                    String[] row = new String[colCount];
                    for (int i = 0; i < colCount; i++) {
                        String v = rs.getString(cols.get(i));
                        if (v == null) v = "";
                        row[i] = v;
                        if (v.length() > widths[i]) widths[i] = v.length();
                    }
                    rows.add(row);
                }

                printSeparator(widths);
                printRow(cols.toArray(new String[0]), widths);
                printSeparator(widths);
                for (String[] r : rows) printRow(r, widths);
                printSeparator(widths);
            }
        }
    } catch (SQLException e) {
        System.err.println("Error reading database: " + e.getMessage());
    }
}

private static void printSeparator(int[] widths) {
    StringBuilder sep = new StringBuilder();
    sep.append("+");
    for (int w : widths) {
        for (int i = 0; i < w + 2; i++) sep.append("-");
        sep.append("+");
    }
    System.out.println(sep);
}

private static void printRow(String[] row, int[] widths) {
    StringBuilder out = new StringBuilder();
    out.append("|");
    for (int i = 0; i < row.length; i++) {
        out.append(" ").append(String.format("%-" + widths[i] + "s", row[i])).append(" |");
    }
    System.out.println(out);
}

    private static void dropAllTables() {
        String[] tablesToDrop = {"AUDIT_LOGS", "PAYROLL", "EMPLOYEE"};

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement()) {

            for (String table : tablesToDrop) {
                try {
                    stmt.executeUpdate("DROP TABLE " + table);
                    System.out.println("Dropped table: " + table);
                } catch (SQLException e) {
                    if ("42Y55".equals(e.getSQLState())) {
                        System.out.println("Table " + table + " does not exist. Skipping.");
                    } else {
                        System.err.println("Error dropping table " + table + ": " + e.getMessage());
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error during table deletion: " + e.getMessage());
        }
    }
}
