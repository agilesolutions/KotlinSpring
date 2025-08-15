package com.agilesolutions.jpa.entity

import jakarta.persistence.*

@Entity
@Table(name="INSTRUCTORS")
data class Instructor(
    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    var id: Int?,
    var name: String,
    @OneToMany(
        mappedBy = "instructor",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        targetEntity = Course::class
    )
    var courses : List<Course> = mutableListOf()
)