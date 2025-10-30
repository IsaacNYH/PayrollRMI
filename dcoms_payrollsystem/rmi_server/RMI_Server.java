package dcoms_payrollsystem.rmi_server;

import dcoms_payrollsystem.common.EmployeeService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMI_Server {
    public static void main(String[] args) {
        try {
            // Force RMI to advertise your external IP
            System.setProperty("java.rmi.server.hostname", "172.20.10.13");

            EmployeeService service = new EmployeeServiceImpl();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("EmployeeService", service);

            System.out.println("RMI Server is running and bound as 'EmployeeService'");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
