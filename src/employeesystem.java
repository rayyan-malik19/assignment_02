import java.util.*;

// Interface
interface Payable {
    double calculateNetSalary();
    void generatePayslip();
}

// Abstract Class
abstract class Employee {
    private String empId;
    private String name;
    private double basicSalary;

    public Employee(String empId, String name, double basicSalary) {
        this.empId = empId;
        this.name = name;
        this.basicSalary = basicSalary;
    }

    // Getters and Setters
    public String getEmpId() { return empId; }
    public String getName() { return name; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    // Abstract Method
    abstract double calculateTax();
}

// Permanent Employee Class
class PermanentEmployee extends Employee implements Payable {
    private double bonus;

    public PermanentEmployee(String empId, String name, double basicSalary, double bonus) {
        super(empId, name, basicSalary);
        this.bonus = bonus;
    }

    @Override
    double calculateTax() {
        return 0.10 * (getBasicSalary() + bonus);
    }

    @Override
    public double calculateNetSalary() {
        return (getBasicSalary() + bonus) - calculateTax();
    }

    @Override
    public void generatePayslip() {
        System.out.println("\n----- Payslip (Permanent Employee) -----");
        System.out.println("ID: " + getEmpId());
        System.out.println("Name: " + getName());
        System.out.println("Basic Salary: " + getBasicSalary());
        System.out.println("Bonus: " + bonus);
        System.out.println("Tax: " + calculateTax());
        System.out.println("Net Salary: " + calculateNetSalary());
        System.out.println("----------------------------------------\n");
    }

    public double getBonus() { return bonus; }
}

// Contract Employee Class
class ContractEmployee extends Employee implements Payable {
    private int contractDuration; // in months

    public ContractEmployee(String empId, String name, double basicSalary, int contractDuration) {
        super(empId, name, basicSalary);
        this.contractDuration = contractDuration;
    }

    @Override
    double calculateTax() {
        return 0.05 * getBasicSalary();
    }

    @Override
    public double calculateNetSalary() {
        return getBasicSalary() - calculateTax();
    }

    @Override
    public void generatePayslip() {
        System.out.println("\n----- Payslip (Contract Employee) -----");
        System.out.println("ID: " + getEmpId());
        System.out.println("Name: " + getName());
        System.out.println("Basic Salary: " + getBasicSalary());
        System.out.println("Contract Duration: " + contractDuration + " months");
        System.out.println("Tax: " + calculateTax());
        System.out.println("Net Salary: " + calculateNetSalary());
        System.out.println("---------------------------------------\n");
    }

    public int getContractDuration() { return contractDuration; }
}

// Main Class
public class employeesystem {
    static ArrayList<Employee> employees = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== Employee Payroll Management System =====");
            System.out.println("1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Search Employee");
            System.out.println("4. Highest Net Salary");
            System.out.println("5. Average Salary");
            System.out.println("6. Generate Payslip");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");
            choice = getIntInput(sc);

            switch (choice) {
                case 1 -> addEmployee(sc);
                case 2 -> viewAll();
                case 3 -> searchEmployee(sc);
                case 4 -> highestSalary();
                case 5 -> averageSalary();
                case 6 -> generatePayslip(sc);
                case 7 -> System.out.println("Exiting... Goodbye!");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 7);

        sc.close();
    }

