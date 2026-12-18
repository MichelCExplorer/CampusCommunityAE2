import database.DatabaseHelper
import model.Administrator
import model.Student
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import repository.AdministratorRepository
import repository.StudentRepository
import service.AuthService
import java.util.UUID

class AuthServiceTest {
    private val dbHelper = DatabaseHelper("jdbc:sqlite:build/test-auth-${UUID.randomUUID()}.db")
    private val studentRepository = StudentRepository(dbHelper)
    private val administratorRepository = AdministratorRepository(dbHelper)
    private val authService = AuthService(studentRepository, administratorRepository)

    @BeforeEach
    fun setupDatabase() {
        dbHelper.createTables()
    }

    @Test
    fun studentLoginSuccessful() {
        val id = UUID.randomUUID().toString()
        val student = Student(
            studentId = "S-$id",
            fullName = "John Smith",
            course = "Computer Science",
            email = "$id@uni.ac.uk",
            username = "john-$id",
            password = "pass123"
        )
        studentRepository.addStudent(student)

        val result = authService.login(student.username, student.password)

        assertNotNull(result)
        assertTrue(result is Student)
    }

    @Test
    fun administratorLoginSuccessful() {
        val id = UUID.randomUUID().toString()
        val admin = Administrator(
            username = "admin-$id",
            password = "admin-pass",
            roleLevel = "Senior"
        )
        administratorRepository.addAdministrator(admin)

        val result = authService.login(admin.username, admin.password)

        assertNotNull(result)
        assertTrue(result is Administrator)
    }

    @Test
    fun loginFailsWithWrongPassword() {
        val id = UUID.randomUUID().toString()
        val student = Student(
            studentId = "S-$id",
            fullName = "Amy Brown",
            course = "Engineering",
            email = "$id@uni.ac.uk",
            username = "amy-$id",
            password = "pass456"
        )
        studentRepository.addStudent(student)

        val result = authService.login(student.username, "wrong-password")

        assertNull(result)
    }
}
