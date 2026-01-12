package queueapp

fun main() {
    try {
        val conn = Database.connect()

        println("Database connected!")
    } catch (e: Exception) {
        e.printStackTrace()
        println("Failed to connect.")
    }
}