    // Add Employee
    static void addEmployee(Scanner sc) {
        if (employees.size() >= 5) {
            System.out.println("Maximum 5 employees allowed!");
            return;
        }

        System.out.print("Enter Employee Type (Permanent/Contract): ");
        String type = sc.nextLine().trim();

        System.out.print("Enter ID: ");
        String id = sc.nextLine().trim();

        // Check for unique ID
        for (Employee e : employees) {
            if (e.getEmpId().equalsIgnoreCase(id)) {
                System.out.println("Employee ID already exists!");
                return;
            }
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Basic Salary: ");
        double basic = getDoubleInput(sc);
        if (basic <= 0) {
            System.out.println("Salary must be positive!");
            return;
        }

        if (type.equalsIgnoreCase("Permanent")) {
            System.out.print("Enter Bonus: ");
            double bonus = getDoubleInput(sc);
            if (bonus < 0) {
                System.out.println("Bonus must be positive!");
                return;
            }
            employees.add(new PermanentEmployee(id, name, basic, bonus));

        } else if (type.equalsIgnoreCase("Contract")) {
            System.out.print("Enter Contract Duration (months): ");
            int duration = getIntInput(sc);
            employees.add(new ContractEmployee(id, name, basic, duration));

        } else {
            System.out.println("Invalid employee type!");
            return;
        }

        System.out.println("Employee added successfully!");
    }

    // View All Employees
    static void viewAll() {
        if (employees.isEmpty()) {
            System.out.println("No employees found!");
            return;
        }

        System.out.println("\n--------------------------------------------------------------------------------------------");
        System.out.printf("%-8s %-12s %-12s %-12s %-15s %-12s %-12s%n",
                "ID", "Name", "Type", "BasicSalary", "Bonus/Duration", "Tax", "NetSalary");
        System.out.println("--------------------------------------------------------------------------------------------");

        for (Employee e : employees) {
            Payable p = (Payable) e;
            String type;
            String extra;

            if (e instanceof PermanentEmployee pe) {
                type = "Permanent";
                extra = String.valueOf(pe.getBonus());
            } else {
                ContractEmployee ce = (ContractEmployee) e;
                type = "Contract";
                extra = ce.getContractDuration() + " months";
            }

            System.out.printf("%-8s %-12s %-12s %-12.2f %-15s %-12.2f %-12.2f%n",
                    e.getEmpId(), e.getName(), type, e.getBasicSalary(), extra,
                    e.calculateTax(), p.calculateNetSalary());
        }
        System.out.println("--------------------------------------------------------------------------------------------");
    }

    // Search Employee
    static void searchEmployee(Scanner sc) {
        System.out.print("Enter Employee ID: ");
        String id = sc.nextLine().trim();

        for (Employee e : employees) {
            if (e.getEmpId().equalsIgnoreCase(id)) {
                ((Payable) e).generatePayslip();
                return;
            }
        }
        System.out.println("Employee not found!");
    }

    // Highest Salary
    static void highestSalary() {
        if (employees.isEmpty()) {
            System.out.println("No employees found!");
            return;
        }

        Employee top = employees.get(0);
        double maxSalary = ((Payable) top).calculateNetSalary();

        for (Employee e : employees) {
            double current = ((Payable) e).calculateNetSalary();
            if (current > maxSalary) {
                maxSalary = current;
                top = e;
            }
        }

        System.out.println("\nEmployee with Highest Net Salary:");
        ((Payable) top).generatePayslip();
    }

    // Average Salary
    static void averageSalary() {
        if (employees.isEmpty()) {
            System.out.println("No employees found!");
            return;
        }

        double total = 0;
        for (Employee e : employees) {
            total += ((Payable) e).calculateNetSalary();
        }

        double avg = total / employees.size();
        System.out.println("Average Net Salary of All Employees: " + avg);
    }

    // Generate Payslip
    static void generatePayslip(Scanner sc) {
        System.out.print("Enter Employee ID: ");
        String id = sc.nextLine().trim();

        for (Employee e : employees) {
            if (e.getEmpId().equalsIgnoreCase(id)) {
                ((Payable) e).generatePayslip();
                return;
            }
        }
        System.out.println("Employee not found!");
    }

    // Helper methods for safe input
    static int getIntInput(Scanner sc) {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.print("Invalid input! Enter a number: ");
            }
        }
    }

    static double getDoubleInput(Scanner sc) {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.print("Invalid input! Enter a number: ");
            }
        }
    }
}
