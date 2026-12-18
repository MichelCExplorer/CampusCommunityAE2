import database.DatabaseHelper
import model.Student
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import repository.StudentRepository
import service.StudentService
import java.util.UUID

class StudentServiceTest {
    private val dbHelper = DatabaseHelper("jdbc:sqlite:build/test-students-${UUID.randomUUID()}.db")
    private val studentRepository = StudentRepository(dbHelper)
    private val studentService = StudentService(studentRepository)

    @BeforeEach
    fun setupDatabase() {
        dbHelper.createTables()
    }

    @Test
    fun registerNewStudentSuccessfully() {
        val suffix = UUID.randomUUID().toString()
        val student = Student(
            studentId = "S-$suffix",
            fullName = "John Smith",
            course = "Computer Science",
            email = "john-$suffix@university.ac.uk",
            username = "john-$suffix",
            password = "password123"
        )

        assertTrue(studentService.registerNewStudent(student))
    }

    @Test
    fun cannotRegisterDuplicateUsername() {
        val username = "amy-${UUID.randomUUID()}"
        val student1 = Student("S1-$username", "Amy Brown", "Engineering", "$username@uni.ac.uk", username, "pass1")
        val student2 = Student("S2-$username", "Bob Lee", "Maths", "bob-$username@uni.ac.uk", username, "pass2")

        assertTrue(studentService.registerNewStudent(student1))
        assertFalse(studentService.registerNewStudent(student2))
    }
}
