package queueapp

object LogManager {

    fun insertLog(number: Int, action: String) {
        val conn = Database.connect()


        val stmt = conn.prepareStatement(
            "INSERT INTO call_log(queue_number, action) VALUES (?, ?)"
        )
        stmt.setInt(1, number)
        stmt.setString(2, action)

        stmt.executeUpdate()
        conn.close()
    }
}
