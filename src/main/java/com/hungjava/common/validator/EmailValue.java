package com.hungjava.common.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {EmailValidator.class})
@Target({ElementType.FIELD, ElementType.PARAMETER})
public @interface EmailValue {
    String message() default "Invalid email format";
    boolean allowInternational() default true;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
