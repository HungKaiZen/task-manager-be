package com.hungjava.common.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PasswordStrengthValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordStrength {
    int minLength() default 8;
    int maxLength() default 64;

    boolean requiredUpperCase() default true;
    boolean requiredLowerCase() default true;
    boolean requiredDigit() default true;
    boolean requiredSpecialChar() default true;

    String message() default "Password does not meet strength requirements";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
