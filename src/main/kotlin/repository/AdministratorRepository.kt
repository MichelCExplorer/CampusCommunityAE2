package repository

import database.DatabaseHelper
import model.Administrator

class AdministratorRepository(private val dbHelper: DatabaseHelper) {

    fun hasAnyAdministrators(): Boolean {
        dbHelper.getConnection().use { connection ->
            connection.prepareStatement("SELECT 1 FROM administrators LIMIT 1").use { statement ->
                statement.executeQuery().use { resultSet ->
                    return resultSet.next()
                }
            }
        }
    }

    fun addAdministrator(admin: Administrator) {
        val connection = dbHelper.getConnection()
        val query = """
            INSERT INTO administrators (username, password, roleLevel)
            VALUES (?, ?, ?)
        """
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, admin.username)
        preparedStatement.setString(2, admin.password)
        preparedStatement.setString(3, admin.roleLevel)
        preparedStatement.executeUpdate()
        preparedStatement.close()
        connection.close()
    }

    fun findAdminByUsername(username: String): Administrator? {
        val connection = dbHelper.getConnection()
        val query = "SELECT * FROM administrators WHERE username = ?"
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, username)
        val resultSet = preparedStatement.executeQuery()

        var admin: Administrator? = null
        if (resultSet.next()) {
            admin = Administrator(
                username = resultSet.getString("username"),
                password = resultSet.getString("password"),
                roleLevel = resultSet.getString("roleLevel")
            )
        }
        resultSet.close()
        preparedStatement.close()
        connection.close()
        return admin
    }
}
