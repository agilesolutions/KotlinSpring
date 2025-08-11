package com.agilesolutions.exception

class CourseNotFoundException(s: String) : RuntimeException(s) {
    companion object {
        private const val serialVersionUID = 1L
    }

}
