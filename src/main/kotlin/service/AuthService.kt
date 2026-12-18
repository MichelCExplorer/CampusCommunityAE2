package service

import model.Administrator
import model.Student
import repository.AdministratorRepository
import repository.StudentRepository

class AuthService(
    private val studentRepository: StudentRepository,
    private val administratorRepository: AdministratorRepository
) {
    fun login(username: String, password: String): Any? {
        // First check for Student
        val student = studentRepository.findStudentByUsername(username)
        if (student != null && student.password == password) {
            return student
        }

        // Then check for Administrator
        val admin = administratorRepository.findAdminByUsername(username)
        if (admin != null && admin.password == password) {
            return admin
        }

        // Invalid login
        return null
    }
}