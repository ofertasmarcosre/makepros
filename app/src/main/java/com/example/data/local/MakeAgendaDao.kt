package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppointmentEntity
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.BlockedSlotEntity
import com.example.data.model.ClientEntity
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.model.ServiceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MakeAgendaDao {
    // Artist Profile
    @Query("SELECT * FROM artist_profile WHERE id = 1")
    fun observeProfile(): Flow<ArtistProfileEntity?>

    @Query("SELECT * FROM artist_profile WHERE id = 1")
    suspend fun getProfileOnce(): ArtistProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ArtistProfileEntity)

    // Services
    @Query("SELECT * FROM services ORDER BY isPackage DESC, price ASC")
    fun observeServices(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Update
    suspend fun updateService(service: ServiceEntity)

    @Delete
    suspend fun deleteService(service: ServiceEntity)

    // Clients
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun observeClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :id")
    fun observeClientById(id: Long): Flow<ClientEntity?>

    @Query("SELECT * FROM clients WHERE whatsapp = :whatsapp LIMIT 1")
    suspend fun findClientByWhatsapp(whatsapp: String): ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClients(clients: List<ClientEntity>)

    @Update
    suspend fun updateClient(client: ClientEntity)

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY dateIso ASC, startMinutes ASC")
    fun observeAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    fun observeAppointmentById(id: Long): Flow<AppointmentEntity?>

    @Query("SELECT * FROM appointments WHERE clientId = :clientId ORDER BY dateIso DESC, startMinutes DESC")
    fun observeAppointmentsForClient(clientId: Long): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointments(appointments: List<AppointmentEntity>)

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)

    // Blocked slots
    @Query("SELECT * FROM blocked_slots ORDER BY dateIso ASC, startMinutes ASC")
    fun observeBlockedSlots(): Flow<List<BlockedSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedSlot(slot: BlockedSlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedSlots(slots: List<BlockedSlotEntity>)

    @Delete
    suspend fun deleteBlockedSlot(slot: BlockedSlotEntity)

    // Neighborhood travel fees
    @Query("SELECT * FROM neighborhood_fees ORDER BY fee ASC")
    fun observeNeighborhoodFees(): Flow<List<NeighborhoodFeeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNeighborhoodFees(fees: List<NeighborhoodFeeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNeighborhoodFee(fee: NeighborhoodFeeEntity): Long

    @Delete
    suspend fun deleteNeighborhoodFee(fee: NeighborhoodFeeEntity)
}
