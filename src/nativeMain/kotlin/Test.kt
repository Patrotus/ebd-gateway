import kotlinx.cinterop.*
import platform.posix.*
import termios.*

@OptIn(ExperimentalForeignApi::class)
fun test(name: String) {
    memScoped {
        val x = open(name, O_RDWR or O_NOCTTY)
        if (x < 0) {
            perror("Error opening port")
            return@memScoped
        }


        println("Works")

        val termios = alloc<termios>()

        val attr = tcgetattr(x, termios.ptr)
        println(attr)

        val message = "Hello from Kotlin/Native!\n"
        val messageBytes = message.encodeToByteArray()
        messageBytes.usePinned { pinned ->
            write(x, pinned.addressOf(0), messageBytes.size.toULong())
        }


        close(x)
    }
}