package queueapp

import java.awt.*
import javax.swing.*
import javax.swing.border.EmptyBorder
import javax.swing.border.LineBorder

class MainFrame : JFrame("Queue System") {

    private val lblCurrent = JLabel("Nomor Saat Ini: -")
    private val lblTotal = JLabel("Total Antrian: 0")
    private val lblStats = JLabel("Statistik Hari Ini: 0")

    private val logArea = JTextArea()

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(500, 700)
        setLocationRelativeTo(null)
        layout = BorderLayout()
        background = Color(245, 245, 245)

        add(headerPanel(), BorderLayout.NORTH)
        add(centerPanel(), BorderLayout.CENTER)
        add(statsPanel(), BorderLayout.SOUTH)

        isVisible = true

        refreshStats()
    }

    private fun headerPanel(): JPanel {
        val p = JPanel()
        p.background = Color(255, 140, 0)
        p.border = EmptyBorder(20, 20, 20, 20)
        p.layout = GridLayout(2, 1)

        lblCurrent.font = Font("Segoe UI", Font.BOLD, 26)
        lblCurrent.foreground = Color.WHITE

        lblTotal.font = Font("Segoe UI", Font.PLAIN, 18)
        lblTotal.foreground = Color.WHITE

        p.add(lblCurrent)
        p.add(lblTotal)

        return p
    }

    private fun centerPanel(): JPanel {
        val panel = JPanel()
        panel.layout = BoxLayout(panel, BoxLayout.Y_AXIS)
        panel.background = Color(245, 245, 245)
        panel.border = EmptyBorder(20, 20, 20, 20)

        val btnTake = orangeButton("Ambil Nomor")
        val btnCall = orangeButton("Panggil Nomor")
        val btnSkip = orangeButton("Skip")
        val btnReset = orangeButton("Reset Semua")

        btnTake.addActionListener {
            val num = QueueManager.takeNumber()
            lblCurrent.text = "Nomor Saat Ini: $num"
            lblTotal.text = "Total Antrian: " + QueueManager.getQueueCount()
            appendLog("Ambil nomor → $num")
            refreshStats()
        }

        btnCall.addActionListener {
            val next = QueueManager.callNext()
            if (next == null) {
                appendLog("Tidak ada nomor tersisa")
            } else {
                lblCurrent.text = "Nomor Saat Ini: $next"
                appendLog("Memanggil nomor → $next")
            }
            lblTotal.text = "Total Antrian: " + QueueManager.getQueueCount()
            refreshStats()
        }

        btnSkip.addActionListener {
            val skipped = QueueManager.skipCurrent()
            if (skipped) appendLog("Nomor ter-skip")
            lblTotal.text = "Total Antrian: " + QueueManager.getQueueCount()
            refreshStats()
        }

        btnReset.addActionListener {
            QueueManager.resetQueue()
            lblCurrent.text = "Nomor Saat Ini: -"
            lblTotal.text = "Total Antrian: 0"
            appendLog("RESET antrian")
            refreshStats()
        }

        // Log area
        logArea.font = Font("Consolas", Font.PLAIN, 14)
        val logScroll = JScrollPane(logArea)
        logScroll.border = LineBorder(Color.LIGHT_GRAY, 1)
        logScroll.preferredSize = Dimension(450, 250)

        // Add components
        panel.add(btnTake)
        panel.add(Box.createVerticalStrut(10))
        panel.add(btnCall)
        panel.add(Box.createVerticalStrut(10))
        panel.add(btnSkip)
        panel.add(Box.createVerticalStrut(10))
        panel.add(btnReset)
        panel.add(Box.createVerticalStrut(20))
        panel.add(logScroll)

        return panel
    }

    private fun statsPanel(): JPanel {
        val p = JPanel()
        p.background = Color.WHITE
        p.border = EmptyBorder(15, 15, 15, 15)
        p.layout = GridLayout(1, 1)

        lblStats.font = Font("Segoe UI", Font.BOLD, 16)
        lblStats.foreground = Color(255, 140, 0)

        p.add(lblStats)
        return p
    }

    private fun orangeButton(text: String): JButton {
        val btn = JButton(text)
        btn.background = Color(255, 140, 0)
        btn.foreground = Color.WHITE
        btn.font = Font("Segoe UI", Font.BOLD, 16)
        btn.isFocusPainted = false
        btn.preferredSize = Dimension(200, 45)
        btn.maximumSize = Dimension(300, 45)
        return btn
    }

    private fun refreshStats() {
        lblStats.text = "Statistik Hari Ini: ${QueueManager.getTodayStats()}"
    }

    private fun appendLog(text: String) {
        logArea.append("$text\n")
    }
}
