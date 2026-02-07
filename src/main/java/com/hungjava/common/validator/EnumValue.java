package com.hungjava.common.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EnumValueValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
public @interface EnumValue {

    Class<? extends Enum<?>> enumClass();

    boolean ignoreCase() default true;

    String message() default "Invalid value. Allowed values: {allowedValues}";


    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

}
