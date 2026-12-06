package com.tak.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(IllegalArgumentException ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", 400);
        model.addAttribute("errorTitle", "Bad Request");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleConflict(Exception ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", 409);
        model.addAttribute("errorTitle", "Action Not Allowed");
        String msg = ex instanceof DataIntegrityViolationException
                ? "Cannot complete operation because dependent records (active leases or maintenance tickets) exist."
                : ex.getMessage();
        model.addAttribute("errorMessage", msg);
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler({SecurityException.class, AccessDeniedException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleForbidden(Exception ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", 403);
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler(ResponseStatusException.class)
    public String handleResponseStatus(ResponseStatusException ex, HttpServletRequest request, HttpServletResponse response, Model model) {
        response.setStatus(ex.getStatusCode().value());
        model.addAttribute("statusCode", ex.getStatusCode().value());
        model.addAttribute("errorTitle", ex.getStatusCode().toString());
        model.addAttribute("errorMessage", ex.getReason() != null ? ex.getReason() : "Requested resource could not be accessed.");
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public String handleMaxUploadSize(MaxUploadSizeExceededException ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", 413);
        model.addAttribute("errorTitle", "File Size Limit Exceeded");
        model.addAttribute("errorMessage", "Uploaded file exceeds maximum allowed size (15MB per file). Please upload a smaller image.");
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoResourceFoundException ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", 404);
        model.addAttribute("errorTitle", "Page Not Found");
        model.addAttribute("errorMessage", "The requested resource could not be found.");
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public String handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", 405);
        model.addAttribute("errorTitle", "Method Not Allowed");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneralException(Exception ex, HttpServletRequest request, Model model) {
        model.addAttribute("statusCode", 500);
        model.addAttribute("errorTitle", "Internal Server Error");
        model.addAttribute("errorMessage", "An unexpected error occurred. Our engineering operations team has been notified.");
        model.addAttribute("requestUrl", request.getRequestURI());
        return "error";
    }
}
