package com.example.data.repository

import com.example.data.local.MakeAgendaDao
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.ArtistProfileEntity
import com.example.data.model.BlockedSlotEntity
import com.example.data.model.ClientEntity
import com.example.data.model.DepositType
import com.example.data.model.NeighborhoodFeeEntity
import com.example.data.model.ServiceEntity
import kotlinx.coroutines.flow.Flow

class MakeAgendaRepository(private val dao: MakeAgendaDao) {

    val profile: Flow<ArtistProfileEntity?> = dao.observeProfile()
    val services: Flow<List<ServiceEntity>> = dao.observeServices()
    val clients: Flow<List<ClientEntity>> = dao.observeClients()
    val appointments: Flow<List<AppointmentEntity>> = dao.observeAppointments()
    val blockedSlots: Flow<List<BlockedSlotEntity>> = dao.observeBlockedSlots()
    val neighborhoodFees: Flow<List<NeighborhoodFeeEntity>> = dao.observeNeighborhoodFees()

    fun observeClient(id: Long): Flow<ClientEntity?> = dao.observeClientById(id)
    fun observeAppointment(id: Long): Flow<AppointmentEntity?> = dao.observeAppointmentById(id)
    fun observeClientAppointments(clientId: Long): Flow<List<AppointmentEntity>> =
        dao.observeAppointmentsForClient(clientId)

    suspend fun saveProfile(profile: ArtistProfileEntity) = dao.upsertProfile(profile)

    suspend fun saveService(service: ServiceEntity): Long = dao.insertService(service)
    suspend fun updateService(service: ServiceEntity) = dao.updateService(service)
    suspend fun deleteService(service: ServiceEntity) = dao.deleteService(service)

    suspend fun saveClient(client: ClientEntity): Long = dao.insertClient(client)
    suspend fun updateClient(client: ClientEntity) = dao.updateClient(client)

    suspend fun createOrAttachClientAndBook(
        clientName: String,
        clientWhatsapp: String,
        service: ServiceEntity,
        eventType: String,
        peopleCount: Int,
        dateIso: String,
        startMinutes: Int,
        isHomeService: Boolean,
        neighborhood: NeighborhoodFeeEntity?,
        addressApprox: String,
        notes: String,
        depositPaidNow: Boolean,
        profile: ArtistProfileEntity
    ): Long {
        val existingClient = dao.findClientByWhatsapp(clientWhatsapp)
        val clientId = existingClient?.id ?: dao.insertClient(
            ClientEntity(
                name = clientName.trim(),
                whatsapp = clientWhatsapp.trim(),
                instagram = "",
                skinTone = "A definir no atendimento",
                skinType = "Mista",
                allergies = "Nenhuma informada",
                preferences = notes.ifBlank { "A definir no atendimento" },
                photoAuthorized = false,
                notes = "Cadastrada automaticamente pelo link da bio."
            )
        )

        val estimate = SchedulingEngine.calculateEstimate(
            service = service,
            peopleCount = peopleCount,
            isHomeService = isHomeService,
            neighborhood = neighborhood,
            profile = profile
        )

        val initialStatus = when {
            profile.requireApproval -> AppointmentStatus.PENDENTE.dbValue
            depositPaidNow -> AppointmentStatus.CONFIRMADA.dbValue
            else -> AppointmentStatus.AGUARDANDO_SINAL.dbValue
        }

        val appointment = AppointmentEntity(
            clientId = clientId,
            clientName = clientName.trim(),
            clientWhatsapp = clientWhatsapp.trim(),
            serviceId = service.id,
            serviceName = service.name,
            eventType = eventType,
            peopleCount = peopleCount,
            dateIso = dateIso,
            startMinutes = startMinutes,
            totalDurationMinutes = estimate.totalDurationMinutes,
            travelBufferMinutes = estimate.travelBufferMinutes,
            isHomeService = isHomeService,
            neighborhood = if (isHomeService) (neighborhood?.name ?: "Região Central") else profile.studioName,
            addressApprox = if (isHomeService) addressApprox.ifBlank { neighborhood?.name ?: "" } else "Studio ${profile.city}",
            travelFee = estimate.travelFee,
            serviceSubtotal = estimate.serviceSubtotal,
            totalAmount = estimate.totalAmount,
            depositAmount = estimate.depositAmount,
            depositPaid = depositPaidNow,
            remainingPaid = false,
            paymentMethod = if (depositPaidNow) "Pix (sinal)" else "Pendente",
            status = initialStatus,
            notes = notes
        )

        return dao.insertAppointment(appointment)
    }

