package model

data class Student(
    val studentId: String,
    val fullName: String,
    val course: String,
    val email: String,
    val username: String,  // ✅ NEW for AE2
    val password: String    // ✅ NEW for AE2
)
