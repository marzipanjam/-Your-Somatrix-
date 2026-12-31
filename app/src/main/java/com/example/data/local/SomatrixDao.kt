package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CheckInSlotEntry
import com.example.data.model.DailyLog
import com.example.data.model.DoseLog
import com.example.data.model.EvidenceEntry
import com.example.data.model.Intervention
import com.example.data.model.SymptomEntry
import com.example.data.model.TriggerEntry
import com.example.data.model.UserCondition
import com.example.data.model.WeeklyCheckIn
import kotlinx.coroutines.flow.Flow

@Dao
interface SomatrixDao {

    // Conditions
    @Query("SELECT * FROM user_conditions ORDER BY category, name")
    fun observeConditions(): Flow<List<UserCondition>>

    @Query("SELECT * FROM user_conditions WHERE isSelected = 1 ORDER BY name")
    fun observeSelectedConditions(): Flow<List<UserCondition>>

    @Query("SELECT COUNT(*) FROM user_conditions")
    suspend fun countConditions(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConditionsIgnore(items: List<UserCondition>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConditions(items: List<UserCondition>)

    @Query("UPDATE user_conditions SET isSelected = :selected WHERE code = :code")
    suspend fun setConditionSelected(code: String, selected: Boolean)

    // Daily Logs
    @Query("SELECT * FROM daily_logs ORDER BY dateIso DESC")
    fun observeAllDailyLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE dateIso = :dateIso")
    fun observeDailyLog(dateIso: String): Flow<DailyLog?>

    @Query("SELECT * FROM daily_logs WHERE dateIso = :dateIso")
    suspend fun getDailyLogSync(dateIso: String): DailyLog?

    @Query("SELECT * FROM daily_logs ORDER BY dateIso ASC")
    suspend fun getAllDailyLogsSync(): List<DailyLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyLog)

    // Check-In Slots (Morning / Afternoon / Evening)
    @Query("SELECT * FROM checkin_slots ORDER BY dateIso DESC, completedAtMillis ASC")
    fun observeAllCheckInSlots(): Flow<List<CheckInSlotEntry>>

    @Query("SELECT * FROM checkin_slots WHERE dateIso = :dateIso ORDER BY completedAtMillis ASC")
    fun observeSlotsForDate(dateIso: String): Flow<List<CheckInSlotEntry>>

    @Query("SELECT * FROM checkin_slots WHERE dateIso = :dateIso AND slot = :slot LIMIT 1")
    suspend fun getSlotSync(dateIso: String, slot: String): CheckInSlotEntry?

    @Query("SELECT * FROM checkin_slots ORDER BY dateIso ASC, completedAtMillis ASC")
    suspend fun getAllSlotsSync(): List<CheckInSlotEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckInSlot(entry: CheckInSlotEntry)

    // Symptoms
    @Query("SELECT * FROM symptom_entries ORDER BY dateIso DESC, loggedAtMillis DESC")
    fun observeAllSymptoms(): Flow<List<SymptomEntry>>

    @Query("SELECT * FROM symptom_entries WHERE dateIso = :dateIso ORDER BY loggedAtMillis DESC")
    fun observeSymptomsForDate(dateIso: String): Flow<List<SymptomEntry>>

    @Query("SELECT * FROM symptom_entries ORDER BY dateIso ASC, loggedAtMillis ASC")
    suspend fun getAllSymptomsSync(): List<SymptomEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom(entry: SymptomEntry): Long

    @Query("DELETE FROM symptom_entries WHERE id = :id")
    suspend fun deleteSymptom(id: Long)

    // Triggers
    @Query("SELECT * FROM trigger_entries ORDER BY dateIso DESC, loggedAtMillis DESC")
    fun observeAllTriggers(): Flow<List<TriggerEntry>>

    @Query("SELECT * FROM trigger_entries WHERE dateIso = :dateIso ORDER BY loggedAtMillis DESC")
    fun observeTriggersForDate(dateIso: String): Flow<List<TriggerEntry>>

    @Query("SELECT * FROM trigger_entries ORDER BY dateIso ASC, loggedAtMillis ASC")
    suspend fun getAllTriggersSync(): List<TriggerEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrigger(entry: TriggerEntry): Long

    @Query("DELETE FROM trigger_entries WHERE id = :id")
    suspend fun deleteTrigger(id: Long)

    // Interventions
    @Query("SELECT * FROM interventions ORDER BY status ASC, name ASC")
    fun observeInterventions(): Flow<List<Intervention>>

    @Query("SELECT * FROM interventions WHERE id = :id")
    suspend fun getInterventionSync(id: Long): Intervention?

    @Query("SELECT * FROM interventions ORDER BY id ASC")
    suspend fun getAllInterventionsSync(): List<Intervention>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntervention(intervention: Intervention): Long

    @Update
    suspend fun updateIntervention(intervention: Intervention)

    @Query("DELETE FROM interventions WHERE id = :id")
    suspend fun deleteIntervention(id: Long)

    // Dose Logs (+ onset time in minutes)
    @Query("SELECT * FROM dose_logs ORDER BY takenAtMillis DESC")
    fun observeAllDoseLogs(): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE dateIso = :dateIso ORDER BY takenAtMillis DESC")
    fun observeDoseLogsForDate(dateIso: String): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE interventionId = :interventionId ORDER BY takenAtMillis DESC")
    suspend fun getDoseLogsForInterventionSync(interventionId: Long): List<DoseLog>

    @Query("SELECT * FROM dose_logs ORDER BY takenAtMillis ASC")
    suspend fun getAllDoseLogsSync(): List<DoseLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseLog(log: DoseLog): Long

    @Update
    suspend fun updateDoseLog(log: DoseLog)

    @Query("DELETE FROM dose_logs WHERE id = :id")
    suspend fun deleteDoseLog(id: Long)

    // Weekly Check-Ins (after 7 logged days)
    @Query("SELECT * FROM weekly_checkins ORDER BY completedDateIso DESC, createdAtMillis DESC")
    fun observeAllWeeklyCheckIns(): Flow<List<WeeklyCheckIn>>

    @Query("SELECT * FROM weekly_checkins WHERE interventionId = :interventionId ORDER BY weekNumber DESC")
    suspend fun getWeeklyCheckInsForInterventionSync(interventionId: Long): List<WeeklyCheckIn>

    @Query("SELECT * FROM weekly_checkins ORDER BY completedDateIso ASC")
    suspend fun getAllWeeklyCheckInsSync(): List<WeeklyCheckIn>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyCheckIn(entry: WeeklyCheckIn): Long

    // Evidence Vault (pre-seeded offline)
    @Query("SELECT * FROM evidence_entries ORDER BY tier ASC, title ASC")
    fun observeEvidence(): Flow<List<EvidenceEntry>>

    @Query("SELECT COUNT(*) FROM evidence_entries")
    suspend fun countEvidence(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(items: List<EvidenceEntry>)

    // Full Restore Wipe Helpers
    @Query("DELETE FROM daily_logs") suspend fun clearDailyLogs()
    @Query("DELETE FROM checkin_slots") suspend fun clearCheckInSlots()
    @Query("DELETE FROM symptom_entries") suspend fun clearSymptoms()
    @Query("DELETE FROM trigger_entries") suspend fun clearTriggers()
    @Query("DELETE FROM interventions") suspend fun clearInterventions()
    @Query("DELETE FROM dose_logs") suspend fun clearDoseLogs()
    @Query("DELETE FROM weekly_checkins") suspend fun clearWeeklyCheckIns()
}
