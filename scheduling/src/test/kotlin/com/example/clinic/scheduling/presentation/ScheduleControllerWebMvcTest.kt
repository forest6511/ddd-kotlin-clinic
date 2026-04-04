// ScheduleControllerWebMvcTest.kt
package com.example.clinic.scheduling.presentation

import com.example.clinic.scheduling.application.CreateDayScheduleCommand
import com.example.clinic.scheduling.application.CreateDayScheduleResult
import com.example.clinic.scheduling.application.CreateDayScheduleUseCase
import com.example.clinic.scheduling.application.DayScheduleResult
import com.example.clinic.scheduling.application.GetDayScheduleUseCase
import com.example.clinic.scheduling.application.ScheduleNotFoundException
import com.example.clinic.scheduling.domain.model.DayScheduleId
import com.fasterxml.jackson.databind.ObjectMapper
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.LocalDate
import java.util.UUID

// @WebMvcTest はControllerだけをロードし、UseCaseはMockKでスタブ化する。
// ControllerがDomainを直接知らないことをテスト構成で証明できる。
@WebMvcTest(ScheduleController::class)
@ContextConfiguration(classes = [ScheduleControllerWebMvcTest.TestConfig::class])
class ScheduleControllerWebMvcTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    lateinit var createUseCase: CreateDayScheduleUseCase

    @Autowired
    lateinit var getUseCase: GetDayScheduleUseCase

    @Configuration
    class TestConfig {
        @Bean fun createUseCase() = mockk<CreateDayScheduleUseCase>()
        @Bean fun getUseCase() = mockk<GetDayScheduleUseCase>()
        @Bean fun scheduleController(
            c: CreateDayScheduleUseCase,
            g: GetDayScheduleUseCase,
        ) = ScheduleController(c, g)
    }

    @Test
    fun `POST api schedules — 201 Created を返す`() {
        val scheduleId = DayScheduleId(UUID.randomUUID())
        every { createUseCase.execute(any()) } returns
            CreateDayScheduleResult(scheduleId)

        val body = """
            {
              "doctorId": "${UUID.randomUUID()}",
              "date": "2026-05-01",
              "timeSlots": [
                {"startTime": "09:00", "endTime": "09:30"}
              ]
            }
        """.trimIndent()

        mockMvc.post("/api/schedules") {
            contentType = MediaType.APPLICATION_JSON
            content = body
        }.andExpect {
            status { isCreated() }
            jsonPath("$.scheduleId") { value(scheduleId.value.toString()) }
        }
    }

    @Test
    fun `GET api schedules id — 200 OK を返す`() {
        val scheduleId = UUID.randomUUID()
        val doctorId = UUID.randomUUID()
        every { getUseCase.execute(DayScheduleId(scheduleId)) } returns
            DayScheduleResult(
                scheduleId = scheduleId,
                doctorId = doctorId,
                date = LocalDate.of(2026, 5, 1),
                totalSlots = 3,
                availableSlots = 2,
            )

        mockMvc.get("/api/schedules/$scheduleId")
            .andExpect {
                status { isOk() }
                jsonPath("$.totalSlots") { value(3) }
                jsonPath("$.availableSlots") { value(2) }
            }
    }

    @Test
    fun `GET api schedules id — 存在しないIDは404を返す`() {
        val unknownId = UUID.randomUUID()
        every { getUseCase.execute(DayScheduleId(unknownId)) } throws
            ScheduleNotFoundException(DayScheduleId(unknownId))

        mockMvc.get("/api/schedules/$unknownId")
            .andExpect { status { isNotFound() } }
    }
}
