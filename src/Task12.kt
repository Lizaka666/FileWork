import java.io.File

data class Contact(
    val id: Int,
    val name: String,
    val phone: String,
    val email: String,
    val group: String,
    val notes: String = ""
)

data class ContactGroup(
    val name: String,
    val description: String
)

val contactsFile = File("contacts.txt")
val groupsFile = File("groups.txt")

fun main() {
    while (true) {
        println("\n=== КОНТАКТЫ ===")
        println("1. Все контакты")
        println("2. Добавить контакт")
        println("3. Поиск контакта")
        println("4. Управление группами")
        println("5. Экспорт группы")
        println("6. Удалить контакт")
        println("0. Выход")

        when (readln().trim()) {
            "1" -> showAllContacts()
            "2" -> addContact()
            "3" -> searchContact()
            "4" -> manageGroups()
            "5" -> exportGroup()
            "6" -> deleteContact()
            "0" -> return
            else -> println("Неверный выбор")
        }
    }
}

fun showAllContacts() {
    if (!contactsFile.exists()) {
        println("Контактов нет")
        return
    }

    val contacts = contactsFile.readLines()
    if (contacts.isEmpty()) {
        println("Контактов нет")
        return
    }

    println("\nВсе контакты:")
    for (line in contacts) {
        val parts = line.split("|")
        if (parts.size >= 6) {
            println("ID: ${parts[0]} | Имя: ${parts[1]} | Телефон: ${parts[2]} | Email: ${parts[3]} | Группа: ${parts[4]} | Заметки: ${parts[5]}")
        }
    }
}

fun addContact() {
    print("Введите имя: ")
    val name = readln()

    print("Введите телефон (например, +79161234567): ")
    val phone = readln()

    if (!isValidPhone(phone)) {
        println("Неверный формат телефона")
        return
    }

    print("Введите email: ")
    val email = readln()

    if (!isValidEmail(email)) {
        println("Неверный формат email")
        return
    }

    print("Введите группу: ")
    val group = readln()

    print("Введите заметки: ")
    val notes = readln()

    val id = getNextId()
    val contact = "$id|$name|$phone|$email|$group|$notes"

    if (contactsFile.exists()) {
        contactsFile.appendText("\n$contact")
    } else {
        contactsFile.writeText(contact)
    }

    println("Контакт добавлен")
}

fun searchContact() {
    print("Искать по (1-имя, 2-телефон, 3-группе): ")
    val choice = readln().trim()

    if (!contactsFile.exists()) {
        println("Контактов нет")
        return
    }

    print("Введите поисковый запрос: ")
    val query = readln().lowercase()

    val contacts = contactsFile.readLines()
    var found = false

    for (line in contacts) {
        val parts = line.split("|")
        if (parts.size >= 6) {
            var match = false

            when (choice) {
                "1" -> match = parts[1].lowercase().contains(query)
                "2" -> match = parts[2].contains(query)
                "3" -> match = parts[4].lowercase().contains(query)
            }

            if (match) {
                println("ID: ${parts[0]} | Имя: ${parts[1]} | Телефон: ${parts[2]} | Email: ${parts[3]} | Группа: ${parts[4]} | Заметки: ${parts[5]}")
                found = true
            }
        }
    }

    if (!found) {
        println("Контакты не найдены")
    }
}

fun manageGroups() {
    println("1. Показать группы")
    println("2. Добавить группу")
    println("3. Удалить группу")

    when (readln().trim()) {
        "1" -> showGroups()
        "2" -> addGroup()
        "3" -> deleteGroup()
    }
}

fun showGroups() {
    if (!groupsFile.exists()) {
        println("Групп нет")
        return
    }

    val groups = groupsFile.readLines()
    if (groups.isEmpty()) {
        println("Групп нет")
        return
    }

    println("\nГруппы:")
    for (line in groups) {
        val parts = line.split("|")
        if (parts.size >= 2) {
            println("${parts[0]} - ${parts[1]}")
        }
    }
}

fun addGroup() {
    print("Введите название группы: ")
    val name = readln()

    print("Введите описание: ")
    val description = readln()

    val group = "$name|$description"

    if (groupsFile.exists()) {
        groupsFile.appendText("\n$group")
    } else {
        groupsFile.writeText(group)
    }

    println("Группа добавлена")
}

fun deleteGroup() {
    print("Введите название группы для удаления: ")
    val name = readln()

    if (!groupsFile.exists()) {
        println("Групп нет")
        return
    }

    val groups = groupsFile.readLines()
    val newGroups = mutableListOf<String>()
    var found = false

    for (line in groups) {
        val parts = line.split("|")
        if (parts.isNotEmpty() && parts[0] != name) {
            newGroups.add(line)
        } else {
            found = true
        }
    }

    if (found) {
        if (newGroups.isNotEmpty()) {
            groupsFile.writeText(newGroups.joinToString("\n"))
        } else {
            groupsFile.writeText("")
        }
        println("Группа удалена")
    } else {
        println("Группа не найдена")
    }
}

fun exportGroup() {
    print("Введите название группы для экспорта: ")
    val groupName = readln()

    if (!contactsFile.exists()) {
        println("Контактов нет")
        return
    }

    val contacts = contactsFile.readLines()
    val exportContacts = mutableListOf<String>()

    for (line in contacts) {
        val parts = line.split("|")
        if (parts.size >= 5 && parts[4] == groupName) {
            exportContacts.add(line)
        }
    }

    if (exportContacts.isEmpty()) {
        println("Контакты в этой группе не найдены")
        return
    }

    val exportFile = File("export_$groupName.txt")
    exportFile.writeText(exportContacts.joinToString("\n"))
    println("Контакты экспортированы в файл export_$groupName.txt")
}

fun deleteContact() {
    print("Введите ID контакта для удаления: ")
    val id = readln().toIntOrNull()

    if (id == null) {
        println("Неверный ID")
        return
    }

    if (!contactsFile.exists()) {
        println("Контактов нет")
        return
    }

    val contacts = contactsFile.readLines()
    val newContacts = mutableListOf<String>()
    var found = false

    for (line in contacts) {
        val parts = line.split("|")
        if (parts.isNotEmpty() && parts[0].toIntOrNull() == id) {
            found = true
        } else {
            newContacts.add(line)
        }
    }

    if (found) {
        if (newContacts.isNotEmpty()) {
            contactsFile.writeText(newContacts.joinToString("\n"))
        } else {
            contactsFile.writeText("")
        }
        println("Контакт удален")
    } else {
        println("Контакт не найден")
    }
}

fun isValidPhone(phone: String): Boolean {
    return phone.startsWith("+") && phone.length >= 10 && phone.all { it.isDigit() || it == '+' }
}

fun isValidEmail(email: String): Boolean {
    return email.contains("@") && email.contains(".") && email.indexOf("@") < email.lastIndexOf(".")
}

fun getNextId(): Int {
    if (!contactsFile.exists()) {
        return 1
    }

    val contacts = contactsFile.readLines()
    if (contacts.isEmpty()) {
        return 1
    }

    var maxId = 0
    for (line in contacts) {
        val parts = line.split("|")
        if (parts.isNotEmpty()) {
            val id = parts[0].toIntOrNull()
            if (id != null && id > maxId) {
                maxId = id
            }
        }
    }

    return maxId + 1
}
