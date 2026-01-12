package queueapp

import java.time.LocalDate

object QueueManager {

    // Ambil nomor
    fun takeNumber(): Int {
        val conn = Database.connect()

        // Cari nomor terakhir
        val rs = conn.prepareStatement(
            "SELECT number FROM queue ORDER BY id DESC LIMIT 1"
        ).executeQuery()

        var next = 1
        if (rs.next()) next = rs.getInt("number") + 1

        // Insert ke queue
        val insert = conn.prepareStatement(
            "INSERT INTO queue (number, status) VALUES (?, 'WAIT')"
        )
        insert.setInt(1, next)
        insert.executeUpdate()

        // Log
        val log = conn.prepareStatement(
            "INSERT INTO call_log (queue_number, action) VALUES (?, 'TAKE')"
        )
        log.setInt(1, next)
        log.executeUpdate()

        conn.close()
        updateDailyStats()

        return next
    }

    // Panggil nomor berikutnya
    fun callNext(): Int? {
        val conn = Database.connect()

        val stmt = conn.prepareStatement(
            "SELECT number FROM queue WHERE status='WAIT' ORDER BY id ASC LIMIT 1"
        )
        val rs = stmt.executeQuery()

        if (!rs.next()) {
            conn.close()
            return null
        }

        val num = rs.getInt("number")

        val update = conn.prepareStatement(
            "UPDATE queue SET status='CALL' WHERE number=?"
        )
        update.setInt(1, num)
        update.executeUpdate()

        // Log
        val log = conn.prepareStatement(
            "INSERT INTO call_log (queue_number, action) VALUES (?, 'CALL')"
        )
        log.setInt(1, num)
        log.executeUpdate()

        conn.close()
        return num
    }

    // Skip nomor
    fun skipCurrent(): Boolean {
        val conn = Database.connect()

        val stmt = conn.prepareStatement(
            "SELECT number FROM queue WHERE status='WAIT' ORDER BY id ASC LIMIT 1"
        )
        val rs = stmt.executeQuery()

        if (!rs.next()) {
            conn.close()
            return false
        }

        val num = rs.getInt("number")

        val update = conn.prepareStatement(
            "UPDATE queue SET status='SKIP' WHERE number=?"
        )
        update.setInt(1, num)
        update.executeUpdate()

        // Log
        val log = conn.prepareStatement(
            "INSERT INTO call_log (queue_number, action) VALUES (?, 'SKIP')"
        )
        log.setInt(1, num)
        log.executeUpdate()

        conn.close()
        return true
    }

    // Reset antrian
    fun resetQueue() {
        val conn = Database.connect()
        conn.prepareStatement("DELETE FROM queue").executeUpdate()
        conn.prepareStatement("DELETE FROM call_log").executeUpdate()
        conn.close()
    }

    // Hitung antrian tersisa
    fun getQueueCount(): Int {
        val conn = Database.connect()
        val rs = conn.prepareStatement(
            "SELECT COUNT(*) AS total FROM queue WHERE status='WAIT'"
        ).executeQuery()

        var total = 0
        if (rs.next()) total = rs.getInt("total")

        conn.close()
        return total
    }

    // Statistik hari ini
    fun getTodayStats(): Int {
        val conn = Database.connect()
        val rs = conn.prepareStatement(
            "SELECT total FROM daily_stats WHERE date=?"
        ).apply {
            setString(1, LocalDate.now().toString())
        }.executeQuery()

        var total = 0
        if (rs.next()) total = rs.getInt("total")

        conn.close()
        return total
    }

    private fun updateDailyStats() {
        val conn = Database.connect()

        val today = LocalDate.now().toString()

        // cek row hari ini
        val rs = conn.prepareStatement(
            "SELECT id FROM daily_stats WHERE date=?"
        ).apply {
            setString(1, today)
        }.executeQuery()

        if (!rs.next()) {
            // Insert baru
            conn.prepareStatement(
                "INSERT INTO daily_stats (date, total) VALUES (?,1)"
            ).apply {
                setString(1, today)
            }.executeUpdate()
        } else {
            // Update total +1
            conn.prepareStatement(
                "UPDATE daily_stats SET total = total + 1 WHERE date=?"
            ).apply {
                setString(1, today)
            }.executeUpdate()
        }

        conn.close()
    }
}
