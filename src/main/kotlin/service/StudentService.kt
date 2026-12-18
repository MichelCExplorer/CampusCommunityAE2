package service

import model.Student
import repository.StudentRepository

class StudentService(private val studentRepository: StudentRepository) {
    fun registerNewStudent(student: Student): Boolean {
        if (student.studentId.isBlank() || student.fullName.isBlank() || student.course.isBlank() ||
            !student.email.contains('@') || student.username.isBlank() || student.password.isBlank()
        ) {
            return false
        }
        if (studentRepository.existsStudentId(student.studentId) ||
            studentRepository.existsEmail(student.email) ||
            studentRepository.existsUsername(student.username)
        ) {
            return false
        }

        studentRepository.addStudent(student)
        return true
    }
}
