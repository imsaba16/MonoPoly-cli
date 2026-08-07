package network

import java.io.BufferedReader
import java.io.PrintWriter
import java.net.Socket
import java.net.SocketTimeoutException

class PlayerConnection(
    val socket: Socket? = null,
    val reader: BufferedReader? = null,
    val writer: PrintWriter? = null
) {
    var isDisconnected = false

    init {
        try {
            socket?.soTimeout = 60000 // 60 seconds timeout
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun send(msg: String) {
        if (isDisconnected) return
        if (writer != null) {
            try {
                writer.println(msg)
                writer.flush()
            } catch (e: Exception) {
                isDisconnected = true
            }
        } else {
            kotlin.io.println(msg)
        }
    }

    fun read(): String {
        if (isDisconnected) return ""
        return if (reader != null) {
            try {
                reader.readLine() ?: run {
                    isDisconnected = true
                    ""
                }
            } catch (e: SocketTimeoutException) {
                isDisconnected = true
                ""
            } catch (e: Exception) {
                isDisconnected = true
                ""
            }
        } else {
            kotlin.io.readln()
        }
    }
}
