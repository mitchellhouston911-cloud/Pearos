package com.example.pearos.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pearos.model.ReminderItem
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PearAmber
import com.example.ui.theme.PearBlue
import com.example.ui.theme.PearLightOnSurface
import com.example.ui.theme.PearLightSecondaryText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NotesAppContent(
    initialNotes: String,
    onSaveNotes: (String) -> Unit
) {
    var text by remember(initialNotes) { mutableStateOf(initialNotes) }
    var savedStatus by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Type notes…") },
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                onSaveNotes(text)
                val time = SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(Date())
                savedStatus = "Saved • $time"
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Save Note", style = MaterialTheme.typography.titleMedium)
        }
        if (savedStatus.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(savedStatus, style = MaterialTheme.typography.bodyMedium, color = PearLightSecondaryText)
        }
    }
}

@Composable
fun FilesAppContent(
    files: Map<String, String>,
    onSaveFiles: (Map<String, String>) -> Unit
) {
    var newFileName by remember { mutableStateOf("") }
    var editingKey by remember { mutableStateOf<String?>(null) }
    var editingBody by remember { mutableStateOf("") }

    if (editingKey != null) {
        val key = editingKey!!
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = key,
                style = MaterialTheme.typography.titleLarge,
                color = PearLightOnSurface
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = editingBody,
                onValueChange = { editingBody = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val updated = files.toMutableMap().apply { put(key, editingBody) }
                        onSaveFiles(updated)
                        editingKey = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Save")
                }
                OutlinedButton(
                    onClick = { editingKey = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Back")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newFileName,
                    onValueChange = { newFileName = it },
                    placeholder = { Text("filename.txt") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val name = newFileName.trim().ifEmpty { "note-${System.currentTimeMillis() % 10000}.txt" }
                        val updated = files.toMutableMap().apply {
                            if (!containsKey(name)) put(name, "")
                        }
                        onSaveFiles(updated)
                        newFileName = ""
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New file")
                }
            }
            Spacer(Modifier.height(12.dp))
            if (files.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text("No files yet — create one above", color = PearLightSecondaryText)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(files.keys.toList(), key = { it }) { key ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    editingKey = key
                                    editingBody = files[key] ?: ""
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = PearBlue
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(key, style = MaterialTheme.typography.titleMedium, color = PearLightOnSurface)
                                    Text(
                                        "${files[key]?.length ?: 0} chars",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PearLightSecondaryText
                                    )
                                }
                                IconButton(onClick = {
                                    val updated = files.toMutableMap().apply { remove(key) }
                                    onSaveFiles(updated)
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete $key")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarAppContent(
    events: Map<String, List<String>>,
    onAddEvent: (String, String) -> Unit,
    onRemoveEvent: (String, Int) -> Unit
) {
    val cal = remember { Calendar.getInstance() }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val monthLabel = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time) }
    val daysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val firstDayOffset = remember {
        val c = Calendar.getInstance().apply { set(year, month, 1) }
        c.get(Calendar.DAY_OF_WEEK) - 1
    }

    var selectedDayKey by remember {
        val d = cal.get(Calendar.DAY_OF_MONTH)
        mutableStateOf(formatDateKey(year, month + 1, d))
    }
    var newEventText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = monthLabel,
            style = MaterialTheme.typography.headlineMedium,
            color = PearLightOnSurface
        )
        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                Text(
                    text = d,
                    style = MaterialTheme.typography.labelMedium,
                    color = PearLightSecondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        val totalCells = firstDayOffset + daysInMonth
        val rows = (totalCells + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(rows) { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    repeat(7) { c ->
                        val cellIndex = r * 7 + c
                        val dayNum = cellIndex - firstDayOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val key = formatDateKey(year, month + 1, dayNum)
                            val hasEvents = !events[key].isNullOrEmpty()
                            val isSelected = selectedDayKey == key
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) PearBlue else Color.White,
                                border = if (hasEvents && !isSelected) BorderStroke(1.5.dp, PearBlue) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedDayKey = key }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = dayNum.toString(),
                                        color = if (isSelected) Color.White else PearLightOnSurface,
                                        fontWeight = if (isSelected || hasEvents) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Events for $selectedDayKey",
            style = MaterialTheme.typography.titleMedium,
            color = PearLightOnSurface
        )
        Spacer(Modifier.height(8.dp))

        val dayEvents = events[selectedDayKey].orEmpty()
        dayEvents.forEachIndexed { idx, ev ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(ev, modifier = Modifier.weight(1f), color = PearLightOnSurface)
                    IconButton(onClick = { onRemoveEvent(selectedDayKey, idx) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove event", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newEventText,
                onValueChange = { newEventText = it },
                placeholder = { Text("New event") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val trimmed = newEventText.trim()
                    if (trimmed.isNotEmpty()) {
                        onAddEvent(selectedDayKey, trimmed)
                        newEventText = ""
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier.height(52.dp)
            ) {
                Text("Add")
            }
        }
    }
}

private fun formatDateKey(y: Int, m: Int, d: Int): String =
    "%04d-%02d-%02d".format(Locale.US, y, m, d)

@Composable
fun RemindersAppContent(
    reminders: List<ReminderItem>,
    onAdd: (String) -> Unit,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("New reminder") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val trimmed = input.trim()
                    if (trimmed.isNotEmpty()) {
                        onAdd(trimmed)
                        input = ""
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PearBlue),
                modifier = Modifier.height(52.dp)
            ) {
                Text("Add")
            }
        }
        Spacer(Modifier.height(12.dp))

        if (reminders.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("All reminders completed!", color = PearLightSecondaryText)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(reminders, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Checkbox(
                                checked = item.done,
                                onCheckedChange = { onToggle(item.id) }
                            )
                            Text(
                                text = item.text,
                                textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (item.done) PearLightSecondaryText else PearLightOnSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDelete(item.id) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Delete reminder")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorAppContent() {
    var expression by remember { mutableStateOf("") }
    var display by remember { mutableStateOf("0") }

    val buttons = listOf(
        listOf("C", "(", ")", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "⌫", "=")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF111114),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = display,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.End,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            buttons.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                        val isClear = key == "C"
                        Surface(
                            onClick = {
                                when (key) {
                                    "C" -> {
                                        expression = ""
                                        display = "0"
                                    }
                                    "⌫" -> {
                                        expression = expression.dropLast(1)
                                        display = expression.ifEmpty { "0" }
                                    }
                                    "=" -> {
                                        val result = evaluateMathExpression(expression)
                                        if (result != null) {
                                            val formatted = if (result % 1.0 == 0.0) {
                                                result.toLong().toString()
                                            } else {
                                                "%.6f".format(Locale.US, result).trimEnd('0').trimEnd('.')
                                            }
                                            expression = formatted
                                            display = formatted
                                        } else {
                                            expression = ""
                                            display = "Error"
                                        }
                                    }
                                    else -> {
                                        expression += key
                                        display = expression
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isOp -> PearAmber
                                isClear -> Color(0xFFD1D1D6)
                                else -> Color.White
                            },
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isOp) Color.White else PearLightOnSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun evaluateMathExpression(raw: String): Double? {
    val expr = raw.replace("÷", "/").replace("×", "*").replace(" ", "")
    if (expr.isEmpty()) return 0.0
    return ExprParser(expr).parse()
}

private class ExprParser(private val expr: String) {
    private var pos = 0

    fun parse(): Double? {
        val result = parseExpr() ?: return null
        return if (pos == expr.length && result.isFinite()) result else null
    }

    private fun peek(): Char? = if (pos < expr.length) expr[pos] else null

    private fun parseExpr(): Double? {
        var left = parseTerm() ?: return null
        while (peek() == '+' || peek() == '-') {
            val op = expr[pos++]
            val right = parseTerm() ?: return null
            left = if (op == '+') left + right else left - right
        }
        return left
    }

    private fun parseTerm(): Double? {
        var left = parseFactor() ?: return null
        while (peek() == '*' || peek() == '/') {
            val op = expr[pos++]
            val right = parseFactor() ?: return null
            left = if (op == '*') left * right else {
                if (right == 0.0) return null
                left / right
            }
        }
        return left
    }

    private fun parseFactor(): Double? {
        return if (peek() == '(') {
            pos++
            val v = parseExpr() ?: return null
            if (peek() != ')') return null
            pos++
            v
        } else {
            parseNumber()
        }
    }

    private fun parseNumber(): Double? {
        val start = pos
        if (peek() == '+' || peek() == '-') pos++
        while (pos < expr.length && (expr[pos].isDigit() || expr[pos] == '.')) pos++
        if (pos == start) return null
        return expr.substring(start, pos).toDoubleOrNull()
    }
}
