package com.example.gymapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {
    // Member Operations
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAllMembers(): Flow<List<MemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MemberEntity)

    @Delete
    suspend fun deleteMember(member: MemberEntity)

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getMemberById(id: String): MemberEntity?

    // Weight Log Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLogEntity)

    @Query("SELECT * FROM weight_logs WHERE memberId = :memberId ORDER BY date DESC")
    fun getWeightLogsForMember(memberId: String): Flow<List<WeightLogEntity>>

    // Workout Log Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("SELECT * FROM workout_logs WHERE memberId = :memberId ORDER BY date DESC")
    fun getWorkoutLogsForMember(memberId: String): Flow<List<WorkoutLogEntity>>
}

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: String,
    val weight: Float,
    val date: Long
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: String,
    val exerciseType: String,
    val date: Long
)
