import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

    /**
     * UI.java  –  Console User Interface
     * ------------------------------------
     * This class handles everything the user SEES and TYPES in the terminal.

     * Flow:
     *   1. Show Login Screen
     *   2. If login succeeds → show Main Menu
     *   3. Admin can pick an option from the menu (add, view, update, delete, search, stats)
     *   4. Each option calls the right StudentDAO method
     */
    public class UI {

        private static final Scanner scanner = new Scanner(System.in);
        private static StudentDAO studentDAO;

        // Initialise the DAO (connects to DB) when the class loads
        static {
            try {
                studentDAO = new StudentDAO();
            } catch (SQLException e) {
                System.out.println("  ❌ Cannot connect to database: " + e.getMessage());
                System.out.println("  ➡  Make sure XAMPP MySQL is running and student.sql was executed.");
                System.exit(1);
            }
        }

        // ── Entry point called from Main ──────────────────────────────────────────

        public static void start() {
            printBanner();
            showLoginScreen();
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  BANNER
        // ═══════════════════════════════════════════════════════════════════════════

        private static void printBanner() {
            System.out.println();
            System.out.println("  ╔══════════════════════════════════════════════════════════╗");
            System.out.println("  ║      SmartStudent  –  Management System                  ║");
            System.out.println("  ║        Java  +  JDBC  +  MySQL  Console App              ║");
            System.out.println("  ╚══════════════════════════════════════════════════════════╝");
            System.out.println();
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  LOGIN SCREEN
        // ═══════════════════════════════════════════════════════════════════════════

        private static void showLoginScreen() {
            int attempts = 0;
            int maxAttempts = 3;

            while (attempts < maxAttempts) {
                System.out.println("  ┌─────────────────────────────────────┐");
                System.out.println("  │           ADMIN  LOGIN              │");
                System.out.println("  └─────────────────────────────────────┘");
                System.out.print("  Username : ");
                String username = scanner.nextLine().trim();
                System.out.print("  Password : ");
                String password = scanner.nextLine().trim();

                if (AdminService.login(username, password)) {
                    System.out.println("\n  ✅ Login successful! Welcome, Admin!\n");
                    showMainMenu();
                    return;
                } else {
                    attempts++;
                    int left = maxAttempts - attempts;
                    System.out.println("\n  ❌ Invalid credentials! Attempts remaining: " + left + "\n");
                }
            }

            System.out.println("\n  🔒 Too many failed attempts. System locked. Exiting...\n");
            DatabaseConnection.closeConnection();
            System.exit(0);
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MAIN MENU
        // ═══════════════════════════════════════════════════════════════════════════

        private static void showMainMenu() {
            while (true) {
                System.out.println("  ╔══════════════════════════════════════╗");
                System.out.println("  ║            MAIN  MENU                ║");
                System.out.println("  ╠══════════════════════════════════════╣");
                System.out.println("  ║   1.  Add New Student                ║");
                System.out.println("  ║   2.  View All Students              ║");
                System.out.println("  ║   3.  Update Student                 ║");
                System.out.println("  ║   4.  Delete Student                 ║");
                System.out.println("  ║   5.  Search Students                ║");
                System.out.println("  ║   6.  Statistics                     ║");
                System.out.println("  ║   7.  Export to CSV                  ║");
                System.out.println("  ║   0.  Logout & Exit                  ║");
                System.out.println("  ╚══════════════════════════════════════╝");
                System.out.print("  Enter your choice: ");

                String choice = scanner.nextLine().trim();
                System.out.println();

                switch (choice) {
                    case "1": addStudent();     break;
                    case "2": viewAllStudents(); break;
                    case "3": updateStudent();  break;
                    case "4": deleteStudent();  break;
                    case "5": searchMenu();     break;
                    case "6": showStatistics(); break;
                    case "7": exportToCSV();    break;
                    case "0":
                        System.out.println("  👋 Logging out. Goodbye!\n");
                        DatabaseConnection.closeConnection();
                        System.exit(0);
                        break;
                    default:
                        System.out.println("  ⚠️  Invalid choice. Please enter a number 0-7.\n");
                }
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MENU OPTION 1:  ADD STUDENT
        // ═══════════════════════════════════════════════════════════════════════════

        private static void addStudent() {
            System.out.println("  ┌──────────────────────────────────────┐");
            System.out.println("  │           ADD NEW STUDENT            │");
            System.out.println("  └──────────────────────────────────────┘");

            try {
                System.out.print("  Name       : ");
                String name = scanner.nextLine().trim();

                System.out.print("  Roll No    : ");
                String rollNo = scanner.nextLine().trim();

                System.out.print("  Department : ");
                String department = scanner.nextLine().trim();

                System.out.print("  Email      : ");
                String email = scanner.nextLine().trim();

                System.out.print("  Phone      : ");
                String phone = scanner.nextLine().trim();

                System.out.print("  Marks (0-100) : ");
                double marks = Double.parseDouble(scanner.nextLine().trim());

                // Validate marks
                if (marks < 0 || marks > 100) {
                    System.out.println("\n  ⚠️  Marks must be between 0 and 100.\n");
                    return;
                }

                Student student = new Student(name, rollNo, department, email, phone, marks);

                if (studentDAO.addStudent(student)) {
                    System.out.println("\n  ✅ Student added successfully! Grade: " + student.getGrade() + "\n");
                } else {
                    System.out.println("\n  ❌ Failed to add student. Roll No '" + rollNo + "' may already exist.\n");
                }

            } catch (NumberFormatException e) {
                System.out.println("\n  ⚠️  Invalid marks input. Please enter a number.\n");
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MENU OPTION 2:  VIEW ALL STUDENTS
        // ═══════════════════════════════════════════════════════════════════════════

        private static void viewAllStudents() {
            System.out.println("  ┌──────────────────────────────────────┐");
            System.out.println("  │           ALL STUDENTS               │");
            System.out.println("  └──────────────────────────────────────┘");

            List<Student> students = studentDAO.getAllStudents();

            if (students.isEmpty()) {
                System.out.println("  No students in the database yet.\n");
            } else {
                printTableHeader();
                for (Student s : students) {
                    System.out.println("  " + s);
                }
                printTableFooter();
                System.out.println("  Total: " + students.size() + " student(s)\n");
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MENU OPTION 3:  UPDATE STUDENT
        // ═══════════════════════════════════════════════════════════════════════════

        private static void updateStudent() {
            System.out.println("  ┌──────────────────────────────────────┐");
            System.out.println("  │           UPDATE STUDENT             │");
            System.out.println("  └──────────────────────────────────────┘");
            System.out.print("  Enter Roll No to update: ");
            String rollNo = scanner.nextLine().trim();

            Student existing = studentDAO.searchByRollNo(rollNo);

            if (existing == null) {
                System.out.println("\n  ❌ No student found with Roll No: " + rollNo + "\n");
                return;
            }

            // Show current data
            System.out.println("\n  Current Data:");
            printTableHeader();
            System.out.println("  " + existing);
            printTableFooter();

            System.out.println("\n  ℹ️  Press ENTER to keep the current value, or type a new one:\n");

            try {
                System.out.print("  New Name [" + existing.getName() + "]: ");
                String name = scanner.nextLine().trim();
                if (!name.isEmpty()) existing.setName(name);

                System.out.print("  New Department [" + existing.getDepartment() + "]: ");
                String dept = scanner.nextLine().trim();
                if (!dept.isEmpty()) existing.setDepartment(dept);

                System.out.print("  New Email [" + existing.getEmail() + "]: ");
                String email = scanner.nextLine().trim();
                if (!email.isEmpty()) existing.setEmail(email);

                System.out.print("  New Phone [" + existing.getPhone() + "]: ");
                String phone = scanner.nextLine().trim();
                if (!phone.isEmpty()) existing.setPhone(phone);

                System.out.print("  New Marks [" + existing.getMarks() + "]: ");
                String marksInput = scanner.nextLine().trim();
                if (!marksInput.isEmpty()) {
                    double newMarks = Double.parseDouble(marksInput);
                    if (newMarks < 0 || newMarks > 100) {
                        System.out.println("\n  ⚠️  Invalid marks. Update cancelled.\n");
                        return;
                    }
                    existing.setMarks(newMarks);
                }

                if (studentDAO.updateStudent(existing)) {
                    System.out.println("\n  ✅ Student updated successfully!\n");
                } else {
                    System.out.println("\n  ❌ Update failed.\n");
                }

            } catch (NumberFormatException e) {
                System.out.println("\n  ⚠️  Invalid marks input. Update cancelled.\n");
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MENU OPTION 4:  DELETE STUDENT
        // ═══════════════════════════════════════════════════════════════════════════

        private static void deleteStudent() {
            System.out.println("  ┌──────────────────────────────────────┐");
            System.out.println("  │           DELETE STUDENT             │");
            System.out.println("  └──────────────────────────────────────┘");
            System.out.print("  Enter Roll No to delete: ");
            String rollNo = scanner.nextLine().trim();

            Student existing = studentDAO.searchByRollNo(rollNo);

            if (existing == null) {
                System.out.println("\n  ❌ No student found with Roll No: " + rollNo + "\n");
                return;
            }

            // Show the student before deleting
            System.out.println("\n  Found:");
            printTableHeader();
            System.out.println("  " + existing);
            printTableFooter();

            System.out.print("\n  ⚠️  Are you sure you want to DELETE this student? (yes / no): ");
            String confirm = scanner.nextLine().trim();

            if (confirm.equalsIgnoreCase("yes")) {
                if (studentDAO.deleteStudent(rollNo)) {
                    System.out.println("\n  ✅ Student deleted successfully!\n");
                } else {
                    System.out.println("\n  ❌ Delete failed.\n");
                }
            } else {
                System.out.println("\n  ↩  Delete cancelled.\n");
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MENU OPTION 5:  SEARCH MENU
        // ═══════════════════════════════════════════════════════════════════════════

        private static void searchMenu() {
            System.out.println("  ┌──────────────────────────────────────┐");
            System.out.println("  │           SEARCH STUDENTS            │");
            System.out.println("  ├──────────────────────────────────────┤");
            System.out.println("  │   1.  Search by Roll Number          │");
            System.out.println("  │   2.  Search by Name                 │");
            System.out.println("  │   3.  Search by Department           │");
            System.out.println("  │   4.  Search by Marks Range          │");
            System.out.println("  │   0.  Back to Main Menu              │");
            System.out.println("  └──────────────────────────────────────┘");
            System.out.print("  Choice: ");
            String choice = scanner.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1":
                    System.out.print("  Enter Roll No: ");
                    String rollNo = scanner.nextLine().trim();
                    Student found = studentDAO.searchByRollNo(rollNo);
                    if (found != null) {
                        printTableHeader();
                        System.out.println("  " + found);
                        printTableFooter();
                        System.out.println("  1 record found.\n");
                    } else {
                        System.out.println("  ❌ No student found with Roll No: " + rollNo + "\n");
                    }
                    break;

                case "2":
                    System.out.print("  Enter Name (full or partial): ");
                    String name = scanner.nextLine().trim();
                    displayStudentList(studentDAO.searchByName(name));
                    break;

                case "3":
                    System.out.print("  Enter Department (full or partial): ");
                    String dept = scanner.nextLine().trim();
                    displayStudentList(studentDAO.searchByDepartment(dept));
                    break;

                case "4":
                    try {
                        System.out.print("  Min Marks: ");
                        double min = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("  Max Marks: ");
                        double max = Double.parseDouble(scanner.nextLine().trim());
                        System.out.println();
                        displayStudentList(studentDAO.searchByMarksRange(min, max));
                    } catch (NumberFormatException e) {
                        System.out.println("  ⚠️  Invalid marks. Please enter numbers.\n");
                    }
                    break;

                case "0":
                    break;

                default:
                    System.out.println("  ⚠️  Invalid choice.\n");
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MENU OPTION 6:  STATISTICS
        // ═══════════════════════════════════════════════════════════════════════════

        private static void showStatistics() {
            System.out.println("  ┌──────────────────────────────────────┐");
            System.out.println("  │             STATISTICS               │");
            System.out.println("  └──────────────────────────────────────┘");
            System.out.printf("  Total Students  : %d%n",    studentDAO.getTotalStudents());
            System.out.printf("  Highest Marks   : %.2f%n",  studentDAO.getHighestMarks());
            System.out.printf("  Lowest Marks    : %.2f%n",  studentDAO.getLowestMarks());
            System.out.printf("  Average Marks   : %.2f%n",  studentDAO.getAverageMarks());
            studentDAO.getDepartmentWiseCount();
            System.out.println();
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  MENU OPTION 7:  EXPORT TO CSV
        // ═══════════════════════════════════════════════════════════════════════════

        private static void exportToCSV() {
            System.out.println("  ┌──────────────────────────────────────┐");
            System.out.println("  │         EXPORT TO CSV FILE           │");
            System.out.println("  └──────────────────────────────────────┘");
            studentDAO.exportToCSV();
            System.out.println();
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  HELPER METHODS
        // ═══════════════════════════════════════════════════════════════════════════

        /** Prints a list of students in table format, or "no results" message. */
        private static void displayStudentList(List<Student> students) {
            if (students.isEmpty()) {
                System.out.println("  ❌ No students found matching your search.\n");
            } else {
                printTableHeader();
                for (Student s : students) {
                    System.out.println("  " + s);
                }
                printTableFooter();
                System.out.println("  Found " + students.size() + " record(s).\n");
            }
        }

        /** Prints the table column header row. */
        private static void printTableHeader() {
            String line = "  " + "═".repeat(115);
            System.out.println(line);
            System.out.printf("  | %-4s | %-20s | %-8s | %-25s | %-25s | %-12s | %-6s | %-3s |%n",
                    "ID", "Name", "Roll No", "Department", "Email", "Phone", "Marks", "Grd");
            System.out.println(line);
        }

        /** Prints the table footer line. */
        private static void printTableFooter() {
            System.out.println("  " + "═".repeat(115));
        }
    }


