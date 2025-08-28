package com.agilesolutions.mongo.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("Course")
data class Course(
    @Id
    var id: Int?,
    var name: String,
    var category: String,
    var instructorId: Int? = null
)