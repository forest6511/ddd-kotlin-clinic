// DoctorIdConverter.kt（インフラ層）
package com.example.clinic.scheduling.infrastructure.jpa

import com.example.clinic.scheduling.domain.model.DoctorId
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter
import java.util.UUID

@Converter(autoApply = true)
class DoctorIdConverter :
    AttributeConverter<DoctorId, UUID> {

    override fun convertToDatabaseColumn(
        attribute: DoctorId?,
    ): UUID? = attribute?.value

    override fun convertToEntityAttribute(
        dbData: UUID?,
    ): DoctorId? = dbData?.let { DoctorId(it) }
}
