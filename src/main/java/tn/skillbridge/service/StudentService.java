
package tn.skillbridge.service;

import tn.skillbridge.dao.StudentDAO;
import tn.skillbridge.model.Student;

import java.sql.SQLException;
import java.util.List;

public class StudentService {

    private final StudentDAO studentDAO;

    public StudentService() {
        this.studentDAO = new StudentDAO();
    }

    // 1. Add student
    public int addStudent(Student student) throws SQLException {

        validateStudent(student);

        if (studentDAO.emailExists(student.getEmail().trim())) {
            throw new IllegalArgumentException(
                    "This email is already used by another student."
            );
        }

        return studentDAO.addStudent(student);
    }

    // 2. Get all students
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAllStudents();
    }

    // 3. Get student by ID
    public Student getStudentById(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        return studentDAO.getStudentById(id);
    }

    // 4. Update student
    public boolean updateStudent(Student student) throws SQLException {

        validateStudent(student);

        if (student.getId() <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        if (studentDAO.emailExistsExceptId(
                student.getEmail().trim(), student.getId())) {

            throw new IllegalArgumentException(
                    "This email is already used by another student."
            );
        }

        return studentDAO.updateStudent(student);
    }

    // 5. Delete student
    public boolean deleteStudent(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid student ID.");
        }

        return studentDAO.deleteStudent(id);
    }

    // 6. Validate student information
    private void validateStudent(Student student) {

        if (student == null) {
            throw new IllegalArgumentException(
                    "Student information cannot be empty."
            );
        }

        String firstName = student.getFirstName();
        String lastName = student.getLastName();
        String email = student.getEmail();

        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "First name is required."
            );
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Last name is required."
            );
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        firstName = firstName.trim();
        lastName = lastName.trim();
        email = email.trim();

        if (firstName.length() > 100) {
            throw new IllegalArgumentException(
                    "First name must not exceed 100 characters."
            );
        }

        if (lastName.length() > 100) {
            throw new IllegalArgumentException(
                    "Last name must not exceed 100 characters."
            );
        }

        if (email.length() > 150) {
            throw new IllegalArgumentException(
                    "Email must not exceed 150 characters."
            );
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (student.getPhone() != null
                && student.getPhone().length() > 20) {
            throw new IllegalArgumentException(
                    "Phone must not exceed 20 characters."
            );
        }

        if (student.getUniversity() != null
                && student.getUniversity().length() > 150) {
            throw new IllegalArgumentException(
                    "University must not exceed 150 characters."
            );
        }

        // Store cleaned mandatory fields
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
    }
}

