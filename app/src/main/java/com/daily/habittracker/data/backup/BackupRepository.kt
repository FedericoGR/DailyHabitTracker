package com.daily.habittracker.data.backup

interface BackupRepository {
    suspend fun exportBackupJson(): String

    fun validateBackupJson(json: String): BackupValidationResult

    suspend fun importBackupReplace(backup: DailyBackup)
}
