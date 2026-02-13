import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EmployeeManagementSystem {
    
    // Database configuration
    private static final String URL = "jdbc:mysql://localhost:3306/company_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";  // Change to your MySQL username
    private static final String PASSWORD = "shiva@jjmvs999";  // Change to your MySQL password
    
    // Employee class (inner class)
    static class Employee {
        private int id;
        private String name;
        private String email;
        private String department;
        private double salary;
        
        public Employee() {}
        
        public Employee(String name, String email, String department, double salary) {
            this.name = name;
            this.email = email;
            this.department = department;
            this.salary = salary;
        }
        
        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public double getSalary() { return salary; }
        public void setSalary(double salary) { this.salary = salary; }
        
        @Override
        public String toString() {
            return String.format("ID: %d | Name: %s | Email: %s | Dept: %s | Salary: ₹%.2f", 
                               id, name, email, department, salary);
        }
    }
    
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("🔗 Connecting to database...");
        if (!testConnection()) {
            System.out.println("❌ Database connection failed! Please check credentials.");
            return;
        }
        
        while (true) {
            showMenu();
            int choice = getChoice();
            
            switch (choice) {
                case 1: addEmployee(); break;
                case 2: viewAllEmployees(); break;
                case 3: updateEmployee(); break;
                case 4: deleteEmployee(); break;
                case 5: searchEmployee(); break;
                case 6: 
                    System.out.println("👋 Thank you for using Employee Management System!");
                    scanner.close();
                    return;
                default: 
                    System.out.println("❌ Invalid choice! Please try again.");
            }
            System.out.println("\n" + "=".repeat(50) + "\n");
        }
    }
    
    private static void showMenu() {
        System.out.println("\n📋 ==== Employee Management System ====");
        System.out.println("1. ➕ Add Employee");
        System.out.println("2. 📋 View All Employees");
        System.out.println("3. ✏️ Update Employee");
        System.out.println("4. ❌ Delete Employee");
        System.out.println("5. 🔍 Search Employee by ID");
        System.out.println("6. 🚪 Exit");
        System.out.print("Enter your choice: ");
    }
    
    private static int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private static boolean testConnection() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            return true;
        } catch (SQLException e) {
            System.out.println("Connection Error: " + e.getMessage());
            return false;
        }
    }
    
    private static void addEmployee() {
        System.out.print("👤 Enter employee name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("❌ Name cannot be empty!");
            return;
        }
        
        System.out.print("📧 Enter employee email: ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) {
            System.out.println("❌ Email cannot be empty!");
            return;
        }
        
        System.out.print("🏢 Enter department: ");
        String dept = scanner.nextLine().trim();
        
        System.out.print("💰 Enter salary: ");
        try {
            double salary = Double.parseDouble(scanner.nextLine().trim());
            Employee emp = new Employee(name, email, dept, salary);
            
            String sql = "INSERT INTO employees (name, email, department, salary) VALUES (?, ?, ?, ?)";
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, emp.getName());
                pstmt.setString(2, emp.getEmail());
                pstmt.setString(3, emp.getDepartment());
                pstmt.setDouble(4, emp.getSalary());
                
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("✅ Employee added successfully!");
                } else {
                    System.out.println("❌ Failed to add employee!");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid salary format!");
        } catch (SQLException e) {
            System.out.println("❌ Error adding employee: " + e.getMessage());
        }
    }
    
    private static void viewAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY id";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getInt("id"));
                emp.setName(rs.getString("name"));
                emp.setEmail(rs.getString("email"));
                emp.setDepartment(rs.getString("department"));
                emp.setSalary(rs.getDouble("salary"));
                employees.add(emp);
            }
            
            if (employees.isEmpty()) {
                System.out.println("📭 No employees found!");
                return;
            }
            
            System.out.println("\n📋 --- All Employees (" + employees.size() + ") ---");
            System.out.println("-".repeat(80));
            for (Employee emp : employees) {
                System.out.println(emp);
            }
            System.out.println("-".repeat(80));
            
        } catch (SQLException e) {
            System.out.println("❌ Error fetching employees: " + e.getMessage());
        }
    }
    
    private static void searchEmployee() {
        System.out.print("🔍 Enter employee ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            String sql = "SELECT * FROM employees WHERE id = ?";
            
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, id);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        Employee emp = new Employee();
                        emp.setId(rs.getInt("id"));
                        emp.setName(rs.getString("name"));
                        emp.setEmail(rs.getString("email"));
                        emp.setDepartment(rs.getString("department"));
                        emp.setSalary(rs.getDouble("salary"));
                        System.out.println("\n✅ Employee found:\n" + emp);
                    } else {
                        System.out.println("❌ Employee not found with ID: " + id);
                    }
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format!");
        } catch (SQLException e) {
            System.out.println("❌ Error searching employee: " + e.getMessage());
        }
    }
    
    private static void updateEmployee() {
        System.out.print("✏️ Enter employee ID to update: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Employee emp = getEmployeeById(id);
            
            if (emp == null) {
                System.out.println("❌ Employee not found!");
                return;
            }
            
            System.out.println("Current details: " + emp);
            scanner.nextLine(); // consume newline
            
            System.out.print("🏢 New department (Enter to skip): ");
            String dept = scanner.nextLine().trim();
            if (!dept.isEmpty()) emp.setDepartment(dept);
            
            System.out.print("💰 New salary (Enter to skip): ");
            String salaryStr = scanner.nextLine().trim();
            if (!salaryStr.isEmpty()) {
                try {
                    double salary = Double.parseDouble(salaryStr);
                    emp.setSalary(salary);
                } catch (NumberFormatException e) {
                    System.out.println("❌ Invalid salary format!");
                    return;
                }
            }
            
            String sql = "UPDATE employees SET department = ?, salary = ? WHERE id = ?";
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, emp.getDepartment());
                pstmt.setDouble(2, emp.getSalary());
                pstmt.setInt(3, emp.getId());
                
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("✅ Employee updated successfully!");
                } else {
                    System.out.println("❌ Update failed!");
                }
            }
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format!");
        } catch (SQLException e) {
            System.out.println("❌ Error updating employee: " + e.getMessage());
        }
    }
    
    private static void deleteEmployee() {
        System.out.print("❌ Enter employee ID to delete: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            String sql = "DELETE FROM employees WHERE id = ?";
            
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, id);
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("✅ Employee deleted successfully!");
                } else {
                    System.out.println("❌ No employee found with ID: " + id);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format!");
        } catch (SQLException e) {
            System.out.println("❌ Error deleting employee: " + e.getMessage());
        }
    }
    
    private static Employee getEmployeeById(int id) {
        String sql = "SELECT * FROM employees WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Employee emp = new Employee();
                    emp.setId(rs.getInt("id"));
                    emp.setName(rs.getString("name"));
                    emp.setEmail(rs.getString("email"));
                    emp.setDepartment(rs.getString("department"));
                    emp.setSalary(rs.getDouble("salary"));
                    return emp;
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return null;
    }
}
