# PayrollRMI
This project uses Java RMI (Remote Method Invocation) to execute remote employee registration, login, and payroll processing. Clients invoke methods on a remote server device via RMI interface. The system integrates an Apache Derby database for persistent storage and adopts a 3-tier architecture: Presentation (client), Logic (RMI server), and Data (JDBC/Derby). This project is made to run on 2-3 (configurable) seperate devices connected by a network.



Key Folders:

common/
Employee.java – Serializable POJO for employee data transfer over RMI.
EmployeeService.java – RMI remote interface defining register, login, getPayroll.

rmi_server/
RMI_Server.java – Starts RMI registry on port 1099 and binds EmployeeService.
EmployeeServiceImpl.java – Implements RMI methods with JDBC calls to embedded Derby.

jdbc/
PayrollDBSetup.java – Creates EMPLOYEE and PAYROLL tables in embedded Derby.
DatabaseAdminMenu.java – Admin console to view/drop tables (debug only).

client/
PayrollMainGUI.java – Main launcher of the payroll client GUI; orchestrates login, registration, and service portal via RMI.
LoginEmployeeGUI.java, RegisterEmployeeGUI.java, SelfServicePortalGUI.java – Swing-based UI panels for login, registration, and employee self-service.
RMIClient.java – RMI stub loader; connects to EmployeeService on the host IP address.
RegisterEmployee.java, ReportsGUI.java, SelfServicePortal.java – Backend logic and data models for registration, reporting, and portal actions.


Server Device (172.20.10.13): Requires the rmi_server/ + jdbc/ + common/ folders.
– Runs RMI registry & embedded Derby DB.
- Host IP can and should be changed.
- The third tier (DB) currently exists as logical separation (JDBC layer) and can be seperated easily to another physical device.
- The RMI server exposes remote objects for payroll operations, while the JDBC layer manages persistent employee and transaction data.
  
Client Device: Requires the client/ + common/ folders.
- Runs payroll client.
- Runs the Payroll Client Application, which connects remotely to the RMI Server for authentication, employee registration, and payroll computation.
- Uses Java RMI to invoke methods hosted on the server, providing a thin-client architecture where business logic and data management remain centralized.
- Designed for multi-user environments, allowing multiple clients to access and interact with the system concurrently.

NOTE: Unrelated folders for each device should be deleted to ensure proper isolation between components. For example, the client device should not contain any server or database files, and vice versa.



Firewall Configuration (Enable TCP Access for RMI Communication)

| Device | Port        | Protocol | Direction | Purpose                               |
|---------|-------------|-----------|------------|------------------------------------|
| Server  | 1099        | TCP       | Inbound    | RMI Registry                       |
| Server  | 1527        | TCP       | Inbound    | Derby Network Server               |
| Client  | 1099        | TCP       | Outbound   | Connect to RMI                     |
| Client  | 1527        | TCP       | Outbound   | Connect to Derby (future)          |
