package com.agilesolutions.repository

import com.agilesolutions.entity.Instructor
import org.springframework.data.repository.CrudRepository

interface InstructorRepository: CrudRepository<Instructor, Int> {

    fun findInstructorByName(name : String) : Instructor

}