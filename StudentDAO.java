import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

    /**
     * StudentDAO.java  –  Data Access Object
     * ----------------------------------------
     * DAO = Data Access Object.
     * This class contains ALL the database SQL operations:
     *   - Add student
     *   - View all students
     *   - Search students (by roll no, name, department, marks range)
     *   - Update student
     *   - Delete student
     *   - Statistics (total, highest/lowest marks, dept-wise count)
     *   - Export to CSV

     * Every method here talks to the MySQL database using JDBC.
     */
    public class StudentDAO {

        private Connection connection;

        /** Constructor: grabs the shared DB connection */
        public StudentDAO() throws SQLException {
            this.connection = DatabaseConnection.getConnection();
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  1. ADD STUDENT
        // ═══════════════════════════════════════════════════════════════════════════

        /**
         * Inserts a new student record into the database.
         * Returns true if successful, false otherwise.
         */
        public boolean addStudent(Student student) {
            String sql = "INSERT INTO students (name, roll_no, department, email, phone, marks) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, student.getName());
                ps.setString(2, student.getRollNo());
                ps.setString(3, student.getDepartment());
                ps.setString(4, student.getEmail());
                ps.setString(5, student.getPhone());
                ps.setDouble(6, student.getMarks());

                int rowsInserted = ps.executeUpdate();
                return rowsInserted > 0;   // true = success

            } catch (SQLException e) {
                // Duplicate roll_no will throw here
                System.out.println("  ❌ Error adding student: " + e.getMessage());
                return false;
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  2. VIEW ALL STUDENTS
        // ═══════════════════════════════════════════════════════════════════════════

        /** Fetches every student from the DB and returns them as a List. */
        public List<Student> getAllStudents() {
            List<Student> students = new ArrayList<>();
            String sql = "SELECT * FROM students ORDER BY id";

            try (Statement stmt = connection.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    students.add(mapResultSet(rs));
                }

            } catch (SQLException e) {
                System.out.println("  ❌ Error fetching students: " + e.getMessage());
            }

            return students;
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  3. SEARCH METHODS
        // ═══════════════════════════════════════════════════════════════════════════

        /** Search by exact Roll Number. Returns ONE student or null. */
        public Student searchByRollNo(String rollNo) {
            String sql = "SELECT * FROM students WHERE roll_no = ?";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, rollNo);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return mapResultSet(rs);

            } catch (SQLException e) {
                System.out.println("  ❌ Error searching by roll no: " + e.getMessage());
            }

            return null;  // Not found
        }

        /** Search by Name (partial match). Returns a List of matching students. */
        public List<Student> searchByName(String name) {
            List<Student> students = new ArrayList<>();
            String sql = "SELECT * FROM students WHERE name LIKE ?";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, "%" + name + "%");  // % = wildcard
                ResultSet rs = ps.executeQuery();
                while (rs.next()) students.add(mapResultSet(rs));

            } catch (SQLException e) {
                System.out.println("  ❌ Error searching by name: " + e.getMessage());
            }

            return students;
        }

        /** Search by Department (partial match). Returns a List. */
        public List<Student> searchByDepartment(String department) {
            List<Student> students = new ArrayList<>();
            String sql = "SELECT * FROM students WHERE department LIKE ?";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, "%" + department + "%");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) students.add(mapResultSet(rs));

            } catch (SQLException e) {
                System.out.println("  ❌ Error searching by department: " + e.getMessage());
            }

            return students;
        }

        /** Search by Marks range. Example: min=80, max=100 returns students with 80-100 marks. */
        public List<Student> searchByMarksRange(double minMarks, double maxMarks) {
            List<Student> students = new ArrayList<>();
            String sql = "SELECT * FROM students WHERE marks BETWEEN ? AND ? ORDER BY marks DESC";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setDouble(1, minMarks);
                ps.setDouble(2, maxMarks);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) students.add(mapResultSet(rs));

            } catch (SQLException e) {
                System.out.println("  ❌ Error searching by marks range: " + e.getMessage());
            }

            return students;
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  4. UPDATE STUDENT
        // ═══════════════════════════════════════════════════════════════════════════

        /**
         * Updates student info. Finds the student by roll_no, then changes the other fields.
         * Returns true if a record was actually changed.
         */
        public boolean updateStudent(Student student) {
            String sql = "UPDATE students SET name=?, department=?, email=?, phone=?, marks=? " +
                    "WHERE roll_no=?";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, student.getName());
                ps.setString(2, student.getDepartment());
                ps.setString(3, student.getEmail());
                ps.setString(4, student.getPhone());
                ps.setDouble(5, student.getMarks());
                ps.setString(6, student.getRollNo());

                int rowsUpdated = ps.executeUpdate();
                return rowsUpdated > 0;

            } catch (SQLException e) {
                System.out.println("  ❌ Error updating student: " + e.getMessage());
                return false;
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  5. DELETE STUDENT
        // ═══════════════════════════════════════════════════════════════════════════

        /**
         * Deletes a student record from the DB by Roll Number.
         * Returns true if deleted successfully.
         */
        public boolean deleteStudent(String rollNo) {
            String sql = "DELETE FROM students WHERE roll_no = ?";

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, rollNo);
                int rowsDeleted = ps.executeUpdate();
                return rowsDeleted > 0;

            } catch (SQLException e) {
                System.out.println("  ❌ Error deleting student: " + e.getMessage());
                return false;
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  6. STATISTICS MODULE
        // ═══════════════════════════════════════════════════════════════════════════

        /** Returns the total number of students in the DB. */
        public int getTotalStudents() {
            String sql = "SELECT COUNT(*) FROM students";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {
                if (rs.next()) return rs.getInt(1);
            } catch (SQLException e) {
                System.out.println("  ❌ Error: " + e.getMessage());
            }
            return 0;
        }

        /** Returns the highest marks among all students. */
        public double getHighestMarks() {
            String sql = "SELECT MAX(marks) FROM students";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {
                if (rs.next()) return rs.getDouble(1);
            } catch (SQLException e) {
                System.out.println("  ❌ Error: " + e.getMessage());
            }
            return 0;
        }

        /** Returns the lowest marks among all students. */
        public double getLowestMarks() {
            String sql = "SELECT MIN(marks) FROM students";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {
                if (rs.next()) return rs.getDouble(1);
            } catch (SQLException e) {
                System.out.println("  ❌ Error: " + e.getMessage());
            }
            return 0;
        }

        /** Returns the average marks of all students. */
        public double getAverageMarks() {
            String sql = "SELECT AVG(marks) FROM students";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {
                if (rs.next()) return rs.getDouble(1);
            } catch (SQLException e) {
                System.out.println("  ❌ Error: " + e.getMessage());
            }
            return 0;
        }

        /** Prints how many students are in each department. */
        public void getDepartmentWiseCount() {
            String sql = "SELECT department, COUNT(*) AS count FROM students GROUP BY department ORDER BY count DESC";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {

                System.out.println("\n  Department-wise Student Count:");
                System.out.println("  " + "-".repeat(40));
                while (rs.next()) {
                    System.out.printf("  %-30s : %d student(s)%n",
                            rs.getString("department"), rs.getInt("count"));
                }

            } catch (SQLException e) {
                System.out.println("  ❌ Error: " + e.getMessage());
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  7. EXPORT TO CSV (Bonus Feature)
        // ═══════════════════════════════════════════════════════════════════════════

        /**
         * Exports all student records to a CSV file named "students_export.csv".
         * You can open this in Microsoft Excel.
         */
        public void exportToCSV() {
            List<Student> students = getAllStudents();
            String filename = "students_export.csv";

            try (PrintWriter writer = new PrintWriter(new File(filename))) {
                // Header row
                writer.println("ID,Name,Roll No,Department,Email,Phone,Marks,Grade");

                // Data rows
                for (Student s : students) {
                    writer.printf("%d,%s,%s,%s,%s,%s,%.2f,%s%n",
                            s.getId(), s.getName(), s.getRollNo(),
                            s.getDepartment(), s.getEmail(), s.getPhone(),
                            s.getMarks(), s.getGrade());
                }

                System.out.println("\n  ✅ Successfully exported " + students.size() + " records to: " + filename);

            } catch (FileNotFoundException e) {
                System.out.println("  ❌ Error exporting to CSV: " + e.getMessage());
            }
        }

        // ═══════════════════════════════════════════════════════════════════════════
        //  PRIVATE HELPER METHOD
        // ═══════════════════════════════════════════════════════════════════════════

        /**
         * Converts one row of a ResultSet into a Student object.
         * Called inside every method that reads from DB.
         */
        private Student mapResultSet(ResultSet rs) throws SQLException {
            return new Student(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("roll_no"),
                    rs.getString("department"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getDouble("marks")
            );
        }
    }


