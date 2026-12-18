package database

import java.sql.Connection
import java.sql.DriverManager

class DatabaseHelper(private val databaseUrl: String = "jdbc:sqlite:campus_community.db") {

    fun getConnection(): Connection {
        return DriverManager.getConnection(databaseUrl)
    }

    fun createTables() {
        val connection = getConnection()
        val statement = connection.createStatement()

        // Students Table
        statement.execute("""
            CREATE TABLE IF NOT EXISTS students (
                studentId TEXT PRIMARY KEY,
                fullName TEXT NOT NULL,
                course TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                username TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL
            )
        """)

        // Administrators Table
        statement.execute("""
            CREATE TABLE IF NOT EXISTS administrators (
                username TEXT PRIMARY KEY,
                password TEXT NOT NULL,
                roleLevel TEXT NOT NULL
            )
        """)

        // Community Events Table
        statement.execute("""
            CREATE TABLE IF NOT EXISTS community_events (
                eventId TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                category TEXT NOT NULL,
                organiser TEXT NOT NULL,
                date TEXT NOT NULL,
                time TEXT NOT NULL,
                location TEXT NOT NULL,
                maximumCapacity INTEGER NOT NULL,
                status TEXT NOT NULL
            )
        """)

        // Reservations Table
        statement.execute("""
            CREATE TABLE IF NOT EXISTS reservations (
                reservationId TEXT PRIMARY KEY,
                studentId TEXT NOT NULL,
                eventId TEXT NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY (studentId) REFERENCES students(studentId),
                FOREIGN KEY (eventId) REFERENCES community_events(eventId)
            )
        """)

        statement.close()
        connection.close()
    }
}
