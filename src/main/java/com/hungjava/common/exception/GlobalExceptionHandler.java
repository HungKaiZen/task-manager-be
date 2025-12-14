package com.hungjava.common.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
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
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /*
     * Handle exception when validate data 404(@PathVariable, @RequestBody, @RequestParam)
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
    public ErrorResponse handleValidationException(Exception e, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(new Date());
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

        return errorResponse;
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
    public ErrorResponse handleInternalAuthenticationServiceException(Exception e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(new Date());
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

        return responseError;
    }


    @ExceptionHandler(SessionRevokedException.class)
    public ResponseEntity<?> handleSessionRevoked(SessionRevokedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "errorCode", "SESSION_REVOKED",
                "message", "Your session has been revoked. Please login again."
        ));
    }




    /*
     * Handle Access Denied Exception (403)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler({AccessDeniedException.class})
    public ErrorResponse handleAccessDeniedException(AccessDeniedException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(new Date());
        responseError.setStatus(HttpStatus.FORBIDDEN.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setMessage(e.getMessage());
        responseError.setError("Access Denied");

        return responseError;
    }

    /*
     * Handle Account Locked Exception (403 Forbidden)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(LockedException.class)
    public ErrorResponse handleLockedException(LockedException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(new Date());
        responseError.setStatus(HttpStatus.FORBIDDEN.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError("Account Locked");
        responseError.setMessage(e.getMessage());
        responseError.setRemainingSeconds(e.getRemainingSeconds());
        return responseError;
    }




    /*
     * Handle Resource not found exception (404)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ErrorResponse handleResourceNotFoundException(ResourceNotFoundException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(new Date());
        responseError.setStatus(HttpStatus.NOT_FOUND.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError(e.getMessage());
        responseError.setMessage("Resource not found");

        return responseError;
    }

    /*
     * Handle Method allow exception (405)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ErrorResponse handleMethodNotAllowedException(HttpRequestMethodNotSupportedException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(new Date());
        responseError.setStatus(HttpStatus.METHOD_NOT_ALLOWED.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError(e.getMessage() + " for this endpoint");
        responseError.setMessage("Method not allowed");

        return responseError;
    }

    /*
     * Handle Duplicate key exception (409)
     * @param e
     * @param request
     * @return responseError
     * */
    @ExceptionHandler(DuplicateKeyException.class)
    public ErrorResponse handleDuplicateKeyException(DuplicateKeyException e, WebRequest request) {
        ErrorResponse responseError = new ErrorResponse();
        responseError.setTimestamp(new Date());
        responseError.setStatus(HttpStatus.CONFLICT.value());
        responseError.setPath(request.getDescription(false).replace("uri=", ""));
        responseError.setError("Duplicate Key Error");
        responseError.setMessage(e.getMessage());

        return responseError;
    }

    /*
     * Handle Internal Server errors (500)
     * @param e
     * @param request
     * @return responseError
     * */
//    @ExceptionHandler(Exception.class)
//    public ErrorResponse handleException(Exception e, WebRequest request) {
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

    private ErrorResponse handleMissingServletRequestParameterException(MissingServletRequestParameterException e, ErrorResponse errorResponse) {
        errorResponse.setMessage("Missing required parameter: " + e.getParameterName());
        errorResponse.setError("Invalid Parameter");
        return errorResponse;
    }

    private ErrorResponse handleConstraintViolationException(ConstraintViolationException e, ErrorResponse errorResponse) {
        errorResponse.setMessage("Validation Failed");
        errorResponse.setError("Invalid parameter");
        List<String> errors = e.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .toList();
        errorResponse.setErrors(errors);

        return errorResponse;
    }

    private ErrorResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException e, ErrorResponse errorResponse) {
        errorResponse.setMessage("Validation Failed");
        errorResponse.setError("Invalid Payload");
        List<String> errors = e.getBindingResult().getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();
        errorResponse.setErrors(errors);

        return errorResponse;
    }

    private ErrorResponse handleIllegalArgumentException(IllegalArgumentException e, ErrorResponse errorResponse) {
        errorResponse.setMessage(e.getMessage());
        errorResponse.setError("Invalid Argument");

        return errorResponse;
    }



}
