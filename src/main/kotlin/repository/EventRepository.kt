package repository

import database.DatabaseHelper
import model.CommunityEvent
import model.EventStatus
import java.time.LocalDate
import java.time.LocalTime

class EventRepository(private val dbHelper: DatabaseHelper) {

    fun addEvent(event: CommunityEvent) {
        val connection = dbHelper.getConnection()
        val query = """
            INSERT INTO community_events (eventId, title, category, organiser, date, time, location, maximumCapacity, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, event.eventId)
        preparedStatement.setString(2, event.title)
        preparedStatement.setString(3, event.category)
        preparedStatement.setString(4, event.organiser)
        preparedStatement.setString(5, event.date.toString())
        preparedStatement.setString(6, event.time.toString())
        preparedStatement.setString(7, event.location)
        preparedStatement.setInt(8, event.maximumCapacity)
        preparedStatement.setString(9, event.status.name)
        preparedStatement.executeUpdate()
        preparedStatement.close()
        connection.close()
    }

    fun findAllEvents(): List<CommunityEvent> {
        val events = mutableListOf<CommunityEvent>()
        val connection = dbHelper.getConnection()
        val query = "SELECT * FROM community_events"
        val preparedStatement = connection.prepareStatement(query)
        val resultSet = preparedStatement.executeQuery()

        while (resultSet.next()) {
            val event = CommunityEvent(
                eventId = resultSet.getString("eventId"),
                title = resultSet.getString("title"),
                category = resultSet.getString("category"),
                organiser = resultSet.getString("organiser"),
                date = LocalDate.parse(resultSet.getString("date")),
                time = LocalTime.parse(resultSet.getString("time")),
                location = resultSet.getString("location"),
                maximumCapacity = resultSet.getInt("maximumCapacity"),
                status = EventStatus.valueOf(resultSet.getString("status"))
            )
            events.add(event)
        }
        resultSet.close()
        preparedStatement.close()
        connection.close()
        return events
    }

    fun findEventById(eventId: String): CommunityEvent? =
        findAllEvents().firstOrNull { it.eventId == eventId }

    fun updateEvent(event: CommunityEvent) {
        val connection = dbHelper.getConnection()
        val query = """
            UPDATE community_events
            SET title = ?, category = ?, organiser = ?, date = ?, time = ?, location = ?, maximumCapacity = ?, status = ?
            WHERE eventId = ?
        """
        val preparedStatement = connection.prepareStatement(query)
        preparedStatement.setString(1, event.title)
        preparedStatement.setString(2, event.category)
        preparedStatement.setString(3, event.organiser)
        preparedStatement.setString(4, event.date.toString())
        preparedStatement.setString(5, event.time.toString())
        preparedStatement.setString(6, event.location)
        preparedStatement.setInt(7, event.maximumCapacity)
        preparedStatement.setString(8, event.status.name)
        preparedStatement.setString(9, event.eventId)
        preparedStatement.executeUpdate()
        preparedStatement.close()
        connection.close()
    }
}
