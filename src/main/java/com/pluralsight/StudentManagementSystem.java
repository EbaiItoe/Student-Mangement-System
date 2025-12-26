package com.pluralsight;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

/**
 * Student Management System GUI
 * - Add / Update / View Students
 * - Enroll Students in Courses
 * - Assign Grades
 * - Dynamic updates and basic error handling
 */
public class StudentManagementSystem extends JFrame {

    // Data models
    private static class Student {
        int id;
        String name;
        String email;

        Student(int id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    private static class Enrollment {
        Student student;
        String course;
        String grade; // can be null or empty

        Enrollment(Student student, String course) {
            this.student = student;
            this.course = course;
            this.grade = "";
        }
    }

    // In-memory storage
    private final java.util.List<Student> students = new ArrayList<>();
    private final java.util.List<String> courses = Arrays.asList("Math 101", "CS 201", "History 110", "Physics 220");
    private final java.util.List<Enrollment> enrollments = new ArrayList<>();

    // GUI components
    private DefaultTableModel studentTableModel;
    private JTable studentTable;

    private JComboBox<Student> enrollStudentCombo;
    private JComboBox<String> enrollCourseCombo;
    private DefaultTableModel enrollmentTableModel;

    private JComboBox<Student> gradeStudentCombo;
    private JComboBox<String> gradeCourseCombo;
    private JTextField gradeField;
    private DefaultTableModel gradeTableModel;

    private int nextStudentId = 1;

    public StudentManagementSystem() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", createStudentPanel());
        tabs.addTab("Enrollment", createEnrollmentPanel());
        tabs.addTab("Grades", createGradePanel());

        setJMenuBar(createMenuBar());
        add(tabs);
    }

    // ---------------- MENU BAR ----------------

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu studentMenu = new JMenu("Student");
        JMenuItem addStudentItem = new JMenuItem("Add Student");
        JMenuItem updateStudentItem = new JMenuItem("Update Selected Student");
        JMenuItem viewStudentsItem = new JMenuItem("View Students");

        addStudentItem.addActionListener(e -> showAddStudentDialog());
        updateStudentItem.addActionListener(e -> showUpdateStudentDialog());
        viewStudentsItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Students are displayed in the Students tab.", "Info", JOptionPane.INFORMATION_MESSAGE));

        studentMenu.add(addStudentItem);
        studentMenu.add(updateStudentItem);
        studentMenu.add(viewStudentsItem);

        menuBar.add(studentMenu);
        return menuBar;
    }

    // ---------------- STUDENT PANEL ----------------

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Top controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Student");
        JButton updateButton = new JButton("Update Selected Student");
        topPanel.add(addButton);
        topPanel.add(updateButton);

        addButton.addActionListener(e -> showAddStudentDialog());
        updateButton.addActionListener(e -> showUpdateStudentDialog());

