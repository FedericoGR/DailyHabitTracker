package com.daily.habittracker.data.backup

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class BackupJsonCodec {
    fun encode(backup: DailyBackup): String {
        val root = JSONObject()
            .put("schemaVersion", backup.schemaVersion)
            .put("app", backup.app)
            .putNullable("exportedAt", backup.exportedAt)
            .put(
                "habits",
                JSONArray().apply {
                    backup.habits.forEach { habit ->
                        put(
                            JSONObject()
                                .put("id", habit.id)
                                .put("title", habit.title)
                                .put("createdAt", habit.createdAt)
                                .put("updatedAt", habit.updatedAt)
                                .put("reminderEnabled", habit.reminderEnabled)
                                .putNullable("reminderHour", habit.reminderHour)
                                .putNullable("reminderMinute", habit.reminderMinute)
                                .putNullable("reminderMessage", habit.reminderMessage)
                                .putNullable("reminderUpdatedAt", habit.reminderUpdatedAt),
                        )
                    }
                },
            )
            .put(
                "marks",
                JSONArray().apply {
                    backup.marks.forEach { mark ->
                        put(
                            JSONObject()
                                .put("habitId", mark.habitId)
                                .put("date", mark.date)
                                .put("status", mark.status)
                                .put("createdAt", mark.createdAt)
                                .put("updatedAt", mark.updatedAt),
                        )
                    }
                },
            )
        return root.toString(2)
    }

    fun decode(json: String): DailyBackup =
        try {
            val root = JSONObject(json)
            if (!root.has("schemaVersion")) {
                throw BackupValidationException(BackupValidationError.MissingSchemaVersion)
            }
            if (!root.has("habits")) {
                throw BackupValidationException(BackupValidationError.MissingHabits)
            }
            if (!root.has("marks")) {
                throw BackupValidationException(BackupValidationError.MissingMarks)
            }

            DailyBackup(
                schemaVersion = root.getInt("schemaVersion"),
                app = root.optString("app", DailyBackup.AppName),
                exportedAt = root.nullableString("exportedAt"),
                habits = root.getJSONArray("habits").mapObjects { habit ->
                    BackupHabit(
                        id = habit.getString("id"),
                        title = habit.getString("title"),
                        createdAt = habit.optLong("createdAt", 0L),
                        updatedAt = habit.optLong("updatedAt", 0L),
                        reminderEnabled = habit.optBoolean("reminderEnabled", false),
                        reminderHour = habit.nullableInt("reminderHour"),
                        reminderMinute = habit.nullableInt("reminderMinute"),
                        reminderMessage = habit.nullableString("reminderMessage"),
                        reminderUpdatedAt = habit.nullableLong("reminderUpdatedAt"),
                    )
                },
                marks = root.getJSONArray("marks").mapObjects { mark ->
                    BackupMark(
                        habitId = mark.getString("habitId"),
                        date = mark.getString("date"),
                        status = mark.getString("status"),
                        createdAt = mark.optLong("createdAt", 0L),
                        updatedAt = mark.optLong("updatedAt", 0L),
                    )
                },
            )
        } catch (exception: BackupValidationException) {
            throw exception
        } catch (exception: JSONException) {
            throw BackupValidationException(BackupValidationError.InvalidJson)
        }

    private fun JSONObject.putNullable(
        name: String,
        value: Any?,
    ): JSONObject = put(name, value ?: JSONObject.NULL)

    private fun JSONObject.nullableString(name: String): String? =
        if (!has(name) || isNull(name)) null else getString(name)

    private fun JSONObject.nullableInt(name: String): Int? =
        if (!has(name) || isNull(name)) null else getInt(name)

    private fun JSONObject.nullableLong(name: String): Long? =
        if (!has(name) || isNull(name)) null else getLong(name)

    private fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
        List(length()) { index -> transform(getJSONObject(index)) }
}
