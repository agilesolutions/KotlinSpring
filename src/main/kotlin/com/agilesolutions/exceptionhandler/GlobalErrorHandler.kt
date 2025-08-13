package com.agilesolutions.exceptionhandler

import com.agilesolutions.exception.CourseNotFoundException
import com.agilesolutions.exception.InstructorNotValidException
import mu.KLogging
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@Component
@ControllerAdvice
class GlobalErrorHandler : ResponseEntityExceptionHandler() {

    companion object: KLogging()

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest
    ): ResponseEntity<Any>? {

        logger.error ( "Validation error: ${ex.message}",ex )
        val errors = ex.bindingResult.allErrors.map { error -> error.defaultMessage!! }.sorted()

        logger.info( "Returning validation errors: $errors" )

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(errors.joinToString ( ", " ) { it })
    }

    fun handleCourseNotFoundException(
        ex: CourseNotFoundException,
        request: WebRequest
    ): ResponseEntity<Any> {

        logger.error("Course not found: ${ex.message}", ex)

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body("Course not found: ${ex.message}")
    }

    fun handleInstructorNotValidException(
        ex: InstructorNotValidException,
        request: WebRequest
    ): ResponseEntity<Any> {

        logger.error("Instructor not valid: ${ex.message}", ex)

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body("Instructor not valid: ${ex.message}")
    }

    @ExceptionHandler(Exception::class)
    fun handleAllExceptions(
        ex: Exception,
        request: WebRequest
    ): ResponseEntity<Any> {

        logger.error("An unexpected error occurred: ${ex.message}", ex)

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body("An unexpected error occurred: ${ex.message}")
    }

}