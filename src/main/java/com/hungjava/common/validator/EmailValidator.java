package com.hungjava.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EmailValidator implements ConstraintValidator<EmailValue, String> {
    private static final org.apache.commons.validator.routines.EmailValidator EMAIL_VALIDATOR = org.apache.commons.validator.routines.EmailValidator.getInstance();
    private boolean allowInternational;


    @Override
    public void initialize(EmailValue annotation) {
        this.allowInternational = annotation.allowInternational();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true;

        if (!allowInternational && value.contains("＠")) {
            return false;
        }

        return EMAIL_VALIDATOR.isValid(value);
    }
}