    suspend fun updateAppointment(appointment: AppointmentEntity) = dao.updateAppointment(appointment)

    suspend fun addBlockedSlot(slot: BlockedSlotEntity): Long = dao.insertBlockedSlot(slot)
    suspend fun removeBlockedSlot(slot: BlockedSlotEntity) = dao.deleteBlockedSlot(slot)

    suspend fun addNeighborhoodFee(fee: NeighborhoodFeeEntity): Long = dao.insertNeighborhoodFee(fee)
    suspend fun deleteNeighborhoodFee(fee: NeighborhoodFeeEntity) = dao.deleteNeighborhoodFee(fee)

    suspend fun seedInitialDataIfNeeded() {
        if (dao.getProfileOnce() != null) return

        val defaultProfile = ArtistProfileEntity(
            id = 1,
            name = "Camila Ferreira",
            studioName = "Studio Camila Ferreira Beauty",
            email = "camila@makeagendapro.app",
            city = "São Paulo - SP",
            instagramHandle = "@camilaferreiramakeup",
            whatsappNumber = "11987654321",
            publicSlug = "camila-ferreira",
            bio = "Especialista em pele iluminada, noivas, madrinhas e maquiagem social de longa duração. Atendimento no studio (Jardins) e em domicílio.",
            workingDaysCsv = "2,3,4,5,6,7", // Seg a Sab
            workStartMinutes = 8 * 60, // 08:00
            workEndMinutes = 20 * 60, // 20:00
            travelBufferMinutes = 30,
            requireApproval = true,
            pixKeyType = "Celular",
            pixKey = "(11) 98765-4321",
            pixRecipientName = "Camila Ferreira Beauty",
            depositType = DepositType.PERCENTAGE.dbValue,
            depositValue = 30.0,
            depositNotice = "O horário só fica reservado após o pagamento do sinal de 30% via Pix.",
            cancellationPolicy = "Reagendamento gratuito com até 48h de antecedência (sujeito à disponibilidade). Em cancelamentos abaixo de 48h ou falta, o sinal não é reembolsável por cobrir a reserva do horário.",
            activePlan = "PROFISSIONAL",
            trialDaysLeft = 14,
            isAnnualBilling = false
        )
        dao.upsertProfile(defaultProfile)

        val services = listOf(
            ServiceEntity(
                id = 1,
                name = "Maquiagem Social Glam",
                category = "Social",
                description = "Preparação de pele blindada, olhos esfumados sob medida e cílios postiços inclusos.",
                price = 230.0,
                durationMinutes = 60,
                isPackage = false,
                includedPeopleCount = 1
            ),
            ServiceEntity(
                id = 2,
                name = "Pacote Noiva Clássica",
                category = "Noiva",
                description = "Teste de maquiagem prévio + produção completa no dia do casamento + kit retoque exclusivo.",
                price = 1280.0,
                durationMinutes = 150,
                isPackage = true,
                includedPeopleCount = 1,
                extraPersonPrice = 210.0,
                extraPersonDurationMinutes = 50
            ),
            ServiceEntity(
                id = 3,
                name = "Combo Noiva + 3 Madrinhas",
                category = "Pacote Grupo",
                description = "Atendimento VIP para noiva e até 3 madrinhas ou mãe da noiva no mesmo local com cronograma organizado.",
                price = 1950.0,
                durationMinutes = 270,
                isPackage = true,
                includedPeopleCount = 4,
                extraPersonPrice = 200.0,
                extraPersonDurationMinutes = 50
            ),
            ServiceEntity(
                id = 4,
                name = "Maquiagem Formanda + Cílios",
                category = "Formanda",
                description = "Pele resistente à pista de dança, iluminação estratégica para flash e cílios tufinhos.",
                price = 260.0,
                durationMinutes = 75,
                isPackage = false,
                includedPeopleCount = 1
            ),
            ServiceEntity(
                id = 5,
                name = "Maquiagem Madrinha / Convidada",
                category = "Social",
                description = "Visual sofisticado harmonizado com o vestido e horário da cerimônia.",
                price = 210.0,
                durationMinutes = 60,
                isPackage = false,
                includedPeopleCount = 1
            )
        )
        dao.insertServices(services)

        val neighborhoods = listOf(
            NeighborhoodFeeEntity(id = 1, name = "Jardins / Pinheiros / Itaim", distanceRange = "Até 5 km", fee = 45.0, extraTravelMinutes = 15),
            NeighborhoodFeeEntity(id = 2, name = "Vila Mariana / Moema / Brooklin", distanceRange = "5 a 10 km", fee = 70.0, extraTravelMinutes = 25),
            NeighborhoodFeeEntity(id = 3, name = "Perdizes / Higienópolis / Paulista", distanceRange = "5 a 10 km", fee = 65.0, extraTravelMinutes = 20),
            NeighborhoodFeeEntity(id = 4, name = "Tatuapé / Santana / Morumbi", distanceRange = "10 a 18 km", fee = 110.0, extraTravelMinutes = 35),
            NeighborhoodFeeEntity(id = 5, name = "Alphaville / Granja Viana / ABC", distanceRange = "Acima de 18 km", fee = 160.0, extraTravelMinutes = 45)
        )
        dao.insertNeighborhoodFees(neighborhoods)

        val clients = listOf(
            ClientEntity(
                id = 1,
                name = "Juliana Mendes",
                whatsapp = "11991234501",
                instagram = "@jumendes",
                skinTone = "Médio quente (NC30)",
                skinType = "Mista a oleosa na zona T",
                allergies = "Látex (usar cola de cílios hipoalergênica sem látex)",
                preferences = "Ama pele glow natural, batom rosa queimado e delineado esfumado marrom.",
                photoAuthorized = true,
                notes = "Noiva de dezembro — já realizou teste em novembro e aprovou paleta rose gold."
            ),
            ClientEntity(
                id = 2,
                name = "Beatriz Nogueira",
                whatsapp = "11992345602",
                instagram = "@bianogueira_",
                skinTone = "Claro neutro (NC20)",
                skinType = "Seca / sensível",
                allergies = "Fragrância forte em primer",
                preferences = "Prefere cobertura leve, sobrancelha natural penteada e gloss nude.",
                photoAuthorized = true,
                notes = "Madrinha de casamento diurno; prefere atendimento cedo."
            ),
            ClientEntity(
                id = 3,
                name = "Larissa Cavalcanti",
                whatsapp = "11993456703",
                instagram = "@laricavalcanti",
                skinTone = "Negro retinto frio (NW50)",
                skinType = "Normal a mista",
                allergies = "Nenhuma conhecida",
                preferences = "Iluminador dourado bronze, olho glam marcante e boca contornada com gloss.",
                photoAuthorized = true,
                notes = "Formanda de Direito — evento com muita foto de flash."
            ),
            ClientEntity(
                id = 4,
                name = "Mariana Duarte",
                whatsapp = "11994567804",
                instagram = "@mariduarte.arq",
                skinTone = "Médio oliva (NC35)",
                skinType = "Oleosa",
                allergies = "Nenhuma conhecida",
                preferences = "Acabamento velvet matte, blush pêssego e cílios naturais.",
                photoAuthorized = false,
                notes = "Prefere não publicar fotos antes/depois no Instagram."
            ),
            ClientEntity(
                id = 5,
                name = "Fernanda Salles",
                whatsapp = "11995678905",
                instagram = "@fesalles",
                skinTone = "Médio claro rosado (NW22)",
                skinType = "Mista",
                allergies = "Sombra com glitter solto (olhos sensíveis com lente)",
                preferences = "Tons champagne e rosê, usa lente de contato.",
                photoAuthorized = true,
                notes = "Cliente recorrente de eventos corporativos."
            )
        )
        dao.insertClients(clients)

        val today = SchedulingEngine.todayIso(0)
        val tomorrow = SchedulingEngine.todayIso(1)
        val day2 = SchedulingEngine.todayIso(2)
        val day3 = SchedulingEngine.todayIso(3)
        val yesterday = SchedulingEngine.todayIso(-1)
        val past3 = SchedulingEngine.todayIso(-3)

        val appointments = listOf(
            AppointmentEntity(
                id = 1,
                clientId = 1,
                clientName = "Juliana Mendes",
                clientWhatsapp = "11991234501",
                serviceId = 3,
                serviceName = "Combo Noiva + 3 Madrinhas",
                eventType = "Noiva",
                peopleCount = 4,
                dateIso = today,
                startMinutes = 9 * 60, // 09:00
                totalDurationMinutes = 270,
                travelBufferMinutes = 45,
                isHomeService = true,
                neighborhood = "Jardins / Pinheiros / Itaim",
                addressApprox = "Hotel Fasano - Rua Vittorio Fasano, Jardins",
                travelFee = 45.0,
                serviceSubtotal = 1950.0,
                totalAmount = 1995.0,
                depositAmount = 598.50,
                depositPaid = true,
                remainingPaid = false,
                paymentMethod = "Pix (sinal)",
                status = AppointmentStatus.CONFIRMADA.dbValue,
                notes = "Noiva + mãe + 2 madrinhas. Lembrar cola sem látex!",
                reminderSent = true
            ),
            AppointmentEntity(
                id = 2,
                clientId = 3,
                clientName = "Larissa Cavalcanti",
                clientWhatsapp = "11993456703",
                serviceId = 4,
                serviceName = "Maquiagem Formanda + Cílios",
                eventType = "Formanda",
                peopleCount = 1,
                dateIso = today,
                startMinutes = 16 * 60, // 16:00
                totalDurationMinutes = 75,
                travelBufferMinutes = 30,
                isHomeService = false,
                neighborhood = defaultProfile.studioName,
                addressApprox = "Studio Jardins",
                travelFee = 0.0,
                serviceSubtotal = 260.0,
                totalAmount = 260.0,
                depositAmount = 78.0,
                depositPaid = true,
                remainingPaid = false,
                paymentMethod = "Pix (sinal)",
                status = AppointmentStatus.CONFIRMADA.dbValue,
                notes = "Vestido verde esmeralda. Quer olho glam dourado.",
                reminderSent = false
            ),
            AppointmentEntity(
                id = 3,
                clientId = 2,
                clientName = "Beatriz Nogueira",
                clientWhatsapp = "11992345602",
                serviceId = 5,
                serviceName = "Maquiagem Madrinha / Convidada",
                eventType = "Madrinha",
                peopleCount = 2,
                dateIso = tomorrow,
                startMinutes = 10 * 60, // 10:00
                totalDurationMinutes = 120,
                travelBufferMinutes = 55,
                isHomeService = true,
                neighborhood = "Vila Mariana / Moema / Brooklin",
                addressApprox = "Av. Bem-te-vi, Moema",
                travelFee = 70.0,
                serviceSubtotal = 420.0,
                totalAmount = 490.0,
                depositAmount = 147.0,
                depositPaid = false,
                remainingPaid = false,
                paymentMethod = "Pendente",
                status = AppointmentStatus.PENDENTE.dbValue,
                notes = "Eu e minha irmã (duas madrinhas). Cerimônia às 15h.",
                reminderSent = false
            ),
            AppointmentEntity(
                id = 4,
                clientId = 5,
                clientName = "Fernanda Salles",
                clientWhatsapp = "11995678905",
                serviceId = 1,
                serviceName = "Maquiagem Social Glam",
                eventType = "Evento Social",
                peopleCount = 1,
                dateIso = tomorrow,
                startMinutes = 15 * 60, // 15:00
                totalDurationMinutes = 60,
                travelBufferMinutes = 30,
                isHomeService = false,
                neighborhood = defaultProfile.studioName,
                addressApprox = "Studio Jardins",
                travelFee = 0.0,
                serviceSubtotal = 230.0,
                totalAmount = 230.0,
                depositAmount = 69.0,
                depositPaid = false,
                remainingPaid = false,
                paymentMethod = "Pendente",
                status = AppointmentStatus.AGUARDANDO_SINAL.dbValue,
                notes = "Jantar de gala da empresa. Usa lente de contato.",
                reminderSent = false
            ),
            AppointmentEntity(
                id = 5,
                clientId = 4,
                clientName = "Mariana Duarte",
                clientWhatsapp = "11994567804",
                serviceId = 1,
                serviceName = "Maquiagem Social Glam",
                eventType = "Evento Social",
                peopleCount = 1,
                dateIso = day2,
                startMinutes = 14 * 60,
                totalDurationMinutes = 60,
                travelBufferMinutes = 30,
                isHomeService = false,
                neighborhood = defaultProfile.studioName,
                addressApprox = "Studio Jardins",
                travelFee = 0.0,
                serviceSubtotal = 230.0,
                totalAmount = 230.0,
                depositAmount = 69.0,
                depositPaid = false,
                remainingPaid = false,
                paymentMethod = "Pendente",
                status = AppointmentStatus.PENDENTE.dbValue,
                notes = "Festa de aniversário à noite. Pele bem matte.",
                reminderSent = false
            ),
            AppointmentEntity(
                id = 6,
                clientId = 1,
                clientName = "Juliana Mendes",
                clientWhatsapp = "11991234501",
                serviceId = 2,
                serviceName = "Pacote Noiva Clássica",
                eventType = "Noiva",
                peopleCount = 1,
                dateIso = yesterday,
                startMinutes = 11 * 60,
                totalDurationMinutes = 150,
                travelBufferMinutes = 30,
                isHomeService = false,
                neighborhood = defaultProfile.studioName,
                addressApprox = "Studio Jardins",
                travelFee = 0.0,
                serviceSubtotal = 1280.0,
                totalAmount = 1280.0,
                depositAmount = 384.0,
                depositPaid = true,
                remainingPaid = true,
                paymentMethod = "Pix",
                status = AppointmentStatus.CONCLUIDA.dbValue,
                notes = "Prévia concluída com sucesso. Base escolhida: Dior Forever 2W.",
                reminderSent = true
            ),
            AppointmentEntity(
                id = 7,
                clientId = 5,
                clientName = "Fernanda Salles",
                clientWhatsapp = "11995678905",
                serviceId = 1,
                serviceName = "Maquiagem Social Glam",
                eventType = "Evento Social",
                peopleCount = 1,
                dateIso = past3,
                startMinutes = 17 * 60,
                totalDurationMinutes = 60,
                travelBufferMinutes = 30,
                isHomeService = false,
                neighborhood = defaultProfile.studioName,
                addressApprox = "Studio Jardins",
                travelFee = 0.0,
                serviceSubtotal = 230.0,
                totalAmount = 230.0,
                depositAmount = 69.0,
                depositPaid = true,
                remainingPaid = true,
                paymentMethod = "Cartão",
                status = AppointmentStatus.CONCLUIDA.dbValue,
                notes = "Amou o batom nude rosado. Voltará mês que vem.",
                reminderSent = true
            ),
            AppointmentEntity(
                id = 8,
                clientId = 4,
                clientName = "Mariana Duarte",
                clientWhatsapp = "11994567804",
                serviceId = 5,
                serviceName = "Maquiagem Madrinha / Convidada",
                eventType = "Madrinha",
                peopleCount = 1,
                dateIso = day3,
                startMinutes = 10 * 60,
                totalDurationMinutes = 60,
                travelBufferMinutes = 30,
                isHomeService = false,
                neighborhood = defaultProfile.studioName,
                addressApprox = "Studio Jardins",
                travelFee = 0.0,
                serviceSubtotal = 210.0,
                totalAmount = 210.0,
                depositAmount = 63.0,
                depositPaid = true,
                remainingPaid = false,
                paymentMethod = "Pix (sinal)",
                status = AppointmentStatus.FALTA.dbValue,
                notes = "Não compareceu no horário reservado. Sinal retido conforme política.",
                reminderSent = true
            )
        )
        dao.insertAppointments(appointments)

        val blocks = listOf(
            BlockedSlotEntity(
                id = 1,
                dateIso = day2,
                startMinutes = 8 * 60,
                endMinutes = 12 * 60,
                fullDay = false,
                reason = "Reposição de estoque e higienização de pincéis"
            ),
            BlockedSlotEntity(
                id = 2,
                dateIso = SchedulingEngine.todayIso(5),
                startMinutes = 8 * 60,
                endMinutes = 20 * 60,
                fullDay = true,
                reason = "Folga pessoal / Curso de noivas"
            )
        )
        dao.insertBlockedSlots(blocks)
    }
}
