package com.hanaro.common.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.hanaro.common.validator.AccountNumberValidator;


import java.util.regex.Pattern;

public class AccountNumberValidator implements ConstraintValidator<com.hanaro.common.validator.ValidAccountNumber, String> {

    private static final Pattern pattern = Pattern.compile("^\\d{11}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        if (value == null || value.isBlank()) {
            return true;
        }

        // 공백 / 하이픈 제거
        String normalized = value.replaceAll("[\\s-]", "");

        return pattern.matcher(normalized).matches();
    }
}
