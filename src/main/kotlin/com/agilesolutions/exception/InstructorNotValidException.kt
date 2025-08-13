package com.agilesolutions.exception

class InstructorNotValidException(message: String): RuntimeException(message) {
    companion object {
        private const val serialVersionUID: Long = 1L
    }
    override val message: String?
        get() = super.message ?: "Instructor is not valid"

    override fun toString(): String {
        return "InstructorNotValidException(message=$message)"
    }

}
