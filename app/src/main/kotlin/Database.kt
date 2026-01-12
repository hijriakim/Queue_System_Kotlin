package queueapp

import java.sql.Connection
import java.sql.DriverManager

object Database {

    private const val URL = "jdbc:mysql://localhost:3306/queue_db"
    private const val USER = "root"
    private const val PASS = ""

    init {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver")
            println("MySQL Driver Loaded Successfully")
        } catch (e: Exception) {
            println("Failed to load MySQL Driver!")
            e.printStackTrace()
        }
    }

    fun connect(): Connection {
        return DriverManager.getConnection(URL, USER, PASS)
    }
}
