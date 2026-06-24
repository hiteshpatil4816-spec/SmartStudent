public class Student {
    /**
     * Student.java  –  Model Class
     * ----------------------------
     * This class represents a single student record.
     * It holds all fields that match the MySQL 'students' table columns.

     * Think of this class as a "blueprint" for a student object.
     */


        // ── Fields (same as DB columns) ───────────────────────────────────────────
        private int    id;
        private String name;
        private String rollNo;
        private String department;
        private String email;
        private String phone;
        private double marks;

        // ── Constructors ─────────────────────────────────────────────────────────

        /** Empty constructor */
        public Student() {}

        /** Constructor without id (used when ADDING a new student – DB auto-generates id) */
        public Student(String name, String rollNo, String department,
                       String email, String phone, double marks) {
            this.name       = name;
            this.rollNo     = rollNo;
            this.department = department;
            this.email      = email;
            this.phone      = phone;
            this.marks      = marks;
        }

        /** Full constructor with id (used when READING from DB) */
        public Student(int id, String name, String rollNo, String department,
                       String email, String phone, double marks) {
            this.id         = id;
            this.name       = name;
            this.rollNo     = rollNo;
            this.department = department;
            this.email      = email;
            this.phone      = phone;
            this.marks      = marks;
        }

        // ── Getters (read the value) ──────────────────────────────────────────────

        public int    getId()         { return id; }
        public String getName()       { return name; }
        public String getRollNo()     { return rollNo; }
        public String getDepartment() { return department; }
        public String getEmail()      { return email; }
        public String getPhone()      { return phone; }
        public double getMarks()      { return marks; }

        // ── Setters (change the value) ────────────────────────────────────────────

        public void setId(int id)               { this.id = id; }
        public void setName(String name)         { this.name = name; }
        public void setRollNo(String rollNo)     { this.rollNo = rollNo; }
        public void setDepartment(String dept)   { this.department = dept; }
        public void setEmail(String email)       { this.email = email; }
        public void setPhone(String phone)       { this.phone = phone; }
        public void setMarks(double marks)       { this.marks = marks; }

        // ── Grade calculator (Bonus feature) ─────────────────────────────────────

        /**
         * Returns a letter grade based on marks:
         *  90-100 → A+
         *  80-89  → A
         *  70-79  → B
         *  60-69  → C
         *  50-59  → D
         *  < 50   → F
         */
        public String getGrade() {
            if (marks >= 90) return "A+";
            if (marks >= 80) return "A";
            if (marks >= 70) return "B";
            if (marks >= 60) return "C";
            if (marks >= 50) return "D";
            return "F";
        }

        /**
         * Returns a formatted table row string for console display.
         * Used when printing the student table on screen.
         */
        @Override
        public String toString() {
            return String.format("| %-4d | %-20s | %-8s | %-25s | %-25s | %-12s | %-6.2f | %-3s |",
                    id, name, rollNo, department, email, phone, marks, getGrade());
        }
    }


