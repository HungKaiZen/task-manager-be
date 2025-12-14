package com.hungjava.common.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {DateValidator.class})
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.CONSTRUCTOR})
public @interface BirthdayValidator {
    String message() default "Ngày sinh không hợp lệ (dd/MM/yyyy)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

}
