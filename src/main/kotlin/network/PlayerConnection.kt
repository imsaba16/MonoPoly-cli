package network

import java.io.BufferedReader
import java.io.PrintWriter
import java.net.Socket

class PlayerConnection(
    val socket: Socket? = null,
    val reader: BufferedReader? = null,
    val writer: PrintWriter? = null
) {
    fun send(msg: String) {
        if (writer != null) {
            writer.println(msg)
            writer.flush()
        } else {
            kotlin.io.println(msg)
        }
    }

    fun read(): String {
        return if (reader != null) {
            reader.readLine() ?: ""
        } else {
            kotlin.io.readln()
        }
    }
}
