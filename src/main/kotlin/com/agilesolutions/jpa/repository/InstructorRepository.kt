package com.agilesolutions.jpa.repository

import com.agilesolutions.jpa.entity.Instructor
import org.springframework.data.repository.CrudRepository

interface InstructorRepository: CrudRepository<Instructor, Int> {

    fun findInstructorByName(name : String) : Instructor

}