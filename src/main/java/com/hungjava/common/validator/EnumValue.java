package com.hungjava.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;
import java.util.stream.Stream;

public class EnumValue implements ConstraintValidator<EnumValueValidator, CharSequence> {
    private List<String> acceptedValues;


    @Override
    public void initialize(EnumValueValidator enumValueValidator) {
        acceptedValues = Stream.of(enumValueValidator.enumClass().getEnumConstants())
                .map(Enum::name)
                .toList();
    }

    @Override
    public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
        return value == null || acceptedValues.contains(value.toString().toUpperCase());
    }
}
