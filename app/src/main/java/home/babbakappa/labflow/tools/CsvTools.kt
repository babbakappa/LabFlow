package home.babbakappa.labflow.tools

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import home.babbakappa.labflow.database.database.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader

private const val CSV_DELIMITER = ";"
private const val CSV_HEADER = "subject_name;lab_number;lab_topic;status_1;status_2;status_3;status_4;grade;done"

suspend fun exportTasksToCsv(
    context: Context,
    tasks: List<TaskEntity>,
    fileName: String = "labflow_export_${System.currentTimeMillis()}.csv"
): Boolean = withContext(Dispatchers.IO) {
    try {
        val csvContent = buildString {
            append("\uFEFF") // BOM для корректной кириллицы в Excel
            appendLine(CSV_HEADER)
            for (task in tasks) {
                appendLine(
                    listOf(
                        escapeCsvField(task.subjectName),
                        escapeCsvField(task.labNumber),
                        escapeCsvField(task.labTopic),
                        task.status1.toString(),
                        task.status2.toString(),
                        task.status3.toString(),
                        task.status4.toString(),
                        task.grade.toString(),
                        task.done.toString()
                    ).joinToString(CSV_DELIMITER)
                )
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                ?: return@withContext false

            resolver.openOutputStream(uri)?.use { it.write(csvContent.toByteArray(Charsets.UTF_8)) }
        } else {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            FileOutputStream(File(downloadsDir, fileName)).use { it.write(csvContent.toByteArray(Charsets.UTF_8)) }
        }
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

suspend fun importTasksFromCsv(context: Context, uri: Uri): List<TaskEntity> = withContext(Dispatchers.IO) {
    val resultList = mutableListOf<TaskEntity>()
    try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                var isFirstLine = true
                reader.forEachLine { rawLine ->
                    val line = rawLine.removePrefix("\uFEFF").trim()
                    if (line.isBlank()) return@forEachLine

                    if (isFirstLine) {
                        isFirstLine = false
                        if (line.startsWith("subject_name")) return@forEachLine
                    }

                    val columns = parseCsvLine(line)
                    if (columns.size >= 9) {
                        resultList.add(
                            TaskEntity(
                                id = 0,
                                subjectName = columns[0],
                                labNumber = columns[1],
                                labTopic = columns[2],
                                status1 = columns[3].toIntOrNull() ?: 0,
                                status2 = columns[4].toIntOrNull() ?: -1,
                                status3 = columns[5].toIntOrNull() ?: -1,
                                status4 = columns[6].toIntOrNull() ?: -1,
                                grade = columns[7].toIntOrNull() ?: 2,
                                done = columns[8].toBooleanStrictOrNull() ?: false
                            )
                        )
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    resultList
}

private fun escapeCsvField(value: String): String {
    return if (value.contains(CSV_DELIMITER) || value.contains("\"") || value.contains("\n")) {
        "\"${value.replace("\"", "\"\"")}\""
    } else {
        value
    }
}

private fun parseCsvLine(line: String): List<String> {
    val tokens = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    var i = 0

    while (i < line.length) {
        val c = line[i]
        if (inQuotes) {
            if (c == '"') {
                if (i + 1 < line.length && line[i + 1] == '"') {
                    current.append('"')
                    i++
                } else {
                    inQuotes = false
                }
            } else {
                current.append(c)
            }
        } else {
            if (c == '"') {
                inQuotes = true
            } else if (c.toString() == CSV_DELIMITER) {
                tokens.add(current.toString())
                current.clear()
            } else {
                current.append(c)
            }
        }
        i++
    }
    tokens.add(current.toString())
    return tokens
}
