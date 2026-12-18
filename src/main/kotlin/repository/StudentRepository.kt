package repository

import database.DatabaseHelper
import model.Student

class StudentRepository(private val dbHelper: DatabaseHelper) {

    fun addStudent(student: Student) {
        val connection = dbHelper.getConnection()
        val query = """
            INSERT INTO students (studentId, fullName, course, email, username, password)
            VALUES (?, ?, ?, ?, ?, ?)
        """
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, student.studentId)
        preparedStatement.setString(2, student.fullName)
        preparedStatement.setString(3, student.course)
        preparedStatement.setString(4, student.email)
        preparedStatement.setString(5, student.username)
        preparedStatement.setString(6, student.password)
        preparedStatement.executeUpdate()
        preparedStatement.close()
        connection.close()
    }

    fun findStudentByUsername(username: String): Student? {
        val connection = dbHelper.getConnection()
        val query = "SELECT * FROM students WHERE username = ?"
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, username)
        val resultSet = preparedStatement.executeQuery()

        var student: Student? = null
        if (resultSet.next()) {
            student = Student(
                studentId = resultSet.getString("studentId"),
                fullName = resultSet.getString("fullName"),
                course = resultSet.getString("course"),
                email = resultSet.getString("email"),
                username = resultSet.getString("username"),
                password = resultSet.getString("password")
            )
        }
        resultSet.close()
        preparedStatement.close()
        connection.close()
        return student
    }

    fun existsStudentId(studentId: String): Boolean {
        val connection = dbHelper.getConnection()
        val query = "SELECT * FROM students WHERE studentId = ?"
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, studentId)
        val resultSet = preparedStatement.executeQuery()
        val exists = resultSet.next()
        resultSet.close()
        preparedStatement.close()
        connection.close()
        return exists
    }

    fun existsEmail(email: String): Boolean {
        val connection = dbHelper.getConnection()
        val query = "SELECT * FROM students WHERE email = ?"
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, email)
        val resultSet = preparedStatement.executeQuery()
        val exists = resultSet.next()
        resultSet.close()
        preparedStatement.close()
        connection.close()
        return exists
    }

    fun existsUsername(username: String): Boolean {
        val connection = dbHelper.getConnection()
        val query = "SELECT * FROM students WHERE username = ?"
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, username)
        val resultSet = preparedStatement.executeQuery()
        val exists = resultSet.next()
        resultSet.close()
        preparedStatement.close()
        connection.close()
        return exists
    }
}
