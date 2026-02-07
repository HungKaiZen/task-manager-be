package com.hungjava.common.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /*
     * Handle exception when validate data 400(@PathVariable, @RequestBody, @RequestParam)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            MissingServletRequestParameterException.class,
            ConstraintViolationException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<ErrorResponse> handleValidationException(Exception e, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(Instant.now());
        errorResponse.setStatus(HttpStatus.BAD_REQUEST.value());
        errorResponse.setPath(request.getDescription(false).replace("uri=", ""));

        if (e instanceof MethodArgumentNotValidException) {
            return handleMethodArgumentNotValidException((MethodArgumentNotValidException) e, errorResponse);
        } else if (e instanceof ConstraintViolationException) {
            return handleConstraintViolationException((ConstraintViolationException) e, errorResponse);
        } else if (e instanceof MissingServletRequestParameterException) {
            return handleMissingServletRequestParameterException((MissingServletRequestParameterException) e, errorResponse);
        } else if (e instanceof IllegalArgumentException) {
            return handleIllegalArgumentException((IllegalArgumentException)e, errorResponse);
        } else {
            errorResponse.setMessage(e.getMessage());
            errorResponse.setError("Invalid Data");
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /*
     * Handle InternalAuthenticationServiceException and BadCredentialsException (401)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler({
            InternalAuthenticationServiceException.class,
            BadCredentialsException.class,
            VerificationException.class
    })
    public ResponseEntity<ErrorResponse> handleInternalAuthenticationServiceException(Exception e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(Instant.now());
        responseError.setStatus(UNAUTHORIZED.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));

        if (e instanceof InternalAuthenticationServiceException) {
            responseError.setMessage("Username or password is incorrect");
            responseError.setError(UNAUTHORIZED.getReasonPhrase());
        }else if (e instanceof BadCredentialsException) {
            responseError.setMessage(e.getMessage());
            responseError.setError("Bad Credentials");
        }else if (e instanceof VerificationException) {
            responseError.setMessage(e.getMessage());
            responseError.setError("Verification Failed");
        }

//        return ResponseEntity.status(UNAUTHORIZED).body(responseError);
        return ResponseEntity.ok(responseError);
    }


    @ExceptionHandler(SessionRevokedException.class)
    public ResponseEntity<ErrorResponse> handleSessionRevoked(SessionRevokedException ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(
                Instant.now(),
                HttpStatus.UNAUTHORIZED.value(),
                request.getDescription(false).replace("uri=", ""),
                "Your session has been revoked. Please login again.",
                "SESSION_REVOKED",
                null,
                null
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }


    @ExceptionHandler(DeviceVerificationRequiredException.class)
    public ResponseEntity<ErrorResponse> handleDeviceVerification(Exception e, WebRequest request) {
        ErrorResponse error = new ErrorResponse(
                Instant.now(),
                HttpStatus.ACCEPTED.value(),
                request.getDescription(false).replace("uri=", ""),
                e.getMessage(),
                "DEVICE_VERIFICATION_REQUIRED",
                null,
                null
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(error);
    }



    /*
     * Handle Access Denied Exception (403)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler({AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(Instant.now());
        responseError.setStatus(HttpStatus.FORBIDDEN.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setMessage(e.getMessage());
        responseError.setError("Access Denied");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(responseError);
    }

    /*
     * Handle Account Locked Exception (403 Forbidden)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ErrorResponse> handleLockedException(LockedException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(Instant.now());
        responseError.setStatus(HttpStatus.FORBIDDEN.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError("Account Locked");
        responseError.setMessage(e.getMessage());
        responseError.setRemainingMinutes(e.getRemainingMinutes());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(responseError);
    }




    /*
     * Handle Resource not found exception (404)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(Instant.now());
        responseError.setStatus(HttpStatus.NOT_FOUND.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError(e.getMessage());
        responseError.setMessage("Resource not found");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseError);
    }

    /*
     * Handle Method allow exception (405)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowedException(HttpRequestMethodNotSupportedException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(Instant.now());
        responseError.setStatus(HttpStatus.METHOD_NOT_ALLOWED.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError(e.getMessage() + " for this endpoint");
        responseError.setMessage("Method not allowed");

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(responseError);
    }

    /*
     * Handle Duplicate key exception (409)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKeyException(DuplicateKeyException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(Instant.now());
        responseError.setStatus(HttpStatus.CONFLICT.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError("Duplicate Key Error");
        responseError.setMessage(e.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(responseError);
    }


    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException e,
            WebRequest request
    ) {
        ErrorResponse response = new ErrorResponse();
        response.setTimestamp(Instant.now());
        response.setStatus(HttpStatus.CONFLICT.value());
        response.setPath(request.getDescription(false).replace("uri=", ""));
        response.setError("Duplicate Key Error");
        response.setMessage("Resource already exists");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }


    /*
     * Handle Internal Server errors (500)
     * @param e
     * @param request
     * @return responseError
     * */
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorResponse> handleException(Exception e, WebRequest request) {
//        ErrorResponse responseError = new ErrorResponse();
//        responseError.setTimestamp(new Date());
//        responseError.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
//        responseError.setPath(request.getDescription(false).replace("uri=", ""));
//        responseError.setMessage("An Unexpected error occurred, please try again");
//        responseError.setError("Internal Server Error");
//
//        return responseError;
//    }

    // ----------------- PRIVATE METHODS FOR VALIDATION HANDLING ----------------

    private ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, ErrorResponse errorResponse) {
        errorResponse.setMessage("Missing required parameter: " + e.getParameterName());
        errorResponse.setError("Invalid Parameter");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    private ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException e, ErrorResponse errorResponse) {
        errorResponse.setMessage("Validation Failed");
        errorResponse.setError("Invalid parameter");
        List<String> errors = e.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .toList();
        errorResponse.setErrors(errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    private ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, ErrorResponse errorResponse) {
        errorResponse.setMessage("Validation Failed");
        errorResponse.setError("Invalid Payload");
        List<String> errors = e.getBindingResult().getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();
        errorResponse.setErrors(errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    private ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e, ErrorResponse errorResponse) {
        errorResponse.setMessage(e.getMessage());
        errorResponse.setError("Invalid Argument");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }



}
