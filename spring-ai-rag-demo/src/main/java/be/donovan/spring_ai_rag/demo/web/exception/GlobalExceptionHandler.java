package be.donovan.spring_ai_rag.demo.web.exception;

import be.donovan.spring_ai_rag.document.DocumentProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(DocumentProcessingService.DocumentProcessingException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleDocumentProcessingException(
            DocumentProcessingService.DocumentProcessingException e,
            Model model) {
        log.error("Document processing error", e);
        model.addAttribute("error", "Failed to process document: " + e.getMessage());
        return "error";
    }
    
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public String handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException e,
            Model model) {
        log.error("File upload size exceeded", e);
        model.addAttribute("error", "File size exceeds maximum allowed size");
        return "error";
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgumentException(
            IllegalArgumentException e,
            Model model) {
        log.error("Invalid argument", e);
        model.addAttribute("error", "Invalid request: " + e.getMessage());
        return "error";
    }
    
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGenericException(Exception e, Model model) {
        log.error("Unexpected error", e);
        model.addAttribute("error", "An unexpected error occurred. Please try again.");
        return "error";
    }
}