        // Table
        studentTableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Email"}, 0);
        studentTable = new JTable(studentTableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void showAddStudentDialog() {
        JTextField nameField = new JTextField(15);
        JTextField emailField = new JTextField(15);

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                showError("Name and Email cannot be empty.");
                return;
            }

            Student s = new Student(nextStudentId++, name, email);
            students.add(s);
            refreshStudentTable();
            refreshStudentCombos();
        }
    }

    private void showUpdateStudentDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a student to update.");
            return;
        }

        int id = (int) studentTableModel.getValueAt(selectedRow, 0);
        Student s = findStudentById(id);
        if (s == null) {
            showError("Selected student not found.");
            return;
        }

        JTextField nameField = new JTextField(s.name, 15);
        JTextField emailField = new JTextField(s.email, 15);

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                showError("Name and Email cannot be empty.");
                return;
            }

            s.name = name;
            s.email = email;
            refreshStudentTable();
            refreshStudentCombos();
            refreshEnrollmentTable();
            refreshGradeTable();
        }
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student s : students) {
            studentTableModel.addRow(new Object[]{s.id, s.name, s.email});
        }
    }

    private Student findStudentById(int id) {
        for (Student s : students) {
            if (s.id == id) return s;
        }
        return null;
    }

    // ---------------- ENROLLMENT PANEL ----------------

    private JPanel createEnrollmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        enrollStudentCombo = new JComboBox<>();
        enrollCourseCombo = new JComboBox<>(courses.toArray(new String[0]));
        JButton enrollButton = new JButton("Enroll Student");

        topPanel.add(new JLabel("Student:"));
        topPanel.add(enrollStudentCombo);
        topPanel.add(new JLabel("Course:"));
        topPanel.add(enrollCourseCombo);
        topPanel.add(enrollButton);

        enrollButton.addActionListener(e -> enrollStudentInCourse());

        enrollmentTableModel = new DefaultTableModel(new Object[]{"Student", "Course", "Grade"}, 0);
        JTable enrollmentTable = new JTable(enrollmentTableModel);
        JScrollPane scrollPane = new JScrollPane(enrollmentTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void enrollStudentInCourse() {
        Student s = (Student) enrollStudentCombo.getSelectedItem();
        String course = (String) enrollCourseCombo.getSelectedItem();

        if (s == null || course == null) {
            showError("Please select both a student and a course.");
            return;
        }

        // Check if already enrolled
        for (Enrollment e : enrollments) {
            if (e.student.id == s.id && e.course.equals(course)) {
                showError("Student is already enrolled in this course.");
                return;
            }
        }

        enrollments.add(new Enrollment(s, course));
        refreshEnrollmentTable();
        refreshGradeCombos();
    }

    private void refreshEnrollmentTable() {
        enrollmentTableModel.setRowCount(0);
        for (Enrollment e : enrollments) {
            enrollmentTableModel.addRow(new Object[]{e.student.toString(), e.course, e.grade});
        }
    }

    // ---------------- GRADE PANEL ----------------

    private JPanel createGradePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        gradeStudentCombo = new JComboBox<>();
        gradeCourseCombo = new JComboBox<>();
        gradeField = new JTextField(5);
        JButton assignGradeButton = new JButton("Assign Grade");

        gradeStudentCombo.addActionListener(e -> refreshGradeCourseCombo());

        topPanel.add(new JLabel("Student:"));
        topPanel.add(gradeStudentCombo);
        topPanel.add(new JLabel("Course:"));
        topPanel.add(gradeCourseCombo);
        topPanel.add(new JLabel("Grade:"));
        topPanel.add(gradeField);
        topPanel.add(assignGradeButton);

        assignGradeButton.addActionListener(e -> assignGradeToStudent());

        gradeTableModel = new DefaultTableModel(new Object[]{"Student", "Course", "Grade"}, 0);
        JTable gradeTable = new JTable(gradeTableModel);
        JScrollPane scrollPane = new JScrollPane(gradeTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void assignGradeToStudent() {
        Student s = (Student) gradeStudentCombo.getSelectedItem();
        String course = (String) gradeCourseCombo.getSelectedItem();
        String grade = gradeField.getText().trim();

        if (s == null || course == null) {
            showError("Please select a student and a course.");
            return;
        }
        if (grade.isEmpty()) {
            showError("Please enter a grade.");
            return;
        }

        Enrollment target = null;
        for (Enrollment e : enrollments) {
            if (e.student.id == s.id && e.course.equals(course)) {
                target = e;
                break;
            }
        }

        if (target == null) {
            showError("This student is not enrolled in the selected course.");
            return;
        }

        target.grade = grade;
        refreshEnrollmentTable();
        refreshGradeTable();
    }

    private void refreshGradeCourseCombo() {
        gradeCourseCombo.removeAllItems();
        Student s = (Student) gradeStudentCombo.getSelectedItem();
        if (s == null) return;

        for (Enrollment e : enrollments) {
            if (e.student.id == s.id) {
                gradeCourseCombo.addItem(e.course);
            }
        }
    }

    private void refreshGradeTable() {
        gradeTableModel.setRowCount(0);
        for (Enrollment e : enrollments) {
            gradeTableModel.addRow(new Object[]{e.student.toString(), e.course, e.grade});
        }
    }

    // ---------------- SHARED REFRESH METHODS ----------------

    private void refreshStudentCombos() {
        enrollStudentCombo.removeAllItems();
        gradeStudentCombo.removeAllItems();
        for (Student s : students) {
            enrollStudentCombo.addItem(s);
            gradeStudentCombo.addItem(s);
        }
        refreshGradeCourseCombo();
    }

    private void refreshGradeCombos() {
        refreshStudentCombos();
        refreshGradeCourseCombo();
    }

    // ---------------- ERROR HANDLING ----------------

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------------- MAIN ----------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentManagementSystem app = new StudentManagementSystem();
            app.setVisible(true);
        });
    }
}
