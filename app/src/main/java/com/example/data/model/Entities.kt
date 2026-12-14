package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AppointmentStatus(val dbValue: String, val labelPt: String) {
    PENDENTE("PENDENTE", "Pendente"),
    AGUARDANDO_SINAL("AGUARDANDO_SINAL", "Aguardando sinal"),
    CONFIRMADA("CONFIRMADA", "Confirmada"),
    CONCLUIDA("CONCLUIDA", "Concluída"),
    CANCELADA("CANCELADA", "Cancelada"),
    FALTA("FALTA", "Falta");

    companion object {
        fun fromDb(value: String): AppointmentStatus =
            entries.firstOrNull { it.dbValue == value } ?: PENDENTE
    }
}

enum class DepositType(val dbValue: String, val labelPt: String) {
    PERCENTAGE("PERCENTAGE", "Porcentagem (%)"),
    FIXED("FIXED", "Valor fixo (R$)");

    companion object {
        fun fromDb(value: String): DepositType =
            entries.firstOrNull { it.dbValue == value } ?: PERCENTAGE
    }
}

@Entity(tableName = "artist_profile")
data class ArtistProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val studioName: String,
    val email: String,
    val city: String,
    val instagramHandle: String,
    val whatsappNumber: String,
    val publicSlug: String,
    val bio: String,
    val workingDaysCsv: String, // 1=Dom, 2=Seg, 3=Ter, 4=Qua, 5=Qui, 6=Sex, 7=Sab
    val workStartMinutes: Int, // e.g. 540 (09:00)
    val workEndMinutes: Int, // e.g. 1200 (20:00)
    val travelBufferMinutes: Int, // Buffer between appointments
    val requireApproval: Boolean,
    val pixKeyType: String,
    val pixKey: String,
    val pixRecipientName: String,
    val depositType: String, // PERCENTAGE or FIXED
    val depositValue: Double, // e.g. 30.0 (%) or 80.0 (R$)
    val depositNotice: String,
    val cancellationPolicy: String,
    val activePlan: String, // ESSENCIAL, PROFISSIONAL, TRIAL
    val trialDaysLeft: Int,
    val isAnnualBilling: Boolean
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // Social, Noiva, Pacote Grupo, Formanda
    val description: String,
    val price: Double,
    val durationMinutes: Int,
    val isPackage: Boolean = false,
    val includedPeopleCount: Int = 1,
    val extraPersonPrice: Double = 190.0,
    val extraPersonDurationMinutes: Int = 50,
    val isActive: Boolean = true
)

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val whatsapp: String,
    val instagram: String,
    val skinTone: String,
    val skinType: String,
    val allergies: String,
    val preferences: String,
    val photoAuthorized: Boolean,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val clientName: String,
    val clientWhatsapp: String,
    val serviceId: Long,
    val serviceName: String,
    val eventType: String, // Evento Social, Noiva, Madrinha, Formanda
    val peopleCount: Int,
    val dateIso: String, // yyyy-MM-dd
    val startMinutes: Int, // minutes from midnight
    val totalDurationMinutes: Int,
    val travelBufferMinutes: Int,
    val isHomeService: Boolean,
    val neighborhood: String,
    val addressApprox: String,
    val travelFee: Double,
    val serviceSubtotal: Double,
    val totalAmount: Double,
    val depositAmount: Double,
    val depositPaid: Boolean,
    val remainingPaid: Boolean,
    val paymentMethod: String, // Pix, Cartão, Dinheiro, Pendente
    val status: String, // AppointmentStatus.dbValue
    val notes: String,
    val reminderSent: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val endMinutes: Int get() = startMinutes + totalDurationMinutes
    val remainingAmount: Double get() = (totalAmount - depositAmount).coerceAtLeast(0.0)
    val statusEnum: AppointmentStatus get() = AppointmentStatus.fromDb(status)
}

@Entity(tableName = "blocked_slots")
data class BlockedSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val fullDay: Boolean,
    val reason: String
)

@Entity(tableName = "neighborhood_fees")
data class NeighborhoodFeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val distanceRange: String,
    val fee: Double,
    val extraTravelMinutes: Int
)
