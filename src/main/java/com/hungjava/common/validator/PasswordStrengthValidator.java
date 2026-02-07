package com.hungjava.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordStrengthValidator implements ConstraintValidator<PasswordStrength, String> {
    private int minLength;
    private int maxLength;
    private boolean requiredUppercase;
    private boolean requiredLowercase;
    private boolean requiredDigit;
    private boolean requiredSpecialChar;


    @Override
    public void initialize(PasswordStrength annotation) {
        this.minLength = annotation.minLength();
        this.maxLength = annotation.maxLength();
        this.requiredUppercase = annotation.requiredUpperCase();
        this.requiredLowercase = annotation.requiredLowerCase();
        this.requiredDigit = annotation.requiredDigit();
        this.requiredSpecialChar = annotation.requiredSpecialChar();
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null) return false;

        if (password.length() < minLength || password.length() > maxLength) return false;

        if (requiredUppercase && !password.matches(".*[A-Z].*")) return false;

        if (requiredLowercase && !password.matches(".*[a-z].*")) return false;

        if (requiredDigit && !password.matches(".*\\d.*")) return false;

        return !requiredSpecialChar || password.matches(".*[^a-zA-Z0-9].*");
    }

}
