package com.agilesolutions.jpa.service

import com.agilesolutions.jpa.dto.InstructorDTO
import com.agilesolutions.jpa.entity.Instructor
import com.agilesolutions.jpa.repository.InstructorRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(propagation = Propagation.REQUIRED)
class InstructorService(val instructorRepository: InstructorRepository) {
    fun createInstructor(instructorDTO: InstructorDTO): InstructorDTO {

        // Convert InstructorDTO to Instructor entity
        val instructor = instructorDTO.let {
            Instructor(it.id, it.name)
        }

        // Save the instructor entity using the repository
        val savedInstructor = instructorRepository.save(instructor)

        // Return the saved instructor as a DTO
        return savedInstructor.let {
            InstructorDTO(it.id, it.name)
        }

    }

    fun findByInstructorId(instructorId: Int): Optional<Instructor> {
        return instructorRepository.findById(instructorId)
    }

}
