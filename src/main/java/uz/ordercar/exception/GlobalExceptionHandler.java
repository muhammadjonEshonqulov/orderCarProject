package uz.ordercar.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.InvalidDataAccessResourceUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import uz.ordercar.dto.common.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        logger.warn("Data integrity violation: {}", ex.getMessage());

        String message = "Ma'lumotlar bazasi xatosi";

        // Check specific constraint violations
        if (ex.getMessage() != null) {
            if (ex.getMessage().contains("value too long")) {
                message = "Kiritilgan ma'lumot juda uzun";
            } else if (ex.getMessage().contains("duplicate key") || ex.getMessage().contains("already exists")) {
                message = "Bu ma'lumot allaqachon mavjud";
            } else if (ex.getMessage().contains("violates check constraint")) {
                message = "Ma'lumot formati noto'g'ri";
            } else if (ex.getMessage().contains("violates foreign key")) {
                message = "Bog'langan ma'lumot topilmadi";
            } else if (ex.getMessage().contains("violates not-null")) {
                message = "Majburiy maydon bo'sh qoldirilgan";
            }
        }

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(message));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(BusinessException ex, WebRequest request) {
        logger.warn("Business exception: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = new ApiResponse<>(false, "Validatsiya xatosi", errors);
        return ResponseEntity.badRequest().body(response);
    }

    // NEW: Handle missing request body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        logger.warn("HTTP message not readable: {}", ex.getMessage());

        String message = "So'rov tanasi (request body) kerak";

        // Check if it's specifically a missing request body
        if (ex.getMessage() != null && ex.getMessage().contains("Required request body is missing")) {
            message = "So'rov tanasi (JSON ma'lumotlar) yuborilmagan";
        }
        // Check if it's malformed JSON
        else if (ex.getMessage() != null && ex.getMessage().contains("JSON")) {
            message = "Noto'g'ri JSON format";
        }

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(message));
    }

    // NEW: Handle database query errors
    @ExceptionHandler(InvalidDataAccessResourceUsageException.class)
    public ResponseEntity<ApiResponse<Object>> handleInvalidDataAccess(InvalidDataAccessResourceUsageException ex) {
        logger.error("Invalid data access: {}", ex.getMessage());

        String message = "Ma'lumotlar bazasi so'rovi xatosi";

        if (ex.getMessage() != null) {
            if (ex.getMessage().contains("could not determine data type")) {
                message = "So'rov parametrlarida xatolik";
            } else if (ex.getMessage().contains("column") && ex.getMessage().contains("does not exist")) {
                message = "Ma'lumotlar bazasi strukturasi xatosi";
            }
        }

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(message));
    }

    // NEW: Handle missing request parameter
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingRequestParameter(MissingServletRequestParameterException ex) {
        logger.warn("Missing request parameter: {}", ex.getMessage());

        String message = String.format("'%s' parametri majburiy va yuborilmagan", ex.getParameterName());

        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(message));
    }

    // NEW: Handle endpoint not found
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoHandlerFound(NoHandlerFoundException ex) {
        logger.warn("No handler found: {}", ex.getMessage());

        String message = String.format("'%s %s' endpoint topilmadi",
                ex.getHttpMethod(), ex.getRequestURL());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(message));
    }

    // NEW: Handle wrong HTTP method
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        logger.warn("Method not supported: {}", ex.getMessage());

        String supportedMethods = String.join(", ", ex.getSupportedMethods());
        String message = String.format("'%s' metodi qo'llab-quvvatlanmaydi. Qo'llab-quvvatlanadiganlar: %s",
                ex.getMethod(), supportedMethods);

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiResponse.error(message));
    }

    // NEW: Handle type mismatch (e.g., sending string where number expected)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        logger.warn("Type mismatch: {}", ex.getMessage());
        String message = String.format("'%s' parametri uchun noto'g'ri qiymat: %s",
                ex.getName(), ex.getValue());
        return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(message));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentialsException(BadCredentialsException ex) {
        logger.warn("Bad credentials: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Noto'g'ri login yoki parol"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDeniedException(AccessDeniedException ex) {
        logger.warn("Access denied: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Ruxsat berilmagan"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex, WebRequest request) {
        logger.error("Unexpected error: ", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Ichki server xatosi"));
    }
}