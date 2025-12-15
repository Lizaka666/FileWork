import java.io.File

val file = File("src/text.txt")

fun main() {
    while (true) {
        println("Меню:")
        println("1 - Добавить строку в файл")
        println("2 - Показать информацию и заменить строку")
        println("0 - Выход")

        when (readln().trim()) {
            "1" -> addString()
            "2" -> showInfo()
            "0" -> return
            else -> println("Некорректный ввод\n")
        }
    }
}

fun addString() {
    print("Введите строку: ")
    val line = readln()

    if (file.exists() && file.length() > 0) {
        file.appendText("\n$line")
    } else {
        file.writeText(line)
    }
}

fun showInfo() {
    if (!file.exists() || file.length() == 0L) {
        println("Файл пуст\n")
        return
    }

    val lines = file.readLines()
    val wordsPerLine = lines.map {
        it.trim()
            .split(Regex("\\s+"))
            .filter { w -> w.isNotEmpty() }
            .size
    }

    println("Общее кол-во строк: ${lines.size}")
    println("Минимальное кол-во слов: ${wordsPerLine.minOrNull()}")
    println("Максимальное кол-во слов: ${wordsPerLine.maxOrNull()}\n")

    lines.forEachIndexed { i, s -> println("${i + 1}: $s") }

    println()
    println("Дальше:")
    println("1 - Заменить строку")
    println("2 - Вернуться в меню")
    println("0 - Выход")

    when (readln().trim()) {
        "1" -> changeString(lines)
        "2" -> return
        "0" -> kotlin.system.exitProcess(0)
        else -> println("Некорректный ввод\n")
    }
}

fun changeString(lines: List<String>) {
    print("Введите номер строки (1..${lines.size}): ")
    val index = readln().toIntOrNull()

    if (index == null || index !in 1..lines.size) {
        println("Некорректный номер строки\n")
        return
    }

    println("Текущая строка: ${lines[index - 1]}")
    print("Введите новую строку: ")
    val newLine = readln()

    val newLines = lines.toMutableList()
    newLines[index - 1] = newLine

    file.writeText(newLines.filter { it.isNotBlank() }.joinToString("\n"))

    println("\nФайл после замены:")
    val cleaned = newLines.filter { it.isNotBlank() }
    cleaned.forEachIndexed { i, s ->
        val wordCount = s.trim()
            .split(Regex("\\s+"))
            .filter { w -> w.isNotEmpty() }
            .size
        println("${i + 1}: $s (слов: $wordCount)")
    }
}
