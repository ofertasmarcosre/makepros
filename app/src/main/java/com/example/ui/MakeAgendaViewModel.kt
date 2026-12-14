package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MakeAgendaDatabase
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.BlockedSlotEntity
import com.example.data.model.ClientEntity
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.model.ServiceEntity
import com.example.data.repository.MakeAgendaRepository
import com.example.data.repository.SchedulingEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClientBookingDraft(
    val selectedServiceId: Long? = null,
    val eventType: String = "Evento Social",
    val peopleCount: Int = 1,
    val isHomeService: Boolean = false,
    val selectedNeighborhoodId: Long? = null,
    val addressApprox: String = "",
    val selectedDateIso: String = SchedulingEngine.todayIso(1),
    val selectedStartMinutes: Int? = null,
    val clientName: String = "",
    val clientWhatsapp: String = "",
    val notes: String = ""
)

class MakeAgendaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MakeAgendaRepository(
        MakeAgendaDatabase.getInstance(application).dao()
    )

    val profile: StateFlow<ArtistProfileEntity?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val services: StateFlow<List<ServiceEntity>> = repository.services
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clients: StateFlow<List<ClientEntity>> = repository.clients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appointments: StateFlow<List<AppointmentEntity>> = repository.appointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedSlots: StateFlow<List<BlockedSlotEntity>> = repository.blockedSlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val neighborhoodFees: StateFlow<List<NeighborhoodFeeEntity>> = repository.neighborhoodFees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _bookingDraft = MutableStateFlow(ClientBookingDraft())
    val bookingDraft: StateFlow<ClientBookingDraft> = _bookingDraft.asStateFlow()

    private val _lastCreatedAppointmentId = MutableStateFlow<Long?>(null)
    val lastCreatedAppointmentId: StateFlow<Long?> = _lastCreatedAppointmentId.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    fun observeClient(clientId: Long) = repository.observeClient(clientId)
    fun observeAppointment(appointmentId: Long) = repository.observeAppointment(appointmentId)
    fun observeClientAppointments(clientId: Long) = repository.observeClientAppointments(clientId)

    fun loginArtist(email: String) {
        _isLoggedIn.value = true
        val current = profile.value ?: return
        if (email.isNotBlank() && email != current.email) {
            viewModelScope.launch {
                repository.saveProfile(current.copy(email = email.trim()))
            }
        }
    }

    fun registerArtist(
        name: String,
        studioName: String,
        email: String,
        city: String,
        instagram: String,
        whatsapp: String
    ) {
        viewModelScope.launch {
            val current = profile.value
            val slug = name.lowercase()
                .replace("[^a-z0-9]+".toRegex(), "-")
                .trim('-')
                .ifBlank { "studio-beauty" }
            val updated = (current ?: ArtistProfileEntity(
                id = 1,
                name = name,
                studioName = studioName,
                email = email,
                city = city,
                instagramHandle = instagram,
                whatsappNumber = whatsapp,
                publicSlug = slug,
                bio = "Especialista em maquiagem social, noivas e eventos.",
                workingDaysCsv = "2,3,4,5,6,7",
                workStartMinutes = 8 * 60,
                workEndMinutes = 20 * 60,
                travelBufferMinutes = 30,
                requireApproval = true,
                pixKeyType = "Celular",
                pixKey = whatsapp,
                pixRecipientName = name,
                depositType = "PERCENTAGE",
                depositValue = 30.0,
                depositNotice = "O horário só fica reservado após o pagamento do sinal via Pix.",
                cancellationPolicy = "Reagendamento gratuito com até 48h de antecedência.",
                activePlan = "TRIAL",
                trialDaysLeft = 14,
                isAnnualBilling = false
            )).copy(
                name = name.trim().ifBlank { current?.name ?: "Camila Ferreira" },
                studioName = studioName.trim().ifBlank { current?.studioName ?: "Studio Beauty" },
                email = email.trim().ifBlank { current?.email ?: "contato@makeagendapro.app" },
                city = city.trim().ifBlank { current?.city ?: "São Paulo - SP" },
                instagramHandle = instagram.trim().let {
                    if (it.isBlank()) current?.instagramHandle ?: "@makeagendapro"
                    else if (it.startsWith("@")) it else "@$it"
                },
                whatsappNumber = whatsapp.filter { it.isDigit() }.ifBlank { current?.whatsappNumber ?: "11987654321" },
                publicSlug = slug
            )
            repository.saveProfile(updated)
            _isLoggedIn.value = true
        }
    }

    fun saveProfile(updated: ArtistProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(updated)
        }
    }

    // Appointment actions
    fun approveRequestToAwaitingDeposit(appointment: AppointmentEntity) {
        viewModelScope.launch {
            val nextStatus = if (appointment.depositPaid) {
                AppointmentStatus.CONFIRMADA.dbValue
            } else {
                AppointmentStatus.AGUARDANDO_SINAL.dbValue
            }
            repository.updateAppointment(appointment.copy(status = nextStatus))
        }
    }

    fun confirmDepositReceived(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.updateAppointment(
                appointment.copy(
                    depositPaid = true,
                    status = AppointmentStatus.CONFIRMADA.dbValue,
                    paymentMethod = if (appointment.paymentMethod == "Pendente") "Pix (sinal)" else appointment.paymentMethod
                )
            )
        }
    }

    fun declineOrCancelAppointment(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.updateAppointment(
                appointment.copy(status = AppointmentStatus.CANCELADA.dbValue)
            )
        }
    }

    fun markAppointmentCompleted(
        appointment: AppointmentEntity,
        paymentMethod: String,
        postNotes: String
    ) {
        viewModelScope.launch {
            val mergedNotes = if (postNotes.isBlank()) {
                appointment.notes
            } else if (appointment.notes.isBlank()) {
                postNotes
            } else {
                "${appointment.notes}\nPós-atendimento: $postNotes"
            }
            repository.updateAppointment(
                appointment.copy(
                    status = AppointmentStatus.CONCLUIDA.dbValue,
                    depositPaid = true,
                    remainingPaid = true,
                    paymentMethod = paymentMethod,
                    notes = mergedNotes
                )
            )
        }
    }

    fun markAppointmentNoShow(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.updateAppointment(
                appointment.copy(status = AppointmentStatus.FALTA.dbValue)
            )
        }
    }

    fun markReminderSent(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(reminderSent = true))
        }
    }

    fun rescheduleAppointment(
        appointment: AppointmentEntity,
        newDateIso: String,
        newStartMinutes: Int
    ) {
        viewModelScope.launch {
            repository.updateAppointment(
                appointment.copy(
                    dateIso = newDateIso,
                    startMinutes = newStartMinutes
                )
            )
        }
    }

    // Services CRUD
    fun saveService(service: ServiceEntity) {
        viewModelScope.launch {
            if (service.id == 0L) {
                repository.saveService(service)
            } else {
                repository.updateService(service)
            }
        }
    }

    fun deleteService(service: ServiceEntity) {
        viewModelScope.launch {
            repository.deleteService(service)
        }
    }

    // Clients CRUD
    fun saveClient(client: ClientEntity) {
        viewModelScope.launch {
            if (client.id == 0L) {
                repository.saveClient(client)
            } else {
                repository.updateClient(client)
            }
        }
    }

    // Blocks & neighborhoods
    fun addBlockedSlot(slot: BlockedSlotEntity) {
        viewModelScope.launch {
            repository.addBlockedSlot(slot)
        }
    }

    fun removeBlockedSlot(slot: BlockedSlotEntity) {
        viewModelScope.launch {
            repository.removeBlockedSlot(slot)
        }
    }

    fun addNeighborhoodFee(fee: NeighborhoodFeeEntity) {
        viewModelScope.launch {
            repository.addNeighborhoodFee(fee)
        }
    }

    fun deleteNeighborhoodFee(fee: NeighborhoodFeeEntity) {
        viewModelScope.launch {
            repository.deleteNeighborhoodFee(fee)
        }
    }

    // Plan selection
    fun selectPlan(planName: String, isAnnual: Boolean) {
        val current = profile.value ?: return
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(activePlan = planName, isAnnualBilling = isAnnual)
            )
        }
    }

    // Client Booking Draft
    fun startNewBookingDraft(preselectedServiceId: Long? = null) {
        val defaultService = preselectedServiceId ?: services.value.firstOrNull { it.isActive }?.id
        val defaultNeighborhood = neighborhoodFees.value.firstOrNull()?.id
        _bookingDraft.value = ClientBookingDraft(
            selectedServiceId = defaultService,
            selectedNeighborhoodId = defaultNeighborhood,
            selectedDateIso = SchedulingEngine.todayIso(1)
        )
    }

    fun updateBookingDraft(transform: (ClientBookingDraft) -> ClientBookingDraft) {
        _bookingDraft.update(transform)
    }

    fun submitClientBooking(
        depositPaidNow: Boolean,
        onCreated: (Long) -> Unit
    ) {
        val draft = _bookingDraft.value
        val currentProfile = profile.value ?: return
        val selectedService = services.value.firstOrNull { it.id == draft.selectedServiceId }
            ?: services.value.firstOrNull() ?: return
        val selectedNeighborhood = neighborhoodFees.value.firstOrNull { it.id == draft.selectedNeighborhoodId }
            ?: neighborhoodFees.value.firstOrNull()
        val startMin = draft.selectedStartMinutes ?: (10 * 60)

        viewModelScope.launch {
            val newId = repository.createOrAttachClientAndBook(
                clientName = draft.clientName.ifBlank { "Nova Cliente" },
                clientWhatsapp = draft.clientWhatsapp.ifBlank { "11999990000" },
                service = selectedService,
                eventType = draft.eventType,
                peopleCount = draft.peopleCount,
                dateIso = draft.selectedDateIso,
                startMinutes = startMin,
                isHomeService = draft.isHomeService,
                neighborhood = selectedNeighborhood,
                addressApprox = draft.addressApprox,
                notes = draft.notes,
                depositPaidNow = depositPaidNow,
                profile = currentProfile
            )
            _lastCreatedAppointmentId.value = newId
            onCreated(newId)
        }
    }
}
