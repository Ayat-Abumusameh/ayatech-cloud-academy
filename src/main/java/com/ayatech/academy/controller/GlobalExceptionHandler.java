package com.ayatech.academy.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// Global error handler that catches unexpected errors across all controllers
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Log the technical error in the server console and show a safe error page to the user
    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, Model model) {
        logger.error("Application error occurred: ", ex);
        model.addAttribute("errorMessage", "Something went wrong while processing your request. Please try again later.");
        return "error";
    }
}
