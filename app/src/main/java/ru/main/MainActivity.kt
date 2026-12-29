package ru.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

// Класс задачи
data class Task(
    val id: Int,
    val title: String,
    val isDone: Boolean = false
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF315D9C),
                    background = Color(0xFFF5F7FC),
                    surface = Color.White
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    TaskScreen()
                }
            }
        }
    }
}

@Composable
fun TaskScreen() {

    // Список всех задач
    val tasks = remember {
        mutableStateListOf<Task>()
    }

    // Текст в поле ввода
    var input by remember {
        mutableStateOf("")
    }

    // Номер следующей задачи
    var nextId by remember {
        mutableIntStateOf(0)
    }

    // Добавление задачи
    fun addTask() {
        val title = input.trim()

        if (title.isNotEmpty()) {
            tasks.add(Task(nextId, title))
            nextId++
            input = ""
        }
    }

    // Изменение отметки выполнения
    fun toggleTask(id: Int) {
        val index = tasks.indexOfFirst { it.id == id }

        if (index != -1) {
            val task = tasks[index]

            tasks[index] = task.copy(
                isDone = !task.isDone
            )
        }
    }

    // Удаление задачи
    fun deleteTask(id: Int) {
        tasks.removeAll { it.id == id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp
        )
    ) {

        // Название приложения
        Text(
            text = "Учебные дела",
            style = MaterialTheme.typography.headlineMedium
        )

        // Счётчик выполненных задач
        Text(
            text = "Выполнено ${tasks.count { it.isDone }} из ${tasks.size}",
            style = MaterialTheme.typography.bodyLarge
        )

        // Поле ввода
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Что нужно сделать?")
            },
            placeholder = {
                Text("Например, решить задачи")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            )
        )

        // Кнопка добавления
        Button(
            onClick = { addTask() },
            enabled = input.trim().isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить")
        }

        // Если список пуст
        if (tasks.isEmpty()) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Задач пока нет",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Добавь первую задачу")
                }
            }

        } else {

            // Показываем список задач
            TaskList(
                tasks = tasks,
                onToggle = ::toggleTask,
                onDelete = ::deleteTask,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun TaskList(
    tasks: SnapshotStateList<Task>,
    onToggle: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    // Прокручиваемый список
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        items(
            items = tasks,
            key = { it.id }
        ) { task ->

            TaskRow(
                task = task,
                onToggle = { onToggle(task.id) },
                onDelete = { onDelete(task.id) }
            )
        }
    }
}

@Composable
fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {

    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Галочка выполнения
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggle() },
                modifier = Modifier.semantics {
                    contentDescription =
                        "Отметить: ${task.title}"
                }
            )

            // Название задачи
            Text(
                text = task.title,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                textDecoration =
                    if (task.isDone) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
            )

            // Кнопка удаления
            TextButton(
                onClick = onDelete,
                modifier = Modifier.semantics {
                    contentDescription =
                        "Удалить: ${task.title}"
                }
            ) {
                Text("Удалить")
            }
        }
    }
}